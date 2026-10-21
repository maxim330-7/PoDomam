package io.github.maxim.repository;

import io.github.maxim.entity.Message;

import java.util.List;
import java.util.Optional;

public interface MessageRepository {
    Message save(Message entity);
    Optional<Message> findById(Long id);
    List<Message> findAll();
    List<Message> findAccessibleByEmail(String email);
    List<Message> findByDialogId(Long dialogId);
    void deleteById(Long id);
}
