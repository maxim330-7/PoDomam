package io.github.maxim.dto;

import lombok.*;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class UpdateMessagesDto {
    private String encryptedText;
    private Boolean isRead;
}