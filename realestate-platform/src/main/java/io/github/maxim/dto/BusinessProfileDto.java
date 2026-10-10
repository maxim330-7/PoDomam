package io.github.maxim.dto;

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
    private Long userId;
    private String companyName;
    private String avatarCompanyUrl;
    private String inn;
    private Boolean isVerified;
    private LocalDateTime verifiedAt;
    private Long verifiedByUserId;
}