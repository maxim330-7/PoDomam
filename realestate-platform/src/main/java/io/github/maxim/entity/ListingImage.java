package io.github.maxim.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ListingImage {
    private Long imageId;
    private Long listingId;
    private String imageUrl;
    private Integer sortOrder;
}