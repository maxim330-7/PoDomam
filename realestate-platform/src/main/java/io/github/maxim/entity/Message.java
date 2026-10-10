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
public class Message {
    private Long messageId;
    private Long dialogId;
    private Long senderId;
    private String encryptedText;
    private Boolean isRead = false;
    private LocalDateTime sentAt = LocalDateTime.now();
}