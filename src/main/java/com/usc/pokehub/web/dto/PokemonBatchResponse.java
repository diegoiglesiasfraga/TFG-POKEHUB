package com.usc.pokehub.web.dto;

import java.util.List;

public record PokemonBatchResponse(
        List<PokemonCardResponse> pokemon,
        boolean hasMore
) {
}