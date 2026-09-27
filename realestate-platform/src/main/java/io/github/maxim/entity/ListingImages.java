package io.github.maxim.entity;

import lombok.*;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ListingImages {

    private Long imageId;

    @NonNull
    private Long listingId;

    @NonNull
    private String imageUrl;

    @NonNull
    private Integer sortOrder;
}