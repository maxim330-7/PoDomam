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
public class CreateUserDto {
    @NotBlank(message = "Укажите имя")
    @Size(min = 2, max = 100, message = "Имя должно быть от 2 до 100 символов")
    private String firstName;
    @NotBlank(message = "Укажите фамилию")
    @Size(min = 2, max = 100, message = "Фамилия должна быть от 2 до 100 символов")
    private String lastName;
    private String middleName;
    private String login;
    @NotBlank(message = "Укажите email")
    @Email(message = "Некорректный формат email")
    private String email;
    @NotBlank(message = "Укажите пароль")
    @Size(min = 8, message = "Пароль должен быть минимум 8 символов")
    private String password;
    private String confirmPassword;
    private LocalDate dateOfBirth;
    private String phoneNumber;

}
