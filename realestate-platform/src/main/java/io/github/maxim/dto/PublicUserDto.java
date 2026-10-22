package io.github.maxim.dto;

import io.github.maxim.enums.RoleType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PublicUserDto {
    private Long userId;
    private String firstName;
    private String lastName;
    private String middleName;
    private String login;
    private LocalDate dateOfBirth;
    private String avatarUrl;
    private RoleType role;
    private boolean isBlocked;
}
