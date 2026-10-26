package io.github.maxim.service.serviceimpl;

import io.github.maxim.entity.Listing;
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
import org.slf4j.Logger;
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
    private final Logger logger;

    @Autowired
    public DialogServiceImpl(DialogRepository dao, DialogMapper mapping,
                             UserRepository userRepository, ListingRepository listingRepository,
                             Logger logger) {
        this.dao = dao;
        this.mapping = mapping;
        this.userRepository = userRepository;
        this.listingRepository = listingRepository;
        this.logger = logger;
    }

    @Override
    @Transactional
    public DialogDto create(CreateDialogDto dto) {
        validate(dto);

        User buyer = userRepository.findById(dto.getBuyerId())
                .orElseThrow(() -> {
                    logger.warn("Buyer not found for dialog creation: buyerId={}", dto.getBuyerId());
                    return new NoSuchElementException("Buyer not found: id=" + dto.getBuyerId());
                });

        Listing listing = null;
        if (dto.getListingId() != null) {
            listing = listingRepository.findById(dto.getListingId())
                    .orElseThrow(() -> {
                        logger.warn("Listing not found for dialog creation: listingId={}", dto.getListingId());
                        return new NoSuchElementException("Listing not found: id=" + dto.getListingId());
                    });
            if (buyer.getUserId().equals(listing.getSeller().getUserId())) {
                logger.warn("Buyer cannot be seller: userId={}, listingId={}",
                        buyer.getUserId(), listing.getListingId());
                throw new IllegalArgumentException("Buyer cannot be the seller of the listing");
            }
        }

        Optional<Dialog> existing = listing == null
                ? dao.findSupportDialogByBuyerId(dto.getBuyerId())
                : dao.findByListingIdAndBuyerId(dto.getListingId(), dto.getBuyerId());
        if (existing.isPresent()) {
            logger.info("Existing dialog returned: dialogId={}, listingId={}, buyerId={}",
                    existing.get().getDialogId(), dto.getListingId(), dto.getBuyerId());
            return mapping.toDto(existing.get());
        }

        Dialog entity = new Dialog();
        entity.setBuyer(buyer);
        entity.setListing(listing);
        entity.setCreatedAt(LocalDateTime.now());

        Dialog saved = dao.save(entity);
        logger.info("Dialog created: dialogId={}, listingId={}, buyerId={}",
                saved.getDialogId(), dto.getListingId(), buyer.getUserId());
        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public DialogDto getDialog(Long id) {
        return dao.findById(id)
                .map(mapping::toDto)
                .orElseThrow(() -> {
                    logger.warn("Dialog not found: id={}", id);
                    return new NoSuchElementException("Dialog not found: id=" + id);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public List<DialogDto> getAllSupportDialogs() {
        List<DialogDto> dialogs = dao.findAllSupportDialogs().stream()
                .map(mapping::toDto)
                .toList();
        logger.debug("Fetched {} support dialogs", dialogs.size());
        return dialogs;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DialogDto> getDialogsForUser(Long id) {
        List<DialogDto> dialogs = dao.findAccessibleByUserId(id).stream().map(mapping::toDto).toList();
        logger.debug("Fetched {} dialogs for user: id={}", dialogs.size(), id);
        return dialogs;
    }

    @Override
    @Transactional
    public DialogDto update(Long id, UpdateDialogDto dto) {
        Dialog existing = dao.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Dialog not found for update: id={}", id);
                    return new NoSuchElementException("Dialog not found: id=" + id);
                });

        if (dto.getAssignedAdminId() != null) {
            User admin = userRepository.findById(dto.getAssignedAdminId())
                    .orElseThrow(() -> {
                        logger.warn("Admin not found for dialog assignment: adminId={}", dto.getAssignedAdminId());
                        return new NoSuchElementException("User not found: id=" + dto.getAssignedAdminId());
                    });
            existing.setAssignedAdmin(admin);
            logger.info("Admin assigned to dialog: dialogId={}, adminId={}", id, admin.getUserId());
        }

        return mapping.toDto(dao.save(existing));
    }

    @Override
    @Transactional
    public void deleteDialog(Long id) {
        if (dao.findById(id).isEmpty()) {
            logger.warn("Dialog not found for deletion: id={}", id);
            throw new NoSuchElementException("Dialog not found: id=" + id);
        }
        dao.deleteById(id);
        logger.info("Dialog deleted: id={}", id);
    }

    private void validate(CreateDialogDto dto) {
        if (dto.getBuyerId() == null) {
            logger.warn("Dialog validation failed: buyerId is required");
            throw new IllegalArgumentException("buyerId is required");
        }
    }
}