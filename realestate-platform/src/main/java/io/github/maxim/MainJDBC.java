package io.github.maxim;

import io.github.maxim.controller.ListingsController;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import tools.jackson.databind.ObjectMapper;

public class MainJDBC {
    public static ApplicationContext context = new AnnotationConfigApplicationContext(Application.class);
    public static ObjectMapper objectMapper = context.getBean(ObjectMapper.class);

    public static void main(String[] args) {
        ListingsController controller = context.getBean(ListingsController.class);
        System.out.println(controller.readAll());
    }
}
