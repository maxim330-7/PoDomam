package io.github.maxim.service.serviceimpl;

import java.util.UUID;
import io.github.maxim.repository.GenericDao;
import io.github.maxim.exception.ApiException;
import org.springframework.http.HttpStatus;

import io.github.maxim.dto.PublicBusinessProfileDto;
import io.github.maxim.dto.BusinessProfileDto;
import io.github.maxim.dto.CreateBusinessProfileDto;
import io.github.maxim.dto.UpdateBusinessProfileDto;
import io.github.maxim.dto.mapper.BusinessProfileMapper;
import io.github.maxim.entity.BusinessProfile;
import io.github.maxim.entity.User;
import io.github.maxim.service.BusinessProfileService;
import org.slf4j.Logger;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BusinessProfileServiceImpl implements BusinessProfileService {

    private final GenericDao<BusinessProfile, UUID> dao;
    private final GenericDao<User, UUID> userDao;
    private final BusinessProfileMapper mapping;
    private final Logger logger;

    @Autowired
    public BusinessProfileServiceImpl(GenericDao<BusinessProfile, UUID> dao,
                                      GenericDao<User, UUID> userDao,
                                      BusinessProfileMapper mapping,
                                      Logger logger) {
        this.dao = dao;
        this.userDao = userDao;
        this.mapping = mapping;
        this.logger = logger;
    }

    @Override
    @Transactional
    public BusinessProfileDto create(CreateBusinessProfileDto dto) {
        User user = userDao.find(dto.getUserId());
        if (user == null) {
                    logger.warn("User not found for business profile creation: userId={}", dto.getUserId());
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "User not found: id=" + dto.getUserId());
        }

        BusinessProfile entity = mapping.toEntity(dto);
        entity.setUser(user);

        BusinessProfile saved = dao.save(entity);
        logger.info("Business profile created: userId={}, companyName={}",
                user.getUserId(), saved.getCompanyName());
        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public PublicBusinessProfileDto getProfile(UUID id) {
        BusinessProfile profile = dao.find(id);
        if (profile == null) {
                    logger.warn("Business profile not found: id={}", id);
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Profile not found: id=" + id);
        }
        return mapping.toPublicDto(profile);
    }

    @Override
    @Transactional
    public List<PublicBusinessProfileDto> getAllProfiles() {
        List<PublicBusinessProfileDto> profiles = dao.findAll().stream().map(mapping::toPublicDto).toList();
        logger.debug("Fetched {} business profiles", profiles.size());
        return profiles;
    }

    @Override
    @Transactional
    public BusinessProfileDto update(UUID id, UpdateBusinessProfileDto dto) {
        BusinessProfile existing = dao.find(id);
        if (existing == null) {
                    logger.warn("Business profile not found for update: id={}", id);
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Profile not found: id=" + id);
        }
        mapping.updateEntityFromDto(dto, existing);
        existing.setIsVerified(false);
        existing.setVerifiedAt(null);
        existing.setVerifiedBy(null);
        BusinessProfileDto result = mapping.toDto(dao.update(existing));
        logger.info("Business profile updated: id={}", id);
        return result;
    }

    @Override
    @Transactional
    public void deleteProfile(UUID id) {
        BusinessProfile profile = dao.find(id);
        if (profile == null) {
            logger.warn("Business profile not found for deletion: id={}", id);
            throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Profile not found: id=" + id);
        }
        dao.delete(id);
        logger.info("Business profile deleted: id={}", id);
    }

    @Override
    @Transactional
    public BusinessProfileDto verify(UUID id, UUID adminId) {
        User admin = userDao.find(adminId);
        if (admin == null) {
                    logger.warn("Admin not found for business profile verification: adminId={}", adminId);
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "User not found: id=" + adminId);
        }

        BusinessProfile existing = dao.find(id);
        if (existing == null) {
                    logger.warn("Business profile not found for verification: id={}", id);
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Profile not found: id=" + id);
        }
        existing.setIsVerified(true);
        existing.setVerifiedAt(LocalDateTime.now());
        existing.setVerifiedBy(admin);
        BusinessProfileDto result = mapping.toDto(dao.update(existing));
        logger.info("Business profile verified: profileUserId={}, verifiedBy={}",
                id, admin.getUserId());
        return result;
    }
}
