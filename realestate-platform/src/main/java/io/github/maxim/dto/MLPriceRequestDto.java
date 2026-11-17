package io.github.maxim.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MLPriceRequestDto {
    private UUID requestId;
    private UUID listingId;
    private MLPriceFeaturesDto features;
}
