package io.github.maxim.entity;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class Messages {

    private Long messageId;

    @NonNull
    private Long dialogId;

    @NonNull
    private Long senderId;

    @NonNull
    private String encryptedText;

    @Builder.Default
    private Boolean isRead = false;

    @Builder.Default
    private LocalDateTime sentAt = LocalDateTime.now();
}