package io.github.maxim.dto.mapper;

import io.github.maxim.dto.CreateListingDto;
import io.github.maxim.dto.ListingDto;
import io.github.maxim.dto.UpdateListingDto;
import io.github.maxim.entity.Listing;
import io.github.maxim.enums.ListingStatusType;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ListingMapper {

    default ListingDto toDto(Listing e) {
        if (e == null) return null;
        ListingDto dto = new ListingDto();
        dto.setListingId(e.getListingId());
        dto.setSellerId(e.getSeller() != null ?
                e.getSeller().getUserId() : null);
        dto.setBuildingId(e.getBuilding() != null ?
                e.getBuilding().getBuildingId() : null);
        dto.setTitle(e.getTitle());
        dto.setDescription(e.getDescription());
        dto.setPrice(e.getPrice());
        dto.setIsPrimaryMarket(e.getIsPrimaryMarket());
        dto.setIsRent(e.getIsRent());
        dto.setTotalArea(e.getTotalArea());
        dto.setLivingArea(e.getLivingArea());
        dto.setKitchenArea(e.getKitchenArea());
        dto.setAddressDetails(e.getAddressDetails());
        dto.setRenovation(e.getRenovation());
        dto.setPropertyType(e.getPropertyType());
        dto.setFloor(e.getFloor());
        dto.setNumberOfRooms(e.getNumberOfRooms());
        dto.setStatus(e.getStatus());
        dto.setCreatedAt(e.getCreatedAt());
        dto.setDeletedAt(e.getDeletedAt());
        dto.setDeletedBy(e.getDeletedBy() != null ?
                e.getDeletedBy().getUserId() : null);
        return dto;
    }

    default Listing toEntity(CreateListingDto dto) {
        if (dto == null) return null;
        Listing listing = new Listing();
        listing.setTitle(dto.getTitle());
        listing.setDescription(dto.getDescription());
        listing.setPrice(dto.getPrice());
        listing.setIsPrimaryMarket(dto.getIsPrimaryMarket() != null ? dto.getIsPrimaryMarket() : false);
        listing.setIsRent(dto.getIsRent() != null ? dto.getIsRent() : false);
        listing.setTotalArea(dto.getTotalArea());
        listing.setLivingArea(dto.getLivingArea());
        listing.setKitchenArea(dto.getKitchenArea());
        listing.setAddressDetails(dto.getAddressDetails());
        listing.setRenovation(dto.getRenovation());
        listing.setPropertyType(dto.getPropertyType());
        listing.setFloor(dto.getFloor());
        listing.setNumberOfRooms(dto.getNumberOfRooms());
        listing.setStatus(ListingStatusType.DRAFT);
        return listing;
    }

    default void updateEntityFromDto(UpdateListingDto dto, Listing entity) {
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