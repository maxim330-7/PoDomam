package io.github.maxim.security;

import io.github.maxim.service.serviceimpl.JwtTokenManager;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtRequestFilter extends OncePerRequestFilter {
    private static final String BEARER = "Bearer ";

    private final JwtTokenManager jwtTokenManager;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);

        // Если заголовок есть, начинается с Bearer и мы еще не аутентифицированы
        if (header != null && header.startsWith(BEARER)
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            authenticate(header.substring(BEARER.length()).trim(), request);
        }

        // Пропускаем запрос дальше (даже если не аутентифицировались,
        // Spring Security сам вернет 401/403 если эндпоинт защищен)
        filterChain.doFilter(request, response);
    }

    private void authenticate(String jwt, HttpServletRequest request) {
        try {
            String username = jwtTokenManager.getUsername(jwt);
            if (username == null) return;

            // Загружаем пользователя из БД (актуальное состояние)
            UserDetails user = userDetailsService.loadUserByUsername(username);

            // --- БЛОК ПРОВЕРКИ СТАТУСА ---
            // Проверяем, что аккаунт не удален (isEnabled)
            // и не заблокирован (isAccountNonLocked).
            // Если проверка не пройдена, мы просто НЕ устанавливаем аутентификацию.
            // Запрос пойдет дальше как "анонимный" и получит 401 Unauthorized.
            if (!user.isEnabled()) {
                log.warn("Authentication rejected for user {}: account is disabled or blocked", username);
                return;
            }

            // Создаем объект аутентификации и кладем в контекст
            var auth = UsernamePasswordAuthenticationToken.authenticated(
                    user, null, user.getAuthorities());
            auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            SecurityContextHolder.setContext(context);

            log.debug("Successfully authenticated user: {}", username);

        } catch (JwtException | IllegalArgumentException e) {
            log.debug("Invalid JWT: {}", e.getClass().getSimpleName());
        } catch (UsernameNotFoundException e) {
            log.debug("Token subject no longer exists: {}", e.getMessage());
        }
    }
}