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
public class MessageDto {
    private UUID messageId;
    private UUID dialogId;
    private UUID senderId;
    private String encryptedText;
    private Boolean isRead;
    private LocalDateTime sentAt;
}
