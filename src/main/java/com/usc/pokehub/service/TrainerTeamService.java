package com.usc.pokehub.service;

import com.usc.pokehub.domain.Pokemon;

import java.util.List;

public interface TrainerTeamService {

    int TEAM_SIZE = 6;

    List<TeamSlot> findProfileSlots(String username);

    void savePokemonInSlot(String username, int slotNumber, int pokemonNumber);

    void clearPokemonInSlot(String username, int slotNumber);

    record TeamSlot(int slotNumber, Pokemon pokemon) {
        public boolean hasPokemon() {
            return pokemon != null;
        }
    }
}
