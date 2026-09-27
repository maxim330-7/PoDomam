package io.github.maxim.service.serviceimpl;

import io.github.maxim.database.DialogsDatabase;
import io.github.maxim.dto.CreateDialogsDto;
import io.github.maxim.dto.DialogsDto;
import io.github.maxim.dto.UpdateDialogsDto;
import io.github.maxim.dto.mapping.DialogsMapping;
import io.github.maxim.entity.Dialogs;
import io.github.maxim.service.DialogsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Component
public class DialogsServiceImpl implements DialogsService {

    private final DialogsDatabase dao;
    private final DialogsMapping mapping;

    @Autowired
    public DialogsServiceImpl(DialogsDatabase dao, DialogsMapping mapping) {
        this.dao = dao;
        this.mapping = mapping;
    }

    @Override
    public DialogsDto create(CreateDialogsDto dto) {
        validate(dto);

        if (dao.findByListingIdAndBuyerId(dto.getListingId(), dto.getBuyerId()).isPresent()) {
            throw new IllegalStateException(
                    "Dialog already exists for listing " + dto.getListingId()
                            + " and buyer " + dto.getBuyerId());
        }

        Dialogs entity = mapping.toEntity(dto);
        Dialogs saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    public Optional<DialogsDto> getDialog(Long id) {
        return dao.findById(id).map(mapping::toDto);
    }

    @Override
    public List<DialogsDto> getAllDialogs() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    public DialogsDto update(Long id, UpdateDialogsDto dto) {
        Dialogs existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Dialog not found: id=" + id));
        mapping.updateEntityFromDto(dto, existing);
        return mapping.toDto(dao.save(existing));
    }

    @Override
    public void deleteDialog(Long id) {
        dao.deleteById(id);
    }

    private void validate(CreateDialogsDto dto) {
        if (dto.getBuyerId() == null) {
            throw new IllegalArgumentException("buyerId is required");
        }
    }
}