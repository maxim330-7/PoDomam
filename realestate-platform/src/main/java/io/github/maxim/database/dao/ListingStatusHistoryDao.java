package io.github.maxim.database.dao;

import io.github.maxim.database.ListingStatusHistoryDatabase;
import io.github.maxim.entity.ListingStatusHistory;
import io.github.maxim.enums.ListingStatusType;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class ListingStatusHistoryDao implements ListingStatusHistoryDatabase {

    private final Map<Long, ListingStatusHistory> historyMap = new HashMap<>();
    private long nextId = 1L;

    public ListingStatusHistoryDao() {
        ListingStatusHistory entry1 = ListingStatusHistory.builder()
                .updatedBy(3L)
                .listingId(1L)
                .oldStatus(ListingStatusType.DRAFT)
                .newStatus(ListingStatusType.MODERATION)
                .description("Отправлено на модерацию продавцом")
                .build();

        ListingStatusHistory entry2 = ListingStatusHistory.builder()
                .updatedBy(2L)
                .listingId(1L)
                .oldStatus(ListingStatusType.MODERATION)
                .newStatus(ListingStatusType.ACTIVE)
                .description("Одобрено модератором")
                .build();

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