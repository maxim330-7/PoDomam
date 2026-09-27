package io.github.maxim.entity;

import io.github.maxim.enums.RoleType;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Users {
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

    private Users(Builder builder) {
        this.userId = builder.userId;
        this.firstName = builder.firstName;
        this.lastName = builder.lastName;
        this.middleName = builder.middleName;
        this.login = builder.login;
        this.email = builder.email;
        this.passwordHash = builder.passwordHash;
        this.dateOfBirth = builder.dateOfBirth;
        this.phoneNumber = builder.phoneNumber;
        this.avatarUrl = builder.avatarUrl;
        this.createdAt = builder.createdAt;
        this.role = builder.role;
        this.isBlocked = builder.isBlocked;
        this.deletedAt = builder.deletedAt;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getMiddleName() { return middleName; }
    public void setMiddleName(String middleName) { this.middleName = middleName; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public RoleType getRole() { return role; }
    public void setRole(RoleType role) { this.role = role; }

    public boolean isBlocked() { return isBlocked; }
    public void setBlocked(boolean blocked) { isBlocked = blocked; }

    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }

    public static class Builder {
        private Long userId;
        private String firstName;
        private final String lastName;
        private String middleName;
        private final String login;
        private final String email;
        private final String passwordHash;
        private LocalDate dateOfBirth;
        private String phoneNumber;
        private String avatarUrl;
        private final LocalDateTime createdAt = LocalDateTime.now();
        private RoleType role = RoleType.USER;
        private boolean isBlocked = false;
        private LocalDateTime deletedAt;

        public Builder(String lastName, String login, String email, String passwordHash) {
            this.lastName = lastName;
            this.login = login;
            this.email = email;
            this.passwordHash = passwordHash;
        }

        public Builder userId(Long userId) { this.userId = userId; return this; }
        public Builder firstName(String firstName) { this.firstName = firstName; return this; }
        public Builder middleName(String middleName) { this.middleName = middleName; return this; }
        public Builder dateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; return this; }
        public Builder phoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; return this; }
        public Builder avatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; return this; }
        public Builder role(RoleType role) { this.role = role; return this; }
        public Builder isBlocked(boolean isBlocked) { this.isBlocked = isBlocked; return this; }
        public Builder deletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; return this; }

        public Users build() {
            return new Users(this);
        }
    }
}