package io.github.maxim.repository;

import java.util.UUID;

import io.github.maxim.entity.Message;

import java.util.List;
import java.util.Optional;

public interface MessageRepository {
    List<Message> findByDialogId(UUID dialogId, int offset, int size);
    long countByDialogId(UUID dialogId);
}
