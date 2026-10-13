package io.github.maxim;

import io.github.maxim.config.HibernateConfig;
import io.github.maxim.database.dao.ListingRepositoryJpaImpl;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.math.BigDecimal;

public class Main {
    private static AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(HibernateConfig.class);

    public static void main(String[] args){
        listingFetchDemo();
    }

    private static void listingFetchDemo() {
        System.out.println("Listing fetch demo");

        ListingRepositoryJpaImpl repo =
                context.getBean(ListingRepositoryJpaImpl.class);

        // 1. Criteria + between
        System.out.println("by price between 1000 and 30000000:");
        repo.findByPriceBetween(new BigDecimal("1000"), new BigDecimal("30000000"))
                .forEach(l -> System.out.println("  " + l.getListingId() + " " + l.getTitle()));

        // 2. Criteria fetch
        System.out.println("findByIdWithBuilding(1):");
        repo.findByIdWithBuilding(1L).ifPresent(l -> System.out.println(
                "  listing " + l.getListingId() + ", building street = " + l.getBuilding().getStreet()));

        // 3. JPQL JOIN FETCH
        System.out.println("findByIdWithBuildingJpql(1):");
        repo.findByIdWithBuildingJpql(1L).ifPresent(l -> System.out.println(
                "  listing " + l.getListingId() + ", building street = " + l.getBuilding().getStreet()));

        // 4. EntityGraph
        System.out.println("findByIdWithBuildingGraph(1):");
        repo.findByIdWithBuildingGraph(1L).ifPresent(l -> System.out.println(
                "  listing " + l.getListingId() + ", building street = " + l.getBuilding().getStreet()));
    }
}
