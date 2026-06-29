package com.usc.pokehub.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import java.math.BigDecimal;

@Entity
@Table(name = "pokemon")
public class Pokemon {

    @Id
    @Column(name = "pokedex_number")
    private int number;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Column(name = "image_path", nullable = false, length = 255)
    private String imagePath;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "primary_type_code", nullable = false)
    private PokemonType primaryType;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "secondary_type_code")
    private PokemonType secondaryType;

    @Column(name = "description")
    private String description;

    @Column(name = "height_m")
    private BigDecimal heightMeters;

    @Column(name = "weight_kg")
    private BigDecimal weightKilograms;

    @Column(name = "category")
    private String category;

    @Column(name = "abilities")
    private String abilities;

    @Column(name = "hidden_ability")
    private String hiddenAbility;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false, length = 30)
    private PokemonGender gender;

    @Column(name = "hp")
    private Integer hp;

    @Column(name = "attack")
    private Integer attack;

    @Column(name = "defense")
    private Integer defense;

    @Column(name = "special_attack")
    private Integer specialAttack;

    @Column(name = "special_defense")
    private Integer specialDefense;

    @Column(name = "speed")
    private Integer speed;

    @Column(name = "evolution_family_id")
    private Long evolutionFamilyId;

    @Column(name = "evolution_stage")
    private Integer evolutionStage;

    protected Pokemon() {
    }

    public Pokemon(int number, String name, String slug, String imagePath,
                   PokemonType primaryType, PokemonType secondaryType) {
        this.number = number;
        this.name = name;
        this.slug = slug;
        this.imagePath = imagePath;
        this.primaryType = primaryType;
        this.secondaryType = secondaryType;
    }

    public int getNumber() {
        return number;
    }

    public String getName() {
        return name;
    }

    public String getSlug() {
        return slug;
    }

    public String getImagePath() {
        return imagePath;
    }

    public PokemonType getPrimaryType() {
        return primaryType;
    }

    public PokemonType getSecondaryType() {
        return secondaryType;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getHeightMeters() {
        return heightMeters;
    }

    public BigDecimal getWeightKilograms() {
        return weightKilograms;
    }

    public String getCategory() {
        return category;
    }

    public String getAbilities() {
        return abilities;
    }

    public String getHiddenAbility() {
        return hiddenAbility;
    }

    public PokemonGender getGender() {
        return gender;
    }

    public Integer getHp() {
        return hp;
    }

    public Integer getAttack() {
        return attack;
    }

    public Integer getDefense() {
        return defense;
    }

    public Integer getSpecialAttack() {
        return specialAttack;
    }

    public Integer getSpecialDefense() {
        return specialDefense;
    }

    public Integer getSpeed() {
        return speed;
    }

    public Long getEvolutionFamilyId() {
        return evolutionFamilyId;
    }

    public Integer getEvolutionStage() {
        return evolutionStage;
    }

    @Transient
    public String getDetailPath() {
        return "/pokedex/pokemon/" + slug;
    }

    @Transient
    public boolean hasSecondaryType() {
        return secondaryType != null;
    }

    @Transient
    public boolean hasMaleGender() {
        return gender != null && gender.hasMale();
    }

    @Transient
    public boolean hasFemaleGender() {
        return gender != null && gender.hasFemale();
    }

    @Transient
    public boolean isGenderless() {
        return gender == PokemonGender.GENDERLESS;
    }

    @Transient
    public String getGenderLabel() {
        return gender != null ? gender.getDisplayName() : "Sin datos";
    }

    @Transient
    public String getHeightLabel() {
        return formatMeasure(heightMeters, "m");
    }

    @Transient
    public String getWeightLabel() {
        return formatMeasure(weightKilograms, "kg");
    }

    private String formatMeasure(BigDecimal value, String unit) {
        if (value == null) {
            return "Sin datos";
        }

        return value.stripTrailingZeros().toPlainString() + " " + unit;
    }
}
