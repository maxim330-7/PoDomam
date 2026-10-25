package io.github.maxim.dto.mapper;

import io.github.maxim.dto.CreateMessageDto;
import io.github.maxim.dto.MessageDto;
import io.github.maxim.dto.UpdateMessageDto;
import io.github.maxim.entity.Message;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MessageMapper {

    default MessageDto toDto(Message e) {
        if (e == null) return null;
        MessageDto dto = new MessageDto();
        dto.setMessageId(e.getMessageId());
        dto.setDialogId(e.getDialog() != null ?
                e.getDialog().getDialogId() : null);
        dto.setSenderId(e.getSender() != null ?
                e.getSender().getUserId() : null);
        dto.setSender(PublicUserMapper.toDto(e.getSender()));
        dto.setEncryptedText(e.getEncryptedText());
        dto.setIsRead(e.getIsRead());
        dto.setSentAt(e.getSentAt());
        return dto;
    }

    default Message toEntity(CreateMessageDto dto) {
        if (dto == null) return null;
        Message message = new Message();
        message.setEncryptedText(dto.getEncryptedText());
        message.setIsRead(false);
        return message;
    }

    default void updateEntityFromDto(UpdateMessageDto dto, Message entity) {
        if (dto.getEncryptedText() != null) entity.setEncryptedText(dto.getEncryptedText());
        if (dto.getIsRead() != null)        entity.setIsRead(dto.getIsRead());
    }
}
