package io.github.maxim.repository.dao;

import java.util.UUID;

import io.github.maxim.AbstractDao;
import io.github.maxim.repository.BlockedUserRepository;
import io.github.maxim.entity.BlockedUser;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class BlockedUserRepositoryJpaImpl
        extends AbstractDao<BlockedUser, BlockedUser.BlockedUserId>
        implements BlockedUserRepository {

    public BlockedUserRepositoryJpaImpl() {
        super(BlockedUser.class);
    }

    @Override
    public BlockedUser save(BlockedUser entity) {
        return entityManager.merge(entity);
    }

    @Override
    public Optional<BlockedUser> findByBlockedByUserIdAndBlockedUserId(UUID blockedByUserId, UUID blockedUserId) {
        return entityManager
                .createQuery("""
                        SELECT b FROM BlockedUser b
                        WHERE b.id.blockedByUserId = :blockedByUserId
                          AND b.id.blockedUserId = :blockedUserId
                        """, BlockedUser.class)
                .setParameter("blockedByUserId", blockedByUserId)
                .setParameter("blockedUserId", blockedUserId)
                .getResultStream()
                .findFirst();
    }

    @Override
    public List<BlockedUser> findAll() {
        return super.findAll();
    }

    @Override
    public List<BlockedUser> findByBlockedByUserId(UUID blockedByUserId) {
        return entityManager
                .createQuery("""
                        SELECT b FROM BlockedUser b
                        WHERE b.id.blockedByUserId = :blockedByUserId
                        """, BlockedUser.class)
                .setParameter("blockedByUserId", blockedByUserId)
                .getResultList();
    }

    @Override
    public List<BlockedUser> findBlockersOf(UUID blockedUserId) {
        return entityManager
                .createQuery("""
                        SELECT b FROM BlockedUser b
                        WHERE b.id.blockedUserId = :blockedUserId
                        """, BlockedUser.class)
                .setParameter("blockedUserId", blockedUserId)
                .getResultList();
    }

    @Override
    public void deleteByBlockedByUserIdAndBlockedUserId(UUID blockedByUserId, UUID blockedUserId) {
        entityManager
                .createQuery("""
                        DELETE FROM BlockedUser b
                        WHERE b.id.blockedByUserId = :blockedByUserId
                          AND b.id.blockedUserId = :blockedUserId
                        """)
                .setParameter("blockedByUserId", blockedByUserId)
                .setParameter("blockedUserId", blockedUserId)
                .executeUpdate();
    }
}