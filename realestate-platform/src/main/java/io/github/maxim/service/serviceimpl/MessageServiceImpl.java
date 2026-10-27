package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.DialogRepository;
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
import org.springframework.security.access.AccessDeniedException;
import org.slf4j.Logger;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class MessageServiceImpl implements MessageService {

    private final MessageRepository dao;
    private final MessageMapper mapping;
    private final DialogRepository dialogRepository;
    private final UserRepository userRepository;
    private final Logger logger;
    private final AuthorizationService authorization;

    @Autowired
    public MessageServiceImpl(MessageRepository dao,
                              MessageMapper mapping,
                              DialogRepository dialogRepository,
                              UserRepository userRepository,
                              Logger logger,
                              AuthorizationService authorization) {
        this.dao = dao;
        this.mapping = mapping;
        this.dialogRepository = dialogRepository;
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
            throw new AccessDeniedException("Message cannot be sent by this account in this dialog");
        }
        Dialog dialog = dialogRepository.findById(dto.getDialogId())
                .orElseThrow(() -> {
                    logger.warn("Dialog not found for message creation: dialogId={}", dto.getDialogId());
                    return new NoSuchElementException("Dialog not found");
                });
        User sender = userRepository.findByEmail(actorEmail)
                .orElseThrow(() -> {
                    logger.warn("Sender not found for message creation: email={}", actorEmail);
                    return new NoSuchElementException("Sender not found");
                });
        entity.setDialog(dialog);
        entity.setSender(sender);
        entity.setSentAt(LocalDateTime.now());
        Message saved = dao.save(entity);
        logger.info("Message sent: messageId={}, dialogId={}, senderId={}",
                saved.getMessageId(), dialog.getDialogId(), sender.getUserId());
        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public MessageDto getMessage(Long id, String actorEmail) {
        if (!authorization.canReadMessage(id, actorEmail)) {
            throw new AccessDeniedException("Only a dialog participant can read this message");
        }
        markAsRead(id);
        return dao.findById(id)
                .map(mapping::toDto)
                .orElseThrow(() -> new NoSuchElementException("Message not found: id=" + id));
    }

    @Override
    @Transactional
    public List<MessageDto> getMessagesByDialog(Long dialogId, String actorEmail) {
        if (!authorization.canReadMessagesInDialog(dialogId, actorEmail)) {
            throw new AccessDeniedException("Only a dialog participant can read its messages");
        }
        List<MessageDto> messages = dao.findByDialogId(dialogId).stream().map(mapping::toDto).toList();
        logger.debug("Fetched {} messages for dialog: dialogId={}", messages.size(), dialogId);
        return messages;
    }

    @Override
    @Transactional
    public MessageDto update(Long id, UpdateMessageDto dto, String actorEmail) {
        if (!authorization.canEditMessage(id, actorEmail)) {
            throw new AccessDeniedException("Message cannot be edited by this account");
        }
        Message existing = dao.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Message not found for update: id={}", id);
                    return new NoSuchElementException("Message not found: id=" + id);
                });
        if (dto == null || dto.getEncryptedText() == null || dto.getEncryptedText().isBlank()) {
            throw new IllegalArgumentException("Message text is required");
        }
        existing.setEncryptedText(dto.getEncryptedText());
        MessageDto result = mapping.toDto(dao.save(existing));
        logger.info("Message updated: id={}", id);
        return result;
    }

    private void markAsRead(Long id) {
        Message existing = dao.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Message not found for mark-as-read: id={}", id);
                    return new NoSuchElementException("Message not found: id=" + id);
                });
        existing.setIsRead(true);
        mapping.toDto(dao.save(existing));
        logger.info("Message marked as read: id={}", id);
    }

    @Override
    @Transactional
    public void deleteMessage(Long id, String actorEmail) {
        if (!authorization.canDeleteMessage(id, actorEmail)) {
            throw new AccessDeniedException("Message cannot be deleted by this account");
        }
        if (dao.findById(id).isEmpty()) {
            logger.warn("Message not found for deletion: id={}", id);
            throw new NoSuchElementException("Message not found: id=" + id);
        }
        dao.deleteById(id);
        logger.info("Message deleted: id={}", id);
    }

    private void validate(CreateMessageDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Message request is required");
        }
        if (dto.getDialogId() == null) {
            logger.warn("Message validation failed: dialogId is required");
            throw new IllegalArgumentException("dialogId is required");
        }
        if (dto.getEncryptedText() == null || dto.getEncryptedText().isBlank()) {
            logger.warn("Message validation failed: encryptedText is required");
            throw new IllegalArgumentException("encryptedText is required");
        }
    }
}
