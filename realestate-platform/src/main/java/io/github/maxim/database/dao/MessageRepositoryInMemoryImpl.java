package io.github.maxim.database.dao;

import io.github.maxim.database.MessageRepository;
import io.github.maxim.entity.Message;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Repository
public class MessageRepositoryInMemoryImpl implements MessageRepository {

    private final Map<Long, Message> messagesMap = new HashMap<>();
    private long nextId = 1L;

    public MessageRepositoryInMemoryImpl() {
        Message msg1 = new Message();
        msg1.setDialogId(1L);
        msg1.setSenderId(2L);
        msg1.setEncryptedText("Здравствуйте, квартира ещё доступна?");
        msg1.setIsRead(true);

        Message msg2 = new Message();
        msg2.setDialogId(1L);
        msg2.setSenderId(1L);
        msg2.setEncryptedText("Да, доступна. Когда удобно посмотреть?");
        msg2.setIsRead(false);

        save(msg1);
        save(msg2);
    }

    @Override
    public Message save(Message entity) {
        if (entity.getMessageId() == null) {
            entity.setMessageId(nextId++);
        } else if (entity.getMessageId() >= nextId) {
            nextId = entity.getMessageId() + 1;
        }
        messagesMap.put(entity.getMessageId(), entity);
        return entity;
    }

    @Override
    public Optional<Message> findById(Long id) {
        return Optional.ofNullable(messagesMap.get(id));
    }

    @Override
    public List<Message> findAll() {
        return new ArrayList<>(messagesMap.values());
    }

    @Override
    public List<Message> findByDialogId(Long dialogId) {
        return messagesMap.values().stream()
                .filter(m -> Objects.equals(m.getDialogId(), dialogId))
                .sorted(Comparator.comparing(Message::getSentAt))
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        messagesMap.remove(id);
    }
}