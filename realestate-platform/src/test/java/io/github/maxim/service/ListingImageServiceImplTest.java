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
        when(repository.findById(io.github.maxim.TestIds.id(10))).thenReturn(Optional.of(new ListingImage()));
        service.deleteImage(io.github.maxim.TestIds.id(10));
        verify(repository).findById(io.github.maxim.TestIds.id(10));
        verify(repository).deleteById(io.github.maxim.TestIds.id(10));
    }

    @Test void create_shouldCheckSortOrderResolveListingAndSaveImage() {
        CreateListingImageDto input = new CreateListingImageDto(io.github.maxim.TestIds.id(5), "https://img.test/1.jpg", 1);
        Listing listing = new Listing();
        listing.setListingId(io.github.maxim.TestIds.id(5));
        ListingImage entity = new ListingImage();
        ListingImageDto expected = new ListingImageDto();
        when(repository.findByListingId(io.github.maxim.TestIds.id(5))).thenReturn(List.of());
        when(listingRepository.findById(io.github.maxim.TestIds.id(5))).thenReturn(Optional.of(listing));
        when(mapper.toEntity(input)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(expected);

        assertSame(expected, service.create(input));
        assertSame(listing, entity.getListing());
        verify(repository).findByListingId(io.github.maxim.TestIds.id(5));
        verify(listingRepository).findById(io.github.maxim.TestIds.id(5));
        verify(repository).save(entity);
    }

    @Test void create_shouldRejectDuplicateSortOrderBeforeSaving() {
        CreateListingImageDto input = new CreateListingImageDto(io.github.maxim.TestIds.id(5), "https://img.test/1.jpg", 1);
        ListingImage existing = new ListingImage();
        existing.setImageId(io.github.maxim.TestIds.id(3));
        existing.setSortOrder(1);
        when(repository.findByListingId(io.github.maxim.TestIds.id(5))).thenReturn(List.of(existing));
        assertThrows(IllegalArgumentException.class, () -> service.create(input));
        verify(listingRepository, never()).findById(any());
        verify(repository, never()).save(any());
    }

    @Test void getImage_shouldFindAndMapById() {
        ListingImage entity = new ListingImage();
        ListingImageDto expected = new ListingImageDto();
        when(repository.findById(io.github.maxim.TestIds.id(10))).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(expected);
        assertSame(expected, service.getImage(io.github.maxim.TestIds.id(10)));
        verify(repository).findById(io.github.maxim.TestIds.id(10));
        verify(mapper).toDto(entity);
    }

    @Test void getImagesByListing_usesListingSpecificRepositoryMethod() {
        ListingImage entity = new ListingImage();
        ListingImageDto expected = new ListingImageDto();
        when(repository.findByListingId(io.github.maxim.TestIds.id(5))).thenReturn(List.of(entity));
        when(mapper.toDto(entity)).thenReturn(expected);
        assertEquals(List.of(expected), service.getImagesByListing(io.github.maxim.TestIds.id(5)));
        verify(repository).findByListingId(io.github.maxim.TestIds.id(5));
        verify(mapper).toDto(entity);
    }

    @Test void update_shouldCheckAndPersistChangedImage() {
        Listing listing = new Listing();
        listing.setListingId(io.github.maxim.TestIds.id(5));
        ListingImage existing = new ListingImage();
        existing.setImageId(io.github.maxim.TestIds.id(10));
        existing.setSortOrder(1);
        existing.setListing(listing);
        UpdateListingImageDto input = new UpdateListingImageDto("https://img.test/updated.jpg", 2);
        ListingImageDto expected = new ListingImageDto();
        when(repository.findById(io.github.maxim.TestIds.id(10))).thenReturn(Optional.of(existing));
        when(repository.findByListingId(io.github.maxim.TestIds.id(5))).thenReturn(List.of());
        when(repository.save(existing)).thenReturn(existing);
        when(mapper.toDto(existing)).thenReturn(expected);

        assertSame(expected, service.update(io.github.maxim.TestIds.id(10), input));
        verify(mapper).updateEntityFromDto(input, existing);
        verify(repository).save(existing);
    }

    @Test void update_shouldRejectDuplicateSortOrder() {
        Listing listing = new Listing();
        listing.setListingId(io.github.maxim.TestIds.id(5));
        ListingImage existing = new ListingImage();
        existing.setImageId(io.github.maxim.TestIds.id(10));
        existing.setSortOrder(1);
        existing.setListing(listing);
        ListingImage conflict = new ListingImage();
        conflict.setImageId(io.github.maxim.TestIds.id(11));
        conflict.setSortOrder(2);
        UpdateListingImageDto input = new UpdateListingImageDto(null, 2);
        when(repository.findById(io.github.maxim.TestIds.id(10))).thenReturn(Optional.of(existing));
        when(repository.findByListingId(io.github.maxim.TestIds.id(5))).thenReturn(List.of(existing, conflict));

        assertThrows(IllegalArgumentException.class, () -> service.update(io.github.maxim.TestIds.id(10), input));
        verify(repository, never()).save(any());
    }
}
