package io.github.maxim.dto;

import java.util.UUID;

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
public class UpdateBusinessProfileDto {
    private UUID userId;
    private String companyName;
    private String avatarCompanyUrl;
    @Size(min = 10, max = 12, message = "ИНН должен быть от 10 до 12 символов")
    private String inn;
}