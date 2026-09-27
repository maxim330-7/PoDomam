package io.github.maxim.service;

import io.github.maxim.dto.BusinessProfilesDto;
import io.github.maxim.dto.CreateBusinessProfilesDto;
import io.github.maxim.dto.UpdateBusinessProfilesDto;

import java.util.List;
import java.util.Optional;

public interface BusinessProfilesService {
    BusinessProfilesDto create(CreateBusinessProfilesDto dto);
    Optional<BusinessProfilesDto> getProfile(Long id);
    List<BusinessProfilesDto> getAllProfiles();
    BusinessProfilesDto update(Long id, UpdateBusinessProfilesDto dto);
    void deleteProfile(Long id);
    BusinessProfilesDto verify(Long id, Long adminId);
}