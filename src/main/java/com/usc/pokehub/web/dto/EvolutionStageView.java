package com.usc.pokehub.web.dto;

import com.usc.pokehub.domain.Pokemon;

import java.util.List;

public record EvolutionStageView(
        String title,
        List<Pokemon> pokemonList,
        boolean showConnectorAfter
) {
}
