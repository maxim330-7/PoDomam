package io.github.maxim.entity;

import java.util.UUID;

import io.github.maxim.enums.ElevatorType;
import io.github.maxim.enums.ParkingType;
import io.github.maxim.enums.WallMaterialType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.SoftDelete;
import org.hibernate.annotations.SoftDeleteType;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "buildings")
public class Building {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "building_id")
    private UUID buildingId;

    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "wall_material", nullable = false)
    private WallMaterialType wallMaterial;

    @Column(name = "floors_total", nullable = false)
    private Integer floorsTotal;

    @Column(name = "year_built")
    private Integer yearBuilt;

    @Column(name = "country", nullable = false)
    private String country;

    @Column(name = "region", nullable = false)
    private String region;

    @Column(name = "locality", nullable = false)
    private String locality;

    @Column(name = "street", nullable = false)
    private String street;

    @Column(name = "house_number", nullable = false)
    private String houseNumber;

    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "elevator", nullable = false)
    private ElevatorType elevator;

    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "parking", nullable = false)
    private ParkingType parking;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    //Associations
    @OneToMany(mappedBy = "building", fetch = FetchType.LAZY)
    private List<Listing> listings = new ArrayList<>();
}