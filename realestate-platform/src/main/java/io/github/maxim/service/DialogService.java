package io.github.maxim.service;

import java.util.UUID;

import io.github.maxim.dto.CreateDialogDto;
import io.github.maxim.dto.DialogDto;
import io.github.maxim.dto.UpdateDialogDto;
import io.github.maxim.dto.PageResponse;

public interface DialogService {
    DialogDto create(CreateDialogDto dto, String actorEmail);
    DialogDto getDialog(UUID id, String actorEmail);
    PageResponse<DialogDto> getDialogsForUser(UUID id, String actorEmail, int page, int size);
    DialogDto update(UUID id, String actorEmail);
    void deleteDialog(UUID id, String actorEmail);
    PageResponse<DialogDto> getAllSupportDialogs(String actorEmail, int page, int size);
    DialogDto claim(UUID id, String actorEmail);
    void release(UUID id, String actorEmail);
}
