package io.github.maxim.controller;

import io.github.maxim.config.TestWebConfig;
import io.github.maxim.repository.GenericDao;
import io.github.maxim.config.TestJpaConfig;
import io.github.maxim.entity.BlockedUser;
import io.github.maxim.entity.Building;
import io.github.maxim.entity.BusinessProfile;
import io.github.maxim.entity.Dialog;
import io.github.maxim.entity.Favorite;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.ListingImage;
import io.github.maxim.entity.ListingStats;
import io.github.maxim.entity.ListingStatusHistory;
import io.github.maxim.entity.Message;
import io.github.maxim.entity.User;
import io.github.maxim.entity.UserModerationLog;
import io.github.maxim.enums.ElevatorType;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.ParkingType;
import io.github.maxim.enums.PropertyType;
import io.github.maxim.enums.RenovationType;
import io.github.maxim.enums.RoleType;
import io.github.maxim.enums.WallMaterialType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {TestWebConfig.class, TestJpaConfig.class},
        initializers = IntegrationTestContextInitializer.class)
@WebAppConfiguration
@TestPropertySource(properties = "encryption.key=unit-test-key-16")
//абстрактный класс с набором методов для интеграционных тестов
abstract class AbstractControllerIntegrationTest {
    @Autowired protected WebApplicationContext webApplicationContext;
    @Autowired protected PlatformTransactionManager transactionManager;
    @Autowired protected ObjectMapper objectMapper;
    @Autowired protected GenericDao<User, UUID> userDao;
    @Autowired protected GenericDao<Building, UUID> buildingDao;
    @Autowired protected GenericDao<Listing, UUID> listingDao;
    @Autowired protected GenericDao<ListingImage, UUID> imageDao;
    @Autowired protected GenericDao<ListingStats, UUID> statsDao;
    @Autowired protected GenericDao<ListingStatusHistory, UUID> historyDao;
    @Autowired protected GenericDao<Favorite, Favorite.FavoriteId> favoriteDao;
    @Autowired protected GenericDao<Dialog, UUID> dialogDao;
    @Autowired protected GenericDao<Message, UUID> messageDao;
    @Autowired protected GenericDao<BlockedUser, BlockedUser.BlockedUserId> blockedUserDao;
    @Autowired protected GenericDao<BusinessProfile, UUID> businessProfileDao;
    @Autowired protected GenericDao<UserModerationLog, UUID> moderationLogDao;
    @PersistenceContext protected EntityManager entityManager;

    protected MockMvc mockMvc;

    @BeforeEach
    void buildMockMvc() {
        inTransaction(() -> {
            entityManager.createNativeQuery("DELETE FROM messages").executeUpdate();
            entityManager.createNativeQuery("DELETE FROM dialogs").executeUpdate();
            entityManager.createNativeQuery("DELETE FROM favorites").executeUpdate();
            entityManager.createNativeQuery("DELETE FROM listing_images").executeUpdate();
            entityManager.createNativeQuery("DELETE FROM listing_stats").executeUpdate();
            entityManager.createNativeQuery("DELETE FROM listing_status_history").executeUpdate();
            entityManager.createNativeQuery("DELETE FROM blocking_users").executeUpdate();
            entityManager.createNativeQuery("DELETE FROM business_profiles").executeUpdate();
            entityManager.createNativeQuery("DELETE FROM user_moderation_log").executeUpdate();
            entityManager.createNativeQuery("DELETE FROM listings").executeUpdate();
            entityManager.createNativeQuery("DELETE FROM users").executeUpdate();
            entityManager.createNativeQuery("DELETE FROM buildings").executeUpdate();
            return null;
        });
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    protected User persistUser(RoleType role) {
        return persistUser("person_" + UUID.randomUUID() + "@example.com", role);
    }

    protected User persistUser(String email, RoleType role) {
        return inTransaction(() -> {
            User user = new User();
            user.setFirstName("Иван");
            user.setLastName("Петров");
            user.setLogin("login_" + UUID.randomUUID());
            user.setEmail(email);
            user.setPasswordHash("encoded-password");
            user.setCreatedAt(LocalDateTime.now());
            user.setRole(role);
            user.setBlocked(false);
            return userDao.save(user);
        });
    }

    protected Building persistBuilding() {
        return inTransaction(() -> {
            Building building = new Building();
            building.setWallMaterial(WallMaterialType.BRICK);
            building.setFloorsTotal(9);
            building.setCountry("Россия");
            building.setRegion("Московская область");
            building.setLocality("Москва");
            building.setStreet("Тверская");
            building.setHouseNumber("12");
            building.setElevator(ElevatorType.NONE);
            building.setParking(ParkingType.NONE);
            building.setCreatedAt(LocalDateTime.now());
            return buildingDao.save(building);
        });
    }

    protected Listing persistListing(User seller, Building building, ListingStatusType status) {
        return persistListing(seller, building, status, "listing draft");
    }

    protected Listing persistListing(User seller, Building building, ListingStatusType status, String title) {
        return inTransaction(() -> {
            Listing listing = new Listing();
            listing.setSeller(seller);
            listing.setBuilding(building);
            listing.setTitle(title);
            listing.setDescription("Объявление для интеграционного сценария");
            listing.setPrice(new BigDecimal("10000"));
            listing.setIsPrimaryMarket(false);
            listing.setIsRent(false);
            listing.setTotalArea(new BigDecimal("45.00"));
            listing.setRenovation(RenovationType.NONE);
            listing.setPropertyType(PropertyType.APARTMENT);
            listing.setStatus(status);
            listing.setCreatedAt(LocalDateTime.now());
            return listingDao.save(listing);
        });
    }

    protected Dialog persistDialog(User buyer, Listing listing, User assignedAdmin) {
        return inTransaction(() -> {
            Dialog dialog = new Dialog();
            dialog.setBuyer(buyer);
            dialog.setListing(listing);
            dialog.setAssignedAdmin(assignedAdmin);
            dialog.setCreatedAt(LocalDateTime.now());
            return dialogDao.save(dialog);
        });
    }

    protected MockHttpServletRequestBuilder asUser(MockHttpServletRequestBuilder request, User actor) {
        return request.with(user(actor.getEmail()).roles(actor.getRole().name()));
    }

    protected MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    protected <T> T inTransaction(java.util.function.Supplier<T> action) {
        return new TransactionTemplate(transactionManager).execute(status -> action.get());
    }
}
