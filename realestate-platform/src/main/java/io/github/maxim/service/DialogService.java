package io.github.maxim.service;

import io.github.maxim.dto.CreateDialogDto;
import io.github.maxim.dto.DialogDto;
import io.github.maxim.dto.UpdateDialogDto;

import java.util.List;
import java.util.Optional;

public interface DialogService {
    DialogDto create(CreateDialogDto dto);
    DialogDto getDialog(Long id);
    List<DialogDto> getAllDialogs();
    DialogDto update(Long id, UpdateDialogDto dto);
    void deleteDialog(Long id);
}