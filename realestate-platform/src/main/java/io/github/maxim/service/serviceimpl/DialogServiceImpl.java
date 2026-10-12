package io.github.maxim.service.serviceimpl;

import io.github.maxim.database.DialogRepository;
import io.github.maxim.dto.CreateDialogDto;
import io.github.maxim.dto.DialogDto;
import io.github.maxim.dto.UpdateDialogDto;
import io.github.maxim.dto.mapper.DialogMapper;
import io.github.maxim.entity.Dialog;
import io.github.maxim.service.DialogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class DialogServiceImpl implements DialogService {

    private final DialogRepository dao;
    private final DialogMapper mapping;

    @Autowired
    public DialogServiceImpl(DialogRepository dao, DialogMapper mapping) {
        this.dao = dao;
        this.mapping = mapping;
    }

    @Override
    public DialogDto create(CreateDialogDto dto) {
        validate(dto);

        Optional<Dialog> existing = dao.findByListingIdAndBuyerId(dto.getListingId(), dto.getBuyerId());

        if (existing.isPresent()) {
            return mapping.toDto(existing.get());
        }

        Dialog entity = mapping.toEntity(dto);
        Dialog saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    public DialogDto getDialog(Long id) {
        return dao.findById(id)
                .map(mapping::toDto)
                .orElseThrow(() -> new NoSuchElementException("Dialog not found: id=" + id));
    }

    @Override
    public List<DialogDto> getAllDialogs() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    public DialogDto update(Long id, UpdateDialogDto dto) {
        Dialog existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Dialog not found: id=" + id));
        mapping.updateEntityFromDto(dto, existing);
        return mapping.toDto(dao.save(existing));
    }

    @Override
    public void deleteDialog(Long id) {
        dao.deleteById(id);
    }

    private void validate(CreateDialogDto dto) {
        if (dto.getBuyerId() == null) {
            throw new IllegalArgumentException("buyerId is required");
        }
    }
}