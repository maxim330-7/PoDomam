package io.github.maxim.service;

import io.github.maxim.dto.MLPriceFeaturesDto;
import io.github.maxim.dto.MLPriceReplyDto;
import io.github.maxim.dto.MLPriceRequestDto;
import io.github.maxim.dto.MLPriceResponseDto;
import io.github.maxim.entity.Building;
import io.github.maxim.entity.Listing;
import io.github.maxim.enums.PropertyType;
import io.github.maxim.enums.RenovationType;
import io.github.maxim.exception.ApiException;
import io.github.maxim.kafka.MLPriceKafkaContract;
import io.github.maxim.util.JsonHelper;
import org.slf4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
public class MLPriceService {
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(60);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final PriceEstimationStore store;
    private final Logger logger;
    private final ListingService listingService;

    public MLPriceService(KafkaTemplate<String, String> kafkaTemplate,
                          PriceEstimationStore store,
                          Logger logger,
                          ListingService listingService) {
        this.kafkaTemplate = kafkaTemplate;
        this.store = store;
        this.logger = logger;
        this.listingService = listingService;
    }

    public MLPriceResponseDto requestEstimation(UUID listingId) {
        Listing listing = listingService.getListingEntityWithBuilding(listingId);
        MLPriceRequestDto request = createRequest(UUID.randomUUID(), listing);

        PriceEstimationStore.Entry current = store.get(listingId).orElse(null);
        if (current != null && current.status() == PriceEstimationStore.Status.PENDING
                && current.updatedAt().plus(REQUEST_TIMEOUT).isAfter(Instant.now())) {
            return response(current);
        }

        store.putPending(listingId, request.getRequestId());
        try {
            kafkaTemplate.send(MLPriceKafkaContract.REQUEST_TOPIC, listingId.toString(), JsonHelper.toJson(request))
                    .whenComplete((result, error) -> {
                        if (error != null) {
                            logger.error("Failed to send ML request for listing {}", listingId, error);
                            store.complete(listingId, request.getRequestId(), PriceEstimationStore.Status.FAILED,
                                    null, "ML_UNAVAILABLE");
                        }
                    });
        } catch (Exception error) {
            logger.error("Failed to send ML request for listing {}", listingId, error);
            store.complete(listingId, request.getRequestId(), PriceEstimationStore.Status.FAILED,
                    null, "ML_UNAVAILABLE");
            throw unavailable("Сервис оценки временно недоступен");
        }

        return new MLPriceResponseDto("PENDING", null, null);
    }

    public MLPriceResponseDto getEstimation(UUID listingId) {
        PriceEstimationStore.Entry entry = store.get(listingId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ML_NOT_REQUESTED",
                        "Оценка еще не запрашивалась"));

        if (entry.status() == PriceEstimationStore.Status.PENDING
                && entry.updatedAt().plus(REQUEST_TIMEOUT).isBefore(Instant.now())) {
            return new MLPriceResponseDto("FAILED", null, "ML_TIMEOUT");
        }
        return response(entry);
    }

    @KafkaListener(topics = MLPriceKafkaContract.REPLY_TOPIC, groupId = "realestate-ml-reply-group")
    public void onReply(String payload) {
        try {
            applyReply(JsonHelper.fromJson(payload, MLPriceReplyDto.class));
        } catch (Exception error) {
            logger.error("Failed to parse ML reply", error);
        }
    }

    public void applyReply(MLPriceReplyDto reply) {
        if (reply == null || reply.getListingId() == null || reply.getRequestId() == null) {
            logger.warn("Invalid ML reply: {}", reply);
            return;
        }

        PriceEstimationStore.Status status;
        String errorCode = null;
        if ("OK".equals(reply.getStatus()) && reply.getPrice() != null && reply.getPrice().signum() >= 0) {
            status = PriceEstimationStore.Status.READY;
        } else {
            status = PriceEstimationStore.Status.FAILED;
            if ("UNSUPPORTED".equals(reply.getStatus()) || "NOT_ENOUGH_DATA".equals(reply.getStatus())) {
                errorCode = "ML_UNPROCESSABLE";
            } else if ("INVALID_REQUEST".equals(reply.getStatus())) {
                errorCode = "ML_BAD_REQUEST";
            } else {
                errorCode = "ML_UNAVAILABLE";
            }
        }

        store.complete(reply.getListingId(), reply.getRequestId(), status,
                status == PriceEstimationStore.Status.READY ? reply.getPrice() : null, errorCode);
        logger.info("ML reply applied for listing {}: status={}", reply.getListingId(), status);
    }

    private MLPriceResponseDto response(PriceEstimationStore.Entry entry) {
        return new MLPriceResponseDto(entry.status().name(), entry.price(), entry.errorCode());
    }

    private MLPriceRequestDto createRequest(UUID requestId, Listing listing) {
        if (Boolean.TRUE.equals(listing.getIsRent())) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "ML_UNSUPPORTED",
                    "Оценка доступна только для объявлений о продаже");
        }
        if (listing.getPropertyType() != PropertyType.APARTMENT) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "ML_UNSUPPORTED",
                    "Оценка доступна только для квартир");
        }

        Building building = listing.getBuilding();
        if (building == null
                || listing.getIsRent() == null
                || listing.getNumberOfRooms() == null || listing.getNumberOfRooms() < 0
                || listing.getLivingArea() == null || listing.getLivingArea().signum() <= 0
                || listing.getKitchenArea() == null || listing.getKitchenArea().signum() <= 0
                || listing.getFloor() == null || listing.getFloor() < 0
                || building.getFloorsTotal() == null || building.getFloorsTotal() <= 0
                || listing.getFloor() > building.getFloorsTotal()
                || listing.getIsPrimaryMarket() == null
                || building.getRegion() == null || building.getRegion().isBlank()
                || listing.getRenovation() == null) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "ML_NOT_ENOUGH_DATA",
                    "В объявлении или доме недостаточно данных для оценки");
        }

        MLPriceFeaturesDto features = new MLPriceFeaturesDto();
        features.setIsRent(listing.getIsRent());
        features.setPropertyType(listing.getPropertyType().name());
        features.setRooms(listing.getNumberOfRooms());
        features.setLivingArea(listing.getLivingArea());
        features.setKitchenArea(listing.getKitchenArea());
        features.setFloor(listing.getFloor());
        features.setTotalFloors(building.getFloorsTotal());
        features.setApartmentType(Boolean.TRUE.equals(listing.getIsPrimaryMarket()) ? 1 : 0);
        features.setRegion(isMoscow(building.getRegion()) ? 1 : 0);
        features.setRenovationCosmetic(listing.getRenovation() == RenovationType.COSMETIC ? 1 : 0);
        features.setRenovationEuropean(listing.getRenovation() == RenovationType.EURO ? 1 : 0);
        features.setRenovationDesigner(listing.getRenovation() == RenovationType.DESIGNER ? 1 : 0);
        features.setRenovationNone(listing.getRenovation() == RenovationType.NONE ? 1 : 0);

        return new MLPriceRequestDto(requestId, listing.getListingId(), features);
    }

    private boolean isMoscow(String region) {
        String normalized = region.strip().toLowerCase(Locale.ROOT);
        return normalized.equals("москва") || normalized.equals("moscow");
    }

    private ApiException unavailable(String message) {
        return new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "ML_UNAVAILABLE", message);
    }
}
