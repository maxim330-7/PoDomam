package io.github.maxim.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "listing_stats")
public class ListingStats {

    @Id
    @Column(name = "listing_id")
    private UUID listingId;

    @Column(name = "impressions", nullable = false)
    private Long impressions;

    @Column(name = "views", nullable = false)
    private Long views;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // ---------- Associations ----------

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "listing_id")
    private Listing listing;
}