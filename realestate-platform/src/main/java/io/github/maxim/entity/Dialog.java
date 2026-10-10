package io.github.maxim.entity;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Dialog {
    private Long dialogId;
    private Long listingId;
    private Long buyerId;
    private Long assignedAdminId;
    private LocalDateTime createdAt;
}