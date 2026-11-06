package io.github.maxim.dto.mapper;

import io.github.maxim.dto.PublicUserDto;
import io.github.maxim.entity.User;

public final class PublicUserMapper {
    private PublicUserMapper() {}

    public static PublicUserDto toDto(User user) {
        if (user == null) return null;
        return new PublicUserDto(user.getUserId(), user.getFirstName(), user.getLastName(),
                user.getMiddleName(), user.getLogin(), user.getAvatarUrl(), user.getCreatedAt());
    }
}
