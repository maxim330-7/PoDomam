package io.github.maxim.service.serviceimpl;

import io.github.maxim.dto.AppSettingsProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Method;
import java.time.Instant;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

//Класс тестов: проверяет JWT-токенов.
class JwtTokenManagerTest {
    private static final String SECRET = "unit-test-secret-key-with-at-least-thirty-two-bytes";
    private JwtTokenManager tokenManager;

    @BeforeEach
    void setUp() {
        // Arrange
        AppSettingsProperties properties = new AppSettingsProperties(
                "driver", "url", "username", "password", "changelog", "dialect", "false", "create-drop",
                60_000L, SECRET);
        tokenManager = new JwtTokenManager(properties);
        tokenManager.init();
    }

    //Проверяет успешный сценарий: выполнение сценария выполняется ожидаемо.
    @Test
    void generateToken_shouldPreserveUsernameAsSubject_whenUserDetailsAreProvided() {
        // Arrange
        UserDetails userDetails = userDetails();

        // Act
        String token = tokenManager.generateToken(userDetails);

        // Assert
        assertEquals(userDetails.getUsername(), tokenManager.getUsername(token));
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getRoles_shouldReturnAuthorities_whenTokenWasGenerated() {
        // Arrange
        String token = tokenManager.generateToken(userDetails());

        // Act
        Set<String> roles = new HashSet<>(tokenManager.getRoles(token));

        // Assert
        assertEquals(Set.of("ROLE_ADMIN", "ROLE_USER"), roles);
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getAllClaimsFromToken_shouldReturnVerifiedClaims_whenTokenIsValid() throws Exception {
        // Arrange
        String token = tokenManager.generateToken(userDetails());
        Method claimsParser = JwtTokenManager.class.getDeclaredMethod("getAllClaimsFromToken", String.class);
        claimsParser.setAccessible(true);

        // Act
        Claims result = (Claims) claimsParser.invoke(tokenManager, token);

        // Assert
        assertEquals("ivan@example.com", result.getSubject());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getUsername_shouldThrowJwtException_whenTokenIsExpired() {
        // Arrange
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        Instant expiredAt = Instant.parse("2020-01-01T00:00:00Z");
        String expiredToken = Jwts.builder()
                .subject("ivan@example.com")
                .issuedAt(Date.from(expiredAt.minusSeconds(60)))
                .expiration(Date.from(expiredAt))
                .signWith(key)
                .compact();

        // Act
        // Assert
        assertThrows(JwtException.class, () -> tokenManager.getUsername(expiredToken));
    }

    private static UserDetails userDetails() {
        return User.withUsername("ivan@example.com")
                .password("encoded-password")
                .roles("ADMIN", "USER")
                .build();
    }
}
