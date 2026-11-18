package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.UserRepository;
import io.github.maxim.security.MyUser;
import org.slf4j.Logger;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MyUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final Logger logger;

    public MyUserDetailsService(UserRepository userRepository, Logger logger) {
        this.userRepository = userRepository;
        this.logger = logger;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .map(user -> {
                    logger.debug("User loaded by email: {}", email);
                    return new MyUser(
                            user.getEmail(),
                            user.getPasswordHash(),
                            user.getRole(),
                            user.isBlocked(),
                            user.getDeletedAt() != null
                    );
                })
                .orElseThrow(() -> {
                    logger.warn("Authentication failed: user not found with email={}", email);
                    return new UsernameNotFoundException("User not found with email: " + email);
                });
    }
}