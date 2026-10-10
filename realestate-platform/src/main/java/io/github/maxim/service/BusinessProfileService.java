package io.github.maxim.service;

import io.github.maxim.dto.BusinessProfileDto;
import io.github.maxim.dto.CreateBusinessProfileDto;
import io.github.maxim.dto.UpdateBusinessProfileDto;

import java.util.List;
import java.util.Optional;

public interface BusinessProfileService {
    BusinessProfileDto create(CreateBusinessProfileDto dto);
    BusinessProfileDto getProfile(Long id);
    List<BusinessProfileDto> getAllProfiles();
    BusinessProfileDto update(Long id, UpdateBusinessProfileDto dto);
    void deleteProfile(Long id);
    BusinessProfileDto verify(Long id, Long adminId);
}