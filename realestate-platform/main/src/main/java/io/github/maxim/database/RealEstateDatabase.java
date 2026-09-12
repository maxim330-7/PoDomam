package io.github.maxim.database;

import io.github.maxim.Autowire;
import io.github.maxim.Component;
import io.github.maxim.ParametersHolder;

@Component
public class RealEstateDatabase implements DatabaseInterface {

    @Autowire
    private ParametersHolder parametersHolder;

    @Override
    public String execute() {
        return parametersHolder.getSomeText();
    }
}