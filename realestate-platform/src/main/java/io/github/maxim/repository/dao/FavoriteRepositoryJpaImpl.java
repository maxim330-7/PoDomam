package io.github.maxim.repository.dao;

import io.github.maxim.AbstractDao;
import io.github.maxim.repository.FavoriteRepository;
import io.github.maxim.entity.Favorite;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class FavoriteRepositoryJpaImpl
        extends AbstractDao<Favorite, Favorite.FavoriteId>
        implements FavoriteRepository {

    public FavoriteRepositoryJpaImpl() {
        super(Favorite.class);
    }

    @Override
    public Favorite save(Favorite entity) {
        return entityManager.merge(entity);
    }

    @Override
    public boolean existsById(Long listingId, String viewerEmail) {
        if (viewerEmail == null) return false;
        Long count = entityManager.createQuery("""
            SELECT COUNT(f)
              FROM Favorite f
             WHERE f.listing.listingId = :listingId
               AND f.user.email = :email
            """, Long.class)
                .setParameter("listingId", listingId)
                .setParameter("email", viewerEmail)
                .getSingleResult();
        return count > 0;
    }

    @Override
    public void deleteById(Favorite.FavoriteId id) {
        super.delete(id);
    }

    @Override
    public List<Favorite> findAll() {
        return super.findAll();
    }

    @Override
    public Optional<Favorite> findByListingIdAndUserId(Long listingId, Long userId) {
        return entityManager
                .createQuery("SELECT f FROM Favorite f WHERE f.listing.listingId = :listingId AND f.user.userId = :userId",
                        Favorite.class)
                .setParameter("listingId", listingId)
                .setParameter("userId", userId)
                .getResultStream()
                .findFirst();
    }

    @Override
    public List<Favorite> findByUserId(Long userId) {
        return entityManager
                .createQuery("SELECT f FROM Favorite f WHERE f.user.userId = :userId", Favorite.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    @Override
    public List<Favorite> findByListingId(Long listingId) {
        return entityManager
                .createQuery("SELECT f FROM Favorite f WHERE f.listing.listingId = :listingId", Favorite.class)
                .setParameter("listingId", listingId)
                .getResultList();
    }

    @Override
    public void deleteByListingIdAndUserId(Long listingId, Long userId) {
        entityManager.createQuery("DELETE FROM Favorite f WHERE f.listing.listingId = :listingId AND f.user.userId = :userId")
                .setParameter("listingId", listingId)
                .setParameter("userId", userId)
                .executeUpdate();
    }

    @Override
    public long countByListingId(Long listingId) {
        return entityManager.createQuery("""
            SELECT COUNT(f)
              FROM Favorite f
             WHERE f.listing.listingId = :listingId
            """, Long.class)
                .setParameter("listingId", listingId)
                .getSingleResult();
    }
}