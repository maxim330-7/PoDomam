package io.github.maxim.service.serviceimpl;

import java.util.UUID;
import io.github.maxim.repository.GenericDao;
import io.github.maxim.exception.ApiException;
import org.springframework.http.HttpStatus;

import io.github.maxim.repository.MessageRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.dto.CreateMessageDto;
import io.github.maxim.dto.MessageDto;
import io.github.maxim.dto.UpdateMessageDto;
import io.github.maxim.dto.mapper.MessageMapper;
import io.github.maxim.entity.Dialog;
import io.github.maxim.entity.Message;
import io.github.maxim.entity.User;
import io.github.maxim.service.MessageService;
import io.github.maxim.security.AuthorizationService;
import org.slf4j.Logger;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import io.github.maxim.dto.PageResponse;
import io.github.maxim.util.Pagination;

@Service
public class MessageServiceImpl implements MessageService {

    private final MessageRepository dao;
    private final GenericDao<Message, UUID> messageDao;
    private final GenericDao<Dialog, UUID> dialogDao;
    private final MessageMapper mapping;
    private final UserRepository userRepository;
    private final Logger logger;
    private final AuthorizationService authorization;

    @Autowired
    public MessageServiceImpl(MessageRepository dao,
                              GenericDao<Message, UUID> messageDao,
                              GenericDao<Dialog, UUID> dialogDao,
                              MessageMapper mapping,
                              UserRepository userRepository,
                              Logger logger,
                              AuthorizationService authorization) {
        this.dao = dao;
        this.messageDao = messageDao;
        this.dialogDao = dialogDao;
        this.mapping = mapping;
        this.userRepository = userRepository;
        this.logger = logger;
        this.authorization = authorization;
    }

    @Override
    @Transactional
    public MessageDto create(CreateMessageDto dto, String actorEmail) {
        validate(dto);
        Message entity = mapping.toEntity(dto);
        if (!authorization.canSendMessage(dto.getDialogId(), actorEmail)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Message cannot be sent by this account in this dialog");
        }
        Dialog dialog = dialogDao.find(dto.getDialogId());
        if (dialog == null) {
                    logger.warn("Dialog not found for message creation: dialogId={}", dto.getDialogId());
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Dialog not found");
        }
        User sender = userRepository.findByEmail(actorEmail)
                .orElseThrow(() -> {
                    logger.warn("Sender not found for message creation: email={}", actorEmail);
                    return new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Sender not found");
                });
        entity.setDialog(dialog);
        entity.setSender(sender);
        entity.setSentAt(LocalDateTime.now());
        Message saved = messageDao.save(entity);
        logger.info("Message sent: messageId={}, dialogId={}, senderId={}",
                saved.getMessageId(), dialog.getDialogId(), sender.getUserId());
        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public MessageDto getMessage(UUID id, String actorEmail) {
        if (!authorization.canReadMessage(id, actorEmail)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Only a dialog participant can read this message");
        }
        markAsRead(id);
        Message message = messageDao.find(id);
        if (message == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Message not found: id=" + id);
        }
        return mapping.toDto(message);
    }

    @Override
    @Transactional
    public PageResponse<MessageDto> getMessagesByDialog(UUID dialogId, String actorEmail, int page, int size) {
        if (!authorization.canReadMessagesInDialog(dialogId, actorEmail)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Only a dialog participant can read its messages");
        }
        int offset = Pagination.offset(page, size);
        List<MessageDto> messages = dao.findByDialogId(dialogId, offset, size).stream().map(mapping::toDto).toList();
        logger.debug("Fetched {} messages for dialog: dialogId={}", messages.size(), dialogId);
        return new PageResponse<>(messages, page, size, dao.countByDialogId(dialogId));
    }

    @Override
    @Transactional
    public MessageDto update(UUID id, UpdateMessageDto dto, String actorEmail) {
        if (!authorization.canEditMessage(id, actorEmail)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Message cannot be edited by this account");
        }
        Message existing = messageDao.find(id);
        if (existing == null) {
                    logger.warn("Message not found for update: id={}", id);
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Message not found: id=" + id);
        }
        if (existing.getSentAt() == null || existing.getSentAt().plusHours(24).isBefore(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN",
                    "Редактировать сообщение можно только в течение 24 часов после отправки");
        }
        if (dto == null || dto.getEncryptedText() == null || dto.getEncryptedText().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "Некорректные данные сообщения");
        }
        existing.setEncryptedText(dto.getEncryptedText());
        MessageDto result = mapping.toDto(messageDao.update(existing));
        logger.info("Message updated: id={}", id);
        return result;
    }

    private void markAsRead(UUID id) {
        Message existing = messageDao.find(id);
        if (existing == null) {
                    logger.warn("Message not found for mark-as-read: id={}", id);
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Message not found: id=" + id);
        }
        existing.setIsRead(true);
        mapping.toDto(messageDao.update(existing));
        logger.info("Message marked as read: id={}", id);
    }

    @Override
    @Transactional
    public void deleteMessage(UUID id, String actorEmail) {
        if (!authorization.canDeleteMessage(id, actorEmail)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Message cannot be deleted by this account");
        }
        Message message = messageDao.find(id);
        if (message == null) {
            logger.warn("Message not found for deletion: id={}", id);
            throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Message not found: id=" + id);
        }
        messageDao.delete(id);
        logger.info("Message deleted: id={}", id);
    }

    private void validate(CreateMessageDto dto) {
        if (dto == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "Message request is required");
        }
        if (dto.getDialogId() == null) {
            logger.warn("Message validation failed: dialogId is required");
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "dialogId is required");
        }
        if (dto.getEncryptedText() == null || dto.getEncryptedText().isBlank()) {
            logger.warn("Message validation failed: encryptedText is required");
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "encryptedText is required");
        }
    }
}
