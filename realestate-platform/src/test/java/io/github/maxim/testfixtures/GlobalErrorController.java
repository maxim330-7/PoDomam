package io.github.maxim.testfixtures;

import io.github.maxim.exception.ApiException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
public class GlobalErrorController {

    @GetMapping("/test-errors/api")
    public void api() {
        throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "Некорректные данные");
    }

    @PostMapping("/test-errors/validation")
    public void validation(@Valid @RequestBody ValidationPayload payload) {
    }

    @GetMapping("/test-errors/constraint")
    public void constraint(@RequestParam @Positive int value) {
    }

    @GetMapping("/test-errors/unauthorized")
    public void unauthorized() {
        throw new BadCredentialsException("Authentication required");
    }

    @GetMapping("/test-errors/forbidden")
    public void forbidden() {
        throw new AccessDeniedException("Access denied");
    }

    @GetMapping("/test-errors/conflict")
    public void conflict() {
        throw new DataIntegrityViolationException("Unique key violation");
    }

    @GetMapping("/test-errors/unexpected")
    public void unexpected() {
        throw new IllegalStateException("Unexpected failure");
    }

    public static class ValidationPayload {
        @NotBlank
        public String name;
    }
}
