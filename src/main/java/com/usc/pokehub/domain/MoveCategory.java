package com.usc.pokehub.domain;

public enum MoveCategory {
    PHYSICAL,
    SPECIAL,
    STATUS;

    public String getDisplayName() {
        return switch (this) {
            case PHYSICAL -> "Físico";
            case SPECIAL -> "Especial";
            case STATUS -> "Estado";
        };
    }

    public String getIconPath() {
        return switch (this) {
            case PHYSICAL -> "/img/Tipos/fisico.png";
            case SPECIAL -> "/img/Tipos/especial.png";
            case STATUS -> "/img/Tipos/estado.png";
        };
    }
}
