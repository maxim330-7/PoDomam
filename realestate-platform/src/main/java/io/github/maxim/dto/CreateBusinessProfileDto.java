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
public class CreateBusinessProfileDto {
    @NotNull
    private UUID userId;
    @NotNull
    private String companyName;
    private String avatarCompanyUrl;
    @NotNull
    @Size(min = 10, max = 12)
    private String inn;
}