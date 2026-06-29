package com.usc.pokehub.service;

import com.usc.pokehub.domain.Pokemon;

import java.time.LocalDate;

public interface DailyPokemonGameService {

    DailyPokemonChallenge findTodayChallenge(String username);

    DailyPokemonGuessResult submitGuess(String username, String answer);

    record DailyPokemonChallenge(
            Pokemon pokemon,
            String shadowImagePath,
            LocalDate challengeDate,
            boolean alreadySolved,
            int victoryStreak
    ) {
    }

    record DailyPokemonGuessResult(
            DailyPokemonChallenge challenge,
            String submittedAnswer,
            boolean correct,
            boolean streakUpdated
    ) {
    }
}
