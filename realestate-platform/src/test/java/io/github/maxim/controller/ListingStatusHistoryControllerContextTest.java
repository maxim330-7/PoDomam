package io.github.maxim.controller;

import io.github.maxim.config.TestJpaConfig;
import io.github.maxim.config.WebConfig;
import io.github.maxim.repository.BuildingRepository;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.entity.Building;
import io.github.maxim.entity.Listing;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {WebConfig.class, TestJpaConfig.class})
@WebAppConfiguration
class ListingStatusHistoryControllerContextTest {

    @Autowired private WebApplicationContext webApplicationContext;
    @Autowired private UserRepository userRepository;
    @Autowired private BuildingRepository buildingRepository;
    @Autowired private ListingRepository listingRepository;
    @Autowired private PlatformTransactionManager transactionManager;

    private MockMvc mockMvc;
    private Long listingId;
    private Long userId;
    private Long sellerId;
    private String sellerEmail;
    private String moderatorEmail;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(this.webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity()).build();

        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        tx.execute(status -> {
            User user = createUser("admin_" + UUID.randomUUID());
            userId = user.getUserId();
            moderatorEmail = user.getEmail();
            user.setRole(RoleType.MODERATOR);
            userRepository.save(user);

            User seller = createUser("seller_" + UUID.randomUUID());
            sellerId = seller.getUserId();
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
            listing.setTitle("Test Listing for History");
            listing.setPrice(new BigDecimal("10000"));
            listing.setIsPrimaryMarket(false);
            listing.setIsRent(false);
            listing.setRenovation(RenovationType.NONE);
            listing.setPropertyType(PropertyType.APARTMENT);
            listing.setStatus(ListingStatusType.DRAFT);
            listing.setCreatedAt(LocalDateTime.now());
            listingId = listingRepository.save(listing).getListingId();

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
    void ownerStatusChangeAutomaticallyCreatesHistoryEntry() throws Exception {
        String json = """
                {
                    "status": "MODERATION"
                }
                """;

        mockMvc.perform(put("/api/listings/{listingId}/status", listingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .with(user(sellerEmail).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("MODERATION"));

        mockMvc.perform(get("/api/status-history/listings/{listingId}", listingId)
                        .accept(MediaType.APPLICATION_JSON)
                        .with(user(sellerEmail).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].listingId").value(listingId))
                .andExpect(jsonPath("$[0].oldStatus").value("DRAFT"))
                .andExpect(jsonPath("$[0].newStatus").value("MODERATION"));
    }

    @Test
    void readAll_ShouldReturnJsonArrayWithStatus200() throws Exception {
        mockMvc.perform(get("/api/status-history")
                        .accept(MediaType.APPLICATION_JSON)
                        .with(user(moderatorEmail).roles("MODERATOR")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$").isArray());
    }
}
