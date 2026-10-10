package io.github.maxim.entity;

import io.github.maxim.enums.RoleType;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private Long userId;
    private String firstName;
    private String lastName;
    private String middleName;
    private String login;
    private String email;
    private String passwordHash;
    private LocalDate dateOfBirth;
    private String phoneNumber;
    private String avatarUrl;
    private LocalDateTime createdAt;
    private RoleType role;
    private boolean isBlocked;
    private LocalDateTime deletedAt;
}