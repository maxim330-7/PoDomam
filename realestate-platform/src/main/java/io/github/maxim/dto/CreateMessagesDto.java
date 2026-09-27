package io.github.maxim.dto;

import lombok.*;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CreateMessagesDto {
    private Long dialogId;
    private Long senderId;
    private String encryptedText;
}