package io.github.maxim.entity;

import io.github.maxim.enums.RoleType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "middle_name")
    private String middleName;

    @Column(name = "login", nullable = false, unique = true)
    private String login;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "avatar_url")
    private String avatarUrl;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Enumerated(EnumType.ORDINAL)
    @Column(name = "role_id", nullable = false)
    private RoleType role;

    @Column(name = "is_blocked", nullable = false)
    private boolean isBlocked;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    // ---------- Associations ----------

    /** Один пользователь — один бизнес-профиль. */
    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY,
            cascade = CascadeType.ALL, orphanRemoval = true)
    private BusinessProfile businessProfile;

    /** Объявления, которые пользователь продаёт. */
    @OneToMany(mappedBy = "seller", fetch = FetchType.LAZY)
    private List<Listing> listings = new ArrayList<>();

    /** Избранные объявления (обратная сторона Favorite). */
    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private List<Favorite> favorites = new ArrayList<>();

    /** Диалоги, где пользователь — покупатель. */
    @OneToMany(mappedBy = "buyer", fetch = FetchType.LAZY)
    private List<Dialog> buyerDialogs = new ArrayList<>();

    /** Сообщения, которые написал пользователь. */
    @OneToMany(mappedBy = "sender", fetch = FetchType.LAZY)
    private List<Message> messages = new ArrayList<>();

    /** Логи модерации, где этот пользователь — объект. */
    @OneToMany(mappedBy = "targetUser", fetch = FetchType.LAZY)
    private List<UserModerationLog> moderationLogsAsTarget = new ArrayList<>();

    /**
     * Кого пользователь заблокировал (ManyToMany через blocking_users).
     * Сторона-владелец.
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @jakarta.persistence.JoinTable(
            name = "blocking_users",
            joinColumns = @JoinColumn(name = "blocked_by_user_id"),
            inverseJoinColumns = @JoinColumn(name = "blocked_user_id"))
    private List<User> blockedUsers = new ArrayList<>();

    /** Кто заблокировал этого пользователя. */
    @ManyToMany(mappedBy = "blockedUsers", fetch = FetchType.LAZY)
    private List<User> blockedByUsers = new ArrayList<>();
}