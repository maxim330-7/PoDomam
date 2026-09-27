package io.github.maxim.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class BusinessProfilesDto {
    private Long userId;
    private String companyName;
    private String avatarCompanyUrl;
    private String inn;
    private Boolean isVerified;
    private LocalDateTime verifiedAt;
    private Long verifiedBy;
}