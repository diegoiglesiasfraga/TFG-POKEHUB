package com.usc.pokehub.web;

import com.usc.pokehub.domain.Pokemon;
import com.usc.pokehub.domain.PokemonMove;
import com.usc.pokehub.domain.PokemonMoveLearnMethod;
import com.usc.pokehub.service.PokemonMoveService;
import com.usc.pokehub.service.PokemonService;
import com.usc.pokehub.web.dto.BaseStatView;
import com.usc.pokehub.web.dto.EvolutionStageView;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Controller
public class PokedexController {

    private static final int MAX_BASE_STAT = 255;
    private static final int MAX_EVOLUTION_STAGE = 3;
    private static final int MIN_MOVE_GENERATION = 1;
    private static final int MAX_MOVE_GENERATION = 4;
    private static final int DEFAULT_MOVE_GENERATION = 4;
    private static final List<Integer> AVAILABLE_MOVE_GENERATIONS = List.of(1, 2, 3, 4);
    private static final List<PokemonMoveLearnMethod> AVAILABLE_MOVE_LEARN_METHODS = PokemonMoveLearnMethod.detailPageOrder();

    private final PokemonService pokemonService;
    private final PokemonMoveService pokemonMoveService;

    public PokedexController(PokemonService pokemonService, PokemonMoveService pokemonMoveService) {
        this.pokemonService = pokemonService;
        this.pokemonMoveService = pokemonMoveService;
    }

    @GetMapping("/pokedex")
    public String pokedex(@RequestParam(required = false) String query,
                          @RequestParam(name = "type", required = false) List<String> typeCodes,
                          @RequestParam(required = false) String ability,
                          Model model) {
        String sanitizedQuery = sanitizeText(query);
        List<String> selectedTypes = sanitizeTypeCodes(typeCodes);
        String abilityInput = sanitizeText(ability);
        boolean hasActiveSearch = !sanitizedQuery.isBlank() || !selectedTypes.isEmpty() || !abilityInput.isBlank();

        List<Pokemon> pokemonList = hasActiveSearch
                ? pokemonService.findPokemon(sanitizedQuery, selectedTypes, abilityInput)
                : pokemonService.findVisiblePokemon(8);

        model.addAttribute("pokemonList", pokemonList);
        model.addAttribute("query", sanitizedQuery);
        model.addAttribute("selectedTypes", selectedTypes);
        model.addAttribute("ability", abilityInput);
        model.addAttribute("hasActiveSearch", hasActiveSearch);
        model.addAttribute("showAdvancedFilters", !selectedTypes.isEmpty() || !abilityInput.isBlank());
        model.addAttribute("visibleCount", pokemonList.size());
        model.addAttribute("hasNext", !hasActiveSearch && pokemonService.countPokemon() > pokemonList.size());

        return "pokedex";
    }

    @GetMapping("/pokedex/pokemon/{slug}")
    public String pokemonDetail(@PathVariable String slug,
                                @RequestParam(required = false) Integer generation,
                                @RequestParam(required = false) String method,
                                Model model) {
        Pokemon pokemon = pokemonService.findPokemonBySlug(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        int selectedGeneration = sanitizeGeneration(generation);
        PokemonMoveLearnMethod selectedLearnMethod = sanitizeLearnMethod(method);

        model.addAttribute("pokemon", pokemon);
        model.addAttribute("previousPokemon", pokemonService.findPreviousPokemon(pokemon.getNumber()).orElse(null));
        model.addAttribute("nextPokemon", pokemonService.findNextPokemon(pokemon.getNumber()).orElse(null));
        model.addAttribute("baseStats", buildBaseStats(pokemon));
        model.addAttribute("evolutionStages", buildEvolutionStages(pokemonService.findEvolutionFamilyMembers(pokemon)));
        model.addAttribute("pokemonMoveTables", buildPokemonMoveTables(pokemon.getNumber()));
        model.addAttribute("selectedGeneration", selectedGeneration);
        model.addAttribute("selectedLearnMethod", selectedLearnMethod);
        model.addAttribute("availableGenerations", AVAILABLE_MOVE_GENERATIONS);
        model.addAttribute("availableLearnMethods", AVAILABLE_MOVE_LEARN_METHODS);

        return "pokemon-detail";
    }

    private List<BaseStatView> buildBaseStats(Pokemon pokemon) {
        return List.of(
                new BaseStatView("PS", formatStatValue(pokemon.getHp()), toPercentage(pokemon.getHp()), "stat-fill--hp"),
                new BaseStatView("Ataque", formatStatValue(pokemon.getAttack()), toPercentage(pokemon.getAttack()), "stat-fill--attack"),
                new BaseStatView("Defensa", formatStatValue(pokemon.getDefense()), toPercentage(pokemon.getDefense()), "stat-fill--defense"),
                new BaseStatView("Ataque Esp.", formatStatValue(pokemon.getSpecialAttack()), toPercentage(pokemon.getSpecialAttack()), "stat-fill--special-attack"),
                new BaseStatView("Defensa Esp.", formatStatValue(pokemon.getSpecialDefense()), toPercentage(pokemon.getSpecialDefense()), "stat-fill--special-defense"),
                new BaseStatView("Velocidad", formatStatValue(pokemon.getSpeed()), toPercentage(pokemon.getSpeed()), "stat-fill--speed")
        );
    }

    private List<EvolutionStageView> buildEvolutionStages(List<Pokemon> familyMembers) {
        List<EvolutionStageView> stages = new ArrayList<>();

        for (int stageNumber = 1; stageNumber <= MAX_EVOLUTION_STAGE; stageNumber++) {
            int currentStage = stageNumber;
            List<Pokemon> stagePokemon = familyMembers.stream()
                    .filter(member -> normalizeStage(member.getEvolutionStage()) == currentStage)
                    .toList();

            if (!stagePokemon.isEmpty()) {
                stages.add(new EvolutionStageView("Etapa " + stageNumber, stagePokemon, false));
            }
        }

        if (stages.isEmpty()) {
            return List.of(new EvolutionStageView("Etapa 1", familyMembers, false));
        }

        List<EvolutionStageView> resolvedStages = new ArrayList<>();
        for (int index = 0; index < stages.size(); index++) {
            EvolutionStageView stage = stages.get(index);
            resolvedStages.add(new EvolutionStageView(
                    stage.title(),
                    stage.pokemonList(),
                    index < stages.size() - 1
            ));
        }

        return resolvedStages;
    }

    private int normalizeStage(Integer stage) {
        if (stage == null || stage < 1) {
            return 1;
        }

        return Math.min(stage, MAX_EVOLUTION_STAGE);
    }

    private int toPercentage(Integer statValue) {
        if (statValue == null || statValue <= 0) {
            return 0;
        }

        return Math.min(100, (int) Math.round((statValue * 100.0) / MAX_BASE_STAT));
    }

    private String formatStatValue(Integer statValue) {
        return statValue != null ? statValue.toString() : "--";
    }

    private List<PokemonMoveTableView> buildPokemonMoveTables(int pokemonNumber) {
        List<PokemonMoveTableView> moveTables = new ArrayList<>();

        for (Integer generation : AVAILABLE_MOVE_GENERATIONS) {
            for (PokemonMoveLearnMethod learnMethod : AVAILABLE_MOVE_LEARN_METHODS) {
                moveTables.add(new PokemonMoveTableView(
                        generation,
                        learnMethod,
                        learnMethod.isLevelBased(),
                        pokemonMoveService.findPokemonMoves(pokemonNumber, generation, learnMethod)
                ));
            }
        }

        return moveTables;
    }

    private int sanitizeGeneration(Integer generation) {
        if (generation == null || generation < MIN_MOVE_GENERATION || generation > MAX_MOVE_GENERATION) {
            return DEFAULT_MOVE_GENERATION;
        }

        return generation;
    }

    private PokemonMoveLearnMethod sanitizeLearnMethod(String method) {
        if (method == null || method.isBlank()) {
            return PokemonMoveLearnMethod.LEVEL_UP;
        }

        try {
            return PokemonMoveLearnMethod.valueOf(method.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return PokemonMoveLearnMethod.LEVEL_UP;
        }
    }

    private String sanitizeText(String value) {
        return value == null ? "" : value.trim();
    }

    private List<String> sanitizeTypeCodes(List<String> typeCodes) {
        if (typeCodes == null) {
            return List.of();
        }

        return typeCodes.stream()
                .filter(typeCode -> typeCode != null && !typeCode.isBlank())
                .map(typeCode -> typeCode.trim().toUpperCase(Locale.ROOT))
                .distinct()
                .toList();
    }

    public record PokemonMoveTableView(
            int generation,
            PokemonMoveLearnMethod learnMethod,
            boolean levelBased,
            List<PokemonMove> moves
    ) {
    }
}
