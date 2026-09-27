package io.github.maxim.dto.mapping;

import io.github.maxim.dto.CreateUsersDto;
import io.github.maxim.dto.UpdateUsersDto;
import io.github.maxim.dto.UsersDto;
import io.github.maxim.entity.Users;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapping {

    UsersDto toDto(Users user);

    default Users toEntity(CreateUsersDto dto) {
        if (dto == null) return null;
        return new Users.Builder(dto.getLastName(), dto.getLogin(), dto.getEmail(), dto.getPassword())
                .firstName(dto.getFirstName())
                .middleName(dto.getMiddleName())
                .dateOfBirth(dto.getDateOfBirth())
                .phoneNumber(dto.getPhoneNumber())
                .build();
    }

    default void updateEntityFromDto(UpdateUsersDto dto, Users entity) {
        if (dto.getFirstName() != null)   entity.setFirstName(dto.getFirstName());
        if (dto.getLastName() != null)    entity.setLastName(dto.getLastName());
        if (dto.getMiddleName() != null)  entity.setMiddleName(dto.getMiddleName());
        if (dto.getLogin() != null)       entity.setLogin(dto.getLogin());
        if (dto.getEmail() != null)       entity.setEmail(dto.getEmail());
        if (dto.getDateOfBirth() != null) entity.setDateOfBirth(dto.getDateOfBirth());
        if (dto.getPhoneNumber() != null) entity.setPhoneNumber(dto.getPhoneNumber());
        if (dto.getAvatarUrl() != null)   entity.setAvatarUrl(dto.getAvatarUrl());
    }
}