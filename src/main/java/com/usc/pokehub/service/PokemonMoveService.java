package com.usc.pokehub.service;

import com.usc.pokehub.domain.PokemonMove;
import com.usc.pokehub.domain.PokemonMoveLearnMethod;

import java.util.List;

public interface PokemonMoveService {

    List<PokemonMove> findPokemonMoves(int pokemonNumber, int generation, PokemonMoveLearnMethod learnMethod);
}
