package io.github.maxim.service;

import io.github.maxim.dto.BusinessProfileDto;
import io.github.maxim.dto.CreateBusinessProfileDto;
import io.github.maxim.dto.PublicBusinessProfileDto;
import io.github.maxim.dto.UpdateBusinessProfileDto;
import java.util.List;

public interface BusinessProfileService {
    BusinessProfileDto create(CreateBusinessProfileDto dto);
    PublicBusinessProfileDto getProfile(Long id);
    List<PublicBusinessProfileDto> getAllProfiles();
    BusinessProfileDto update(Long id, UpdateBusinessProfileDto dto);
    void deleteProfile(Long id);
    BusinessProfileDto verify(Long id, Long adminId);
}