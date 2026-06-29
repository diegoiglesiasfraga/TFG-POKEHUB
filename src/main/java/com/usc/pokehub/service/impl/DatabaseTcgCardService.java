package com.usc.pokehub.service.impl;

import com.usc.pokehub.domain.Pokemon;
import com.usc.pokehub.domain.TcgCard;
import com.usc.pokehub.repository.TcgCardRepository;
import com.usc.pokehub.service.TcgCardService;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class DatabaseTcgCardService implements TcgCardService {

    private final TcgCardRepository tcgCardRepository;

    public DatabaseTcgCardService(TcgCardRepository tcgCardRepository) {
        this.tcgCardRepository = tcgCardRepository;
    }

    @Override
    public List<TcgCard> findCards(String query, String setId) {
        String sanitizedQuery = sanitizeQuery(query);
        String sanitizedSetId = sanitizeQuery(setId);
        List<TcgCard> cards = tcgCardRepository.findAllByOrderByDisplayOrderAsc();

        String normalizedQuery = normalize(sanitizedQuery);
        return cards.stream()
                .filter(card -> sanitizedSetId.isBlank() || card.getSetId().equalsIgnoreCase(sanitizedSetId))
                .filter(card -> normalizedQuery.isBlank() || matchesQuery(card, normalizedQuery))
                .toList();
    }

    @Override
    public Optional<TcgCard> findCardBySlug(String slug) {
        return tcgCardRepository.findBySlug(slug);
    }

    private boolean matchesQuery(TcgCard card, String query) {
        Pokemon pokemon = card.getPokemon();

        return normalize(card.getName()).contains(query)
                || (pokemon != null && normalize(pokemon.getName()).contains(query));
    }

    private String sanitizeQuery(String query) {
        return query == null ? "" : query.trim();
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }

        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");

        return normalized.toLowerCase(Locale.ROOT);
    }
}
