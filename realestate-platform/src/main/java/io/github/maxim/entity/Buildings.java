package io.github.maxim.entity;

import io.github.maxim.enums.ElevatorType;
import io.github.maxim.enums.ParkingType;
import io.github.maxim.enums.WallMaterialType;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class Buildings {

    private Long buildingId;

    @NonNull
    private WallMaterialType wallMaterial;

    @NonNull
    private Integer floorsTotal;

    private Integer yearBuilt;

    @NonNull
    private String country;

    @NonNull
    private String region;

    @NonNull
    private String locality;

    @NonNull
    private String street;

    @NonNull
    private String houseNumber;

    @Builder.Default
    private ElevatorType elevator = ElevatorType.NONE;

    @Builder.Default
    private ParkingType parking = ParkingType.NONE;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}