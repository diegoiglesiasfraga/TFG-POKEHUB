package com.usc.pokehub.service;

import com.usc.pokehub.domain.TcgCard;

import java.util.List;
import java.util.Optional;

public interface TcgCardService {

    List<TcgCard> findCards(String query, String setId);

    Optional<TcgCard> findCardBySlug(String slug);
}
