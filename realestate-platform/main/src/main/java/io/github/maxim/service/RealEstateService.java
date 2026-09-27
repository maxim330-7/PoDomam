package io.github.maxim.service;

import io.github.maxim.Autowire;
import io.github.maxim.Component;
import io.github.maxim.database.DatabaseInterface;

@Component
public class RealEstateService implements ServiceInterface {

    private DatabaseInterface database;

    @Autowire
    public void setDatabase(DatabaseInterface database) {
        this.database = database;
    }

    @Override
    public String execute() {
        return database.execute();
    }
}