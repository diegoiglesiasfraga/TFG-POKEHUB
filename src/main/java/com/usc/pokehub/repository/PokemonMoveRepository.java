package com.usc.pokehub.repository;

import com.usc.pokehub.domain.PokemonMove;
import com.usc.pokehub.domain.PokemonMoveLearnMethod;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PokemonMoveRepository extends JpaRepository<PokemonMove, Long> {

    List<PokemonMove> findByPokemonNumberAndGenerationAndLearnMethod(
            int pokemonNumber,
            int generation,
            PokemonMoveLearnMethod learnMethod
    );
}
