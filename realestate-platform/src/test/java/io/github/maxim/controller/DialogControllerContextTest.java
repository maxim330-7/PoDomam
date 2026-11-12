package io.github.maxim.controller;

import io.github.maxim.entity.Dialog;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.User;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.RoleType;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DialogControllerContextTest extends AbstractControllerIntegrationTest {

    @Test
    void create_shouldCreateSupportDialog_whenAuthenticatedBuyerRequestsIt() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        String body = "{\"buyerId\":\"%s\"}".formatted(buyer.getUserId());

        // Act
        var result = mockMvc.perform(asUser(post("/api/dialogs").contentType(MediaType.APPLICATION_JSON)
                .content(body), buyer));

        // Assert
        result.andExpect(status().isCreated()).andExpect(jsonPath("$.buyerId").value(buyer.getUserId().toString()));
    }

    @Test
    void create_shouldReturnUnauthorized_whenActorIsAnonymous() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        String body = "{\"buyerId\":\"%s\"}".formatted(buyer.getUserId());

        // Act
        var result = mockMvc.perform(post("/api/dialogs").contentType(MediaType.APPLICATION_JSON).content(body));

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    @Test
    void create_shouldReturnUnprocessableEntity_whenBuyerIdIsMissing() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(post("/api/dialogs").contentType(MediaType.APPLICATION_JSON)
                .content("{}"), buyer));

        // Assert
        result.andExpect(status().isUnprocessableEntity());
    }

    @Test
    void create_shouldReturnNotFound_whenListingDoesNotExist() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        String body = "{\"listingId\":\"00000000-0000-0000-0000-000000000501\",\"buyerId\":\"%s\"}"
                .formatted(buyer.getUserId());

        // Act
        var result = mockMvc.perform(asUser(post("/api/dialogs").contentType(MediaType.APPLICATION_JSON)
                .content(body), buyer));

        // Assert
        result.andExpect(status().isNotFound());
    }

    @Test
    void create_shouldReturnForbidden_whenBuyerIsBlockedByListingSeller() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        User seller = persistUser(RoleType.USER);
        Listing listing = persistListing(seller, persistBuilding(), ListingStatusType.ACTIVE);
        var blockId = new io.github.maxim.entity.BlockedUser.BlockedUserId(seller.getUserId(), buyer.getUserId());
        io.github.maxim.entity.BlockedUser block = new io.github.maxim.entity.BlockedUser();
        block.setId(blockId);
        block.setBlockedBy(seller);
        block.setBlocked(buyer);
        block.setBlockingAt(java.time.LocalDateTime.now());
        inTransaction(() -> blockedUserDao.save(block));
        String body = "{\"listingId\":\"%s\",\"buyerId\":\"%s\"}"
                .formatted(listing.getListingId(), buyer.getUserId());

        // Act
        var result = mockMvc.perform(asUser(post("/api/dialogs").contentType(MediaType.APPLICATION_JSON)
                .content(body), buyer));

        // Assert
        result.andExpect(status().isForbidden());
    }

    @Test
    void create_shouldReturnExistingDialog_whenBuyerRepeatsSupportRequest() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        Dialog existing = persistDialog(buyer, null, null);
        String body = "{\"buyerId\":\"%s\"}".formatted(buyer.getUserId());

        // Act
        var result = mockMvc.perform(asUser(post("/api/dialogs").contentType(MediaType.APPLICATION_JSON)
                .content(body), buyer));

        // Assert
        result.andExpect(status().isCreated()).andExpect(jsonPath("$.dialogId").value(existing.getDialogId().toString()));
    }

    @Test
    void getForUser_shouldReturnPagedDialogs_whenActorReadsOwnDialogs() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        persistDialog(buyer, null, null);

        // Act
        var result = mockMvc.perform(asUser(get("/api/dialogs/user/{id}", buyer.getUserId())
                .param("page", "0").param("size", "10"), buyer));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page").value(0)).andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(1)).andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void getForUser_shouldReturnForbidden_whenActorRequestsAnotherUsersDialogs() throws Exception {
        // Arrange
        User actor = persistUser(RoleType.USER);
        User owner = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(get("/api/dialogs/user/{id}", owner.getUserId()), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    @Test
    void getForUser_shouldReturnUnauthorized_whenActorIsAnonymous() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(get("/api/dialogs/user/{id}", buyer.getUserId()));

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    @Test
    void getSupport_shouldReturnPagedQueue_whenActorIsAdmin() throws Exception {
        // Arrange
        User admin = persistUser(RoleType.ADMIN);
        User buyer = persistUser(RoleType.USER);
        persistDialog(buyer, null, null);

        // Act
        var result = mockMvc.perform(asUser(get("/api/dialogs/support").param("page", "0").param("size", "10"), admin));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page").value(0)).andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(1)).andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void getSupport_shouldReturnForbidden_whenActorIsRegularUser() throws Exception {
        // Arrange
        User user = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(get("/api/dialogs/support"), user));

        // Assert
        result.andExpect(status().isForbidden());
    }

    @Test
    void read_shouldReturnDialog_whenActorIsParticipant() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        Dialog dialog = persistDialog(buyer, null, null);

        // Act
        var result = mockMvc.perform(asUser(get("/api/dialogs/{id}", dialog.getDialogId()), buyer));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$.dialogId").value(dialog.getDialogId().toString()));
    }

    @Test
    void read_shouldReturnForbidden_whenActorIsNotParticipant() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        User actor = persistUser(RoleType.USER);
        Dialog dialog = persistDialog(buyer, null, null);

        // Act
        var result = mockMvc.perform(asUser(get("/api/dialogs/{id}", dialog.getDialogId()), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    @Test
    void update_shouldAssignSupportDialogToAdmin_whenDialogIsUnassigned() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        User admin = persistUser(RoleType.ADMIN);
        Dialog dialog = persistDialog(buyer, null, null);

        // Act
        var result = mockMvc.perform(asUser(patch("/api/dialogs/{id}", dialog.getDialogId()), admin));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$.assignedAdminId").value(admin.getUserId().toString()));
    }

    @Test
    void update_shouldReturnForbidden_whenActorIsRegularUser() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        Dialog dialog = persistDialog(buyer, null, null);

        // Act
        var result = mockMvc.perform(asUser(patch("/api/dialogs/{id}", dialog.getDialogId()), buyer));

        // Assert
        result.andExpect(status().isForbidden());
    }

    @Test
    void delete_shouldDeleteDialog_whenActorIsBuyer() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        Dialog dialog = persistDialog(buyer, null, null);

        // Act
        var result = mockMvc.perform(asUser(delete("/api/dialogs/{id}", dialog.getDialogId()), buyer));

        // Assert
        result.andExpect(status().isNoContent());
    }

    @Test
    void delete_shouldReturnForbidden_whenActorIsNotParticipant() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        User actor = persistUser(RoleType.USER);
        Dialog dialog = persistDialog(buyer, null, null);

        // Act
        var result = mockMvc.perform(asUser(delete("/api/dialogs/{id}", dialog.getDialogId()), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    @Test
    void getForUser_shouldReturnBadRequest_whenPageIsNegative() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(get("/api/dialogs/user/{id}", buyer.getUserId()).param("page", "-1"), buyer));

        // Assert
        result.andExpect(status().isBadRequest());
    }


}
