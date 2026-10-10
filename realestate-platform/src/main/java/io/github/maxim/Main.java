package io.github.maxim;

import io.github.maxim.controller.BlockedUserController;
import io.github.maxim.controller.BuildingController;
import io.github.maxim.controller.BusinessProfileController;
import io.github.maxim.controller.DialogController;
import io.github.maxim.controller.FavoriteController;
import io.github.maxim.controller.ListingController;
import io.github.maxim.controller.ListingImageController;
import io.github.maxim.controller.ListingStatsController;
import io.github.maxim.controller.ListingStatusHistoryController;
import io.github.maxim.controller.MessageController;
import io.github.maxim.controller.UserController;
import io.github.maxim.controller.UserModerationLogController;
import io.github.maxim.dto.BuildingDto;
import io.github.maxim.dto.BusinessProfileDto;
import io.github.maxim.dto.DialogDto;
import io.github.maxim.dto.ListingDto;
import io.github.maxim.dto.ListingImageDto;
import io.github.maxim.dto.ListingStatsDto;
import io.github.maxim.dto.ListingStatusHistoryDto;
import io.github.maxim.dto.MessageDto;
import io.github.maxim.dto.UserDto;
import io.github.maxim.dto.UserModerationLogDto;
import io.github.maxim.enums.ListingStatusType;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import tools.jackson.databind.ObjectMapper;

import java.util.Random;


public class Main {
    public static ApplicationContext context = new AnnotationConfigApplicationContext(Application.class);
    public static ObjectMapper objectMapper = context.getBean(ObjectMapper.class);

    public static void main(String[] args) {
        String separator = "-".repeat(100);

        System.out.println(separator);
        usersCRUD();
        System.out.println(separator);
        userModerationLogCRUD();
        System.out.println(separator);
        businessProfilesCRUD();
        System.out.println(separator);
        buildingsCRUD();
        System.out.println(separator);
        listingsCRUD();
        System.out.println(separator);
        listingStatusHistoryCRUD();
        System.out.println(separator);
        listingImagesCRUD();
        System.out.println(separator);
        listingStatsCRUD();
        System.out.println(separator);
        dialogsCRUD();
        System.out.println(separator);
        messagesCRUD();
        System.out.println(separator);
        favoritesCRUD();
        System.out.println(separator);
        blockingUsersCRUD();

    }

    private static void usersCRUD(){
        System.out.println("User CRUD");
        UserController controller = context.getBean(UserController.class);

        String jsonUser1 = """
            {
                "firstName": "Ivan",
                "lastName": "Sidorov",
                "login": "sidorov99",
                "email": "sidorov@example.com",
                "password": "qwerty123"
            }
            """;
        System.out.println("CREATE User 1");
        String createUser1 = controller.create(jsonUser1);
        System.out.println(createUser1);

        String jsonUser2 = """
            {
                "firstName": "Anna",
                "lastName": "Petrova",
                "login": "petrova01",
                "email": "petrova@example.com",
                "password": "hunter2"
            }
            """;
        System.out.println("CREATE User 2");
        String createUser2 = controller.create(jsonUser2);
        System.out.println(createUser2);

        UserDto firstUser = objectMapper.readValue(createUser1, UserDto.class);
        UserDto secondUser = objectMapper.readValue(createUser2, UserDto.class);
        Long firstId = firstUser.getUserId();
        Long secondId = secondUser.getUserId();

        System.out.println("READ: " + firstId);
        System.out.println(controller.read(firstId));

        System.out.println("DELETE: " + secondId);
        System.out.println(controller.delete(secondId));

        String updateJsonUser1 = """
            {
                "firstName": "Ivan (updated)",
                "login": "sidorov99",
                "email": "new_email@example.com"
            }
            """;

        System.out.println("UPDATE: " + firstId);
        String updateUser1 = controller.update(firstId, updateJsonUser1);
        System.out.println(updateUser1);

        System.out.println("re‑reading user: " + firstId);
        System.out.println(controller.read(firstId));

        System.out.println("All users:");
        System.out.println(controller.readAll());
    }

    private static void userModerationLogCRUD(){
        System.out.println("UserModerationLog CRUD");
        UserModerationLogController controller = context.getBean(UserModerationLogController.class);

        String jsonLog1 = """
            {
                "targetUser" : 3,
                "performedBy": 2,
                "eventType": "UNBLOCKED"
            }
            """;
        System.out.println("CREATE log 1");
        String createLog1 = controller.create(jsonLog1);
        System.out.println(createLog1);

        String jsonLog2 = """
            {
                "targetUser" : 3,
                "performedBy": 1,
                "eventType": "UNBLOCKED",
                "description": "Admin Maxim UNBLOCKED Name"
            }
            """;
        System.out.println("CREATE log 2");
        String createLog2 = controller.create(jsonLog2);
        System.out.println(createLog2);

        UserModerationLogDto firstLog = objectMapper.readValue(createLog1, UserModerationLogDto.class);
        UserModerationLogDto secondLog = objectMapper.readValue(createLog2, UserModerationLogDto.class);
        Long firstId = firstLog.getLogId();
        Long secondId = secondLog.getLogId();

        System.out.println("READ: " + firstId);
        System.out.println(controller.read(firstId));

        System.out.println("DELETE: " + secondId);
        System.out.println(controller.delete(secondId));

        String updateJsonLog1 = """
            {
                "eventType": "DELETED"
            }
            """;

        System.out.println("UPDATE: " + firstId);
        String updateUser1 = controller.update(firstId, updateJsonLog1);
        System.out.println(updateUser1);

        System.out.println("re‑reading log: " + firstId);
        System.out.println(controller.read(firstId));

        System.out.println("All logs:");
        System.out.println(controller.readAll());
    }

    private static void businessProfilesCRUD() {
        System.out.println("businessProfiles CRUD");
        BusinessProfileController controller = context.getBean(BusinessProfileController.class);

        String jsonProfile1 = """
        {
            "userId" : 3,
            "companyName": "Циан",
            "inn": "3900031141"
        }
        """;
        System.out.println("CREATE profile 1");
        String createProfile1 = controller.create(jsonProfile1);
        System.out.println(createProfile1);

        String jsonProfile2 = """
        {
            "userId" : 4,
            "companyName": "тмыв денег",
            "inn": "1123842333"
        }
        """;
        System.out.println("CREATE profile 2");
        String createProfile2 = controller.create(jsonProfile2);
        System.out.println(createProfile2);

        BusinessProfileDto firstProfile = objectMapper.readValue(createProfile1, BusinessProfileDto.class);
        BusinessProfileDto secondProfile = objectMapper.readValue(createProfile2, BusinessProfileDto.class);
        Long firstId = firstProfile.getUserId();
        Long secondId = secondProfile.getUserId();

        System.out.println("READ: " + firstId);
        System.out.println(controller.read(firstId));

        System.out.println("DELETE: " + secondId);
        System.out.println(controller.delete(secondId));

        String updateJsonProfile1 = """
        {
            "companyName": "Циан (updated)"
        }
        """;

        System.out.println("UPDATE: " + firstId);
        String updateProfile1 = controller.update(firstId, updateJsonProfile1);
        System.out.println(updateProfile1);

        System.out.println("VERIFY: " + firstId);
        String verifyProfile = controller.verify(firstId, 2L);
        System.out.println(verifyProfile);

        System.out.println("re-reading profile: " + firstId);
        System.out.println(controller.read(firstId));

        System.out.println("All profiles:");
        System.out.println(controller.readAll());
    }

    private static void buildingsCRUD() {
        System.out.println("Buildings CRUD");
        BuildingController controller = context.getBean(BuildingController.class);

        String jsonBuilding1 = """
        {
            "wallMaterial": "BRICK",
            "floorsTotal": 9,
            "yearBuilt": 1998,
            "country": "Россия",
            "region": "Московская область",
            "locality": "Москва",
            "street": "Тверская",
            "houseNumber": "12",
            "elevator": "PASSENGER",
            "parking": "GROUND"
        }
        """;
        System.out.println("CREATE building 1");
        String createBuilding1 = controller.create(jsonBuilding1);
        System.out.println(createBuilding1);

        String jsonBuilding2 = """
        {
            "wallMaterial": "MONOLITHIC_BRICK",
            "floorsTotal": 25,
            "yearBuilt": 2021,
            "country": "Россия",
            "region": "Московская область",
            "locality": "Москва",
            "street": "Ленинградский проспект",
            "houseNumber": "36",
            "elevator": "BOTH",
            "parking": "UNDERGROUND"
        }
        """;
        System.out.println("CREATE building 2");
        String createBuilding2 = controller.create(jsonBuilding2);
        System.out.println(createBuilding2);

        BuildingDto firstBuilding = objectMapper.readValue(createBuilding1, BuildingDto.class);
        BuildingDto secondBuilding = objectMapper.readValue(createBuilding2, BuildingDto.class);
        Long firstId = firstBuilding.getBuildingId();
        Long secondId = secondBuilding.getBuildingId();

        System.out.println("READ: " + firstId);
        System.out.println(controller.read(firstId));

        System.out.println("DELETE: " + secondId);
        System.out.println(controller.delete(secondId));

        String updateJsonBuilding1 = """
        {
            "yearBuilt": 2000,
            "parking": "MULTILEVEL"
        }
        """;

        System.out.println("UPDATE: " + firstId);
        String updateBuilding1 = controller.update(firstId, updateJsonBuilding1);
        System.out.println(updateBuilding1);

        System.out.println("re-reading building: " + firstId);
        System.out.println(controller.read(firstId));

        System.out.println("All buildings:");
        System.out.println(controller.readAll());
    }

    private static void listingsCRUD() {
        System.out.println("Listings CRUD");
        ListingController controller = context.getBean(ListingController.class);

        String jsonListing1 = """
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
        System.out.println("CREATE listing 1");
        String createListing1 = controller.create(jsonListing1);
        System.out.println(createListing1);

        String jsonListing2 = """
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
        System.out.println("CREATE listing 2");
        String createListing2 = controller.create(jsonListing2);
        System.out.println(createListing2);

        ListingDto firstListing = objectMapper.readValue(createListing1, ListingDto.class);
        ListingDto secondListing = objectMapper.readValue(createListing2, ListingDto.class);
        Long firstId = firstListing.getListingId();
        Long secondId = secondListing.getListingId();

        System.out.println("READ: " + firstId);
        System.out.println(controller.read(firstId));

        System.out.println("DELETE: " + secondId);
        System.out.println(controller.delete(secondId));

        String updateJsonListing1 = """
        {
            "price": 11900000.00,
            "description": "Цена снижена, срочная продажа",
            "renovation": "DESIGNER"
        }
        """;

        System.out.println("UPDATE: " + firstId);
        String updateListing1 = controller.update(firstId, updateJsonListing1);
        System.out.println(updateListing1);

        System.out.println("CHANGE STATUS: " + firstId + " -> ACTIVE");
        String changeStatus = controller.changeStatus(firstId, ListingStatusType.ACTIVE);
        System.out.println(changeStatus);

        System.out.println("re-reading listing: " + firstId);
        System.out.println(controller.read(firstId));

        System.out.println("All listings:");
        System.out.println(controller.readAll());
    }

    private static void listingStatusHistoryCRUD() {
        System.out.println("ListingStatusHistory CRUD");
        ListingStatusHistoryController controller = context.getBean(ListingStatusHistoryController.class);

        String jsonEntry1 = """
        {
            "updatedBy": 3,
            "listingId": 2,
            "oldStatus": "DRAFT",
            "newStatus": "MODERATION",
            "description": "Отправлено на модерацию"
        }
        """;
        System.out.println("CREATE history entry 1");
        String createEntry1 = controller.create(jsonEntry1);
        System.out.println(createEntry1);

        String jsonEntry2 = """
        {
            "updatedBy": 2,
            "listingId": 2,
            "oldStatus": "MODERATION",
            "newStatus": "ACTIVE",
            "description": "Одобрено модератором"
        }
        """;
        System.out.println("CREATE history entry 2");
        String createEntry2 = controller.create(jsonEntry2);
        System.out.println(createEntry2);

        ListingStatusHistoryDto firstEntry = objectMapper.readValue(createEntry1, ListingStatusHistoryDto.class);
        ListingStatusHistoryDto secondEntry = objectMapper.readValue(createEntry2, ListingStatusHistoryDto.class);
        Long firstId = firstEntry.getLogId();
        Long secondId = secondEntry.getLogId();

        System.out.println("READ: " + firstId);
        System.out.println(controller.read(firstId));

        System.out.println("DELETE: " + secondId);
        System.out.println(controller.delete(secondId));

        String updateJsonEntry1 = """
        {
            "description": "Отправлено на модерацию повторно после правок"
        }
        """;

        System.out.println("UPDATE: " + firstId);
        String updateEntry1 = controller.update(firstId, updateJsonEntry1);
        System.out.println(updateEntry1);

        System.out.println("re-reading history entry: " + firstId);
        System.out.println(controller.read(firstId));

        System.out.println("All history entries:");
        System.out.println(controller.readAll());
    }

    private static void listingImagesCRUD() {
        System.out.println("ListingImages CRUD");
        ListingImageController controller = context.getBean(ListingImageController.class);

        String jsonImage1 = """
        {
            "listingId": 2,
            "imageUrl": "https://cdn.example.com/listings/2/cover.jpg",
            "sortOrder": 1
        }
        """;
        System.out.println("CREATE image 1");
        String createImage1 = controller.create(jsonImage1);
        System.out.println(createImage1);

        String jsonImage2 = """
        {
            "listingId": 2,
            "imageUrl": "https://cdn.example.com/listings/2/living.jpg",
            "sortOrder": 2
        }
        """;
        System.out.println("CREATE image 2");
        String createImage2 = controller.create(jsonImage2);
        System.out.println(createImage2);

        ListingImageDto firstImage = objectMapper.readValue(createImage1, ListingImageDto.class);
        ListingImageDto secondImage = objectMapper.readValue(createImage2, ListingImageDto.class);
        Long firstId = firstImage.getImageId();
        Long secondId = secondImage.getImageId();

        System.out.println("READ: " + firstId);
        System.out.println(controller.read(firstId));

        System.out.println("READ by listing 2:");
        System.out.println(controller.readByListing(2L));

        System.out.println("DELETE: " + secondId);
        System.out.println(controller.delete(secondId));

        String updateJsonImage1 = """
        {
            "imageUrl": "https://cdn.example.com/listings/2/cover-updated.jpg",
            "sortOrder": 5
        }
        """;

        System.out.println("UPDATE: " + firstId);
        String updateImage1 = controller.update(firstId, updateJsonImage1);
        System.out.println(updateImage1);

        System.out.println("re-reading image: " + firstId);
        System.out.println(controller.read(firstId));

        System.out.println("All images:");
        System.out.println(controller.readAll());
    }

    private static void listingStatsCRUD(){
        System.out.println("ListingStats CRUD");
        ListingStatsController controller = context.getBean(ListingStatsController.class);
        Random random = new Random();


        String jsonStats1 = """
        {
            "listingId": 1
        }
        """;
        System.out.println("CREATE stats 1");
        String createStats1 = controller.create(jsonStats1);
        System.out.println(createStats1);

        String jsonStats2 = """
        {
            "listingId": 2
        }
        """;
        System.out.println("CREATE stats 2");
        String createStats2 = controller.create(jsonStats2);
        System.out.println(createStats2);

        ListingStatsDto firstStats = objectMapper.readValue(createStats1, ListingStatsDto.class);
        ListingStatsDto secondStats = objectMapper.readValue(createStats2, ListingStatsDto.class);
        Long firstId = firstStats.getListingId();
        Long secondId = secondStats.getListingId();

        System.out.println("READ: " + firstId);
        System.out.println(controller.read(firstId));

        System.out.println("DELETE: " + secondId);
        System.out.println(controller.delete(secondId));

        int impressions = random.nextInt(10, 100);
        int views = random.nextInt(1, impressions);
        System.out.printf("UPDATE (increment impressions x%d, views x%d): %d", impressions, views, firstId);
        for (int i = 0; i < impressions; i++) {
            controller.incrementImpressions(firstId);
        }
        for (int i = 0; i < views; i++) {
            if (i == views-1){
                System.out.println(controller.incrementViews(firstId));
            }else controller.incrementViews(firstId);
        }

        System.out.println("re-reading stats: " + firstId);
        System.out.println(controller.read(firstId));

        System.out.println("All stats:");
        System.out.println(controller.readAll());
    }

    private static void dialogsCRUD() {
        System.out.println("Dialogs CRUD");
        DialogController controller = context.getBean(DialogController.class);

        String jsonDialog1 = """
        {
            "buyerId": 2,
            "assignedAdminId": 3
        }
        """;
        System.out.println("CREATE dialog 1");
        String createDialog1 = controller.create(jsonDialog1);
        System.out.println(createDialog1);

        String jsonDialog2 = """
        {
            "listingId": 1,
            "buyerId": 2
        }
        """;
        System.out.println("CREATE dialog 2");
        String createDialog2 = controller.create(jsonDialog2);
        System.out.println(createDialog2);

        DialogDto firstDialog = objectMapper.readValue(createDialog1, DialogDto.class);
        DialogDto secondDialog = objectMapper.readValue(createDialog2, DialogDto.class);
        Long firstId = firstDialog.getDialogId();
        Long secondId = secondDialog.getDialogId();

        System.out.println("READ: " + firstId);
        System.out.println(controller.read(firstId));

        System.out.println("DELETE: " + secondId);
        System.out.println(controller.delete(secondId));

        String updateJsonDialog1 = """
        {
            "assignedAdminId": 4
        }
        """;

        System.out.println("UPDATE: " + firstId);
        String updateDialog1 = controller.update(firstId, updateJsonDialog1);
        System.out.println(updateDialog1);

        System.out.println("re-reading dialog: " + firstId);
        System.out.println(controller.read(firstId));

        System.out.println("All dialogs:");
        System.out.println(controller.readAll());
    }

    private static void messagesCRUD() {
        System.out.println("Messages CRUD");
        MessageController controller = context.getBean(MessageController.class);

        String jsonMessage1 = """
        {
            "dialogId": 3,
            "senderId": 1,
            "encryptedText": "Здравствуйте, интересует квартира"
        }
        """;
        System.out.println("CREATE message 1");
        String createMessage1 = controller.create(jsonMessage1);
        System.out.println(createMessage1);

        String jsonMessage2 = """
        {
            "dialogId": 3,
            "senderId": 3,
            "encryptedText": "Добрый день! Да, квартира доступна"
        }
        """;
        System.out.println("CREATE message 2");
        String createMessage2 = controller.create(jsonMessage2);
        System.out.println(createMessage2);

        MessageDto firstMessage = objectMapper.readValue(createMessage1, MessageDto.class);
        MessageDto secondMessage = objectMapper.readValue(createMessage2, MessageDto.class);
        Long firstId = firstMessage.getMessageId();
        Long secondId = secondMessage.getMessageId();

        System.out.println("READ: " + firstId);
        System.out.println(controller.read(firstId));

        System.out.println("READ by dialog 3:");
        System.out.println(controller.readByDialog(3L));

        System.out.println("DELETE: " + secondId);
        System.out.println(controller.delete(secondId));

        String updateJsonMessage1 = """
        {
            "encryptedText": "Здравствуйте, интересует квартира (отредактировано)"
        }
        """;

        System.out.println("UPDATE: " + firstId);
        String updateMessage1 = controller.update(firstId, updateJsonMessage1);
        System.out.println(updateMessage1);

        System.out.println("MARK AS READ: " + firstId);
        String markAsRead = controller.markAsRead(firstId);
        System.out.println(markAsRead);

        System.out.println("re-reading message: " + firstId);
        System.out.println(controller.read(firstId));

        System.out.println("All messages:");
        System.out.println(controller.readAll());
    }

    private static void favoritesCRUD(){
        System.out.println("Favorites CRUD");
        FavoriteController controller = context.getBean(FavoriteController.class);

        String jsonFav1 = """
        { "listingId": 3, "userId": 4 }
        """;
        System.out.println("CREATE favorite 1");
        String createFav1 = controller.create(jsonFav1);
        System.out.println(createFav1);

        String jsonFav2 = """
        { "listingId": 3, "userId": 5 }
        """;
        System.out.println("CREATE favorite 2");
        String createFav2 = controller.create(jsonFav2);
        System.out.println(createFav2);

        System.out.println("READ: listingId=3, userId=4");
        System.out.println(controller.read(3L, 4L));

        System.out.println("DELETE: listingId=3, userId=5");
        System.out.println(controller.delete(3L, 5L));

        System.out.println("Favorites by user 4:");
        System.out.println(controller.readByUser(4L));

        System.out.println("Favorites by listing 3:");
        System.out.println(controller.readByListing(3L));

        System.out.println("All favorites:");
        System.out.println(controller.readAll());
    }

    private static void blockingUsersCRUD(){
        System.out.println("BlockingUsers CRUD");
        BlockedUserController controller = context.getBean(BlockedUserController.class);

        String jsonBlock1 = """
        { "blockedByUserId": 4, "blockedUserId": 5 }
        """;
        System.out.println("CREATE block 1");
        String createBlock1 = controller.create(jsonBlock1);
        System.out.println(createBlock1);

        String jsonBlock2 = """
        { "blockedByUserId": 5, "blockedUserId": 4 }
        """;
        System.out.println("CREATE block 2");
        String createBlock2 = controller.create(jsonBlock2);
        System.out.println(createBlock2);

        System.out.println("READ: blockedByUserId=4, blockedUserId=5");
        System.out.println(controller.read(4L, 5L));

        System.out.println("DELETE: blockedByUserId=5, blockedUserId=4");
        System.out.println(controller.delete(5L, 4L));

        System.out.println("Blocked by user 4:");
        System.out.println(controller.readBlockedByUser(4L));

        System.out.println("Blockers of user 5:");
        System.out.println(controller.readBlockersOfUser(5L));

        System.out.println("All blocks:");
        System.out.println(controller.readAll());

        System.out.println("Attempting self-block:");
        try {
            String jsonSelfBlock = """
            { "blockedByUserId": 4, "blockedUserId": 4 }
            """;
            controller.create(jsonSelfBlock);
        } catch (IllegalArgumentException e) {
            System.out.println("Caught expected exception: " + e.getMessage());
        }
    }


}
