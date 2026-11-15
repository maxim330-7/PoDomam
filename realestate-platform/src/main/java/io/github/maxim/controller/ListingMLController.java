package io.github.maxim.controller;

import io.github.maxim.dto.MLPriceResponseDto;
import io.github.maxim.service.MLPriceService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/ml")
public class ListingMLController {

    private final MLPriceService mlPriceService;

    public ListingMLController(MLPriceService mlPriceService) {
        this.mlPriceService = mlPriceService;
    }

    @GetMapping("/listings/{id}")
    @PreAuthorize("@authorization.canReadListing(#p0, authentication.name)")
    public ResponseEntity<MLPriceResponseDto> getEstimatedPrice(@PathVariable UUID id) {
        return ResponseEntity.ok(mlPriceService.getEstimatedPrice(id));
    }
}