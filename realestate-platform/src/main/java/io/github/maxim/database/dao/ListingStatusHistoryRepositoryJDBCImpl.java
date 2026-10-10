package io.github.maxim.database.dao;

import io.github.maxim.database.ListingStatusHistoryRepository;
import io.github.maxim.entity.ListingStatusHistory;
import io.github.maxim.enums.ListingStatusType;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class ListingStatusHistoryRepositoryJDBCImpl implements ListingStatusHistoryRepository {

    private final Map<Long, ListingStatusHistory> historyMap = new HashMap<>();
    private long nextId = 1L;

    public ListingStatusHistoryRepositoryJDBCImpl() {
        ListingStatusHistory entry1 = new ListingStatusHistory();
        entry1.setUpdatedBy(3L);
        entry1.setListingId(1L);
        entry1.setOldStatus(ListingStatusType.DRAFT);
        entry1.setNewStatus(ListingStatusType.MODERATION);
        entry1.setDescription("Отправлено на модерацию продавцом");

        ListingStatusHistory entry2 = new ListingStatusHistory();
        entry2.setUpdatedBy(2L);
        entry2.setListingId(1L);
        entry2.setOldStatus(ListingStatusType.MODERATION);
        entry2.setNewStatus(ListingStatusType.ACTIVE);
        entry2.setDescription("Одобрено модератором");

        save(entry1);
        save(entry2);
    }

    @Override
    public ListingStatusHistory save(ListingStatusHistory entity) {
        if (entity.getLogId() == null) {
            entity.setLogId(nextId++);
        } else if (entity.getLogId() >= nextId) {
            nextId = entity.getLogId() + 1;
        }
        historyMap.put(entity.getLogId(), entity);
        return entity;
    }

    @Override
    public Optional<ListingStatusHistory> findById(Long id) {
        return Optional.ofNullable(historyMap.get(id));
    }

    @Override
    public List<ListingStatusHistory> findAll() {
        return new ArrayList<>(historyMap.values());
    }

    @Override
    public void deleteById(Long id) {
        historyMap.remove(id);
    }
}