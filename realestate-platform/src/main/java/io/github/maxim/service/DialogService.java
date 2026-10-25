package io.github.maxim.service;

import io.github.maxim.dto.CreateDialogDto;
import io.github.maxim.dto.DialogDto;
import io.github.maxim.dto.UpdateDialogDto;
import java.util.List;

public interface DialogService {
    DialogDto create(CreateDialogDto dto);
    DialogDto getDialog(Long id);
    List<DialogDto> getDialogsForUser(Long id);
    DialogDto update(Long id, UpdateDialogDto dto);
    void deleteDialog(Long id);
    List<DialogDto> getAllSupportDialogs();
}
