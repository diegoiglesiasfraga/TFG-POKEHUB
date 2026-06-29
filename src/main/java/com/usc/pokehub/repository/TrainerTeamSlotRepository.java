package com.usc.pokehub.repository;

import com.usc.pokehub.domain.TrainerTeamSlot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TrainerTeamSlotRepository extends JpaRepository<TrainerTeamSlot, Long> {

    List<TrainerTeamSlot> findByUserUsernameOrderBySlotNumberAsc(String username);

    Optional<TrainerTeamSlot> findByUserUsernameAndSlotNumber(String username, int slotNumber);

    void deleteByUserUsernameAndSlotNumber(String username, int slotNumber);
}
