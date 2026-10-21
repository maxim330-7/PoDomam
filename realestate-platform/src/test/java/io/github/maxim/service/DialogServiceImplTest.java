package io.github.maxim.service;

import io.github.maxim.repository.DialogRepository;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.dto.DialogDto;
import io.github.maxim.dto.mapper.DialogMapper;
import io.github.maxim.entity.Dialog;
import io.github.maxim.service.serviceimpl.DialogServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DialogServiceImplTest {
    @Mock DialogRepository repository;
    @Mock DialogMapper mapper;
    @Mock UserRepository userRepository;
    @Mock ListingRepository listingRepository;
    @InjectMocks DialogServiceImpl service;

    @Test void getAllDialogs_shouldUseDialogRepositoryAndMapResults() {
        Dialog entity = new Dialog();
        DialogDto dto = new DialogDto();
        when(repository.findAll()).thenReturn(List.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);
        assertEquals(List.of(dto), service.getAllDialogs());
        verify(repository).findAll();
        verify(mapper).toDto(entity);
    }

    @Test void deleteDialog_shouldDeleteById() {
        service.deleteDialog(9L);
        verify(repository).deleteById(9L);
    }
}
