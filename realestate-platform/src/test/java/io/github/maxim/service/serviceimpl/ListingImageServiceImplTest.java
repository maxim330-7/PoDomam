package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.GenericDao;
import io.github.maxim.dto.CreateListingImageDto;
import io.github.maxim.dto.ListingImageDto;
import io.github.maxim.dto.UpdateListingImageDto;
import io.github.maxim.dto.mapper.ListingImageMapper;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.ListingImage;
import io.github.maxim.exception.ApiException;
import io.github.maxim.repository.ListingImageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.slf4j.Logger;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ListingImageServiceImplTest {
    private static final UUID LISTING_ID = UUID.fromString("00000000-0000-0000-0000-000000000061");
    private static final UUID IMAGE_ID = UUID.fromString("00000000-0000-0000-0000-000000000062");

    @Mock private ListingImageRepository repository;
    @Mock private GenericDao<ListingImage, UUID> imageDao;
    @Mock private GenericDao<Listing, UUID> listingDao;
    @Mock private ListingImageMapper mapper;
    @Mock private Logger logger;
    private ListingImageServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ListingImageServiceImpl(
                repository,
                imageDao,
                listingDao,
                mapper,
                logger
        );
    }

    @Test
    void create_shouldSaveImage_whenListingAndSortOrderAreValid() {
        // Arrange
        CreateListingImageDto input = new CreateListingImageDto(LISTING_ID, "https://images.example/flat.jpg", 1);
        Listing listing = new Listing();
        ListingImage image = new ListingImage();
        ListingImageDto expected = new ListingImageDto();
        when(repository.findByListingId(LISTING_ID)).thenReturn(List.of());
        when(listingDao.find(LISTING_ID)).thenReturn(listing);
        when(mapper.toEntity(input)).thenReturn(image);
        when(imageDao.save(image)).thenReturn(image);
        when(mapper.toDto(image)).thenReturn(expected);

        // Act
        ListingImageDto result = service.create(input);

        // Assert
        assertSame(expected, result);
        verify(imageDao).save(image);
    }

    @Test
    void create_shouldThrowBadRequest_whenListingIdIsMissing() {
        // Arrange
        CreateListingImageDto input = new CreateListingImageDto(null, "https://images.example/flat.jpg", 1);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.create(input));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verify(repository, never()).findByListingId(any());
    }

    @Test
    void create_shouldThrowBadRequest_whenImageUrlIsBlank() {
        // Arrange
        CreateListingImageDto input = new CreateListingImageDto(LISTING_ID, " ", 1);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.create(input));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verify(imageDao, never()).save(any());
    }

    @Test
    void create_shouldThrowBadRequest_whenSortOrderIsBelowOne() {
        // Arrange
        CreateListingImageDto input = new CreateListingImageDto(LISTING_ID, "https://images.example/flat.jpg", 0);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.create(input));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verify(imageDao, never()).save(any());
    }

    @Test
    void create_shouldThrowBadRequest_whenSortOrderIsAlreadyUsed() {
        // Arrange
        CreateListingImageDto input = new CreateListingImageDto(LISTING_ID, "https://images.example/flat.jpg", 1);
        ListingImage existing = new ListingImage();
        existing.setSortOrder(1);
        when(repository.findByListingId(LISTING_ID)).thenReturn(List.of(existing));

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.create(input));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verify(listingDao, never()).find(LISTING_ID);
    }

    @Test
    void create_shouldThrowNotFound_whenListingDoesNotExist() {
        // Arrange
        CreateListingImageDto input = new CreateListingImageDto(LISTING_ID, "https://images.example/flat.jpg", 1);
        when(repository.findByListingId(LISTING_ID)).thenReturn(List.of());
        when(listingDao.find(LISTING_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.create(input));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(imageDao, never()).save(any());
    }

    @Test
    void getImage_shouldReturnMappedImage_whenImageExists() {
        // Arrange
        ListingImage image = new ListingImage();
        ListingImageDto expected = new ListingImageDto();
        when(imageDao.find(IMAGE_ID)).thenReturn(image);
        when(mapper.toDto(image)).thenReturn(expected);

        // Act
        ListingImageDto result = service.getImage(IMAGE_ID);

        // Assert
        assertSame(expected, result);
        verify(imageDao).find(IMAGE_ID);
    }

    @Test
    void getImage_shouldThrowNotFound_whenImageDoesNotExist() {
        // Arrange
        when(imageDao.find(IMAGE_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.getImage(IMAGE_ID));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    @Test
    void getImagesByListing_shouldUseListingSpecificQuery_whenListingIdIsProvided() {
        // Arrange
        ListingImage image = new ListingImage();
        ListingImageDto expected = new ListingImageDto();
        when(repository.findByListingId(LISTING_ID)).thenReturn(List.of(image));
        when(mapper.toDto(image)).thenReturn(expected);

        // Act
        List<ListingImageDto> result = service.getImagesByListing(LISTING_ID);

        // Assert
        assertEquals(List.of(expected), result);
        verify(repository).findByListingId(LISTING_ID);
    }

    @Test
    void update_shouldPersistImage_whenImageExistsAndSortOrderIsAvailable() {
        // Arrange
        ListingImage existing = imageWithSortOrder(1);
        UpdateListingImageDto input = new UpdateListingImageDto("https://images.example/updated.jpg", 2);
        ListingImageDto expected = new ListingImageDto();
        when(imageDao.find(IMAGE_ID)).thenReturn(existing);
        when(repository.findByListingId(LISTING_ID)).thenReturn(List.of());
        when(imageDao.update(existing)).thenReturn(existing);
        when(mapper.toDto(existing)).thenReturn(expected);

        // Act
        ListingImageDto result = service.update(IMAGE_ID, input);

        // Assert
        assertSame(expected, result);
        verify(imageDao).update(existing);
    }

    @Test
    void update_shouldThrowNotFound_whenImageDoesNotExist() {
        // Arrange
        when(imageDao.find(IMAGE_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.update(IMAGE_ID, new UpdateListingImageDto("https://images.example/new.jpg", 2)));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(imageDao, never()).update(any());
    }

    @Test
    void update_shouldThrowBadRequest_whenNewSortOrderIsAlreadyUsed() {
        // Arrange
        ListingImage existing = imageWithSortOrder(1);
        ListingImage conflict = imageWithSortOrder(2);
        conflict.setImageId(UUID.fromString("00000000-0000-0000-0000-000000000063"));
        when(imageDao.find(IMAGE_ID)).thenReturn(existing);
        when(repository.findByListingId(LISTING_ID)).thenReturn(List.of(existing, conflict));

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.update(IMAGE_ID, new UpdateListingImageDto(null, 2)));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verify(imageDao, never()).update(any());
    }

    @Test
    void deleteImage_shouldDelete_whenImageExists() {
        // Arrange
        when(imageDao.find(IMAGE_ID)).thenReturn(new ListingImage());

        // Act
        service.deleteImage(IMAGE_ID);

        // Assert
        verify(imageDao).delete(IMAGE_ID);
    }

    @Test
    void deleteImage_shouldThrowNotFound_whenImageDoesNotExist() {
        // Arrange
        when(imageDao.find(IMAGE_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.deleteImage(IMAGE_ID));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(imageDao, never()).delete(IMAGE_ID);
    }

    private static ListingImage imageWithSortOrder(int sortOrder) {
        Listing listing = new Listing();
        listing.setListingId(LISTING_ID);
        ListingImage image = new ListingImage();
        image.setImageId(IMAGE_ID);
        image.setListing(listing);
        image.setSortOrder(sortOrder);
        return image;
    }
}
