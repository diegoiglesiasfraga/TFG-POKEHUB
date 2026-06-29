package com.usc.pokehub.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "type_effectiveness")
public class TypeEffectiveness {

    @Id
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "attacking_type_code", nullable = false)
    private PokemonType attackingType;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "defending_type_code", nullable = false)
    private PokemonType defendingType;

    @Column(nullable = false, precision = 3, scale = 2)
    private BigDecimal multiplier;

    protected TypeEffectiveness() {
    }

    public Long getId() {
        return id;
    }

    public PokemonType getAttackingType() {
        return attackingType;
    }

    public PokemonType getDefendingType() {
        return defendingType;
    }

    public BigDecimal getMultiplier() {
        return multiplier;
    }
}
