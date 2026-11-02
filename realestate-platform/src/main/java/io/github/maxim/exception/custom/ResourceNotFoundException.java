package io.github.maxim.exception.custom;

import io.github.maxim.exception.ApiException;
import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends ApiException {
    public ResourceNotFoundException(String resourceName, Object id) {
        super(HttpStatus.NOT_FOUND, "NOT_FOUND",
                resourceName + " not found with id: " + id);
    }
}
