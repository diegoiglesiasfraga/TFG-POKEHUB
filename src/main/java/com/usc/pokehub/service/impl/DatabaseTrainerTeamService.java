package com.usc.pokehub.service.impl;

import com.usc.pokehub.domain.Pokemon;
import com.usc.pokehub.domain.TrainerTeamSlot;
import com.usc.pokehub.domain.TrainerUser;
import com.usc.pokehub.repository.TrainerTeamSlotRepository;
import com.usc.pokehub.repository.TrainerUserRepository;
import com.usc.pokehub.service.PokemonService;
import com.usc.pokehub.service.TrainerTeamService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

@Service
public class DatabaseTrainerTeamService implements TrainerTeamService {

    private final TrainerTeamSlotRepository trainerTeamSlotRepository;
    private final TrainerUserRepository trainerUserRepository;
    private final PokemonService pokemonService;

    public DatabaseTrainerTeamService(TrainerTeamSlotRepository trainerTeamSlotRepository,
                                      TrainerUserRepository trainerUserRepository,
                                      PokemonService pokemonService) {
        this.trainerTeamSlotRepository = trainerTeamSlotRepository;
        this.trainerUserRepository = trainerUserRepository;
        this.pokemonService = pokemonService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeamSlot> findProfileSlots(String username) {
        Map<Integer, Pokemon> pokemonBySlot = new LinkedHashMap<>();
        trainerTeamSlotRepository.findByUserUsernameOrderBySlotNumberAsc(username)
                .forEach(slot -> pokemonService.findPokemonByNumber(slot.getPokemonNumber())
                        .ifPresent(pokemon -> pokemonBySlot.put(slot.getSlotNumber(), pokemon)));

        return IntStream.rangeClosed(1, TEAM_SIZE)
                .mapToObj(slotNumber -> new TeamSlot(slotNumber, pokemonBySlot.get(slotNumber)))
                .toList();
    }

    @Override
    @Transactional
    public void savePokemonInSlot(String username, int slotNumber, int pokemonNumber) {
        validateSlotNumber(slotNumber);
        TrainerUser trainerUser = trainerUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("No existe el usuario " + username));
        pokemonService.findPokemonByNumber(pokemonNumber)
                .orElseThrow(() -> new IllegalArgumentException("No existe el Pokemon seleccionado."));

        TrainerTeamSlot teamSlot = trainerTeamSlotRepository
                .findByUserUsernameAndSlotNumber(username, slotNumber)
                .orElseGet(() -> new TrainerTeamSlot(trainerUser, slotNumber, pokemonNumber));
        teamSlot.changePokemonNumber(pokemonNumber);

        trainerTeamSlotRepository.save(teamSlot);
    }

    @Override
    @Transactional
    public void clearPokemonInSlot(String username, int slotNumber) {
        validateSlotNumber(slotNumber);
        trainerTeamSlotRepository.deleteByUserUsernameAndSlotNumber(username, slotNumber);
    }

    private void validateSlotNumber(int slotNumber) {
        if (slotNumber < 1 || slotNumber > TEAM_SIZE) {
            throw new IllegalArgumentException("El slot del equipo no es valido.");
        }
    }
}
