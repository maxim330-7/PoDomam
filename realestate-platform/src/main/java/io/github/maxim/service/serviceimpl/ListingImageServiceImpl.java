package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.ListingImageRepository;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.dto.CreateListingImageDto;
import io.github.maxim.dto.ListingImageDto;
import io.github.maxim.dto.UpdateListingImageDto;
import io.github.maxim.dto.mapper.ListingImageMapper;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.ListingImage;
import io.github.maxim.service.ListingImageService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

@Service
public class ListingImageServiceImpl implements ListingImageService {

    private final ListingImageRepository dao;
    private final ListingImageMapper mapping;
    private final ListingRepository listingRepository;

    @Autowired
    public ListingImageServiceImpl(ListingImageRepository dao,
                                   ListingImageMapper mapping,
                                   ListingRepository listingRepository) {
        this.dao = dao;
        this.mapping = mapping;
        this.listingRepository = listingRepository;
    }

    @Override
    @Transactional
    public ListingImageDto create(CreateListingImageDto dto) {
        validate(dto);

        if (isSortOrderTaken(dto.getListingId(), dto.getSortOrder(), null)) {
            throw new IllegalArgumentException(
                    "sortOrder " + dto.getSortOrder() + " already used for listing " + dto.getListingId());
        }
        Listing listing = listingRepository.findById(dto.getListingId())
                .orElseThrow(() -> new NoSuchElementException("Listing not found"));

        ListingImage entity = mapping.toEntity(dto);
        entity.setListing(listing);
        ListingImage saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public ListingImageDto getImage(Long id) {
        return dao.findById(id)
                .map(mapping::toDto)
                .orElseThrow(() -> new NoSuchElementException("Image not found: id=" + id));
    }

    @Override
    @Transactional
    public List<ListingImageDto> getAllImages() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    @Transactional
    public List<ListingImageDto> getImagesByListing(Long listingId) {
        return dao.findByListingId(listingId).stream().map(mapping::toDto).toList();
    }

    @Override
    @Transactional
    public ListingImageDto update(Long id, UpdateListingImageDto dto) {
        ListingImage existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Image not found: id=" + id));

        if (dto.getSortOrder() != null
                && !Objects.equals(dto.getSortOrder(), existing.getSortOrder())
                && isSortOrderTaken(existing.getListing().getListingId(), dto.getSortOrder(), id)) {
            throw new IllegalArgumentException(
                    "sortOrder " + dto.getSortOrder() + " already used for listing " + existing.getListing().getListingId());
        }

        mapping.updateEntityFromDto(dto, existing);
        return mapping.toDto(dao.save(existing));
    }

    @Override
    @Transactional
    public void deleteImage(Long id) {
        dao.deleteById(id);
    }

    private void validate(CreateListingImageDto dto) {
        if (dto.getListingId() == null) {
            throw new IllegalArgumentException("listingId is required");
        }
        if (dto.getImageUrl() == null || dto.getImageUrl().isBlank()) {
            throw new IllegalArgumentException("imageUrl is required");
        }
        if (dto.getSortOrder() == null || dto.getSortOrder() < 1) {
            throw new IllegalArgumentException("sortOrder must be >= 1");
        }
    }

    private boolean isSortOrderTaken(Long listingId, Integer sortOrder, Long excludeImageId) {
        return dao.findByListingId(listingId).stream()
                .anyMatch(img -> Objects.equals(img.getSortOrder(), sortOrder)
                        && !Objects.equals(img.getImageId(), excludeImageId));
    }
}