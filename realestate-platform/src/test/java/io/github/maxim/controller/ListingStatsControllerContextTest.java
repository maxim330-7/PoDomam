package io.github.maxim.controller;

import io.github.maxim.entity.Listing;
import io.github.maxim.entity.ListingStats;
import io.github.maxim.entity.User;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.RoleType;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ListingStatsControllerContextTest extends AbstractControllerIntegrationTest {

    @Test
    void readAll_shouldReturnStats_whenActorIsAdmin() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        User admin = persistUser(RoleType.ADMIN);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.ACTIVE);
        persistStats(listing);

        // Act
        var result = mockMvc.perform(asUser(get("/api/stats"), admin));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$[0].listingId").value(listing.getListingId().toString()));
    }

    @Test
    void readAll_shouldReturnUnauthorized_whenActorIsAnonymous() throws Exception {
        // Arrange
        // Act
        var result = mockMvc.perform(get("/api/stats"));

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    @Test
    void readAll_shouldReturnForbidden_whenActorIsUser() throws Exception {
        // Arrange
        User actor = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(get("/api/stats"), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    @Test
    void read_shouldReturnPublicViews_whenListingIsActiveAndActorIsAuthenticated() throws Exception {
        // Arrange
        User seller = persistUser(RoleType.USER);
        User viewer = persistUser(RoleType.USER);
        Listing listing = persistListing(seller, persistBuilding(), ListingStatusType.ACTIVE);
        persistStats(listing);

        // Act
        var result = mockMvc.perform(asUser(get("/api/stats/{listingId}", listing.getListingId()), viewer));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$.views").value(7))
                .andExpect(jsonPath("$.favoriteCount").doesNotExist());
    }

    @Test
    void read_shouldReturnFullStats_whenActorIsListingOwner() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.ACTIVE);
        persistStats(listing);

        // Act
        var result = mockMvc.perform(asUser(get("/api/stats/{listingId}", listing.getListingId()), owner));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$.impressions").value(20))
                .andExpect(jsonPath("$.favoriteCount").value(0));
    }

    @Test
    void read_shouldReturnUnauthorized_whenActorIsAnonymous() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.ACTIVE);
        persistStats(listing);

        // Act
        var result = mockMvc.perform(get("/api/stats/{listingId}", listing.getListingId()));

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    @Test
    void read_shouldReturnNotFound_whenStatsAreMissingAndActorCanReadListing() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        User admin = persistUser(RoleType.ADMIN);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.ACTIVE);

        // Act
        var result = mockMvc.perform(asUser(get("/api/stats/{listingId}", listing.getListingId()), admin));

        // Assert
        result.andExpect(status().isNotFound());
    }

    @Test
    void read_shouldReturnForbidden_whenActorCannotReadDraftListing() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        User viewer = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.DRAFT);
        persistStats(listing);

        // Act
        var result = mockMvc.perform(asUser(get("/api/stats/{listingId}", listing.getListingId()), viewer));

        // Assert
        result.andExpect(status().isForbidden());
    }

    private ListingStats persistStats(Listing listing) {
        ListingStats stats = new ListingStats();
        stats.setListingId(listing.getListingId());
        stats.setListing(listing);
        stats.setImpressions(20L);
        stats.setViews(7L);
        stats.setUpdatedAt(LocalDateTime.now());
        return inTransaction(() -> statsDao.save(stats));
    }
}
