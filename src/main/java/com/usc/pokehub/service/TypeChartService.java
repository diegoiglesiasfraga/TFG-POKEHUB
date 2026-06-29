package com.usc.pokehub.service;

import com.usc.pokehub.domain.PokemonType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface TypeChartService {

    List<PokemonType> findAllTypes();

    Map<String, Map<String, BigDecimal>> findEffectivenessByAttackingType();

    Optional<DefensiveProfile> calculateDefensiveProfile(String primaryTypeCode, String secondaryTypeCode);

    record DefensiveProfile(
            PokemonType primaryType,
            PokemonType secondaryType,
            List<DefensiveEffectiveness> effectiveness
    ) {
    }

    record DefensiveEffectiveness(PokemonType attackingType, BigDecimal multiplier) {
    }
}
