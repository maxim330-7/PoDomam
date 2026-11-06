package io.github.maxim.service.serviceimpl;

import io.github.maxim.dto.AppSettingsProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
<<<<<<< HEAD:realestate-platform/src/main/java/io/github/maxim/util/JwtTokenUtils.java
import lombok.experimental.UtilityClass;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
=======
>>>>>>> SENLA-homework-update6-9:realestate-platform/src/main/java/io/github/maxim/service/serviceimpl/JwtTokenManager.java
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class JwtTokenManager {
    private final AppSettingsProperties appSettingsProperties;

    private SecretKey secret;

    public JwtTokenManager(AppSettingsProperties appSettingsProperties) {
        this.appSettingsProperties = appSettingsProperties;
    }

    @PostConstruct
    public void init() {
        this.secret = Keys.hmacShaKeyFor(appSettingsProperties.secretString().getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(UserDetails userDetails){
        Map<String, Object> claims = new HashMap<>();
        List<String> roleList = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
        claims.put("roles", roleList);

        Date issuedDate = new Date();
        Date expiredDate = new Date(issuedDate.getTime() + appSettingsProperties.jwtLifetime());

        return Jwts.builder()
                .claims(claims)
                .subject(userDetails.getUsername())
                .issuedAt(issuedDate)
                .expiration(expiredDate)
                .signWith(secret)
                .compact();
    }

    public String getUsername(String token) {
        return getAllClaimsFromToken(token).getSubject();
    }

    @SuppressWarnings("unchecked")
    public List<String> getRoles(String token) {
        return getAllClaimsFromToken(token).get("roles", List.class);
    }

    private Claims getAllClaimsFromToken(String token) {
        return Jwts.parser()
                .verifyWith(secret)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
