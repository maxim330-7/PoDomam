package io.github.maxim.service;

import io.github.maxim.repository.DialogRepository;
import io.github.maxim.repository.MessageRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.dto.MessageDto;
import io.github.maxim.dto.mapper.MessageMapper;
import io.github.maxim.entity.Message;
import java.util.Optional;
import io.github.maxim.service.serviceimpl.MessageServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessageServiceImplTest {
    @Mock MessageRepository repository;
    @Mock MessageMapper mapper;
    @Mock DialogRepository dialogRepository;
    @Mock UserRepository userRepository;
    @Mock Logger logger;
    @InjectMocks MessageServiceImpl service;

    @Test void getAllMessages_shouldUseMessageRepositoryAndMapResults() {
        Message entity = new Message();
        MessageDto dto = new MessageDto();
        when(repository.findAll()).thenReturn(List.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);
        assertEquals(List.of(dto), service.getAllMessages());
        verify(repository).findAll();
        verify(mapper).toDto(entity);
    }

    @Test void deleteMessage_shouldDeleteById() {
        when(repository.findById(13L)).thenReturn(Optional.of(new Message()));
        service.deleteMessage(13L);
        verify(repository).findById(13L);
        verify(repository).deleteById(13L);
    }
}
