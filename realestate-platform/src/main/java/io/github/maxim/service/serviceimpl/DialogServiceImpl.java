package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.DialogRepository;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.dto.CreateDialogDto;
import io.github.maxim.dto.DialogDto;
import io.github.maxim.dto.UpdateDialogDto;
import io.github.maxim.dto.mapper.DialogMapper;
import io.github.maxim.entity.Dialog;
import io.github.maxim.entity.User;
import io.github.maxim.service.DialogService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class DialogServiceImpl implements DialogService {

    private final DialogRepository dao;
    private final DialogMapper mapping;
    private final UserRepository userRepository;
    private final ListingRepository listingRepository;

    @Autowired
    public DialogServiceImpl(DialogRepository dao, DialogMapper mapping,
                             UserRepository userRepository, ListingRepository listingRepository) {
        this.dao = dao;
        this.mapping = mapping;
        this.userRepository = userRepository;
        this.listingRepository = listingRepository;
    }

    @Override
    @Transactional
    public DialogDto create(CreateDialogDto dto) {
        validate(dto);

        Optional<Dialog> existing = dto.getListingId() == null
                ? dao.findSupportDialogByBuyerId(dto.getBuyerId())
                : dao.findByListingIdAndBuyerId(dto.getListingId(), dto.getBuyerId());
        if (existing.isPresent()) {
            return mapping.toDto(existing.get());
        }

        User buyer = userRepository.findById(dto.getBuyerId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Buyer not found: id=" + dto.getBuyerId()));

        Dialog entity = new Dialog();
        entity.setBuyer(buyer);
        if (dto.getListingId() != null) {
            entity.setListing(listingRepository.findById(dto.getListingId())
                    .orElseThrow(() -> new NoSuchElementException(
                            "Listing not found: id=" + dto.getListingId())));
        }
        entity.setCreatedAt(LocalDateTime.now());

        Dialog saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public DialogDto getDialog(Long id) {
        return dao.findById(id)
                .map(mapping::toDto)
                .orElseThrow(() -> new NoSuchElementException("Dialog not found: id=" + id));
    }

    @Override
    @Transactional
    public List<DialogDto> getAllDialogs() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DialogDto> getDialogsForUser(String email) {
        return dao.findAccessibleByEmail(email).stream().map(mapping::toDto).toList();
    }

    @Override
    @Transactional
    public DialogDto update(Long id, UpdateDialogDto dto) {
        Dialog existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Dialog not found: id=" + id));

        if (dto.getAssignedAdminId() != null) {
            User admin = userRepository.findById(dto.getAssignedAdminId())
                    .orElseThrow(() -> new NoSuchElementException(
                            "User not found: id=" + dto.getAssignedAdminId()));
            existing.setAssignedAdmin(admin);
        }

        return mapping.toDto(dao.save(existing));
    }

    @Override
    @Transactional
    public void deleteDialog(Long id) {
        dao.deleteById(id);
    }

    private void validate(CreateDialogDto dto) {
        if (dto.getBuyerId() == null) {
            throw new IllegalArgumentException("buyerId is required");
        }
    }
}
