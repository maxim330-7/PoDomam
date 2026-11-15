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
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.kafka.requestreply.RequestReplyMessageFuture;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class MLPriceService {
    private final ReplyingKafkaTemplate<String, String, String> kafkaTemplate;
    private final Logger logger;
    private final ListingService listingService;

    public MLPriceService(ReplyingKafkaTemplate<String, String, String> kafkaTemplate,
                          Logger logger,
                          ListingService listingService) {
        this.kafkaTemplate = kafkaTemplate;
        this.logger = logger;
        this.listingService = listingService;
    }

    public MLPriceResponseDto getEstimatedPrice(UUID listingId) {
        Listing listing = listingService.getListingEntityWithBuilding(listingId);
        MLPriceRequestDto request = createRequest(listing);

        try {
            Message<String> message = MessageBuilder
                    .withPayload(JsonHelper.toJson(request))
                    .setHeader(KafkaHeaders.TOPIC, MLPriceKafkaContract.REQUEST_TOPIC)
                    .build();

            RequestReplyMessageFuture<String, String> future = kafkaTemplate.sendAndReceive(message);
            Message<?> replyMessage = future.get(10, TimeUnit.SECONDS);
            MLPriceReplyDto reply = JsonHelper.fromJson(
                    String.valueOf(replyMessage.getPayload()), MLPriceReplyDto.class);

            if (reply == null || !listingId.equals(reply.getListingId())) {
                throw unavailable("Ответ модели не соответствует запросу");
            }

            if ("OK".equals(reply.getStatus())) {
                if (reply.getPrice() == null || reply.getPrice().signum() < 0) {
                    throw unavailable("Модель вернула некорректную цену");
                }
                return new MLPriceResponseDto(reply.getPrice());
            }

            if ("UNSUPPORTED".equals(reply.getStatus())
                    || "NOT_ENOUGH_DATA".equals(reply.getStatus())) {
                throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                        "ML_UNPROCESSABLE", "Недостаточно данных для оценки объявления");
            }

            if ("INVALID_REQUEST".equals(reply.getStatus())) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "ML_BAD_REQUEST", "Не удалось подготовить данные для оценки");
            }

            throw unavailable("Сервис оценки не смог обработать объявление");
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            logger.error("ML service communication error for listing {}", listingId, e);
            throw unavailable("Сервис оценки временно недоступен");
        }
    }

    private MLPriceRequestDto createRequest(Listing listing) {
        if (Boolean.TRUE.equals(listing.getIsRent())) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "ML_UNSUPPORTED", "Оценка доступна только для объявлений о продаже");
        }
        if (listing.getPropertyType() != PropertyType.APARTMENT) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "ML_UNSUPPORTED", "Оценка доступна только для квартир");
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
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "ML_NOT_ENOUGH_DATA", "В объявлении или доме недостаточно данных для оценки");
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

        return new MLPriceRequestDto(listing.getListingId(), features);
    }

    private boolean isMoscow(String region) {
        String normalized = region.strip().toLowerCase(Locale.ROOT);
        return normalized.equals("москва") || normalized.equals("moscow");
    }

    private ApiException unavailable(String message) {
        return new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "ML_UNAVAILABLE", message);
    }
}
