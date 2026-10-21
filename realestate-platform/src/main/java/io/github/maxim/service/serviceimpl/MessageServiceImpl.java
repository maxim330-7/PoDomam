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


    @Autowired
    public MessageServiceImpl(MessageRepository dao,
                              MessageMapper mapping,
                              DialogRepository dialogRepository,
                              UserRepository userRepository) {
        this.dao = dao;
        this.mapping = mapping;
        this.dialogRepository = dialogRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public MessageDto create(CreateMessageDto dto) {
        validate(dto);
        Message entity = mapping.toEntity(dto);
        Dialog dialog = dialogRepository.findById(dto.getDialogId())
                .orElseThrow(() -> new NoSuchElementException("Dialog not found"));
        User sender = userRepository.findById(dto.getSenderId())
                .orElseThrow(() -> new NoSuchElementException("Sender not found"));
        entity.setDialog(dialog);
        entity.setSender(sender);
        entity.setSentAt(LocalDateTime.now());
        Message saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public MessageDto getMessage(Long id) {
        return dao.findById(id)
                .map(mapping::toDto)
                .orElseThrow(() -> new NoSuchElementException("Message not found: id=" + id));
    }

    @Override
    @Transactional
    public List<MessageDto> getAllMessages() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageDto> getMessagesForUser(String email) {
        return dao.findAccessibleByEmail(email).stream().map(mapping::toDto).toList();
    }

    @Override
    @Transactional
    public List<MessageDto> getMessagesByDialog(Long dialogId) {
        return dao.findByDialogId(dialogId).stream().map(mapping::toDto).toList();
    }

    @Override
    @Transactional
    public MessageDto update(Long id, UpdateMessageDto dto) {
        Message existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Message not found: id=" + id));
        mapping.updateEntityFromDto(dto, existing);
        return mapping.toDto(dao.save(existing));
    }

    @Override
    @Transactional
    public MessageDto markAsRead(Long id) {
        Message existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Message not found: id=" + id));
        existing.setIsRead(true);
        return mapping.toDto(dao.save(existing));
    }

    @Override
    @Transactional
    public void deleteMessage(Long id) {
        dao.deleteById(id);
    }

    private void validate(CreateMessageDto dto) {
        if (dto.getDialogId() == null) {
            throw new IllegalArgumentException("dialogId is required");
        }
        if (dto.getSenderId() == null) {
            throw new IllegalArgumentException("senderId is required");
        }
        if (dto.getEncryptedText() == null || dto.getEncryptedText().isBlank()) {
            throw new IllegalArgumentException("encryptedText is required");
        }
    }
}
