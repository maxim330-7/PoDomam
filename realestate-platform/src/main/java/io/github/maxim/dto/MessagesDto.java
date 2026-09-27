package io.github.maxim.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class MessagesDto {
    private Long messageId;
    private Long dialogId;
    private Long senderId;
    private String encryptedText;
    private Boolean isRead;
    private LocalDateTime sentAt;
}