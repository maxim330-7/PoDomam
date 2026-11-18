package io.github.maxim.util;

import io.github.maxim.exception.ApiException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

//Класс тестов: проверяет пагинации.
class PaginationTest {

    //Проверяет: выполнение сценария с некорректными данными отклоняется.
    @ParameterizedTest
    @CsvSource({"0", "1", "25"})
    void validatePage_shouldReturnPage_whenPageIsNonNegative(int page) {
        // Arrange
        // Act
        int result = Pagination.validatePage(page);

        // Assert
        assertEquals(page, result);
    }

    //Проверяет: выполнение сценария с некорректными данными отклоняется.
    @Test
    void validatePage_shouldThrowBadRequest_whenPageIsNegative() {
        // Arrange
        int page = -1;

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> Pagination.validatePage(page));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    //Проверяет успешный сценарий: выполнение сценария выполняется ожидаемо.
    @ParameterizedTest
    @CsvSource({"1", "20", "100"})
    void validateSize_shouldReturnSize_whenSizeIsWithinAllowedRange(int size) {
        // Arrange
        // Act
        int result = Pagination.validateSize(size);

        // Assert
        assertEquals(size, result);
    }

    //Проверяет: выполнение сценария с некорректными данными отклоняется.
    @ParameterizedTest
    @CsvSource({"0", "101"})
    void validateSize_shouldThrowBadRequest_whenSizeIsOutsideAllowedRange(int size) {
        // Arrange
        // Act
        ApiException exception = assertThrows(ApiException.class, () -> Pagination.validateSize(size));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    //Проверяет успешный сценарий: вычисление результата выполняется ожидаемо.
    @ParameterizedTest
    @CsvSource({"0,20,0", "1,20,20", "3,100,300"})
    void offset_shouldReturnProduct_whenOffsetFitsInteger(int page, int size, int expected) {
        // Arrange
        // Act
        int result = Pagination.offset(page, size);

        // Assert
        assertEquals(expected, result);
    }

    //Проверяет: вычисление результата с некорректными данными отклоняется.
    @Test
    void offset_shouldThrowBadRequest_whenProductOverflowsInteger() {
        // Arrange
        int page = Integer.MAX_VALUE;
        int size = 100;

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> Pagination.offset(page, size));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }
}
