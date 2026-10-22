package io.github.maxim.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserDto {
    private String firstName;
    private String lastName;
    private String middleName;
    private String login;
    private String email;
    private String password;
    private String confirmPassword;
    private LocalDate dateOfBirth;
    private String phoneNumber;

}
