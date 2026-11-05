package io.github.maxim.service;

import java.util.UUID;

import io.github.maxim.dto.BusinessProfileDto;
import io.github.maxim.dto.CreateBusinessProfileDto;
import io.github.maxim.dto.PublicBusinessProfileDto;
import io.github.maxim.dto.UpdateBusinessProfileDto;
import java.util.List;

public interface BusinessProfileService {
    BusinessProfileDto create(CreateBusinessProfileDto dto);
    PublicBusinessProfileDto getProfile(UUID id);
    List<PublicBusinessProfileDto> getAllProfiles();
    BusinessProfileDto update(UUID id, UpdateBusinessProfileDto dto);
    void deleteProfile(UUID id);
    BusinessProfileDto verify(UUID id, UUID adminId);
}