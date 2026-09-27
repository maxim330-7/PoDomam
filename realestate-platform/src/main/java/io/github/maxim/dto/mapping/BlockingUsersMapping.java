package io.github.maxim.dto.mapping;

import io.github.maxim.dto.BlockingUsersDto;
import io.github.maxim.entity.BlockingUsers;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BlockingUsersMapping {

    default BlockingUsersDto toDto(BlockingUsers entity) {
        if (entity == null) return null;
        return BlockingUsersDto.builder()
                .userId(entity.getUserId())
                .userBlockId(entity.getUserBlockId())
                .blockingAt(entity.getBlockingAt())
                .build();
    }

    default BlockingUsers toEntity(BlockingUsersDto dto) {
        if (dto == null) return null;
        return BlockingUsers.builder()
                .userId(dto.getUserId())
                .userBlockId(dto.getUserBlockId())
                .build();
    }
}