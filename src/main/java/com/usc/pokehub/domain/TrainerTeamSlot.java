package com.usc.pokehub.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "trainer_team_slot")
public class TrainerTeamSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private TrainerUser user;

    @Column(name = "slot_number", nullable = false)
    private int slotNumber;

    @Column(name = "pokemon_number", nullable = false)
    private int pokemonNumber;

    protected TrainerTeamSlot() {
    }

    public TrainerTeamSlot(TrainerUser user, int slotNumber, int pokemonNumber) {
        this.user = user;
        this.slotNumber = slotNumber;
        this.pokemonNumber = pokemonNumber;
    }

    public Long getId() {
        return id;
    }

    public TrainerUser getUser() {
        return user;
    }

    public int getSlotNumber() {
        return slotNumber;
    }

    public int getPokemonNumber() {
        return pokemonNumber;
    }

    public void changePokemonNumber(int pokemonNumber) {
        this.pokemonNumber = pokemonNumber;
    }
}
