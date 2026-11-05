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

import java.time.LocalDateTime;
import java.math.BigDecimal;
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
class ListingControllerContextTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BuildingRepository buildingRepository;
    @Autowired private ListingRepository listingRepository;

    private MockMvc mockMvc;
    private UUID sellerId;
    private UUID buildingId;
    private UUID ownListingId;
    private String sellerEmail;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(this.webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity()).build();

        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        tx.execute(status -> {
            User seller = new User();
            seller.setLogin("seller_" + UUID.randomUUID());
            seller.setEmail("seller_" + UUID.randomUUID() + "@test.com");
            seller.setLastName("Test");
            seller.setFirstName("Seller");
            seller.setAvatarUrl("https://example.test/seller.png");
            seller.setPasswordHash("hash");
            seller.setCreatedAt(LocalDateTime.now());
            seller.setRole(RoleType.USER);
            sellerId = userRepository.save(seller).getUserId();
            sellerEmail = userRepository.findById(sellerId).orElseThrow().getEmail();

            Building b = new Building();
            b.setWallMaterial(WallMaterialType.BRICK);
            b.setFloorsTotal(9);
            b.setCountry("RU");
            b.setRegion("R");
            b.setLocality("L");
            b.setStreet("S");
            b.setHouseNumber("1");
            b.setElevator(ElevatorType.NONE);
            b.setParking(ParkingType.NONE);
            b.setCreatedAt(LocalDateTime.now());
            buildingId = buildingRepository.save(b).getBuildingId();

            Listing ownListing = new Listing();
            ownListing.setSeller(userRepository.findById(sellerId).orElseThrow());
            ownListing.setBuilding(buildingRepository.findById(buildingId).orElseThrow());
            ownListing.setTitle("Owner draft");
            ownListing.setPrice(new BigDecimal("10000"));
            ownListing.setTotalArea(new BigDecimal("40"));
            ownListing.setIsPrimaryMarket(false);
            ownListing.setIsRent(false);
            ownListing.setRenovation(RenovationType.NONE);
            ownListing.setPropertyType(PropertyType.APARTMENT);
            ownListing.setStatus(ListingStatusType.DRAFT);
            ownListing.setCreatedAt(LocalDateTime.now());
            ownListingId = listingRepository.save(ownListing).getListingId();

            return null;
        });
    }

    @Test
    void readAll_ShouldReturnJsonArrayWithStatus200() throws Exception {
        mockMvc.perform(get("/api/listings")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20));
    }

    @Test
    void ownerCanReadOwnListingInDraftStatus() throws Exception {
        mockMvc.perform(get("/api/listings/{id}", ownListingId)
                        .accept(MediaType.APPLICATION_JSON)
                        .with(user(sellerEmail).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.listingId").value(ownListingId))
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }

    @Test
    void ownerCanReadOwnSoftDeletedListing() throws Exception {
        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        tx.execute(status -> {
            Listing listing = listingRepository.findById(ownListingId).orElseThrow();
            listing.setStatus(ListingStatusType.HIDDEN);
            listing.setDeletedAt(LocalDateTime.now());
            listingRepository.save(listing);
            return null;
        });

        mockMvc.perform(get("/api/listings/{id}", ownListingId)
                        .accept(MediaType.APPLICATION_JSON)
                        .with(user(sellerEmail).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.listingId").value(ownListingId))
                .andExpect(jsonPath("$.status").value("HIDDEN"));
    }

    @Test
    void create_ShouldReturnCreatedListing() throws Exception {
        String newListingJson = """
                {
                    "sellerId": %d,
                    "buildingId": %d,
                    "title": "Новая квартира",
                    "price": 50000,
                    "totalArea": 50.00,
                    "renovation": "NONE",
                    "propertyType": "APARTMENT",
                    "floor": 3,
                    "numberOfRooms": 1
                }
                """.formatted(sellerId, buildingId);

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newListingJson)
                        .with(user(sellerEmail).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Новая квартира"))
                .andExpect(jsonPath("$.sellerId").value(sellerId))
                .andExpect(jsonPath("$.seller.userId").value(sellerId))
                .andExpect(jsonPath("$.seller.firstName").value("Seller"))
                .andExpect(jsonPath("$.seller.avatarUrl").value("https://example.test/seller.png"))
                .andExpect(jsonPath("$.seller.email").doesNotExist())
                .andExpect(jsonPath("$.seller.phoneNumber").doesNotExist());
    }
}
