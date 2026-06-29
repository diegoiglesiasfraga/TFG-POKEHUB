package com.usc.pokehub.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "pokemon_move")
public class PokemonMove {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pokemon_number", nullable = false)
    private int pokemonNumber;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "move_id", nullable = false)
    private Move move;

    @Column(nullable = false)
    private int generation;

    @Enumerated(EnumType.STRING)
    @Column(name = "learn_method", nullable = false, length = 30)
    private PokemonMoveLearnMethod learnMethod;

    @Column(name = "level_learned_at")
    private Integer levelLearnedAt;

    protected PokemonMove() {
    }

    public Long getId() {
        return id;
    }

    public int getPokemonNumber() {
        return pokemonNumber;
    }

    public Move getMove() {
        return move;
    }

    public int getGeneration() {
        return generation;
    }

    public PokemonMoveLearnMethod getLearnMethod() {
        return learnMethod;
    }

    public Integer getLevelLearnedAt() {
        return levelLearnedAt;
    }
}
