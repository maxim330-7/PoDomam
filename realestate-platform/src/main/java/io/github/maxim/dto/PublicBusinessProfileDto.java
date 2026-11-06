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
public class PublicBusinessProfileDto {
    private UUID userId;
    private String companyName;
    private String avatarCompanyUrl;
    private Boolean isVerified;
    private LocalDateTime verifiedAt;
}
