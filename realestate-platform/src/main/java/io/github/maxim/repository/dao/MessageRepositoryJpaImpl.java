package io.github.maxim.repository.dao;

import java.util.UUID;

import io.github.maxim.AbstractDao;
import io.github.maxim.repository.MessageRepository;
import io.github.maxim.entity.Message;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class MessageRepositoryJpaImpl extends AbstractDao<Message, UUID> implements MessageRepository {

    public MessageRepositoryJpaImpl() {
        super(Message.class);
    }

    @Override
    public Message save(Message entity) {
        if (entity.getMessageId() == null) {
            return super.save(entity);
        }
        return super.update(entity);
    }

    @Override
    public Optional<Message> findById(UUID id) {
        return Optional.ofNullable(find(id));
    }

    @Override
    public List<Message> findByDialogId(UUID dialogId) {
        return entityManager
                .createQuery("SELECT m FROM Message m WHERE m.dialog.dialogId = :dialogId ORDER BY m.sentAt", Message.class)
                .setParameter("dialogId", dialogId)
                .getResultList();
    }

    @Override
    public List<Message> findByDialogId(UUID dialogId, int offset, int size) {
        return entityManager.createQuery("SELECT m FROM Message m WHERE m.dialog.dialogId = :dialogId ORDER BY m.sentAt, m.messageId", Message.class)
                .setParameter("dialogId", dialogId).setFirstResult(offset).setMaxResults(size).getResultList();
    }

    @Override
    public long countByDialogId(UUID dialogId) {
        return entityManager.createQuery("SELECT COUNT(m) FROM Message m WHERE m.dialog.dialogId = :dialogId", Long.class)
                .setParameter("dialogId", dialogId).getSingleResult();
    }

    @Override
    public void deleteById(UUID id) {
        super.delete(id);
    }
}
