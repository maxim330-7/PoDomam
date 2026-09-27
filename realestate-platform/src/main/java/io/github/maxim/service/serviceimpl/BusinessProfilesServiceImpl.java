package io.github.maxim.service.serviceimpl;

import io.github.maxim.database.BusinessProfilesDatabase;
import io.github.maxim.dto.BusinessProfilesDto;
import io.github.maxim.dto.CreateBusinessProfilesDto;
import io.github.maxim.dto.UpdateBusinessProfilesDto;
import io.github.maxim.dto.mapping.BusinessProfilesMapping;
import io.github.maxim.entity.BusinessProfiles;
import io.github.maxim.service.BusinessProfilesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Component
public class BusinessProfilesServiceImpl implements BusinessProfilesService {

    private final BusinessProfilesDatabase dao;
    private final BusinessProfilesMapping mapping;

    @Autowired
    public BusinessProfilesServiceImpl(BusinessProfilesDatabase dao, BusinessProfilesMapping mapping) {
        this.dao = dao;
        this.mapping = mapping;
    }

    @Override
    public BusinessProfilesDto create(CreateBusinessProfilesDto dto) {
        BusinessProfiles entity = mapping.toEntity(dto);
        BusinessProfiles saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    public Optional<BusinessProfilesDto> getProfile(Long id) {
        return dao.findById(id).map(mapping::toDto);
    }

    @Override
    public List<BusinessProfilesDto> getAllProfiles() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    public BusinessProfilesDto update(Long id, UpdateBusinessProfilesDto dto) {
        BusinessProfiles existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Profile not found: id=" + id));
        mapping.updateEntityFromDto(dto, existing);
        return mapping.toDto(dao.save(existing));
    }

    @Override
    public void deleteProfile(Long id) {
        dao.deleteById(id);
    }

    @Override
    public BusinessProfilesDto verify(Long id, Long adminId) {
        BusinessProfiles existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Profile not found: id=" + id));
        existing.setIsVerified(true);
        existing.setVerifiedAt(LocalDateTime.now());
        existing.setVerifiedBy(adminId);
        return mapping.toDto(dao.save(existing));
    }
}