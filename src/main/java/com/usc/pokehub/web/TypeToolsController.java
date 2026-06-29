package com.usc.pokehub.web;

import com.usc.pokehub.domain.Pokemon;
import com.usc.pokehub.domain.PokemonType;
import com.usc.pokehub.service.PokemonService;
import com.usc.pokehub.service.TrainerTeamService;
import com.usc.pokehub.service.TypeChartService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Controller
public class TypeToolsController {

    private static final List<BigDecimal> DEFENSIVE_BUCKETS = List.of(
            new BigDecimal("4.00"),
            new BigDecimal("2.00"),
            new BigDecimal("1.00"),
            new BigDecimal("0.50"),
            new BigDecimal("0.25"),
            new BigDecimal("0.00")
    );

    private final TypeChartService typeChartService;
    private final PokemonService pokemonService;
    private final TrainerTeamService trainerTeamService;

    public TypeToolsController(TypeChartService typeChartService,
                               PokemonService pokemonService,
                               TrainerTeamService trainerTeamService) {
        this.typeChartService = typeChartService;
        this.pokemonService = pokemonService;
        this.trainerTeamService = trainerTeamService;
    }

    @GetMapping("/tabla-tipos")
    public String typeChart(@RequestParam(required = false) String primaryType,
                            @RequestParam(required = false) String secondaryType,
                            Model model) {
        List<PokemonType> types = typeChartService.findAllTypes();
        Map<String, Map<String, BigDecimal>> effectivenessChart = typeChartService.findEffectivenessByAttackingType();

        TypeChartService.DefensiveProfile defensiveProfile = typeChartService
                .calculateDefensiveProfile(primaryType, secondaryType)
                .orElse(null);

        model.addAttribute("types", types);
        model.addAttribute("typeChartRows", buildTypeChartRows(types, effectivenessChart));
        model.addAttribute("defensiveProfile", buildDefensiveProfileView(defensiveProfile));
        model.addAttribute("selectedPrimaryType", defensiveProfile != null
                ? defensiveProfile.primaryType().getCode()
                : sanitizeTypeCode(primaryType));
        model.addAttribute("selectedSecondaryType", defensiveProfile != null && defensiveProfile.secondaryType() != null
                ? defensiveProfile.secondaryType().getCode()
                : sanitizeTypeCode(secondaryType));
        model.addAttribute("calculatorOpen", primaryType != null && !primaryType.isBlank());

        return "tabla-tipos";
    }

    @GetMapping("/team-builder")
    public String teamBuilder(@RequestParam(defaultValue = "false") boolean profileTeam,
                              Authentication authentication,
                              Model model) {
        List<PokemonType> types = typeChartService.findAllTypes();

        model.addAttribute("types", types);
        model.addAttribute("pokemonOptions", pokemonService.findAllPokemon().stream()
                .map(this::toTeamPokemonOption)
                .toList());
        model.addAttribute("typeOptions", types.stream()
                .map(this::toTeamTypeOption)
                .toList());
        model.addAttribute("effectivenessChart", toSerializableChart(typeChartService.findEffectivenessByAttackingType()));
        model.addAttribute("initialTeam", findInitialTeam(profileTeam, authentication));

        return "team-builder";
    }

    private List<Integer> findInitialTeam(boolean profileTeam, Authentication authentication) {
        if (!profileTeam || !isAuthenticated(authentication)) {
            return List.of();
        }

        return trainerTeamService.findProfileSlots(authentication.getName()).stream()
                .map(slot -> slot.pokemon() != null ? slot.pokemon().getNumber() : null)
                .toList();
    }

    private List<TypeChartRowView> buildTypeChartRows(List<PokemonType> types,
                                                      Map<String, Map<String, BigDecimal>> effectivenessChart) {
        return types.stream()
                .map(attackingType -> new TypeChartRowView(
                        attackingType,
                        types.stream()
                                .map(defendingType -> {
                                    BigDecimal multiplier = findMultiplier(
                                            effectivenessChart,
                                            attackingType.getCode(),
                                            defendingType.getCode()
                                    );

                                    return new TypeChartCellView(
                                            defendingType,
                                            multiplierLabel(multiplier),
                                            multiplierCssClass(multiplier)
                                    );
                                })
                                .toList()
                ))
                .toList();
    }

    private DefensiveProfileView buildDefensiveProfileView(TypeChartService.DefensiveProfile defensiveProfile) {
        if (defensiveProfile == null) {
            return null;
        }

        return new DefensiveProfileView(
                defensiveProfile.primaryType(),
                defensiveProfile.secondaryType(),
                DEFENSIVE_BUCKETS.stream()
                        .map(multiplier -> new DefensiveBucketView(
                                multiplierLabel(multiplier),
                                multiplierCssClass(multiplier),
                                defensiveProfile.effectiveness().stream()
                                        .filter(effectiveness -> effectiveness.multiplier().compareTo(multiplier) == 0)
                                        .map(TypeChartService.DefensiveEffectiveness::attackingType)
                                        .toList()
                        ))
                        .toList()
        );
    }

    private Map<String, Object> toTeamPokemonOption(Pokemon pokemon) {
        Map<String, Object> pokemonOption = new LinkedHashMap<>();
        pokemonOption.put("number", pokemon.getNumber());
        pokemonOption.put("name", pokemon.getName());
        pokemonOption.put("slug", pokemon.getSlug());
        pokemonOption.put("imagePath", pokemon.getImagePath());
        pokemonOption.put("primaryType", toTeamTypeOption(pokemon.getPrimaryType()));
        pokemonOption.put("secondaryType", pokemon.getSecondaryType() != null
                ? toTeamTypeOption(pokemon.getSecondaryType())
                : null);

        return pokemonOption;
    }

    private Map<String, String> toTeamTypeOption(PokemonType type) {
        Map<String, String> typeOption = new LinkedHashMap<>();
        typeOption.put("code", type.getCode());
        typeOption.put("displayName", type.getDisplayName());
        typeOption.put("iconPath", type.getIconPath());

        return typeOption;
    }

    private Map<String, Map<String, Double>> toSerializableChart(Map<String, Map<String, BigDecimal>> chart) {
        Map<String, Map<String, Double>> serializableChart = new LinkedHashMap<>();

        for (Map.Entry<String, Map<String, BigDecimal>> rowEntry : chart.entrySet()) {
            Map<String, Double> row = new LinkedHashMap<>();

            for (Map.Entry<String, BigDecimal> cellEntry : rowEntry.getValue().entrySet()) {
                row.put(cellEntry.getKey(), cellEntry.getValue().doubleValue());
            }

            serializableChart.put(rowEntry.getKey(), row);
        }

        return serializableChart;
    }

    private BigDecimal findMultiplier(Map<String, Map<String, BigDecimal>> chart,
                                      String attackingTypeCode,
                                      String defendingTypeCode) {
        return chart.getOrDefault(attackingTypeCode, Map.of())
                .getOrDefault(defendingTypeCode, BigDecimal.ONE);
    }

    private String multiplierLabel(BigDecimal multiplier) {
        if (multiplier.compareTo(new BigDecimal("4.00")) == 0) {
            return "x4";
        }

        if (multiplier.compareTo(new BigDecimal("2.00")) == 0) {
            return "x2";
        }

        if (multiplier.compareTo(new BigDecimal("0.50")) == 0) {
            return "x1/2";
        }

        if (multiplier.compareTo(new BigDecimal("0.25")) == 0) {
            return "x1/4";
        }

        if (multiplier.compareTo(BigDecimal.ZERO) == 0) {
            return "x0";
        }

        return "x1";
    }

    private String multiplierCssClass(BigDecimal multiplier) {
        if (multiplier.compareTo(new BigDecimal("4.00")) == 0) {
            return "effect-double-weak";
        }

        if (multiplier.compareTo(new BigDecimal("2.00")) == 0) {
            return "effect-weak";
        }

        if (multiplier.compareTo(new BigDecimal("0.50")) == 0) {
            return "effect-resistant";
        }

        if (multiplier.compareTo(new BigDecimal("0.25")) == 0) {
            return "effect-double-resistant";
        }

        if (multiplier.compareTo(BigDecimal.ZERO) == 0) {
            return "effect-immune";
        }

        return "effect-neutral";
    }

    private String sanitizeTypeCode(String typeCode) {
        return typeCode == null ? "" : typeCode.trim().toUpperCase(Locale.ROOT);
    }

    private boolean isAuthenticated(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    public record TypeChartRowView(PokemonType attackingType, List<TypeChartCellView> cells) {
    }

    public record TypeChartCellView(PokemonType defendingType, String label, String cssClass) {
    }

    public record DefensiveProfileView(PokemonType primaryType,
                                       PokemonType secondaryType,
                                       List<DefensiveBucketView> buckets) {
    }

    public record DefensiveBucketView(String label, String cssClass, List<PokemonType> attackingTypes) {
    }

}
