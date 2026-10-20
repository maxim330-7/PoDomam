package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.BusinessProfileRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.dto.BusinessProfileDto;
import io.github.maxim.dto.CreateBusinessProfileDto;
import io.github.maxim.dto.UpdateBusinessProfileDto;
import io.github.maxim.dto.mapper.BusinessProfileMapper;
import io.github.maxim.entity.BusinessProfile;
import io.github.maxim.entity.User;
import io.github.maxim.service.BusinessProfileService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class BusinessProfileServiceImpl implements BusinessProfileService {

    private final BusinessProfileRepository dao;
    private final BusinessProfileMapper mapping;
    private final UserRepository userRepository;

    @Autowired
    public BusinessProfileServiceImpl(BusinessProfileRepository dao,
                                      BusinessProfileMapper mapping,
                                      UserRepository userRepository) {
        this.dao = dao;
        this.mapping = mapping;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public BusinessProfileDto create(CreateBusinessProfileDto dto) {
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new NoSuchElementException("User not found: id=" + dto.getUserId()));

        BusinessProfile entity = mapping.toEntity(dto);
        entity.setUser(user);

        BusinessProfile saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public BusinessProfileDto getProfile(Long id) {
        return dao.findById(id)
                .map(mapping::toDto)
                .orElseThrow(() -> new NoSuchElementException("Profile not found: id=" + id));
    }

    @Override
    @Transactional
    public List<BusinessProfileDto> getAllProfiles() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    @Transactional
    public BusinessProfileDto update(Long id, UpdateBusinessProfileDto dto) {
        BusinessProfile existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Profile not found: id=" + id));
        mapping.updateEntityFromDto(dto, existing);
        return mapping.toDto(dao.save(existing));
    }

    @Override
    @Transactional
    public void deleteProfile(Long id) {
        dao.deleteById(id);
    }

    @Override
    @Transactional
    public BusinessProfileDto verify(Long id, Long adminId) {

        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new NoSuchElementException("User not found: id=" + adminId));

        BusinessProfile existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Profile not found: id=" + id));
        existing.setIsVerified(true);
        existing.setVerifiedAt(LocalDateTime.now());
        existing.setVerifiedBy(admin);
        return mapping.toDto(dao.save(existing));
    }
}