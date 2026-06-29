package com.usc.pokehub.domain;

import java.util.List;

public enum PokemonMoveLearnMethod {
    LEVEL_UP("Por nivel", true),
    MACHINE("Por MT", false),
    TUTOR("Por Tutor", false),
    EGG("Por Movimiento Huevo", false);

    private final String tabLabel;
    private final boolean levelBased;

    PokemonMoveLearnMethod(String tabLabel, boolean levelBased) {
        this.tabLabel = tabLabel;
        this.levelBased = levelBased;
    }

    public String getTabLabel() {
        return tabLabel;
    }

    public boolean isLevelBased() {
        return levelBased;
    }

    public static List<PokemonMoveLearnMethod> detailPageOrder() {
        return List.of(LEVEL_UP, MACHINE, TUTOR, EGG);
    }
}
