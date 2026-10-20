package io.github.maxim.service;

import io.github.maxim.repository.BusinessProfileRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.dto.BusinessProfileDto;
import io.github.maxim.dto.mapper.BusinessProfileMapper;
import io.github.maxim.entity.BusinessProfile;
import io.github.maxim.service.serviceimpl.BusinessProfileServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BusinessProfileServiceImplTest {
    @Mock BusinessProfileRepository repository;
    @Mock BusinessProfileMapper mapper;
    @Mock UserRepository userRepository;
    @InjectMocks BusinessProfileServiceImpl service;

    @Test void getAllProfiles_shouldUseBusinessProfileRepositoryAndMapResults() {
        BusinessProfile entity = new BusinessProfile();
        BusinessProfileDto dto = new BusinessProfileDto();
        when(repository.findAll()).thenReturn(List.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);
        assertEquals(List.of(dto), service.getAllProfiles());
        verify(repository).findAll();
        verify(mapper).toDto(entity);
    }

    @Test void deleteProfile_shouldDeleteById() {
        service.deleteProfile(8L);
        verify(repository).deleteById(8L);
    }
}
