package io.github.maxim.service.serviceimpl;

import io.github.maxim.service.ServiceInterface;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import io.github.maxim.database.DatabaseInterface;

@Component
public class RealEstateService implements ServiceInterface {

    private DatabaseInterface database;

    @Autowired
    public void setDatabase(DatabaseInterface database) {
        this.database = database;
    }

    @Override
    public String execute() {
        return database.execute();
    }
}