package io.github.maxim.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ListingImageDto {
    private Long imageId;
    private Long listingId;
    private String imageUrl;
    private Integer sortOrder;
}