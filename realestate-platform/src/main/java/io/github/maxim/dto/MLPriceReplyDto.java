package io.github.maxim.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class MLPriceReplyDto {
    private UUID requestId;
    private UUID listingId;
    private String status;
    private BigDecimal price;
    private String error;
}
