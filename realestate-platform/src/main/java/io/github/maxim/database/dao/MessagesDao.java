package io.github.maxim.database.dao;

import io.github.maxim.database.MessagesDatabase;
import io.github.maxim.entity.Messages;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class MessagesDao implements MessagesDatabase {

    private final Map<Long, Messages> messagesMap = new HashMap<>();
    private long nextId = 1L;

    public MessagesDao() {
        Messages msg1 = Messages.builder()
                .dialogId(1L)
                .senderId(2L)
                .encryptedText("Здравствуйте, квартира ещё доступна?")
                .isRead(true)
                .build();

        Messages msg2 = Messages.builder()
                .dialogId(1L)
                .senderId(1L)
                .encryptedText("Да, доступна. Когда удобно посмотреть?")
                .isRead(false)
                .build();

        save(msg1);
        save(msg2);
    }

    @Override
    public Messages save(Messages entity) {
        if (entity.getMessageId() == null) {
            entity.setMessageId(nextId++);
        } else if (entity.getMessageId() >= nextId) {
            nextId = entity.getMessageId() + 1;
        }
        messagesMap.put(entity.getMessageId(), entity);
        return entity;
    }

    @Override
    public Optional<Messages> findById(Long id) {
        return Optional.ofNullable(messagesMap.get(id));
    }

    @Override
    public List<Messages> findAll() {
        return new ArrayList<>(messagesMap.values());
    }

    @Override
    public List<Messages> findByDialogId(Long dialogId) {
        return messagesMap.values().stream()
                .filter(m -> Objects.equals(m.getDialogId(), dialogId))
                .sorted(Comparator.comparing(Messages::getSentAt))
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        messagesMap.remove(id);
    }
}