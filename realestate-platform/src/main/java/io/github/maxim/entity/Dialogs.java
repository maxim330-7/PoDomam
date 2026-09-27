package io.github.maxim.entity;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class Dialogs {

    private Long dialogId;

    private Long listingId;

    @NonNull
    private Long buyerId;

    private Long assignedAdminId;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}