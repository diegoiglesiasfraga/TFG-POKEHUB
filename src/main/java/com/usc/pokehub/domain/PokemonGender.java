package com.usc.pokehub.domain;

public enum PokemonGender {
    MALE_FEMALE,
    MALE_ONLY,
    FEMALE_ONLY,
    GENDERLESS;

    public boolean hasMale() {
        return this == MALE_FEMALE || this == MALE_ONLY;
    }

    public boolean hasFemale() {
        return this == MALE_FEMALE || this == FEMALE_ONLY;
    }

    public String getDisplayName() {
        return switch (this) {
            case MALE_FEMALE -> "Macho y hembra";
            case MALE_ONLY -> "Solo macho";
            case FEMALE_ONLY -> "Solo hembra";
            case GENDERLESS -> "Sin genero";
        };
    }
}
