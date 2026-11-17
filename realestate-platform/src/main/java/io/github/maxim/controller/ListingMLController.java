package io.github.maxim.controller;

import io.github.maxim.dto.MLPriceResponseDto;
import io.github.maxim.service.MLPriceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/ml")
public class ListingMLController {

    private final MLPriceService mlPriceService;

    public ListingMLController(MLPriceService mlPriceService) {
        this.mlPriceService = mlPriceService;
    }

    @PostMapping("/listings/{id}")
    @PreAuthorize("@authorization.canReadListing(#p0, authentication.name)")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public MLPriceResponseDto requestEstimation(@PathVariable UUID id) {
        return mlPriceService.requestEstimation(id);
    }

    @GetMapping("/listings/{id}")
    @PreAuthorize("@authorization.canReadListing(#p0, authentication.name)")
    public ResponseEntity<MLPriceResponseDto> getEstimation(@PathVariable UUID id) {
        return ResponseEntity.ok(mlPriceService.getEstimation(id));
    }
}
