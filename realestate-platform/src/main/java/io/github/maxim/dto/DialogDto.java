package io.github.maxim.dto;

import java.util.UUID;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DialogDto {
    private UUID dialogId;
    private UUID listingId;
    private UUID buyerId;
    private UUID assignedAdminId;
    private PublicUserDto buyer;
    private PublicUserDto seller;
    private PublicUserDto assignedAgent;
    private LocalDateTime createdAt;
}
