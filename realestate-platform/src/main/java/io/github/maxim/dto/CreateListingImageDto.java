package io.github.maxim.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateListingImageDto {
    @NotNull
    private UUID listingId;
    @NotNull
    private String imageUrl;
    @NotNull
    private Integer sortOrder;
}