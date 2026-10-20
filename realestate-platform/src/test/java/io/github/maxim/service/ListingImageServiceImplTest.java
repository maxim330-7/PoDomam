package io.github.maxim.service;

import io.github.maxim.repository.ListingImageRepository;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.dto.ListingImageDto;
import io.github.maxim.dto.mapper.ListingImageMapper;
import io.github.maxim.entity.ListingImage;
import io.github.maxim.service.serviceimpl.ListingImageServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListingImageServiceImplTest {
    @Mock ListingImageRepository repository;
    @Mock ListingImageMapper mapper;
    @Mock ListingRepository listingRepository;
    @InjectMocks ListingImageServiceImpl service;

    @Test void getAllImages_shouldUseListingImageRepositoryAndMapResults() {
        ListingImage entity = new ListingImage();
        ListingImageDto dto = new ListingImageDto();
        when(repository.findAll()).thenReturn(List.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);
        assertEquals(List.of(dto), service.getAllImages());
        verify(repository).findAll();
        verify(mapper).toDto(entity);
    }

    @Test void deleteImage_shouldDeleteById() {
        service.deleteImage(10L);
        verify(repository).deleteById(10L);
    }
}
