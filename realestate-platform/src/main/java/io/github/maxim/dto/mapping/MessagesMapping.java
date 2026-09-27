package io.github.maxim.dto.mapping;

import io.github.maxim.dto.CreateMessagesDto;
import io.github.maxim.dto.MessagesDto;
import io.github.maxim.dto.UpdateMessagesDto;
import io.github.maxim.entity.Messages;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MessagesMapping {

    default MessagesDto toDto(Messages e) {
        if (e == null) return null;
        return MessagesDto.builder()
                .messageId(e.getMessageId())
                .dialogId(e.getDialogId())
                .senderId(e.getSenderId())
                .encryptedText(e.getEncryptedText())
                .isRead(e.getIsRead())
                .sentAt(e.getSentAt())
                .build();
    }

    default Messages toEntity(CreateMessagesDto dto) {
        if (dto == null) return null;
        return Messages.builder()
                .dialogId(dto.getDialogId())
                .senderId(dto.getSenderId())
                .encryptedText(dto.getEncryptedText())
                .isRead(false)
                .build();
    }

    default void updateEntityFromDto(UpdateMessagesDto dto, Messages entity) {
        if (dto.getEncryptedText() != null) entity.setEncryptedText(dto.getEncryptedText());
        if (dto.getIsRead() != null)        entity.setIsRead(dto.getIsRead());
    }
}