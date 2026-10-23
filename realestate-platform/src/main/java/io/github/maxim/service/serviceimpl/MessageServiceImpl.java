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

    @Autowired
    public MessageServiceImpl(MessageRepository dao,
                              MessageMapper mapping,
                              DialogRepository dialogRepository,
                              UserRepository userRepository,
                              Logger logger) {
        this.dao = dao;
        this.mapping = mapping;
        this.dialogRepository = dialogRepository;
        this.userRepository = userRepository;
        this.logger = logger;
    }

    @Override
    @Transactional
    public MessageDto create(CreateMessageDto dto) {
        validate(dto);
        Message entity = mapping.toEntity(dto);
        Dialog dialog = dialogRepository.findById(dto.getDialogId())
                .orElseThrow(() -> {
                    logger.warn("Dialog not found for message creation: dialogId={}", dto.getDialogId());
                    return new NoSuchElementException("Dialog not found");
                });
        User sender = userRepository.findById(dto.getSenderId())
                .orElseThrow(() -> {
                    logger.warn("Sender not found for message creation: senderId={}", dto.getSenderId());
                    return new NoSuchElementException("Sender not found");
                });
        entity.setDialog(dialog);
        entity.setSender(sender);
        entity.setSentAt(LocalDateTime.now());
        Message saved = dao.save(entity);
        // Логируем факт отправки, но НЕ текст сообщения (он чувствительный)
        logger.info("Message sent: messageId={}, dialogId={}, senderId={}",
                saved.getMessageId(), dialog.getDialogId(), sender.getUserId());
        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public MessageDto getMessage(Long id) {
        return dao.findById(id)
                .map(mapping::toDto)
                .orElseThrow(() -> {
                    logger.warn("Message not found: id={}", id);
                    return new NoSuchElementException("Message not found: id=" + id);
                });
    }

    @Override
    @Transactional
    public List<MessageDto> getAllMessages() {
        List<MessageDto> messages = dao.findAll().stream().map(mapping::toDto).toList();
        logger.debug("Fetched {} messages (all)", messages.size());
        return messages;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageDto> getMessagesForUser(String email) {
        List<MessageDto> messages = dao.findAccessibleByEmail(email).stream().map(mapping::toDto).toList();
        logger.debug("Fetched {} messages for user: email={}", messages.size(), email);
        return messages;
    }

    @Override
    @Transactional
    public List<MessageDto> getMessagesByDialog(Long dialogId) {
        List<MessageDto> messages = dao.findByDialogId(dialogId).stream().map(mapping::toDto).toList();
        logger.debug("Fetched {} messages for dialog: dialogId={}", messages.size(), dialogId);
        return messages;
    }

    @Override
    @Transactional
    public MessageDto update(Long id, UpdateMessageDto dto) {
        Message existing = dao.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Message not found for update: id={}", id);
                    return new NoSuchElementException("Message not found: id=" + id);
                });
        mapping.updateEntityFromDto(dto, existing);
        MessageDto result = mapping.toDto(dao.save(existing));
        logger.info("Message updated: id={}", id);
        return result;
    }

    @Override
    @Transactional
    public MessageDto markAsRead(Long id) {
        Message existing = dao.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Message not found for mark-as-read: id={}", id);
                    return new NoSuchElementException("Message not found: id=" + id);
                });
        existing.setIsRead(true);
        MessageDto result = mapping.toDto(dao.save(existing));
        logger.info("Message marked as read: id={}", id);
        return result;
    }

    @Override
    @Transactional
    public void deleteMessage(Long id) {
        if (dao.findById(id).isEmpty()) {
            logger.warn("Message not found for deletion: id={}", id);
            throw new NoSuchElementException("Message not found: id=" + id);
        }
        dao.deleteById(id);
        logger.info("Message deleted: id={}", id);
    }

    private void validate(CreateMessageDto dto) {
        if (dto.getDialogId() == null) {
            logger.warn("Message validation failed: dialogId is required");
            throw new IllegalArgumentException("dialogId is required");
        }
        if (dto.getSenderId() == null) {
            logger.warn("Message validation failed: senderId is required");
            throw new IllegalArgumentException("senderId is required");
        }
        if (dto.getEncryptedText() == null || dto.getEncryptedText().isBlank()) {
            logger.warn("Message validation failed: encryptedText is required");
            throw new IllegalArgumentException("encryptedText is required");
        }
    }
}