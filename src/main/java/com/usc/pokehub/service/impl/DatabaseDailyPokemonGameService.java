package com.usc.pokehub.service.impl;

import com.usc.pokehub.domain.Pokemon;
import com.usc.pokehub.domain.TrainerUser;
import com.usc.pokehub.service.DailyPokemonGameService;
import com.usc.pokehub.service.PokemonService;
import com.usc.pokehub.service.TrainerUserService;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Random;

@Service
public class DatabaseDailyPokemonGameService implements DailyPokemonGameService {

    private static final String SHADOW_IMAGE_FOLDER = "/img/Sombras/";

    private final PokemonService pokemonService;
    private final TrainerUserService trainerUserService;

    public DatabaseDailyPokemonGameService(PokemonService pokemonService,
                                           TrainerUserService trainerUserService) {
        this.pokemonService = pokemonService;
        this.trainerUserService = trainerUserService;
    }

    @Override
    public DailyPokemonChallenge findTodayChallenge(String username) {
        return buildChallenge(username, LocalDate.now());
    }

    @Override
    public DailyPokemonGuessResult submitGuess(String username, String answer) {
        LocalDate challengeDate = LocalDate.now();
        DailyPokemonChallenge challenge = buildChallenge(username, challengeDate);
        String submittedAnswer = sanitizeSubmittedAnswer(answer);
        boolean correct = isCorrectAnswer(challenge.pokemon(), submittedAnswer);
        boolean streakUpdated = false;

        if (correct && !challenge.alreadySolved()) {
            trainerUserService.registerDailyVictory(username, challengeDate);
            streakUpdated = true;
            challenge = buildChallenge(username, challengeDate);
        }

        return new DailyPokemonGuessResult(challenge, submittedAnswer, correct, streakUpdated);
    }

    private DailyPokemonChallenge buildChallenge(String username, LocalDate challengeDate) {
        TrainerUser trainerUser = trainerUserService.findRequiredByUsername(username);
        Pokemon pokemon = findDailyPokemon(challengeDate);

        return new DailyPokemonChallenge(
                pokemon,
                SHADOW_IMAGE_FOLDER + pokemon.getSlug() + ".png",
                challengeDate,
                trainerUser.hasWonDailyChallenge(challengeDate),
                trainerUser.getVictoryStreak()
        );
    }

    private Pokemon findDailyPokemon(LocalDate challengeDate) {
        List<Pokemon> pokemonList = pokemonService.findAllPokemon();

        if (pokemonList.isEmpty()) {
            throw new IllegalStateException("No hay Pokemon disponibles para el minijuego diario.");
        }

        int index = new Random(challengeDate.toEpochDay()).nextInt(pokemonList.size());
        return pokemonList.get(index);
    }

    private boolean isCorrectAnswer(Pokemon pokemon, String answer) {
        String normalizedAnswer = normalizeAnswer(answer);

        if (normalizedAnswer.isBlank()) {
            return false;
        }

        return normalizedAnswer.equals(normalizeAnswer(pokemon.getName()))
                || normalizedAnswer.equals(normalizeAnswer(pokemon.getSlug()));
    }

    private String sanitizeSubmittedAnswer(String answer) {
        return answer == null ? "" : answer.trim();
    }

    private String normalizeAnswer(String value) {
        if (value == null) {
            return "";
        }

        String valueWithGenderSymbols = value
                .replace("♀", "f")
                .replace("♂", "m");
        String normalizedValue = Normalizer.normalize(valueWithGenderSymbols, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");

        return normalizedValue.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", "");
    }
}
