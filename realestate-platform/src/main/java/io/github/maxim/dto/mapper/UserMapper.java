package io.github.maxim.dto.mapper;

import io.github.maxim.dto.CreateUserDto;
import io.github.maxim.dto.PublicUserDto;
import io.github.maxim.dto.UpdateUserDto;
import io.github.maxim.dto.UserDto;
import io.github.maxim.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDto toDto(User user);

    default PublicUserDto toPublicUserDto(User user) {
        if (user == null) return null;
        return new PublicUserDto(
                user.getUserId(),
                user.getFirstName(),
                user.getLastName(),
                user.getMiddleName(),
                user.getLogin(),
                user.getAvatarUrl(),
                user.getCreatedAt());
    }

    default User toEntity(CreateUserDto dto) {
        if (dto == null) return null;
        User user = new User();
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());
        user.setFirstName(dto.getFirstName());
        user.setMiddleName(dto.getMiddleName());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setDateOfBirth(dto.getDateOfBirth());
        return user;
    }

    default void updateEntityFromDto(UpdateUserDto dto, User entity) {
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