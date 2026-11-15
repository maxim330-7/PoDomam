package io.github.maxim.dto;

import java.util.UUID;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BusinessProfileDto {
    private UUID userId;
    private String companyName;
    private String avatarCompanyUrl;
    private String inn;
    private Boolean isVerified;
    private LocalDateTime verifiedAt;
    private UUID verifiedByUserId;
}