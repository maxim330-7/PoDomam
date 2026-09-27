package io.github.maxim.dto;

import lombok.*;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CreateDialogsDto {
    private Long listingId;
    private Long buyerId;
    private Long assignedAdminId;
}