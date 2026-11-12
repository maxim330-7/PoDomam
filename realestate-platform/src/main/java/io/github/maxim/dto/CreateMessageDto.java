package io.github.maxim.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateMessageDto {
    @NotNull
    private UUID dialogId;
    private UUID senderId;
    @NotBlank(message = "Введите текст сообщения")
    private String encryptedText;
}