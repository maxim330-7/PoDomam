package io.github.maxim.database.dao;

import io.github.maxim.database.DialogsDatabase;
import io.github.maxim.entity.Dialogs;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class DialogsDao implements DialogsDatabase {

    private final Map<Long, Dialogs> dialogsMap = new HashMap<>();
    private long nextId = 1L;

    public DialogsDao() {
        Dialogs dialog1 = Dialogs.builder()
                .buyerId(1L)
                .assignedAdminId(3L)
                .build();

        Dialogs dialog2 = Dialogs.builder()
                .listingId(2L)
                .buyerId(1L)
                .build();

        save(dialog1);
        save(dialog2);
    }

    @Override
    public Dialogs save(Dialogs entity) {
        if (entity.getDialogId() == null) {
            entity.setDialogId(nextId++);
        } else if (entity.getDialogId() >= nextId) {
            nextId = entity.getDialogId() + 1;
        }
        dialogsMap.put(entity.getDialogId(), entity);
        return entity;
    }

    @Override
    public Optional<Dialogs> findById(Long id) {
        return Optional.ofNullable(dialogsMap.get(id));
    }

    @Override
    public List<Dialogs> findAll() {
        return new ArrayList<>(dialogsMap.values());
    }

    @Override
    public Optional<Dialogs> findByListingIdAndBuyerId(Long listingId, Long buyerId) {
        return dialogsMap.values().stream()
                .filter(d -> Objects.equals(d.getListingId(), listingId)
                        && Objects.equals(d.getBuyerId(), buyerId))
                .findFirst();
    }

    @Override
    public void deleteById(Long id) {
        dialogsMap.remove(id);
    }
}