package io.github.maxim.database.dao;

import io.github.maxim.config.TestJpaConfig;
import io.github.maxim.database.ListingRepository;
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
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringJUnitConfig(TestJpaConfig.class)
@Transactional
class ListingRepositoryJpaImplTest {

    @Autowired ListingRepository listingRepository;
    @Autowired UserRepositoryJpaImpl userRepository;
    @Autowired BuildingRepositoryJpaImpl buildingRepository;

    @PersistenceContext EntityManager em;

    private Listing buildListing(String title, BigDecimal price, User seller, Building building) {
        Listing l = new Listing();
        l.setTitle(title);
        l.setPrice(price);
        l.setSeller(seller);
        l.setBuilding(building);
        l.setIsPrimaryMarket(false);
        l.setIsRent(false);
        l.setRenovation(RenovationType.NONE);
        l.setPropertyType(PropertyType.APARTMENT);
        l.setStatus(ListingStatusType.DRAFT);
        l.setCreatedAt(LocalDateTime.now());
        return l;
    }

    private User newUser(String login) {
        User u = new User();
        u.setLogin(login);
        u.setEmail(login + "@t.com");
        u.setLastName("L");
        u.setPasswordHash("h");
        u.setCreatedAt(LocalDateTime.now());
        u.setRole(RoleType.USER);
        return userRepository.save(u);
    }

    private Building newBuilding() {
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
        return buildingRepository.save(b);
    }

    @Test
    void findByPriceBetween_criteria() {
        User seller = newUser("s1");
        Building b = newBuilding();
        listingRepository.save(buildListing("a", new BigDecimal("100"), seller, b));
        listingRepository.save(buildListing("b", new BigDecimal("500"), seller, b));
        listingRepository.save(buildListing("c", new BigDecimal("1000"), seller, b));

        List<Listing> result = listingRepository.findByPriceBetween(
                new BigDecimal("200"), new BigDecimal("900"));

        assertEquals(1, result.size());
        assertEquals("b", result.get(0).getTitle());
    }

    @Test
    void findByIdWithBuilding_criteriaFetch() {
        User seller = newUser("s2");
        Building b = newBuilding();
        Listing saved = listingRepository.save(buildListing("x", new BigDecimal("10"), seller, b));

        em.flush();
        em.clear();

        Optional<Listing> found = listingRepository.findByIdWithBuilding(saved.getListingId());
        assertTrue(found.isPresent());
        // building уже загружен через fetch — обращение не вызовет LazyInit
        assertEquals("S", found.get().getBuilding().getStreet());
    }

    @Test
    void findByIdWithBuildingJpql() {
        User seller = newUser("s3");
        Building b = newBuilding();
        Listing saved = listingRepository.save(buildListing("y", new BigDecimal("20"), seller, b));

        em.flush();
        em.clear();

        Optional<Listing> found = listingRepository.findByIdWithBuildingJpql(saved.getListingId());
        assertTrue(found.isPresent());
        assertEquals("S", found.get().getBuilding().getStreet());
    }

    @Test
    void findByIdWithBuildingGraph() {
        User seller = newUser("s4");
        Building b = newBuilding();
        Listing saved = listingRepository.save(buildListing("z", new BigDecimal("30"), seller, b));

        em.flush();
        em.clear();

        Optional<Listing> found = listingRepository.findByIdWithBuildingGraph(saved.getListingId());
        assertTrue(found.isPresent());
        assertEquals("S", found.get().getBuilding().getStreet());
    }
}