package io.github.maxim.database;

import io.github.maxim.entity.Message;

import java.util.List;
import java.util.Optional;

public interface MessageRepository {
    Message save(Message entity);
    Optional<Message> findById(Long id);
    List<Message> findAll();
    List<Message> findByDialogId(Long dialogId);
    void deleteById(Long id);
}