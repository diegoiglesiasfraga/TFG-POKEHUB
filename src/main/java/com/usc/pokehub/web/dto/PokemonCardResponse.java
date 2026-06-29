package com.usc.pokehub.web.dto;

public record PokemonCardResponse(
        int number,
        String name,
        String imagePath,
        String detailPath,
        String primaryTypeDisplayName,
        String primaryTypeIconPath,
        String secondaryTypeDisplayName,
        String secondaryTypeIconPath
) {
}