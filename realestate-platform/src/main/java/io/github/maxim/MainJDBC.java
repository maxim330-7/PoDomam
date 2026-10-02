package io.github.maxim;

import io.github.maxim.controller.ListingsController;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class MainJDBC {
    public static void main(String[] args) throws InterruptedException {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(Application.class);
        ListingsController controller = context.getBean(ListingsController.class);

        Thread t1 = new Thread(() -> {
            System.out.println("Thread 1: " + controller.readAll());
        }, "worker-1");

        Thread t2 = new Thread(() -> {
            System.out.println("Thread 2: " + controller.readAll());
        }, "worker-2");


        t1.start();
        t2.start();
        t1.join();
        t2.join();



        context.close();
    }
}
