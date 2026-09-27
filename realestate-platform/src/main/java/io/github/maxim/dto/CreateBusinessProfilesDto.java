package io.github.maxim.dto;

import lombok.*;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CreateBusinessProfilesDto {
    private Long userId;
    private String companyName;
    private String avatarCompanyUrl;
    private String inn;
}