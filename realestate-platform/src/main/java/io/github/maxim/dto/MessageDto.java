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
public class MessageDto {
    private Long messageId;
    private Long dialogId;
    private Long senderId;
    private PublicUserDto sender;
    private String encryptedText;
    private Boolean isRead;
    private LocalDateTime sentAt;
}
