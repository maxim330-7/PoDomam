package io.github.maxim.dto.mapping;

import io.github.maxim.dto.BusinessProfilesDto;
import io.github.maxim.dto.CreateBusinessProfilesDto;
import io.github.maxim.dto.UpdateBusinessProfilesDto;
import io.github.maxim.entity.BusinessProfiles;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BusinessProfilesMapping {

    default BusinessProfilesDto toDto(BusinessProfiles e) {
        if (e == null) return null;
        return BusinessProfilesDto.builder()
                .userId(e.getUserId())
                .companyName(e.getCompanyName())
                .avatarCompanyUrl(e.getAvatarCompanyUrl())
                .inn(e.getInn())
                .isVerified(e.getIsVerified())
                .verifiedAt(e.getVerifiedAt())
                .verifiedBy(e.getVerifiedBy())
                .build();
    }

    default BusinessProfiles toEntity(CreateBusinessProfilesDto dto) {
        if (dto == null) return null;
        return BusinessProfiles.builder()
                .userId(dto.getUserId())
                .companyName(dto.getCompanyName())
                .avatarCompanyUrl(dto.getAvatarCompanyUrl())
                .inn(dto.getInn())
                .isVerified(false)
                .build();
    }

    default void updateEntityFromDto(UpdateBusinessProfilesDto dto, BusinessProfiles entity) {
        if (dto.getAvatarCompanyUrl() != null) entity.setAvatarCompanyUrl(dto.getAvatarCompanyUrl());
        if (dto.getCompanyName() != null)      entity.setCompanyName(dto.getCompanyName());
        if (dto.getInn() != null)              entity.setInn(dto.getInn());
    }
}