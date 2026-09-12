package io.github.maxim.controller;
import io.github.maxim.Autowire;
import io.github.maxim.Component;
import io.github.maxim.service.ServiceInterface;

@Component
public class RealEstateController {

    private final ServiceInterface service;

    @Autowire
    public RealEstateController(ServiceInterface service) {
        this.service = service;
    }

    public String execute() {
        return service.execute();
    }
}