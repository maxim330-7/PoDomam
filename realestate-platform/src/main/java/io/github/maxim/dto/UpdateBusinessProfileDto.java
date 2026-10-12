package io.github.maxim.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateBusinessProfileDto {
    private Long userId;
    private String companyName;
    private String avatarCompanyUrl;
    private String inn;
}