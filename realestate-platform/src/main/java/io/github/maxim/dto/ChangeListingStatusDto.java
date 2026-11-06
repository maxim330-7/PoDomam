package io.github.maxim.dto;

import io.github.maxim.enums.ListingStatusType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChangeListingStatusDto {
    @NotNull
    private ListingStatusType status;

    @Size(max = 1000)
    private String comment;
}