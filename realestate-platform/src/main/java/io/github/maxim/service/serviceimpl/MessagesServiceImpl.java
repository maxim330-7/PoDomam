package io.github.maxim.service.serviceimpl;

import io.github.maxim.database.MessagesDatabase;
import io.github.maxim.dto.CreateMessagesDto;
import io.github.maxim.dto.MessagesDto;
import io.github.maxim.dto.UpdateMessagesDto;
import io.github.maxim.dto.mapping.MessagesMapping;
import io.github.maxim.entity.Messages;
import io.github.maxim.service.MessagesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Component
public class MessagesServiceImpl implements MessagesService {

    private final MessagesDatabase dao;
    private final MessagesMapping mapping;

    @Autowired
    public MessagesServiceImpl(MessagesDatabase dao, MessagesMapping mapping) {
        this.dao = dao;
        this.mapping = mapping;
    }

    @Override
    public MessagesDto create(CreateMessagesDto dto) {
        validate(dto);
        Messages entity = mapping.toEntity(dto);
        Messages saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    public Optional<MessagesDto> getMessage(Long id) {
        return dao.findById(id).map(mapping::toDto);
    }

    @Override
    public List<MessagesDto> getAllMessages() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    public List<MessagesDto> getMessagesByDialog(Long dialogId) {
        return dao.findByDialogId(dialogId).stream().map(mapping::toDto).toList();
    }

    @Override
    public MessagesDto update(Long id, UpdateMessagesDto dto) {
        Messages existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Message not found: id=" + id));
        mapping.updateEntityFromDto(dto, existing);
        return mapping.toDto(dao.save(existing));
    }

    @Override
    public MessagesDto markAsRead(Long id) {
        Messages existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Message not found: id=" + id));
        existing.setIsRead(true);
        return mapping.toDto(dao.save(existing));
    }

    @Override
    public void deleteMessage(Long id) {
        dao.deleteById(id);
    }

    private void validate(CreateMessagesDto dto) {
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