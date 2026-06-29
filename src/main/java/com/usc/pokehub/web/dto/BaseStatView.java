package com.usc.pokehub.web.dto;

public record BaseStatView(
        String label,
        String value,
        int percentage,
        String fillClass
) {
}
