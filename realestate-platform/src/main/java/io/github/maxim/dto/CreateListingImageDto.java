package io.github.maxim.dto;

import java.util.UUID;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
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
    @NotBlank(message = "Укажите URL изображения")
    private String imageUrl;
    @NotNull(message = "Укажите порядок сортировки")
    @Min(value = 1, message = "Порядок сортировки должен быть больше или равен 1")
    private Integer sortOrder;
}