package io.github.maxim.dto;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateMessageDto {
    private UUID dialogId;
    private UUID senderId;
    private String encryptedText;
}