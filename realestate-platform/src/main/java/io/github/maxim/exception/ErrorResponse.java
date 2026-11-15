package io.github.maxim.exception;


import lombok.Getter;
import java.time.Instant;
import java.util.List;

@Getter
public class ErrorResponse {
    private final String errorCode;
    private final String message;
    private final long timestamp;
    private final int status;
    private final String path;
    private final List<String> errors;

    public ErrorResponse(String errorCode, String message, int status, String path, List<String> errors) {
        this.errorCode = errorCode;
        this.message = message;
        this.timestamp = Instant.now().toEpochMilli();
        this.status = status;
        this.path = path;
        this.errors = errors;
    }
}