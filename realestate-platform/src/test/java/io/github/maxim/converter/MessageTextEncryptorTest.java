package io.github.maxim.converter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

//Класс тестов: проверяет сообщений.
class MessageTextEncryptorTest {
    private MessageTextEncryptor encryptor;

    @BeforeEach
    void setUp() {
        // Arrange
        encryptor = new MessageTextEncryptor();
        encryptor.keyString = "unit-test-key-16";
        encryptor.init();
    }

    //Проверяет успешный сценарий: шифрование или преобразование данных выполняется ожидаемо.
    @Test
    void convertToDatabaseColumn_shouldEncryptTextThatCanBeDecrypted_whenTextIsProvided() {
        // Arrange
        String message = "Встреча у дома в 18:30";

        // Act
        String encrypted = encryptor.convertToDatabaseColumn(message);
        String decrypted = encryptor.convertToEntityAttribute(encrypted);

        // Assert
        assertEquals(message, decrypted);
    }

    //Проверяет успешный сценарий: шифрование или преобразование данных выполняется ожидаемо.
    @Test
    void convertToDatabaseColumn_shouldReturnNull_whenAttributeIsNull() {
        // Arrange
        // Act
        String result = encryptor.convertToDatabaseColumn(null);

        // Assert
        assertNull(result);
    }

    //Проверяет успешный сценарий: шифрование или преобразование данных выполняется ожидаемо.
    @Test
    void convertToEntityAttribute_shouldReturnNull_whenDatabaseValueIsNull() {
        // Arrange
        // Act
        String result = encryptor.convertToEntityAttribute(null);

        // Assert
        assertNull(result);
    }

    //Проверяет: шифрование или преобразование данных с некорректными данными отклоняется.
    @Test
    void convertToEntityAttribute_shouldThrowRuntimeException_whenCiphertextIsInvalid() {
        // Arrange
        String invalidCiphertext = "%%%";

        // Act
        // Assert
        assertThrows(RuntimeException.class,
                () -> encryptor.convertToEntityAttribute(invalidCiphertext));
    }
}
