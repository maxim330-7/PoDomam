package io.github.maxim.dto.mapper;

import io.github.maxim.dto.BusinessProfileDto;
import io.github.maxim.dto.CreateBusinessProfileDto;
import io.github.maxim.dto.PublicBusinessProfileDto;
import io.github.maxim.dto.UpdateBusinessProfileDto;
import io.github.maxim.entity.BusinessProfile;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BusinessProfileMapper {

    default BusinessProfileDto toDto(BusinessProfile e) {
        if (e == null) return null;
        BusinessProfileDto dto = new BusinessProfileDto();
        dto.setUserId(e.getUserId());
        dto.setCompanyName(e.getCompanyName());
        dto.setAvatarCompanyUrl(e.getAvatarCompanyUrl());
        dto.setInn(e.getInn());
        dto.setIsVerified(e.getIsVerified());
        dto.setVerifiedAt(e.getVerifiedAt());
        dto.setVerifiedByUserId(e.getVerifiedBy() != null
                ? e.getVerifiedBy().getUserId() : null);
        return dto;
    }

    default PublicBusinessProfileDto toPublicDto(BusinessProfile e) {
        if (e == null) return null;
        PublicBusinessProfileDto dto = new PublicBusinessProfileDto();
        dto.setUserId(e.getUserId());
        dto.setCompanyName(e.getCompanyName());
        dto.setAvatarCompanyUrl(e.getAvatarCompanyUrl());
        dto.setIsVerified(e.getIsVerified());
        dto.setVerifiedAt(e.getVerifiedAt());
        return dto;
    }

    default BusinessProfile toEntity(CreateBusinessProfileDto dto) {
        if (dto == null) return null;
        BusinessProfile profile = new BusinessProfile();
        profile.setCompanyName(dto.getCompanyName());
        profile.setAvatarCompanyUrl(dto.getAvatarCompanyUrl());
        profile.setInn(dto.getInn());
        profile.setIsVerified(false);
        return profile;
    }

    default void updateEntityFromDto(UpdateBusinessProfileDto dto, BusinessProfile entity) {
        if (dto.getAvatarCompanyUrl() != null) entity.setAvatarCompanyUrl(dto.getAvatarCompanyUrl());
        if (dto.getCompanyName() != null)      entity.setCompanyName(dto.getCompanyName());
        if (dto.getInn() != null)              entity.setInn(dto.getInn());
    }
}