package com.usc.pokehub.service;

import com.usc.pokehub.domain.Pokemon;

import java.util.List;
import java.util.Optional;

public interface PokemonService {

    List<Pokemon> findVisiblePokemon(int limit);

    List<Pokemon> findPokemonBatch(int offset, int limit);

    List<Pokemon> findAllPokemon();

    List<Pokemon> findPokemon(String query, List<String> typeCodes, String ability);

    Optional<Pokemon> findPokemonBySlug(String slug);

    Optional<Pokemon> findPokemonByNumber(int number);

    Optional<Pokemon> findPreviousPokemon(int pokedexNumber);

    Optional<Pokemon> findNextPokemon(int pokedexNumber);

    List<Pokemon> findEvolutionFamilyMembers(Pokemon pokemon);

    long countPokemon();
}
