package io.github.maxim.controller;

import io.github.maxim.service.ServiceInterface;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class RealEstateController {
    private final ServiceInterface service;

    @Autowired
    public RealEstateController(ServiceInterface service) {
        this.service = service;
    }

    public String execute() {
        return service.execute();
    }
}