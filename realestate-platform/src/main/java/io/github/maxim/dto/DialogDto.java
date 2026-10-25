package io.github.maxim.dto;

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
    private Long dialogId;
    private Long listingId;
    private Long buyerId;
    private Long assignedAdminId;
    private PublicUserDto buyer;
    private PublicUserDto seller;
    private PublicUserDto assignedAgent;
    private LocalDateTime createdAt;
}
