package com.usc.pokehub.web;

import com.usc.pokehub.domain.Pokemon;
import com.usc.pokehub.service.DailyPokemonGameService;
import com.usc.pokehub.service.DailyPokemonGameService.DailyPokemonGuessResult;
import com.usc.pokehub.service.PokemonService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
public class DailyPokemonGameController {

    private final DailyPokemonGameService dailyPokemonGameService;
    private final PokemonService pokemonService;

    public DailyPokemonGameController(DailyPokemonGameService dailyPokemonGameService,
                                      PokemonService pokemonService) {
        this.dailyPokemonGameService = dailyPokemonGameService;
        this.pokemonService = pokemonService;
    }

    @GetMapping("/wtp")
    public String dailyPokemonGame(Authentication authentication, Model model) {
        model.addAttribute("pageTitle", "-Who's that Pokemon?-");
        model.addAttribute("challenge", dailyPokemonGameService.findTodayChallenge(authentication.getName()));
        model.addAttribute("pokemonOptions", pokemonService.findAllPokemon().stream()
                .map(this::toPokemonOption)
                .toList());
        return "wtp";
    }

    @PostMapping("/wtp")
    public String submitAnswer(@RequestParam("respuesta") String answer,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        DailyPokemonGuessResult result = dailyPokemonGameService.submitGuess(authentication.getName(), answer);

        redirectAttributes.addFlashAttribute("submittedAnswer", result.submittedAnswer());
        redirectAttributes.addFlashAttribute("guessCorrect", result.correct());
        redirectAttributes.addFlashAttribute("streakUpdated", result.streakUpdated());

        return "redirect:/wtp";
    }

    private Map<String, Object> toPokemonOption(Pokemon pokemon) {
        Map<String, Object> pokemonOption = new LinkedHashMap<>();
        pokemonOption.put("number", pokemon.getNumber());
        pokemonOption.put("name", pokemon.getName());
        pokemonOption.put("slug", pokemon.getSlug());

        return pokemonOption;
    }
}
