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

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "business_profiles")
public class BusinessProfile {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "company_name", nullable = false)
    private String companyName;

    @Column(name = "avatar_company_url")
    private String avatarCompanyUrl;

    @Column(name = "inn", nullable = false)
    private String inn;

    @Column(name = "is_verified", nullable = false)
    private Boolean isVerified;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    // ---------- Associations ----------

    /** Владелец профиля (OneToOne). */
    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    /** Кто верифицировал профиль (админ). */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verified_by_user_id")
    private User verifiedBy;
}