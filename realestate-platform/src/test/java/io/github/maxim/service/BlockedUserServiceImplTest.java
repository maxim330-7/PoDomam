package io.github.maxim.service;

import java.util.UUID;

import io.github.maxim.repository.BlockedUserRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.dto.BlockedUserDto;
import io.github.maxim.dto.mapper.BlockedUserMapper;
import io.github.maxim.entity.BlockedUser;
import io.github.maxim.entity.User;
import io.github.maxim.service.serviceimpl.BlockedUserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BlockedUserServiceImplTest {

    @Mock
    private BlockedUserRepository blockedUserRepository;

    @Mock
    private BlockedUserMapper blockedUserMapper;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Logger logger;

    @Captor
    private ArgumentCaptor<BlockedUser> captor;

    @InjectMocks
    private BlockedUserServiceImpl blockedUserService;

    @Test
    void create_shouldSaveBlockedUserWithBlockedByBlockedAndBlockingAt() {
        UUID blockedById = io.github.maxim.TestIds.id(1);
        UUID blockedId = io.github.maxim.TestIds.id(2);

        BlockedUserDto dto = new BlockedUserDto();
        dto.setBlockedUserId(blockedId);

        User blockedByUser = new User();
        blockedByUser.setUserId(blockedById);
        blockedByUser.setLogin("blockedBy");

        User blockedUser = new User();
        blockedUser.setUserId(blockedId);
        blockedUser.setLogin("blocked");

        BlockedUserDto expectedDto = new BlockedUserDto();
        expectedDto.setBlockedUserId(blockedId);

        when(userRepository.findById(blockedById)).thenReturn(Optional.of(blockedByUser));
        when(userRepository.findById(blockedId)).thenReturn(Optional.of(blockedUser));

        when(blockedUserRepository.save(any(BlockedUser.class))).thenAnswer(inv -> inv.getArgument(0));
        when(blockedUserMapper.toDto(any(BlockedUser.class))).thenReturn(expectedDto);

        BlockedUserDto result = blockedUserService.create(blockedById, dto.getBlockedUserId());

        assertSame(expectedDto, result, "Должен вернуться DTO от маппера");

        verify(userRepository).findById(blockedById);
        verify(userRepository).findById(blockedId);

        verify(blockedUserRepository).save(captor.capture());
        BlockedUser saved = captor.getValue();

        assertSame(blockedUser, saved.getBlocked(), "blockedUser должен быть установлен");
        assertSame(blockedByUser, saved.getBlockedBy(), "blockedByUser должен быть установлен");
        assertNotNull(saved.getBlockingAt(), "blockingAt должен быть установлен");
    }

    @Test
    void create_shouldThrowException_whenUserBlocksHimself() {
        UUID userId = io.github.maxim.TestIds.id(1);
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> blockedUserService.create(userId, userId)
        );

        assertEquals("A user cannot block themselves", exception.getMessage());
    }
}
