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
public class CreateDialogDto {
    private UUID listingId;
    @NotNull
    private UUID buyerId;
    private UUID assignedAdminId;
}