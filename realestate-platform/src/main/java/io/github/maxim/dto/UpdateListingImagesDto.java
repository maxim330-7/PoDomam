package io.github.maxim.dto;

import lombok.*;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class UpdateListingImagesDto {
    private String imageUrl;
    private Integer sortOrder;
}