package io.github.maxim.repository.dao;

import io.github.maxim.AbstractDao;
import io.github.maxim.repository.ListingStatusHistoryRepository;
import io.github.maxim.entity.ListingStatusHistory;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class ListingStatusHistoryRepositoryJpaImpl extends AbstractDao<ListingStatusHistory, Long>  implements ListingStatusHistoryRepository {

    public ListingStatusHistoryRepositoryJpaImpl() {
        super(ListingStatusHistory.class);
    }

    @Override
    public ListingStatusHistory save(ListingStatusHistory entity) {
        if (entity.getLogId() == null) {
            return super.save(entity);
        }
        return super.update(entity);
    }

    @Override
    public Optional<ListingStatusHistory> findById(Long id) {
        return Optional.ofNullable(find(id));
    }

    @Override
    public List<ListingStatusHistory> findAll() {
        return super.findAll();
    }

    @Override
    public void deleteById(Long id) {
        super.delete(id);
    }
}