package com.usc.pokehub.web;

import com.usc.pokehub.domain.Pokemon;
import com.usc.pokehub.service.PokemonService;
import com.usc.pokehub.web.dto.PokemonBatchResponse;
import com.usc.pokehub.web.dto.PokemonCardResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/pokemon")
public class PokedexRestController {

    private final PokemonService pokemonService;

    public PokedexRestController(PokemonService pokemonService) {
        this.pokemonService = pokemonService;
    }

    @GetMapping
    public PokemonBatchResponse getPokemonBatch(
            @RequestParam(defaultValue = "0") int offset,
            @RequestParam(defaultValue = "8") int limit
    ) {
        List<Pokemon> pokemonBatch = pokemonService.findPokemonBatch(offset, limit);

        List<PokemonCardResponse> pokemonResponse = pokemonBatch.stream()
                .map(this::toCardResponse)
                .toList();

        boolean hasMore = pokemonService.countPokemon() > (offset + pokemonResponse.size());

        return new PokemonBatchResponse(pokemonResponse, hasMore);
    }

    private PokemonCardResponse toCardResponse(Pokemon pokemon) {
        return new PokemonCardResponse(
                pokemon.getNumber(),
                pokemon.getName(),
                pokemon.getImagePath(),
                pokemon.getDetailPath(),
                pokemon.getPrimaryType().getDisplayName(),
                pokemon.getPrimaryType().getIconPath(),
                pokemon.getSecondaryType() != null ? pokemon.getSecondaryType().getDisplayName() : null,
                pokemon.getSecondaryType() != null ? pokemon.getSecondaryType().getIconPath() : null
        );
    }
}