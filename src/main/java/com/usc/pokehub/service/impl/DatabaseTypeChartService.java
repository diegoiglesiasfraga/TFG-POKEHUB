package com.usc.pokehub.service.impl;

import com.usc.pokehub.domain.PokemonType;
import com.usc.pokehub.domain.TypeEffectiveness;
import com.usc.pokehub.repository.PokemonTypeRepository;
import com.usc.pokehub.repository.TypeEffectivenessRepository;
import com.usc.pokehub.service.TypeChartService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Service
public class DatabaseTypeChartService implements TypeChartService {

    private static final BigDecimal NEUTRAL_MULTIPLIER = BigDecimal.ONE;
    private static final List<String> TYPE_ORDER = List.of(
            "NORMAL",
            "FIRE",
            "WATER",
            "GRASS",
            "ELECTRIC",
            "ICE",
            "FIGHTING",
            "POISON",
            "GROUND",
            "FLYING",
            "PSYCHIC",
            "BUG",
            "ROCK",
            "GHOST",
            "DRAGON",
            "DARK",
            "STEEL",
            "FAIRY"
    );

    private final PokemonTypeRepository pokemonTypeRepository;
    private final TypeEffectivenessRepository typeEffectivenessRepository;

    public DatabaseTypeChartService(PokemonTypeRepository pokemonTypeRepository,
                                    TypeEffectivenessRepository typeEffectivenessRepository) {
        this.pokemonTypeRepository = pokemonTypeRepository;
        this.typeEffectivenessRepository = typeEffectivenessRepository;
    }

    @Override
    public List<PokemonType> findAllTypes() {
        Map<String, PokemonType> typesByCode = findTypesByCode();

        return TYPE_ORDER.stream()
                .map(typesByCode::get)
                .filter(type -> type != null)
                .toList();
    }

    @Override
    public Map<String, Map<String, BigDecimal>> findEffectivenessByAttackingType() {
        List<PokemonType> types = findAllTypes();
        Map<String, Map<String, BigDecimal>> chart = initializeNeutralChart(types);

        for (TypeEffectiveness effectiveness : typeEffectivenessRepository.findAll()) {
            String attackingTypeCode = effectiveness.getAttackingType().getCode();
            String defendingTypeCode = effectiveness.getDefendingType().getCode();

            if (chart.containsKey(attackingTypeCode)) {
                chart.get(attackingTypeCode).put(defendingTypeCode, effectiveness.getMultiplier());
            }
        }

        return chart;
    }

    @Override
    public Optional<DefensiveProfile> calculateDefensiveProfile(String primaryTypeCode, String secondaryTypeCode) {
        Map<String, PokemonType> typesByCode = findTypesByCode();
        PokemonType primaryType = typesByCode.get(sanitizeTypeCode(primaryTypeCode));

        if (primaryType == null) {
            return Optional.empty();
        }

        PokemonType secondaryType = typesByCode.get(sanitizeTypeCode(secondaryTypeCode));
        if (secondaryType != null && secondaryType.getCode().equals(primaryType.getCode())) {
            secondaryType = null;
        }

        Map<String, Map<String, BigDecimal>> chart = findEffectivenessByAttackingType();
        List<DefensiveEffectiveness> profileRows = new ArrayList<>();

        for (PokemonType attackingType : findAllTypes()) {
            BigDecimal multiplier = findMultiplier(chart, attackingType.getCode(), primaryType.getCode());

            if (secondaryType != null) {
                multiplier = multiplier.multiply(findMultiplier(chart, attackingType.getCode(), secondaryType.getCode()));
            }

            profileRows.add(new DefensiveEffectiveness(attackingType, multiplier));
        }

        return Optional.of(new DefensiveProfile(primaryType, secondaryType, profileRows));
    }

    private Map<String, PokemonType> findTypesByCode() {
        Map<String, PokemonType> typesByCode = new LinkedHashMap<>();

        for (PokemonType type : pokemonTypeRepository.findAll()) {
            typesByCode.put(type.getCode(), type);
        }

        return typesByCode;
    }

    private Map<String, Map<String, BigDecimal>> initializeNeutralChart(List<PokemonType> types) {
        Map<String, Map<String, BigDecimal>> chart = new LinkedHashMap<>();

        for (PokemonType attackingType : types) {
            Map<String, BigDecimal> row = new LinkedHashMap<>();

            for (PokemonType defendingType : types) {
                row.put(defendingType.getCode(), NEUTRAL_MULTIPLIER);
            }

            chart.put(attackingType.getCode(), row);
        }

        return chart;
    }

    private BigDecimal findMultiplier(Map<String, Map<String, BigDecimal>> chart,
                                      String attackingTypeCode,
                                      String defendingTypeCode) {
        return chart.getOrDefault(attackingTypeCode, Map.of())
                .getOrDefault(defendingTypeCode, NEUTRAL_MULTIPLIER);
    }

    private String sanitizeTypeCode(String typeCode) {
        return typeCode == null ? "" : typeCode.trim().toUpperCase(Locale.ROOT);
    }
}
