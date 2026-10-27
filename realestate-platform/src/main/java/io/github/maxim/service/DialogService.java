package io.github.maxim.service;

import io.github.maxim.dto.CreateDialogDto;
import io.github.maxim.dto.DialogDto;
import io.github.maxim.dto.UpdateDialogDto;
import java.util.List;

public interface DialogService {
    DialogDto create(CreateDialogDto dto, String actorEmail);
    DialogDto getDialog(Long id, String actorEmail);
    List<DialogDto> getDialogsForUser(Long id, String actorEmail);
    DialogDto update(Long id, String actorEmail);
    void deleteDialog(Long id, String actorEmail);
    List<DialogDto> getAllSupportDialogs(String actorEmail);
}
