package io.github.maxim;

import io.github.maxim.enums.ListingStatusType;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class MainJDBC {

    public static void main(String[] args) throws InterruptedException {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(Application.class);

        String jsonListingT1 = """
            {
                "sellerId": 1,
                "buildingId": 1,
                "title": "2-к квартира, 60 м², 5/9 эт.",
                "description": "Уютная квартира рядом с метро",
                "price": 12500000.00,
                "isPrimaryMarket": false,
                "isRent": false,
                "totalArea": 60.00,
                "livingArea": 40.00,
                "kitchenArea": 10.00,
                "addressDetails": "кв. 42",
                "renovation": "EURO",
                "propertyType": "APARTMENT",
                "floor": 5,
                "numberOfRooms": 2
            }
            """;
        String updateJsonListingT1 = """
            {
                "title": "2-к квартира, 60 м², 5/9 эт. (update)",
                "isRent": true,
                "description": "Уютная квартира рядом с метро. Теперь с арендой"
            }
            """;
        ListingsCRUD t1 = new ListingsCRUD("Thread 1", jsonListingT1, updateJsonListingT1, context, 999L, ListingStatusType.BLOCKED);


        String jsonListingT2 = """
            {
                "sellerId": 2,
                "buildingId": 2,
                "title": "3-к квартира, 85 м², 12/25 эт.",
                "description": "Панорамный вид, новый дом",
                "price": 25000000.00,
                "isPrimaryMarket": true,
                "isRent": false,
                "totalArea": 85.00,
                "livingArea": 55.00,
                "kitchenArea": 15.00,
                "addressDetails": "кв. 120",
                "renovation": "DESIGNER",
                "propertyType": "APARTMENT",
                "floor": 12,
                "numberOfRooms": 3
            }
            """;
        String updateJsonListingT2 = """
            {
                "price": 11900000.00,
                "description": "Цена снижена, срочная продажа",
                "renovation": "DESIGNER",
                "title": "3-к квартира, 85 м², 12/25 эт. (update)"
            }
            """;
        ListingsCRUD t2 = new ListingsCRUD("Thread 2", jsonListingT2, updateJsonListingT2, context, 10L, ListingStatusType.ACTIVE);

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        context.close();
    }
}
