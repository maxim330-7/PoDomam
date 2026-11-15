package io.github.maxim.dto;

import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateListingImageDto {
    private String imageUrl;
    @Min(value = 1, message = "Порядок сортировки должен быть больше или равен 1")
    private Integer sortOrder;
}