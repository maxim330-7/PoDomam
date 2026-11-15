package io.github.maxim.dto;

import java.util.UUID;

import io.github.maxim.enums.PropertyType;
import io.github.maxim.enums.RenovationType;
import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateListingDto {
    @NotNull
    private UUID buildingId;
    @NotBlank(message = "Укажите заголовок")
    @Size(max = 200, message = "Заголовок не должен превышать 200 символов")
    private String title;
    @Size(max = 5000, message = "Описание не должно превышать 5000 символов")
    private String description;
    @DecimalMin(value = "0", message = "Цена не может быть отрицательной")
    private BigDecimal price;
    private Boolean isPrimaryMarket;
    private Boolean isRent;
    @DecimalMin(value = "0", inclusive = false, message = "Площадь должна быть положительной")
    private BigDecimal totalArea;
    @DecimalMin(value = "0", inclusive = false, message = "Площадь должна быть положительной")
    private BigDecimal livingArea;
    @DecimalMin(value = "0", inclusive = false, message = "Площадь должна быть положительной")
    private BigDecimal kitchenArea;
    @Size(max = 128, message = "Уточнение адреса не должно превышать 128 символов")
    private String addressDetails;
    @NotNull(message = "Укажите тип ремонта")
    private RenovationType renovation;
    @NotNull(message = "Укажите тип недвижимости")
    private PropertyType propertyType;
    @Positive(message = "Этаж должен быть положительным")
    private Integer floor;
    @Min(value = 0, message = "Количество комнат не может быть отрицательным")
    private Integer numberOfRooms;
}