package io.github.maxim.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserDto {
    @Size(min=2, max=100) private String firstName;
    @Size(min=2, max=100) private String lastName;
    private String middleName;
    private String login;
    @Email private String email;
    private LocalDate dateOfBirth;
    private String phoneNumber;
    private String avatarUrl;
}