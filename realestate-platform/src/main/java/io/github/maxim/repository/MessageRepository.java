package io.github.maxim.repository;

import java.util.UUID;

import io.github.maxim.entity.Message;

import java.util.List;
import java.util.Optional;

public interface MessageRepository {
    Message save(Message entity);
    Optional<Message> findById(UUID id);
    List<Message> findAll();
    List<Message> findByDialogId(UUID dialogId);
    List<Message> findByDialogId(UUID dialogId, int offset, int size);
    long countByDialogId(UUID dialogId);
    void deleteById(UUID id);
}
