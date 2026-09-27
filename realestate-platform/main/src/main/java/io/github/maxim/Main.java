package io.github.maxim;

import io.github.maxim.controller.RealEstateController;


public class Main {
    public static void main(String[] args) {
        RealEstateController controller = IocContainer.getBean(RealEstateController.class);
        String result = controller.execute();
        System.out.println(result);
    }
}
