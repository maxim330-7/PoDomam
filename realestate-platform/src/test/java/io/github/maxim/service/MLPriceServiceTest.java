package io.github.maxim.service;

import io.github.maxim.dto.MLPriceReplyDto;
import io.github.maxim.dto.MLPriceResponseDto;
import io.github.maxim.entity.Building;
import io.github.maxim.entity.Listing;
import io.github.maxim.enums.PropertyType;
import io.github.maxim.enums.RenovationType;
import io.github.maxim.kafka.MLPriceKafkaContract;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
//Класс тестов: проверяет асинхронной оценки цены.
class MLPriceServiceTest {
    private static final UUID LISTING_ID = UUID.fromString("00000000-0000-0000-0000-000000000051");
    private static final UUID REQUEST_ID = UUID.fromString("00000000-0000-0000-0000-000000000052");

    @Mock private KafkaTemplate<String, String> kafkaTemplate;
    @Mock private PriceEstimationStore store;
    @Mock private Logger logger;
    @Mock private ListingService listingService;
    @InjectMocks private MLPriceService service;

    //Проверяет успешный сценарий: выполнение сценария выполняется ожидаемо.
    @Test
    void requestEstimation_shouldReturnPendingAndPublishRequest_whenListingIsValid() {
        // Arrange
        Listing listing = validListing();
        CompletableFuture<SendResult<String, String>> sendFuture = CompletableFuture.completedFuture(null);
        when(listingService.getListingEntityWithBuilding(LISTING_ID)).thenReturn(listing);
        when(store.get(LISTING_ID)).thenReturn(Optional.empty());
        when(kafkaTemplate.send(eq(MLPriceKafkaContract.REQUEST_TOPIC), eq(LISTING_ID.toString()), anyString()))
                .thenReturn(sendFuture);

        // Act
        MLPriceResponseDto result = service.requestEstimation(LISTING_ID);

        // Assert
        assertEquals("PENDING", result.getStatus());
        verify(store).putPending(eq(LISTING_ID), org.mockito.ArgumentMatchers.any(UUID.class));
    }

    //Проверяет успешный сценарий: выполнение сценария выполняется ожидаемо.
    @Test
    void requestEstimation_shouldReusePendingRequest_whenRequestIsStillFresh() {
        // Arrange
        Listing listing = validListing();
        PriceEstimationStore.Entry pending = new PriceEstimationStore.Entry(
                REQUEST_ID, PriceEstimationStore.Status.PENDING, null, null, Instant.now());
        when(listingService.getListingEntityWithBuilding(LISTING_ID)).thenReturn(listing);
        when(store.get(LISTING_ID)).thenReturn(Optional.of(pending));

        // Act
        MLPriceResponseDto result = service.requestEstimation(LISTING_ID);

        // Assert
        assertEquals("PENDING", result.getStatus());
        verify(kafkaTemplate, never()).send(eq(MLPriceKafkaContract.REQUEST_TOPIC),
                eq(LISTING_ID.toString()), anyString());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getEstimation_shouldReturnReadyPrice_whenReplyWasReceived() {
        // Arrange
        PriceEstimationStore.Entry ready = new PriceEstimationStore.Entry(
                REQUEST_ID, PriceEstimationStore.Status.READY, new BigDecimal("12661629.00"), null, Instant.now());
        when(store.get(LISTING_ID)).thenReturn(Optional.of(ready));

        // Act
        MLPriceResponseDto result = service.getEstimation(LISTING_ID);

        // Assert
        assertEquals(new BigDecimal("12661629.00"), result.getPrice());
    }

    //Проверяет успешный сценарий: выполнение сценария выполняется ожидаемо.
    @Test
    void applyReply_shouldCompleteMatchingRequest_whenReplyContainsPrice() {
        // Arrange
        MLPriceReplyDto reply = new MLPriceReplyDto();
        reply.setRequestId(REQUEST_ID);
        reply.setListingId(LISTING_ID);
        reply.setStatus("OK");
        reply.setPrice(new BigDecimal("12661629.00"));

        // Act
        service.applyReply(reply);

        // Assert
        verify(store).complete(LISTING_ID, REQUEST_ID, PriceEstimationStore.Status.READY,
                new BigDecimal("12661629.00"), null);
    }

    private Listing validListing() {
        Building building = new Building();
        building.setFloorsTotal(12);
        building.setRegion("Москва");

        Listing listing = new Listing();
        listing.setListingId(LISTING_ID);
        listing.setBuilding(building);
        listing.setPropertyType(PropertyType.APARTMENT);
        listing.setIsRent(false);
        listing.setIsPrimaryMarket(false);
        listing.setNumberOfRooms(2);
        listing.setLivingArea(new BigDecimal("42.5"));
        listing.setKitchenArea(new BigDecimal("10.0"));
        listing.setFloor(5);
        listing.setRenovation(RenovationType.COSMETIC);
        return listing;
    }
}
