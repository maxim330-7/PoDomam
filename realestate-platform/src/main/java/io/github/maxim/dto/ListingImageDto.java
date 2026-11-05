package io.github.maxim.dto;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ListingImageDto {
    private UUID imageId;
    private UUID listingId;
    private String imageUrl;
    private Integer sortOrder;
}