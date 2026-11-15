package io.github.maxim.exception.custom;

import io.github.maxim.exception.ApiException;
import org.springframework.http.HttpStatus;

public class AccessDeniedCustomException extends ApiException {
    public AccessDeniedCustomException(String message) {
        super(HttpStatus.FORBIDDEN, "ACCESS_DENIED", message);
    }
}
