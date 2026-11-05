package io.github.maxim.util;


import io.github.maxim.exception.ApiException;
import org.springframework.http.HttpStatus;

public final class Pagination {
    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 100;

    private Pagination() { }

    public static int validatePage(int page) {
        if (page < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "Номер страницы не может быть отрицательным");
        }
        return page;
    }

    public static int validateSize(int size) {
        if (size < 1 || size > MAX_SIZE) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "Размер страницы должен быть от 1 до " + MAX_SIZE);
        }
        return size;
    }

    public static int offset(int page, int size) {
        long offset = (long) validatePage(page) * validateSize(size);
        if (offset > Integer.MAX_VALUE) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "Номер страницы слишком велик");
        }
        return (int) offset;
    }
}
