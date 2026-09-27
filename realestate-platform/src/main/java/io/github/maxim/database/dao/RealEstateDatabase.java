package io.github.maxim.database.dao;

import io.github.maxim.database.DatabaseInterface;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import io.github.maxim.ParametersHolder;


@Component
public class RealEstateDatabase implements DatabaseInterface {

    @Autowired
    private ParametersHolder parametersHolder;

    @Override
    public String execute() {
        return parametersHolder.getSomeText();
    }
}