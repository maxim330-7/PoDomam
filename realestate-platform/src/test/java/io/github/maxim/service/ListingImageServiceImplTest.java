package io.github.maxim.service;

import io.github.maxim.repository.ListingImageRepository;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.dto.mapper.ListingImageMapper;
import io.github.maxim.service.serviceimpl.ListingImageServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import io.github.maxim.entity.ListingImage;
import io.github.maxim.entity.Listing;
import io.github.maxim.dto.CreateListingImageDto;
import io.github.maxim.dto.UpdateListingImageDto;
import io.github.maxim.dto.ListingImageDto;

import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListingImageServiceImplTest {
    @Mock ListingImageRepository repository;
    @Mock ListingImageMapper mapper;
    @Mock ListingRepository listingRepository;
    @Mock Logger logger;
    @InjectMocks ListingImageServiceImpl service;

    @Test void deleteImage_shouldDeleteById() {
        when(repository.findById(10L)).thenReturn(Optional.of(new ListingImage()));
        service.deleteImage(10L);
        verify(repository).findById(10L);
        verify(repository).deleteById(10L);
    }

    @Test void create_shouldCheckSortOrderResolveListingAndSaveImage() {
        CreateListingImageDto input = new CreateListingImageDto(5L, "https://img.test/1.jpg", 1);
        Listing listing = new Listing();
        listing.setListingId(5L);
        ListingImage entity = new ListingImage();
        ListingImageDto expected = new ListingImageDto();
        when(repository.findByListingId(5L)).thenReturn(List.of());
        when(listingRepository.findById(5L)).thenReturn(Optional.of(listing));
        when(mapper.toEntity(input)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(expected);

        assertSame(expected, service.create(input));
        assertSame(listing, entity.getListing());
        verify(repository).findByListingId(5L);
        verify(listingRepository).findById(5L);
        verify(repository).save(entity);
    }

    @Test void create_shouldRejectDuplicateSortOrderBeforeSaving() {
        CreateListingImageDto input = new CreateListingImageDto(5L, "https://img.test/1.jpg", 1);
        ListingImage existing = new ListingImage();
        existing.setImageId(3L);
        existing.setSortOrder(1);
        when(repository.findByListingId(5L)).thenReturn(List.of(existing));
        assertThrows(IllegalArgumentException.class, () -> service.create(input));
        verify(listingRepository, never()).findById(any());
        verify(repository, never()).save(any());
    }

    @Test void getImage_shouldFindAndMapById() {
        ListingImage entity = new ListingImage();
        ListingImageDto expected = new ListingImageDto();
        when(repository.findById(10L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(expected);
        assertSame(expected, service.getImage(10L));
        verify(repository).findById(10L);
        verify(mapper).toDto(entity);
    }

    @Test void getImagesByListing_usesListingSpecificRepositoryMethod() {
        ListingImage entity = new ListingImage();
        ListingImageDto expected = new ListingImageDto();
        when(repository.findByListingId(5L)).thenReturn(List.of(entity));
        when(mapper.toDto(entity)).thenReturn(expected);
        assertEquals(List.of(expected), service.getImagesByListing(5L));
        verify(repository).findByListingId(5L);
        verify(mapper).toDto(entity);
    }

    @Test void update_shouldCheckAndPersistChangedImage() {
        Listing listing = new Listing();
        listing.setListingId(5L);
        ListingImage existing = new ListingImage();
        existing.setImageId(10L);
        existing.setSortOrder(1);
        existing.setListing(listing);
        UpdateListingImageDto input = new UpdateListingImageDto("https://img.test/updated.jpg", 2);
        ListingImageDto expected = new ListingImageDto();
        when(repository.findById(10L)).thenReturn(Optional.of(existing));
        when(repository.findByListingId(5L)).thenReturn(List.of());
        when(repository.save(existing)).thenReturn(existing);
        when(mapper.toDto(existing)).thenReturn(expected);

        assertSame(expected, service.update(10L, input));
        verify(mapper).updateEntityFromDto(input, existing);
        verify(repository).save(existing);
    }

    @Test void update_shouldRejectDuplicateSortOrder() {
        Listing listing = new Listing();
        listing.setListingId(5L);
        ListingImage existing = new ListingImage();
        existing.setImageId(10L);
        existing.setSortOrder(1);
        existing.setListing(listing);
        ListingImage conflict = new ListingImage();
        conflict.setImageId(11L);
        conflict.setSortOrder(2);
        UpdateListingImageDto input = new UpdateListingImageDto(null, 2);
        when(repository.findById(10L)).thenReturn(Optional.of(existing));
        when(repository.findByListingId(5L)).thenReturn(List.of(existing, conflict));

        assertThrows(IllegalArgumentException.class, () -> service.update(10L, input));
        verify(repository, never()).save(any());
    }
}
