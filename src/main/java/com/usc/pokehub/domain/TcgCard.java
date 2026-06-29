package com.usc.pokehub.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name = "tcg_card")
public class TcgCard {

    @Id
    @Column(length = 50)
    private String id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, unique = true, length = 140)
    private String slug;

    @Column(name = "image_path", nullable = false, length = 255)
    private String imagePath;

    @Column(name = "set_id", nullable = false, length = 50)
    private String setId;

    @Column(name = "set_name", nullable = false, length = 120)
    private String setName;

    @Column(name = "card_number", nullable = false, length = 20)
    private String cardNumber;

    @Column(length = 80)
    private String rarity;

    @Column(length = 120)
    private String artist;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "pokemon_number")
    private Pokemon pokemon;

    protected TcgCard() {
    }

    public String getId() {
        return id;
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

    public String getSetId() {
        return setId;
    }

    public String getSetName() {
        return setName;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public String getRarity() {
        return rarity;
    }

    public String getArtist() {
        return artist;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public Pokemon getPokemon() {
        return pokemon;
    }

    @Transient
    public String getDetailPath() {
        return "/pokemon-tcg/cartas/" + slug;
    }

    @Transient
    public boolean hasPokemonDetail() {
        return pokemon != null;
    }

    @Transient
    public String getSetCardLabel() {
        return getDisplaySetName() + " #" + cardNumber;
    }

    @Transient
    public String getDisplaySetName() {
        if ("base1".equalsIgnoreCase(setId) && "Base".equalsIgnoreCase(setName)) {
            return "Base Set";
        }

        return setName;
    }
}
