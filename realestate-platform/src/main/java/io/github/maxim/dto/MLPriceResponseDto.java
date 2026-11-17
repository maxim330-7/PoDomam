package io.github.maxim.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MLPriceResponseDto {
    private String status;
    private BigDecimal price;
    private String errorCode;
}
