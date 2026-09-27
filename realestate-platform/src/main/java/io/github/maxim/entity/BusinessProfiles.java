package io.github.maxim.entity;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class BusinessProfiles {
    @NonNull
    private Long userId;
    @NonNull
    private String companyName;
    private String avatarCompanyUrl;
    @NonNull
    private String inn;
    @Builder.Default
    private Boolean isVerified = false;
    private LocalDateTime verifiedAt;
    private Long verifiedBy;
}