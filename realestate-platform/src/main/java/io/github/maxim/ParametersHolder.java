package io.github.maxim;

import lombok.Getter;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

@Getter
@Component
public class ParametersHolder {

    @Value("${my.param.db}")
    private String someText;

}