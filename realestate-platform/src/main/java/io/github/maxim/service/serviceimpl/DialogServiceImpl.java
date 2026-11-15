package io.github.maxim.service.serviceimpl;

import java.util.UUID;
import io.github.maxim.repository.GenericDao;
import io.github.maxim.exception.ApiException;
import org.springframework.http.HttpStatus;

import io.github.maxim.entity.Listing;
import io.github.maxim.repository.DialogRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.dto.CreateDialogDto;
import io.github.maxim.dto.DialogDto;
import io.github.maxim.dto.mapper.DialogMapper;
import io.github.maxim.entity.Dialog;
import io.github.maxim.entity.User;
import io.github.maxim.service.DialogService;
import io.github.maxim.security.AuthorizationService;
import org.slf4j.Logger;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import io.github.maxim.dto.PageResponse;
import io.github.maxim.util.Pagination;

@Service
public class DialogServiceImpl implements DialogService {

    private final DialogRepository dao;
    private final GenericDao<Dialog, UUID> dialogDao;
    private final GenericDao<Listing, UUID> listingDao;
    private final DialogMapper mapping;
    private final UserRepository userRepository;
    private final Logger logger;
    private final AuthorizationService authorization;

    @Autowired
    public DialogServiceImpl(DialogRepository dao, GenericDao<Dialog, UUID> dialogDao,
                             GenericDao<Listing, UUID> listingDao, DialogMapper mapping,
                             UserRepository userRepository,
                             Logger logger, AuthorizationService authorization) {
        this.dao = dao;
        this.dialogDao = dialogDao;
        this.listingDao = listingDao;
        this.mapping = mapping;
        this.userRepository = userRepository;
        this.logger = logger;
        this.authorization = authorization;
    }

    @Override
    @Transactional
    public DialogDto create(CreateDialogDto dto, String actorEmail) {
        validate(dto);

        User buyer = userRepository.findByEmail(actorEmail)
                .orElseGet(() -> userRepository.findByEmailIncludingDeleted(actorEmail)
                        .filter(user -> user.getDeletedAt() != null)
                        .orElseThrow(() -> {
                            logger.warn("Buyer not found for dialog creation: email={}", actorEmail);
                            return new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Buyer not found");
                        }));
        if (buyer.getDeletedAt() != null) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Deleted accounts cannot create dialogs");
        }

        Listing listing = null;
        if (dto.getListingId() != null) {
            listing = listingDao.find(dto.getListingId());
            if (listing == null) {
                        logger.warn("Listing not found for dialog creation: listingId={}", dto.getListingId());
                        throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Listing not found: id=" + dto.getListingId());
            }
            if (!authorization.canCreateDialog(buyer.getUserId(), listing.getListingId(), actorEmail)) {
                logger.warn("Dialog creation denied: buyerId={}, listingId={}",
                        buyer.getUserId(), listing.getListingId());
                throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Dialog cannot be created for this listing");
            }
        }

        Optional<Dialog> existing = listing == null
                ? dao.findSupportDialogByBuyerId(buyer.getUserId())
                : dao.findByListingIdAndBuyerId(dto.getListingId(), buyer.getUserId());
        if (existing.isPresent()) {
            logger.info("Existing dialog returned: dialogId={}, listingId={}, buyerId={}",
                    existing.get().getDialogId(), dto.getListingId(), dto.getBuyerId());
            return mapping.toDto(existing.get());
        }

        Dialog entity = new Dialog();
        entity.setBuyer(buyer);
        entity.setListing(listing);
        entity.setAssignedAdmin(null);
        entity.setCreatedAt(LocalDateTime.now());

        Dialog saved = dialogDao.save(entity);
        logger.info("Dialog created: dialogId={}, listingId={}, buyerId={}",
                saved.getDialogId(), dto.getListingId(), buyer.getUserId());
        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public DialogDto getDialog(UUID id, String actorEmail) {
        if (!authorization.canReadDialog(id, actorEmail)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Only a dialog participant can read it");
        }
        Dialog dialog = dialogDao.find(id);
        if (dialog == null) {
                    logger.warn("Dialog not found: id={}", id);
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Dialog not found: id=" + id);
        }
        return mapping.toDto(dialog);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DialogDto> getAllSupportDialogs(String actorEmail, int page, int size) {
        if (!authorization.isStaff(actorEmail)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Only support staff can read the support queue");
        }
        int offset = Pagination.offset(page, size);
        List<DialogDto> dialogs = dao.findAllSupportDialogs(offset, size).stream()
                .map(mapping::toDto)
                .toList();
        logger.debug("Fetched {} support dialogs", dialogs.size());
        return new PageResponse<>(dialogs, page, size, dao.countAllSupportDialogs());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DialogDto> getDialogsForUser(UUID id, String actorEmail, int page, int size) {
        if (!authorization.isCurrentUser(id, actorEmail)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Users can only read their own dialogs");
        }
        int offset = Pagination.offset(page, size);
        List<DialogDto> dialogs = dao.findAccessibleByUserId(id, offset, size).stream().map(mapping::toDto).toList();
        logger.debug("Fetched {} dialogs for user: id={}", dialogs.size(), id);
        return new PageResponse<>(dialogs, page, size, dao.countAccessibleByUserId(id));
    }

    @Override
    @Transactional
    public DialogDto update(UUID id, String actorEmail) {
        if (!authorization.canClaimSupportDialog(id, actorEmail)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Only support staff can claim a free support dialog");
        }
        Dialog existing = dialogDao.find(id);
        if (existing == null) {
                    logger.warn("Dialog not found for update: id={}", id);
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Dialog not found: id=" + id);
        }

        User admin = userRepository.findByEmail(actorEmail)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "User not found"));
        if (existing.getListing() != null || existing.getAssignedAdmin() != null) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Only a free support dialog can be claimed");
        }
        existing.setAssignedAdmin(admin);
        logger.info("Support dialog claimed: dialogId={}, staffId={}", id, admin.getUserId());

        return mapping.toDto(dialogDao.update(existing));
    }

    @Override
    @Transactional
    public void deleteDialog(UUID id, String actorEmail) {
        if (!authorization.canReadDialog(id, actorEmail)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Only a dialog participant can delete it");
        }
        Dialog dialog = dialogDao.find(id);
        if (dialog == null) {
            logger.warn("Dialog not found for deletion: id={}", id);
            throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Dialog not found: id=" + id);
        }
        dialogDao.delete(id);
        logger.info("Dialog deleted: id={}", id);
    }

    private void validate(CreateDialogDto dto) {
        if (dto == null) throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "Dialog request is required");
    }

    @Override
    @Transactional
    public DialogDto claim(UUID id, String actorEmail) {
        if (!authorization.canClaimSupportDialog(id, actorEmail)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN",
                    "Only a free support dialog can be claimed");
        }

        Dialog dialog = dialogDao.find(id);
        if (dialog == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Dialog not found: id=" + id);
        }

        User staff = userRepository.findByEmail(actorEmail)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "User not found"));

        dialog.setAssignedAdmin(staff);
        logger.info("Support dialog claimed: dialogId={}, staffId={}", id, staff.getUserId());

        return mapping.toDto(dialogDao.update(dialog));
    }

    @Override
    @Transactional
    public void release(UUID id, String actorEmail) {
        if (!authorization.canReleaseSupportDialog(id, actorEmail)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN",
                    "Only the assigned staff member can release this dialog");
        }

        Dialog dialog = dialogDao.find(id);
        if (dialog == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Dialog not found: id=" + id);
        }

        dialog.setAssignedAdmin(null);
        dialogDao.update(dialog);
        logger.info("Support dialog released: dialogId={}, releasedBy={}", id, actorEmail);
    }
}
