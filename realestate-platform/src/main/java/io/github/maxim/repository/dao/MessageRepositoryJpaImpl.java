package io.github.maxim.repository.dao;

import io.github.maxim.AbstractDao;
import io.github.maxim.repository.MessageRepository;
import io.github.maxim.entity.Message;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class MessageRepositoryJpaImpl extends AbstractDao<Message, Long> implements MessageRepository {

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
    public Optional<Message> findById(Long id) {
        return Optional.ofNullable(find(id));
    }

    @Override
    public List<Message> findAll() {
        return super.findAll();
    }

    @Override
    public List<Message> findAccessibleByEmail(String email) {
        return entityManager.createQuery("SELECT DISTINCT m FROM Message m "
                        + "JOIN m.dialog d LEFT JOIN d.listing l "
                        + "WHERE d.buyer.email = :email OR l.seller.email = :email "
                        + "OR (l IS NULL AND d.assignedAdmin.email = :email) ORDER BY m.sentAt", Message.class)
                .setParameter("email", email)
                .getResultList();
    }

    @Override
    public List<Message> findByDialogId(Long dialogId) {
        return entityManager
                .createQuery("SELECT m FROM Message m WHERE m.dialog.dialogId = :dialogId ORDER BY m.sentAt", Message.class)
                .setParameter("dialogId", dialogId)
                .getResultList();
    }

    @Override
    public void deleteById(Long id) {
        super.delete(id);
    }
}
