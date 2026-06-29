package com.usc.pokehub.service;

import com.usc.pokehub.domain.TrainerUser;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.time.LocalDate;

public interface TrainerUserService extends UserDetailsService {

    TrainerUser registerUser(String username, String email, String rawPassword, String gender,
                             LocalDate birthDate, String favoriteTypeCode);

    TrainerUser findRequiredByUsername(String username);

    TrainerUser updateProfile(String username, String email, String gender,
                              LocalDate birthDate, String favoriteTypeCode);

    TrainerUser registerDailyVictory(String username, LocalDate victoryDate);

    void changePassword(String username, String currentPassword, String newPassword);

    void changeProfileImage(String username, String profileImagePath);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByEmailForAnotherUser(String email, String username);
}
