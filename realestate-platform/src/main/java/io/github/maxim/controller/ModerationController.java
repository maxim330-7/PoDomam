package io.github.maxim.controller;

import io.github.maxim.dto.DialogDto;
import io.github.maxim.dto.ListingDto;
import io.github.maxim.dto.PageResponse;
import io.github.maxim.service.DialogService;
import io.github.maxim.service.ListingService;
import io.github.maxim.util.Pagination;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/moderation")
@PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR') and @authorization.isAccountWritable(authentication.name)")
public class ModerationController {
    private final DialogService dialogService;
    private final ListingService listingService;

    public ModerationController(DialogService dialogService, ListingService listingService) {
        this.dialogService = dialogService;
        this.listingService = listingService;
    }

    @GetMapping("/dialogs")
    public PageResponse<DialogDto> getSupportDialogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        return dialogService.getAllSupportDialogs(
                authentication.getName(),
                Pagination.validatePage(page),
                Pagination.validateSize(size));
    }

    @GetMapping("/listings")
    public PageResponse<ListingDto> getModerationQueue(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return listingService.getModerationQueue(
                Pagination.validatePage(page),
                Pagination.validateSize(size));
    }

    @PatchMapping("/dialogs/{id}")
    public DialogDto claim(@PathVariable UUID id, Authentication auth) {
        return dialogService.claim(id, auth.getName());
    }

    @DeleteMapping("/dialogs/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void release(@PathVariable UUID id, Authentication auth) {
        dialogService.release(id, auth.getName());
    }
}
