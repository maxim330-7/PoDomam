package io.github.maxim;

import io.github.maxim.controller.ListingsController;
import io.github.maxim.dto.ListingsDto;
import io.github.maxim.enums.ListingStatusType;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import tools.jackson.databind.ObjectMapper;

public class ListingsCRUD extends Thread{
    private final AnnotationConfigApplicationContext context;
    private final ListingsController controller;
    private final ObjectMapper objectMapper;
    private final String name;
    private final String json;
    private final String jsonUpdate;
    private final Long changeStatusPerformedBy;
    private final ListingStatusType type;

    public ListingsCRUD(String name, String json, String jsonUpdate,
                        AnnotationConfigApplicationContext context,
                        Long changeStatusPerformedBy,
                        ListingStatusType type) {
        this.name = name;
        this.json = json;
        this.jsonUpdate = jsonUpdate;
        this.context = context;
        this.controller = context.getBean(ListingsController.class);
        this.objectMapper = context.getBean(ObjectMapper.class);
        this.changeStatusPerformedBy = changeStatusPerformedBy;
        this.type = type;
    }

    @Override
    public void run(){
        String createListing = controller.create(json);
        ListingsDto dto = objectMapper.readValue(createListing, ListingsDto.class);
        Long id = dto.getListingId();

        System.out.println("CREATE " + name + ":\n" + createListing);
        System.out.println("READ " + name + ":\n" + controller.read(id));
        System.out.println("UPDATE " + name + ":\n" + controller.update(id, jsonUpdate));
        allListings(name, controller.readAll());
        try {
            System.out.println(controller.changeStatus(id, ListingStatusType.BLOCKED, changeStatusPerformedBy));
        } catch (RuntimeException e) {
            System.out.println("Expected rollback: " + e.getMessage() + "\n" + name);
            System.out.println("After failed changeStatus: " + "\n" + name + controller.read(id));
        }
        System.out.println("DELETE " + name + ":\n" + controller.delete(id));
        allListings(name + " after deletion", controller.readAll());
        System.out.println("ChangeStatus " + name + " : ");
    }

    private static void allListings(String name, String all){
        System.out.println("----All listings ----\n"
                + name + "\n"
                + all
                + "\n" + name
                + "\n----All listings END----");
    }
}
