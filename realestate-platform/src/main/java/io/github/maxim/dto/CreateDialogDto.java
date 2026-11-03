package io.github.maxim.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateDialogDto {
    private Long listingId;
    @NotNull
    private Long buyerId;
    private Long assignedAdminId;
}