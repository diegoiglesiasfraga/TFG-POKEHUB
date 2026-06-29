package com.usc.pokehub.service.impl;

import com.usc.pokehub.domain.TrainerUser;
import com.usc.pokehub.domain.UserRole;
import com.usc.pokehub.repository.TrainerUserRepository;
import com.usc.pokehub.service.TrainerUserService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Locale;

@Service
public class DatabaseTrainerUserService implements TrainerUserService {

    private final TrainerUserRepository trainerUserRepository;
    private final PasswordEncoder passwordEncoder;

    public DatabaseTrainerUserService(TrainerUserRepository trainerUserRepository,
                                      PasswordEncoder passwordEncoder) {
        this.trainerUserRepository = trainerUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public TrainerUser registerUser(String username, String email, String rawPassword, String gender,
                                    LocalDate birthDate, String favoriteTypeCode) {
        TrainerUser trainerUser = new TrainerUser(
                username.trim(),
                normalizeEmail(email),
                passwordEncoder.encode(rawPassword),
                UserRole.USER,
                normalizeNullableValue(gender),
                birthDate,
                normalizeNullableTypeCode(favoriteTypeCode),
                0,
                TrainerUser.DEFAULT_PROFILE_IMAGE_PATH
        );

        return trainerUserRepository.save(trainerUser);
    }

    @Override
    @Transactional(readOnly = true)
    public TrainerUser findRequiredByUsername(String username) {
        return trainerUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("No existe el usuario " + username));
    }

    @Override
    @Transactional
    public TrainerUser updateProfile(String username, String email, String gender,
                                     LocalDate birthDate, String favoriteTypeCode) {
        TrainerUser trainerUser = findRequiredByUsername(username);
        trainerUser.updateProfile(
                normalizeEmail(email),
                normalizeNullableValue(gender),
                birthDate,
                normalizeNullableTypeCode(favoriteTypeCode)
        );

        return trainerUser;
    }

    @Override
    @Transactional
    public TrainerUser registerDailyVictory(String username, LocalDate victoryDate) {
        TrainerUser trainerUser = findRequiredByUsername(username);
        trainerUser.registerDailyVictory(victoryDate);
        return trainerUser;
    }

    @Override
    @Transactional
    public void changePassword(String username, String currentPassword, String newPassword) {
        TrainerUser trainerUser = findRequiredByUsername(username);

        if (!passwordEncoder.matches(currentPassword, trainerUser.getPasswordHash())) {
            throw new IllegalArgumentException("La contraseña actual no es correcta.");
        }

        trainerUser.changePasswordHash(passwordEncoder.encode(newPassword));
    }

    @Override
    @Transactional
    public void changeProfileImage(String username, String profileImagePath) {
        TrainerUser trainerUser = findRequiredByUsername(username);
        trainerUser.changeProfileImagePath(profileImagePath);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return trainerUserRepository.existsByUsername(username.trim());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return trainerUserRepository.existsByEmail(normalizeEmail(email));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmailForAnotherUser(String email, String username) {
        return trainerUserRepository.existsByEmailAndUsernameNot(normalizeEmail(email), username);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        TrainerUser trainerUser = findRequiredByUsername(username);

        return User.withUsername(trainerUser.getUsername())
                .password(trainerUser.getPasswordHash())
                .authorities(trainerUser.getRole().asAuthority())
                .build();
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeNullableValue(String value) {
        if (value == null) {
            return null;
        }

        String trimmedValue = value.trim();
        return trimmedValue.isEmpty() ? null : trimmedValue;
    }

    private String normalizeNullableTypeCode(String value) {
        String trimmedValue = normalizeNullableValue(value);
        return trimmedValue == null ? null : trimmedValue.toUpperCase(Locale.ROOT);
    }
}
