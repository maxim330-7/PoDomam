package io.github.maxim.dto;

import lombok.*;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ListingImagesDto {
    private Long imageId;
    private Long listingId;
    private String imageUrl;
    private Integer sortOrder;
}