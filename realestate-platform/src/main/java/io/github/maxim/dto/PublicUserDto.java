package io.github.maxim.dto;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PublicUserDto {
    private UUID userId;
    private String firstName;
    private String lastName;
    private String middleName;
    private String login;
    private String avatarUrl;
    private LocalDateTime createdAt;
}
