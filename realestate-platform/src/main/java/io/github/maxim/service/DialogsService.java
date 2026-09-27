package io.github.maxim.service;

import io.github.maxim.dto.CreateDialogsDto;
import io.github.maxim.dto.DialogsDto;
import io.github.maxim.dto.UpdateDialogsDto;

import java.util.List;
import java.util.Optional;

public interface DialogsService {
    DialogsDto create(CreateDialogsDto dto);
    Optional<DialogsDto> getDialog(Long id);
    List<DialogsDto> getAllDialogs();
    DialogsDto update(Long id, UpdateDialogsDto dto);
    void deleteDialog(Long id);
}