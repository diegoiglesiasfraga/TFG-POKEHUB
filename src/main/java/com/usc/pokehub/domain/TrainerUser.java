package com.usc.pokehub.domain;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

@Entity
@Table(name = "app_user")
public class TrainerUser {

    public static final String DEFAULT_PROFILE_IMAGE_PATH = "/img/General/imagen-perfil.png";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private UserRole role;

    @Column(length = 30)
    private String gender;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "favorite_type_code", length = 30)
    private String favoriteTypeCode;

    @Column(name = "victory_streak", nullable = false)
    private int victoryStreak;

    @Column(name = "last_daily_victory_date")
    private LocalDate lastDailyVictoryDate;

    @Column(name = "profile_image_path", nullable = false, length = 255)
    private String profileImagePath;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected TrainerUser() {
    }

    public TrainerUser(String username, String email, String passwordHash, UserRole role,
                       String gender, LocalDate birthDate, String favoriteTypeCode,
                       int victoryStreak, String profileImagePath) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.gender = gender;
        this.birthDate = birthDate;
        this.favoriteTypeCode = favoriteTypeCode;
        this.victoryStreak = victoryStreak;
        this.profileImagePath = profileImagePath;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public UserRole getRole() {
        return role;
    }

    public String getGender() {
        return gender;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public String getFavoriteTypeCode() {
        return favoriteTypeCode;
    }

    public int getVictoryStreak() {
        return victoryStreak;
    }

    public LocalDate getLastDailyVictoryDate() {
        return lastDailyVictoryDate;
    }

    public String getProfileImagePath() {
        return profileImagePath;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Transient
    public Integer getAge() {
        if (birthDate == null || birthDate.isAfter(LocalDate.now())) {
            return null;
        }

        return Period.between(birthDate, LocalDate.now()).getYears();
    }

    public void updateProfile(String email, String gender, LocalDate birthDate,
                              String favoriteTypeCode) {
        this.email = email;
        this.gender = gender;
        this.birthDate = birthDate;
        this.favoriteTypeCode = favoriteTypeCode;
    }

    public void changePasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void changeProfileImagePath(String profileImagePath) {
        this.profileImagePath = profileImagePath;
    }

    public boolean hasWonDailyChallenge(LocalDate challengeDate) {
        return challengeDate != null && challengeDate.equals(lastDailyVictoryDate);
    }

    public boolean registerDailyVictory(LocalDate victoryDate) {
        if (victoryDate == null || victoryDate.equals(lastDailyVictoryDate)) {
            return false;
        }

        if (lastDailyVictoryDate != null && lastDailyVictoryDate.plusDays(1).equals(victoryDate)) {
            victoryStreak++;
        } else {
            victoryStreak = 1;
        }

        lastDailyVictoryDate = victoryDate;
        return true;
    }

    @PrePersist
    void assignCreatedAtIfMissing() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
