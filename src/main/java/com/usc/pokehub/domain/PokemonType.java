package com.usc.pokehub.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "pokemon_type")
public class PokemonType {

    @Id
    @Column(length = 30)
    private String code;

    @Column(name = "display_name", nullable = false, length = 50)
    private String displayName;

    @Column(name = "icon_path", nullable = false, length = 255)
    private String iconPath;

    protected PokemonType() {
    }

    public PokemonType(String code, String displayName, String iconPath) {
        this.code = code;
        this.displayName = displayName;
        this.iconPath = iconPath;
    }

    public String getCode() {
        return code;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getIconPath() {
        return iconPath;
    }
}