package com.usc.pokehub.web;

import com.usc.pokehub.domain.TcgCard;
import com.usc.pokehub.service.TcgCardService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Controller
public class TcgController {

    private static final String DEFAULT_SET_ID = "base1";
    private static final List<TcgSetOption> AVAILABLE_SETS = List.of(
            new TcgSetOption(DEFAULT_SET_ID, "Base Set")
    );

    private final TcgCardService tcgCardService;

    public TcgController(TcgCardService tcgCardService) {
        this.tcgCardService = tcgCardService;
    }

    @GetMapping("/pokemon-tcg")
    public String pokemonTcg(@RequestParam(required = false) String query,
                             @RequestParam(required = false) String setId,
                             Model model) {
        String sanitizedQuery = sanitizeQuery(query);
        String selectedSetId = sanitizeSetId(setId);
        List<TcgCard> cards = tcgCardService.findCards(sanitizedQuery, selectedSetId);

        model.addAttribute("cards", cards);
        model.addAttribute("query", sanitizedQuery);
        model.addAttribute("hasSearch", !sanitizedQuery.isBlank());
        model.addAttribute("selectedSetId", selectedSetId);
        model.addAttribute("selectedSetName", findSetName(selectedSetId));
        model.addAttribute("availableSets", AVAILABLE_SETS);

        return "pokemon-tcg";
    }

    @GetMapping("/pokemon-tcg/cartas/{slug}")
    public String tcgCardDetail(@PathVariable String slug, Model model) {
        TcgCard card = tcgCardService.findCardBySlug(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        model.addAttribute("card", card);

        return "tcg-card-detail";
    }

    private String sanitizeQuery(String query) {
        return query == null ? "" : query.trim();
    }

    private String sanitizeSetId(String setId) {
        String sanitizedSetId = sanitizeQuery(setId);

        return AVAILABLE_SETS.stream()
                .map(TcgSetOption::id)
                .filter(id -> id.equalsIgnoreCase(sanitizedSetId))
                .findFirst()
                .orElse(DEFAULT_SET_ID);
    }

    private String findSetName(String setId) {
        return AVAILABLE_SETS.stream()
                .filter(set -> set.id().equalsIgnoreCase(setId))
                .map(TcgSetOption::name)
                .findFirst()
                .orElse("Base Set");
    }

    public record TcgSetOption(String id, String name) {
    }
}
