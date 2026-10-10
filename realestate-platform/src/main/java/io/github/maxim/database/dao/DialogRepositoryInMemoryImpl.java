package io.github.maxim.database.dao;

import io.github.maxim.database.DialogRepository;
import io.github.maxim.entity.Dialog;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Repository
public class DialogRepositoryInMemoryImpl implements DialogRepository {

    private final Map<Long, Dialog> dialogsMap = new HashMap<>();
    private long nextId = 1L;

    public DialogRepositoryInMemoryImpl() {
        Dialog dialog1 = new Dialog();
        dialog1.setBuyerId(1L);
        dialog1.setAssignedAdminId(3L);

        Dialog dialog2 = new Dialog();
        dialog2.setListingId(2L);
        dialog2.setBuyerId(1L);

        save(dialog1);
        save(dialog2);
    }

    @Override
    public Dialog save(Dialog entity) {
        if (entity.getDialogId() == null) {
            entity.setDialogId(nextId++);
        } else if (entity.getDialogId() >= nextId) {
            nextId = entity.getDialogId() + 1;
        }
        dialogsMap.put(entity.getDialogId(), entity);
        return entity;
    }

    @Override
    public Optional<Dialog> findById(Long id) {
        return Optional.ofNullable(dialogsMap.get(id));
    }

    @Override
    public List<Dialog> findAll() {
        return new ArrayList<>(dialogsMap.values());
    }

    @Override
    public Optional<Dialog> findByListingIdAndBuyerId(Long listingId, Long buyerId) {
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