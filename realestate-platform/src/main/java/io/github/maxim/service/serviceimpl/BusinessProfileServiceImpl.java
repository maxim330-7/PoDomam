package io.github.maxim.service.serviceimpl;

import io.github.maxim.database.BusinessProfileRepository;
import io.github.maxim.dto.BusinessProfileDto;
import io.github.maxim.dto.CreateBusinessProfileDto;
import io.github.maxim.dto.UpdateBusinessProfileDto;
import io.github.maxim.dto.mapper.BusinessProfileMapper;
import io.github.maxim.entity.BusinessProfile;
import io.github.maxim.service.BusinessProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class BusinessProfileServiceImpl implements BusinessProfileService {

    private final BusinessProfileRepository dao;
    private final BusinessProfileMapper mapping;

    @Autowired
    public BusinessProfileServiceImpl(BusinessProfileRepository dao, BusinessProfileMapper mapping) {
        this.dao = dao;
        this.mapping = mapping;
    }

    @Override
    public BusinessProfileDto create(CreateBusinessProfileDto dto) {
        BusinessProfile entity = mapping.toEntity(dto);
        BusinessProfile saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    public BusinessProfileDto getProfile(Long id) {
        return dao.findById(id)
                .map(mapping::toDto)
                .orElseThrow(() -> new NoSuchElementException("Profile not found: id=" + id));
    }

    @Override
    public List<BusinessProfileDto> getAllProfiles() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    public BusinessProfileDto update(Long id, UpdateBusinessProfileDto dto) {
        BusinessProfile existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Profile not found: id=" + id));
        mapping.updateEntityFromDto(dto, existing);
        return mapping.toDto(dao.save(existing));
    }

    @Override
    public void deleteProfile(Long id) {
        dao.deleteById(id);
    }

    @Override
    public BusinessProfileDto verify(Long id, Long adminId) {
        BusinessProfile existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Profile not found: id=" + id));
        existing.setIsVerified(true);
        existing.setVerifiedAt(LocalDateTime.now());
        existing.setVerifiedByUserId(adminId);
        return mapping.toDto(dao.save(existing));
    }
}