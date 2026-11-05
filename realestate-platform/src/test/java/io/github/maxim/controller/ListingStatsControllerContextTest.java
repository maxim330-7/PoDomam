package io.github.maxim.controller;

import io.github.maxim.config.TestJpaConfig;
import io.github.maxim.config.WebConfig;
import io.github.maxim.repository.BuildingRepository;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.ListingStatsRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.entity.Building;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.ListingStats;
import io.github.maxim.entity.User;
import io.github.maxim.enums.ElevatorType;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.ParkingType;
import io.github.maxim.enums.PropertyType;
import io.github.maxim.enums.RenovationType;
import io.github.maxim.enums.RoleType;
import io.github.maxim.enums.WallMaterialType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {WebConfig.class, TestJpaConfig.class})
@WebAppConfiguration
class ListingStatsControllerContextTest {

    @Autowired private WebApplicationContext webApplicationContext;
    @Autowired private UserRepository userRepository;
    @Autowired private BuildingRepository buildingRepository;
    @Autowired private ListingRepository listingRepository;
    @Autowired private ListingStatsRepository listingStatsRepository;
    @Autowired private PlatformTransactionManager transactionManager;

    private MockMvc mockMvc;
    private UUID listingId;
    private String sellerEmail;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(this.webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity()).build();

        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        tx.execute(status -> {
            User seller = createUser("seller_" + UUID.randomUUID());
            sellerEmail = seller.getEmail();

            Building building = new Building();
            building.setWallMaterial(WallMaterialType.BRICK);
            building.setFloorsTotal(9);
            building.setCountry("RU");
            building.setRegion("R");
            building.setLocality("L");
            building.setStreet("S");
            building.setHouseNumber("1");
            building.setElevator(ElevatorType.NONE);
            building.setParking(ParkingType.NONE);
            building.setCreatedAt(LocalDateTime.now());
            buildingRepository.save(building);

            Listing listing = new Listing();
            listing.setSeller(seller);
            listing.setBuilding(building);
            listing.setTitle("Test Listing for Stats");
            listing.setPrice(new BigDecimal("10000"));
            listing.setIsPrimaryMarket(false);
            listing.setIsRent(false);
            listing.setRenovation(RenovationType.NONE);
            listing.setPropertyType(PropertyType.APARTMENT);
            listing.setStatus(ListingStatusType.DRAFT);
            listing.setCreatedAt(LocalDateTime.now());
            listingId = listingRepository.save(listing).getListingId();

            ListingStats stats = new ListingStats();
            stats.setListing(listing);
            stats.setImpressions(0L);
            stats.setViews(0L);
            stats.setUpdatedAt(LocalDateTime.now());
            listingStatsRepository.save(stats);

            return null;
        });
    }

    private User createUser(String login) {
        User user = new User();
        user.setLogin(login);
        user.setEmail(login + "@test.com");
        user.setLastName("Test");
        user.setPasswordHash("hash");
        user.setCreatedAt(LocalDateTime.now());
        user.setRole(RoleType.USER);
        return userRepository.save(user);
    }

    @Test
    void ownerCanReadOwnStats() throws Exception {
        mockMvc.perform(get("/api/stats/{listingId}", listingId)
                        .accept(MediaType.APPLICATION_JSON)
                        .with(user(sellerEmail).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.listingId").value(listingId))
                .andExpect(jsonPath("$.impressions").value(0));
    }

    @Test
    void ownerCanReadResponsesCount() throws Exception {
        mockMvc.perform(get("/api/stats/{listingId}/responses", listingId)
                        .with(user(sellerEmail).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string("0"));
    }

    @Test
    void readAll_ShouldReturnJsonArrayWithStatus200() throws Exception {
        mockMvc.perform(get("/api/stats")
                        .accept(MediaType.APPLICATION_JSON)
                        .with(user("admin@test.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$").isArray());
    }
}
