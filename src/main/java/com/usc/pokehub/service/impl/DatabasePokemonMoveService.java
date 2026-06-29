package com.usc.pokehub.service.impl;

import com.usc.pokehub.domain.PokemonMove;
import com.usc.pokehub.domain.PokemonMoveLearnMethod;
import com.usc.pokehub.repository.PokemonMoveRepository;
import com.usc.pokehub.service.PokemonMoveService;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class DatabasePokemonMoveService implements PokemonMoveService {

    private final PokemonMoveRepository pokemonMoveRepository;

    public DatabasePokemonMoveService(PokemonMoveRepository pokemonMoveRepository) {
        this.pokemonMoveRepository = pokemonMoveRepository;
    }

    @Override
    public List<PokemonMove> findPokemonMoves(int pokemonNumber, int generation, PokemonMoveLearnMethod learnMethod) {
        PokemonMoveLearnMethod resolvedLearnMethod = learnMethod != null
                ? learnMethod
                : PokemonMoveLearnMethod.LEVEL_UP;

        return pokemonMoveRepository
                .findByPokemonNumberAndGenerationAndLearnMethod(pokemonNumber, generation, resolvedLearnMethod)
                .stream()
                .sorted(buildComparator(resolvedLearnMethod))
                .toList();
    }

    private Comparator<PokemonMove> buildComparator(PokemonMoveLearnMethod learnMethod) {
        Comparator<PokemonMove> byMoveName = Comparator.comparing(
                pokemonMove -> pokemonMove.getMove().getName(),
                String.CASE_INSENSITIVE_ORDER
        );

        if (!learnMethod.isLevelBased()) {
            return byMoveName;
        }

        return Comparator.comparing(
                        PokemonMove::getLevelLearnedAt,
                        Comparator.nullsLast(Integer::compareTo)
                )
                .thenComparing(byMoveName);
    }
}
