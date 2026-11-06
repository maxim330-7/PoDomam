package io.github.maxim.service.serviceimpl;

import java.util.UUID;
import io.github.maxim.repository.GenericDao;
import io.github.maxim.exception.ApiException;
import org.springframework.http.HttpStatus;

import io.github.maxim.repository.ListingImageRepository;
import io.github.maxim.dto.CreateListingImageDto;
import io.github.maxim.dto.ListingImageDto;
import io.github.maxim.dto.UpdateListingImageDto;
import io.github.maxim.dto.mapper.ListingImageMapper;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.ListingImage;
import io.github.maxim.service.ListingImageService;
import org.slf4j.Logger;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class ListingImageServiceImpl implements ListingImageService {

    private final ListingImageRepository dao;
    private final GenericDao<ListingImage, UUID> imageDao;
    private final GenericDao<Listing, UUID> listingDao;
    private final ListingImageMapper mapping;
    private final Logger logger;

    @Autowired
    public ListingImageServiceImpl(ListingImageRepository dao,
                                   GenericDao<ListingImage, UUID> imageDao,
                                   GenericDao<Listing, UUID> listingDao,
                                   ListingImageMapper mapping,
                                   Logger logger) {
        this.dao = dao;
        this.imageDao = imageDao;
        this.listingDao = listingDao;
        this.mapping = mapping;
        this.logger = logger;
    }

    @Override
    @Transactional
    public ListingImageDto create(CreateListingImageDto dto) {
        validate(dto);

        if (isSortOrderTaken(dto.getListingId(), dto.getSortOrder(), null)) {
            logger.warn("Sort order already taken: listingId={}, sortOrder={}",
                    dto.getListingId(), dto.getSortOrder());
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", 
                    "sortOrder " + dto.getSortOrder() + " already used for listing " + dto.getListingId());
        }
        Listing listing = listingDao.find(dto.getListingId());
        if (listing == null) {
                    logger.warn("Listing not found for image creation: listingId={}", dto.getListingId());
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Listing not found");
        }

        ListingImage entity = mapping.toEntity(dto);
        entity.setListing(listing);
        ListingImage saved = imageDao.save(entity);
        logger.info("Image created: imageId={}, listingId={}, sortOrder={}",
                saved.getImageId(), listing.getListingId(), saved.getSortOrder());
        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public ListingImageDto getImage(UUID id) {
        ListingImage image = imageDao.find(id);
        if (image == null) {
                    logger.warn("Image not found: id={}", id);
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Image not found: id=" + id);
        }
        return mapping.toDto(image);
    }

    @Override
    @Transactional
    public List<ListingImageDto> getImagesByListing(UUID listingId) {
        List<ListingImageDto> images = dao.findByListingId(listingId).stream().map(mapping::toDto).toList();
        logger.debug("Fetched {} images for listing: listingId={}", images.size(), listingId);
        return images;
    }

    @Override
    @Transactional
    public ListingImageDto update(UUID id, UpdateListingImageDto dto) {
        ListingImage existing = imageDao.find(id);
        if (existing == null) {
                    logger.warn("Image not found for update: id={}", id);
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Image not found: id=" + id);
        }

        if (dto.getSortOrder() != null
                && !Objects.equals(dto.getSortOrder(), existing.getSortOrder())
                && isSortOrderTaken(existing.getListing().getListingId(), dto.getSortOrder(), id)) {
            logger.warn("Sort order already taken on update: listingId={}, sortOrder={}, imageId={}",
                    existing.getListing().getListingId(), dto.getSortOrder(), id);
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", 
                    "sortOrder " + dto.getSortOrder() + " already used for listing " + existing.getListing().getListingId());
        }

        mapping.updateEntityFromDto(dto, existing);
        ListingImageDto result = mapping.toDto(imageDao.update(existing));
        logger.info("Image updated: id={}", id);
        return result;
    }

    @Override
    @Transactional
    public void deleteImage(UUID id) {
        ListingImage image = imageDao.find(id);
        if (image == null) {
            logger.warn("Image not found for deletion: id={}", id);
            throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Image not found: id=" + id);
        }
        imageDao.delete(id);
        logger.info("Image deleted: id={}", id);
    }

    private void validate(CreateListingImageDto dto) {
        if (dto.getListingId() == null) {
            logger.warn("Image validation failed: listingId is required");
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "listingId is required");
        }
        if (dto.getImageUrl() == null || dto.getImageUrl().isBlank()) {
            logger.warn("Image validation failed: imageUrl is required");
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "imageUrl is required");
        }
        if (dto.getSortOrder() == null || dto.getSortOrder() < 1) {
            logger.warn("Image validation failed: sortOrder must be >= 1");
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "sortOrder must be >= 1");
        }
    }

    private boolean isSortOrderTaken(UUID listingId, Integer sortOrder, UUID excludeImageId) {
        return dao.findByListingId(listingId).stream()
                .anyMatch(img -> Objects.equals(img.getSortOrder(), sortOrder)
                        && (excludeImageId == null
                        || !Objects.equals(img.getImageId(), excludeImageId)));
    }
}
