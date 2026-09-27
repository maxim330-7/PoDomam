package io.github.maxim.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DialogsDto {
    private Long dialogId;
    private Long listingId;
    private Long buyerId;
    private Long assignedAdminId;
    private LocalDateTime createdAt;
}