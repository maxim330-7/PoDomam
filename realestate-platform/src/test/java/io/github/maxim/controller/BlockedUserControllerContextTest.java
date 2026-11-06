package io.github.maxim.controller;

import io.github.maxim.entity.BlockedUser;
import io.github.maxim.entity.User;
import io.github.maxim.enums.RoleType;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class BlockedUserControllerContextTest extends AbstractControllerIntegrationTest {

    @Test
    void create_shouldBlockTargetAsAuthenticatedInitiator_whenTargetExists() throws Exception {
        // Arrange
        User initiator = persistUser(RoleType.USER);
        User target = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(post("/api/blocked-users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"blockedUserId\":\"" + target.getUserId() + "\"}"), initiator));

        // Assert
        result.andExpect(status().isCreated())
                .andExpect(jsonPath("$.blockedUserId").value(target.getUserId().toString()));
    }

    @Test
    void create_shouldReturnUnauthorized_whenActorIsAnonymous() throws Exception {
        // Arrange
        User target = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(post("/api/blocked-users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"blockedUserId\":\"" + target.getUserId() + "\"}"));

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    @Test
    void create_shouldReturnBadRequest_whenUserBlocksThemself() throws Exception {
        // Arrange
        User actor = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(post("/api/blocked-users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"blockedUserId\":\"" + actor.getUserId() + "\"}"), actor));

        // Assert
        result.andExpect(status().isBadRequest());
    }

    @Test
    void create_shouldReturnNotFound_whenBlockedUserDoesNotExist() throws Exception {
        // Arrange
        User initiator = persistUser(RoleType.USER);
        UUID absentTargetId = UUID.fromString("00000000-0000-0000-0000-000000000302");

        // Act
        var result = mockMvc.perform(asUser(post("/api/blocked-users").contentType(MediaType.APPLICATION_JSON)
                .content("{\"blockedUserId\":\"" + absentTargetId + "\"}"), initiator));

        // Assert
        result.andExpect(status().isNotFound());
    }

    @Test
    void getAll_shouldReturnForbidden_whenActorIsRegularUser() throws Exception {
        // Arrange
        User actor = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(get("/api/blocked-users"), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    @Test
    void getAll_shouldReturnAllBlocks_whenActorIsAdmin() throws Exception {
        // Arrange
        User admin = persistUser(RoleType.ADMIN);
        User initiator = persistUser(RoleType.USER);
        User target = persistUser(RoleType.USER);
        BlockedUser block = new BlockedUser();
        block.setId(new BlockedUser.BlockedUserId(initiator.getUserId(), target.getUserId()));
        block.setBlockedBy(initiator);
        block.setBlocked(target);
        block.setBlockingAt(java.time.LocalDateTime.now());
        inTransaction(() -> blockedUserDao.save(block));

        // Act
        var result = mockMvc.perform(asUser(get("/api/blocked-users"), admin));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$[0].blockedUserId").value(target.getUserId().toString()));
    }

    @Test
    void read_shouldReturnBlock_whenActorIsInitiator() throws Exception {
        // Arrange
        User initiator = persistUser(RoleType.USER);
        User target = persistUser(RoleType.USER);
        saveBlock(initiator, target);

        // Act
        var result = mockMvc.perform(asUser(get("/api/blocked-users/blocked-by/{x}/blocked/{y}",
                initiator.getUserId(), target.getUserId()), initiator));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$.blockedUserId").value(target.getUserId().toString()));
    }

    @Test
    void read_shouldReturnForbidden_whenActorIsNotInitiator() throws Exception {
        // Arrange
        User initiator = persistUser(RoleType.USER);
        User target = persistUser(RoleType.USER);
        User actor = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(get("/api/blocked-users/blocked-by/{x}/blocked/{y}",
                initiator.getUserId(), target.getUserId()), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    @Test
    void read_shouldReturnNotFound_whenBlockDoesNotExistAndActorIsInitiator() throws Exception {
        // Arrange
        User initiator = persistUser(RoleType.USER);
        UUID absentTargetId = UUID.fromString("00000000-0000-0000-0000-000000000301");

        // Act
        var result = mockMvc.perform(asUser(get("/api/blocked-users/blocked-by/{x}/blocked/{y}",
                initiator.getUserId(), absentTargetId), initiator));

        // Assert
        result.andExpect(status().isNotFound());
    }

    @Test
    void readBlockedByUser_shouldReturnOwnedBlockList_whenActorIsInitiator() throws Exception {
        // Arrange
        User initiator = persistUser(RoleType.USER);
        User target = persistUser(RoleType.USER);
        saveBlock(initiator, target);

        // Act
        var result = mockMvc.perform(asUser(get("/api/blocked-users/by-user/{x}", initiator.getUserId()), initiator));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$[0].blockedUserId").value(target.getUserId().toString()));
    }

    @Test
    void readBlockersOfUser_shouldReturnBlockers_whenActorIsBlockedUser() throws Exception {
        // Arrange
        User initiator = persistUser(RoleType.USER);
        User target = persistUser(RoleType.USER);
        saveBlock(initiator, target);

        // Act
        var result = mockMvc.perform(asUser(get("/api/blocked-users/of-user/{x}", target.getUserId()), target));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$[0].blockedUserId").value(target.getUserId().toString()));
    }

    @Test
    void delete_shouldRemoveBlock_whenActorIsInitiator() throws Exception {
        // Arrange
        User initiator = persistUser(RoleType.USER);
        User target = persistUser(RoleType.USER);
        saveBlock(initiator, target);

        // Act
        var result = mockMvc.perform(asUser(delete("/api/blocked-users/blocked-by/{x}/blocked/{y}",
                initiator.getUserId(), target.getUserId()), initiator));

        // Assert
        result.andExpect(status().isNoContent());
    }

    @Test
    void delete_shouldReturnForbidden_whenActorIsNotInitiator() throws Exception {
        // Arrange
        User initiator = persistUser(RoleType.USER);
        User target = persistUser(RoleType.USER);
        User actor = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(delete("/api/blocked-users/blocked-by/{x}/blocked/{y}",
                initiator.getUserId(), target.getUserId()), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    private void saveBlock(User initiator, User target) {
        BlockedUser block = new BlockedUser();
        block.setId(new BlockedUser.BlockedUserId(initiator.getUserId(), target.getUserId()));
        block.setBlockedBy(initiator);
        block.setBlocked(target);
        block.setBlockingAt(java.time.LocalDateTime.now());
        inTransaction(() -> blockedUserDao.save(block));
    }
}
