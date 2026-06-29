package com.usc.pokehub.repository;

import com.usc.pokehub.domain.TrainerUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TrainerUserRepository extends JpaRepository<TrainerUser, Long> {

    Optional<TrainerUser> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByEmailAndUsernameNot(String email, String username);
}
