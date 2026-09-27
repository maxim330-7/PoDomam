package io.github.maxim.dto.mapping;

import io.github.maxim.dto.CreateListingsDto;
import io.github.maxim.dto.ListingsDto;
import io.github.maxim.dto.UpdateListingsDto;
import io.github.maxim.entity.Listings;
import io.github.maxim.enums.ListingStatusType;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ListingsMapping {

    default ListingsDto toDto(Listings e) {
        if (e == null) return null;
        return ListingsDto.builder()
                .listingId(e.getListingId())
                .sellerId(e.getSellerId())
                .buildingId(e.getBuildingId())
                .title(e.getTitle())
                .description(e.getDescription())
                .price(e.getPrice())
                .isPrimaryMarket(e.getIsPrimaryMarket())
                .isRent(e.getIsRent())
                .totalArea(e.getTotalArea())
                .livingArea(e.getLivingArea())
                .kitchenArea(e.getKitchenArea())
                .addressDetails(e.getAddressDetails())
                .renovation(e.getRenovation())
                .propertyType(e.getPropertyType())
                .floor(e.getFloor())
                .numberOfRooms(e.getNumberOfRooms())
                .status(e.getStatus())
                .createdAt(e.getCreatedAt())
                .deletedAt(e.getDeletedAt())
                .deletedBy(e.getDeletedBy())
                .build();
    }

    default Listings toEntity(CreateListingsDto dto) {
        if (dto == null) return null;
        return Listings.builder()
                .sellerId(dto.getSellerId())
                .buildingId(dto.getBuildingId())
                .title(dto.getTitle())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .isPrimaryMarket(dto.getIsPrimaryMarket() != null ? dto.getIsPrimaryMarket() : false)
                .isRent(dto.getIsRent() != null ? dto.getIsRent() : false)
                .totalArea(dto.getTotalArea())
                .livingArea(dto.getLivingArea())
                .kitchenArea(dto.getKitchenArea())
                .addressDetails(dto.getAddressDetails())
                .renovation(dto.getRenovation())
                .propertyType(dto.getPropertyType())
                .floor(dto.getFloor())
                .numberOfRooms(dto.getNumberOfRooms())
                .status(ListingStatusType.DRAFT)
                .build();
    }

    default void updateEntityFromDto(UpdateListingsDto dto, Listings entity) {
        if (dto.getTitle() != null)          entity.setTitle(dto.getTitle());
        if (dto.getDescription() != null)    entity.setDescription(dto.getDescription());
        if (dto.getPrice() != null)          entity.setPrice(dto.getPrice());
        if (dto.getIsPrimaryMarket() != null) entity.setIsPrimaryMarket(dto.getIsPrimaryMarket());
        if (dto.getIsRent() != null)         entity.setIsRent(dto.getIsRent());
        if (dto.getTotalArea() != null)      entity.setTotalArea(dto.getTotalArea());
        if (dto.getLivingArea() != null)     entity.setLivingArea(dto.getLivingArea());
        if (dto.getKitchenArea() != null)    entity.setKitchenArea(dto.getKitchenArea());
        if (dto.getAddressDetails() != null) entity.setAddressDetails(dto.getAddressDetails());
        if (dto.getRenovation() != null)     entity.setRenovation(dto.getRenovation());
        if (dto.getPropertyType() != null)   entity.setPropertyType(dto.getPropertyType());
        if (dto.getFloor() != null)          entity.setFloor(dto.getFloor());
        if (dto.getNumberOfRooms() != null)  entity.setNumberOfRooms(dto.getNumberOfRooms());
    }
}