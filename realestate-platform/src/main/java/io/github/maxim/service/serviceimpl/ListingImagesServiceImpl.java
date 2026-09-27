package io.github.maxim.service.serviceimpl;

import io.github.maxim.database.ListingImagesDatabase;
import io.github.maxim.dto.CreateListingImagesDto;
import io.github.maxim.dto.ListingImagesDto;
import io.github.maxim.dto.UpdateListingImagesDto;
import io.github.maxim.dto.mapping.ListingImagesMapping;
import io.github.maxim.entity.ListingImages;
import io.github.maxim.service.ListingImagesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

@Component
public class ListingImagesServiceImpl implements ListingImagesService {

    private final ListingImagesDatabase dao;
    private final ListingImagesMapping mapping;

    @Autowired
    public ListingImagesServiceImpl(ListingImagesDatabase dao, ListingImagesMapping mapping) {
        this.dao = dao;
        this.mapping = mapping;
    }

    @Override
    public ListingImagesDto create(CreateListingImagesDto dto) {
        validate(dto);

        if (isSortOrderTaken(dto.getListingId(), dto.getSortOrder(), null)) {
            throw new IllegalArgumentException(
                    "sortOrder " + dto.getSortOrder() + " already used for listing " + dto.getListingId());
        }

        ListingImages entity = mapping.toEntity(dto);
        ListingImages saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    public Optional<ListingImagesDto> getImage(Long id) {
        return dao.findById(id).map(mapping::toDto);
    }

    @Override
    public List<ListingImagesDto> getAllImages() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    public List<ListingImagesDto> getImagesByListing(Long listingId) {
        return dao.findByListingId(listingId).stream().map(mapping::toDto).toList();
    }

    @Override
    public ListingImagesDto update(Long id, UpdateListingImagesDto dto) {
        ListingImages existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Image not found: id=" + id));

        if (dto.getSortOrder() != null
                && !Objects.equals(dto.getSortOrder(), existing.getSortOrder())
                && isSortOrderTaken(existing.getListingId(), dto.getSortOrder(), id)) {
            throw new IllegalArgumentException(
                    "sortOrder " + dto.getSortOrder() + " already used for listing " + existing.getListingId());
        }

        mapping.updateEntityFromDto(dto, existing);
        return mapping.toDto(dao.save(existing));
    }

    @Override
    public void deleteImage(Long id) {
        dao.deleteById(id);
    }

    private void validate(CreateListingImagesDto dto) {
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