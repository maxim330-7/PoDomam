package io.github.maxim.database;

import io.github.maxim.entity.Messages;

import java.util.List;
import java.util.Optional;

public interface MessagesDatabase {
    Messages save(Messages entity);
    Optional<Messages> findById(Long id);
    List<Messages> findAll();
    List<Messages> findByDialogId(Long dialogId);
    void deleteById(Long id);
}