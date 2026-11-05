package io.github.maxim.service;

import io.github.maxim.repository.BusinessProfileRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.dto.BusinessProfileDto;
import io.github.maxim.dto.CreateBusinessProfileDto;
import io.github.maxim.dto.UpdateBusinessProfileDto;
import io.github.maxim.dto.mapper.BusinessProfileMapper;
import io.github.maxim.entity.BusinessProfile;
import io.github.maxim.entity.User;
import io.github.maxim.service.serviceimpl.BusinessProfileServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BusinessProfileServiceImplTest {
    @Mock BusinessProfileRepository repository;
    @Mock BusinessProfileMapper mapper;
    @Mock UserRepository userRepository;
    @Mock Logger logger;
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

    @Test void create_shouldLoadOwnerAndSaveMappedProfile() {
        CreateBusinessProfileDto input = new CreateBusinessProfileDto();
        input.setUserId(io.github.maxim.TestIds.id(4));
        User owner = new User();
        BusinessProfile entity = new BusinessProfile();
        BusinessProfileDto expected = new BusinessProfileDto();
        when(userRepository.findById(io.github.maxim.TestIds.id(4))).thenReturn(Optional.of(owner));
        when(mapper.toEntity(input)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(expected);

        assertSame(expected, service.create(input));
        assertSame(owner, entity.getUser());
        verify(userRepository).findById(io.github.maxim.TestIds.id(4));
        verify(repository).save(entity);
    }

    @Test void create_shouldFailWhenOwnerDoesNotExist() {
        CreateBusinessProfileDto input = new CreateBusinessProfileDto();
        input.setUserId(io.github.maxim.TestIds.id(44));
        when(userRepository.findById(io.github.maxim.TestIds.id(44))).thenReturn(Optional.empty());
        assertThrows(java.util.NoSuchElementException.class, () -> service.create(input));
        verifyNoInteractions(mapper);
        verify(repository, never()).save(any());
    }

    @Test void getProfile_shouldFindAndMapById() {
        BusinessProfile entity = new BusinessProfile();
        BusinessProfileDto expected = new BusinessProfileDto();
        when(repository.findById(io.github.maxim.TestIds.id(6))).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(expected);
        assertSame(expected, service.getProfile(io.github.maxim.TestIds.id(6)));
        verify(repository).findById(io.github.maxim.TestIds.id(6));
        verify(mapper).toDto(entity);
    }

    @Test void update_shouldMapSaveAndReturnUpdatedProfile() {
        BusinessProfile entity = new BusinessProfile();
        UpdateBusinessProfileDto input = new UpdateBusinessProfileDto();
        BusinessProfileDto expected = new BusinessProfileDto();
        when(repository.findById(io.github.maxim.TestIds.id(8))).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(expected);
        assertSame(expected, service.update(io.github.maxim.TestIds.id(8), input));
        verify(mapper).updateEntityFromDto(input, entity);
        verify(repository).save(entity);
    }

    @Test void verify_shouldMarkProfileAndRecordAdmin() {
        User admin = new User();
        admin.setUserId(io.github.maxim.TestIds.id(9));
        BusinessProfile profile = new BusinessProfile();
        BusinessProfileDto expected = new BusinessProfileDto();
        when(userRepository.findById(io.github.maxim.TestIds.id(9))).thenReturn(Optional.of(admin));
        when(repository.findById(io.github.maxim.TestIds.id(8))).thenReturn(Optional.of(profile));
        when(repository.save(profile)).thenReturn(profile);
        when(mapper.toDto(profile)).thenReturn(expected);

        assertSame(expected, service.verify(io.github.maxim.TestIds.id(8), io.github.maxim.TestIds.id(9)));
        assertEquals(true, profile.getIsVerified());
        assertSame(admin, profile.getVerifiedBy());
        org.junit.jupiter.api.Assertions.assertNotNull(profile.getVerifiedAt());
        verify(userRepository).findById(io.github.maxim.TestIds.id(9));
        verify(repository).findById(io.github.maxim.TestIds.id(8));
        verify(repository).save(profile);
    }

    @Test void deleteProfile_shouldDeleteById() {
        when(repository.findById(io.github.maxim.TestIds.id(8))).thenReturn(Optional.of(new BusinessProfile()));
        service.deleteProfile(io.github.maxim.TestIds.id(8));
        verify(repository).findById(io.github.maxim.TestIds.id(8));
        verify(repository).deleteById(io.github.maxim.TestIds.id(8));
    }
}
