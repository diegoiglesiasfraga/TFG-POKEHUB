package com.usc.pokehub.service.impl;

import com.usc.pokehub.domain.Pokemon;
import com.usc.pokehub.repository.PokemonRepository;
import com.usc.pokehub.service.PokemonService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class DatabasePokemonService implements PokemonService {

    private static final int DEFAULT_INITIAL_LIMIT = 8;
    private static final int MAX_VISIBLE_LIMIT = 151;
    private static final int MAX_BATCH_LIMIT = 24;

    private final PokemonRepository pokemonRepository;

    public DatabasePokemonService(PokemonRepository pokemonRepository) {
        this.pokemonRepository = pokemonRepository;
    }

    @Override
    public List<Pokemon> findVisiblePokemon(int limit) {
        int sanitizedLimit = Math.max(DEFAULT_INITIAL_LIMIT, Math.min(limit, MAX_VISIBLE_LIMIT));
        return pokemonRepository.findAllByOrderByNumberAsc(PageRequest.of(0, sanitizedLimit));
    }

    @Override
    public List<Pokemon> findPokemonBatch(int offset, int limit) {
        int sanitizedOffset = Math.max(0, offset);
        int sanitizedLimit = Math.max(1, Math.min(limit, MAX_BATCH_LIMIT));

        int page = sanitizedOffset / sanitizedLimit;

        return pokemonRepository.findAllByOrderByNumberAsc(PageRequest.of(page, sanitizedLimit));
    }

    @Override
    public List<Pokemon> findAllPokemon() {
        return pokemonRepository.findAll(Sort.by(Sort.Direction.ASC, "number"));
    }

    @Override
    public List<Pokemon> findPokemon(String query, List<String> typeCodes, String ability) {
        String sanitizedQuery = sanitizeText(query);
        List<String> sanitizedTypeCodes = sanitizeTypeCodes(typeCodes);
        String sanitizedAbility = sanitizeText(ability);

        Specification<Pokemon> specification = Specification.where(hasQuery(sanitizedQuery))
                .and(hasAnyType(sanitizedTypeCodes))
                .and(hasAbility(sanitizedAbility));

        return pokemonRepository.findAll(specification, Sort.by(Sort.Direction.ASC, "number"));
    }

    @Override
    public Optional<Pokemon> findPokemonBySlug(String slug) {
        return pokemonRepository.findBySlug(slug);
    }

    @Override
    public Optional<Pokemon> findPokemonByNumber(int number) {
        return pokemonRepository.findById(number);
    }

    @Override
    public Optional<Pokemon> findPreviousPokemon(int pokedexNumber) {
        return pokemonRepository.findFirstByNumberLessThanOrderByNumberDesc(pokedexNumber)
                .or(() -> pokemonRepository.findFirstByOrderByNumberDesc());
    }

    @Override
    public Optional<Pokemon> findNextPokemon(int pokedexNumber) {
        return pokemonRepository.findFirstByNumberGreaterThanOrderByNumberAsc(pokedexNumber)
                .or(() -> pokemonRepository.findFirstByOrderByNumberAsc());
    }

    @Override
    public List<Pokemon> findEvolutionFamilyMembers(Pokemon pokemon) {
        if (pokemon.getEvolutionFamilyId() == null) {
            return List.of(pokemon);
        }

        List<Pokemon> familyMembers = pokemonRepository
                .findByEvolutionFamilyIdOrderByEvolutionStageAscNumberAsc(pokemon.getEvolutionFamilyId());

        return familyMembers.isEmpty() ? List.of(pokemon) : familyMembers;
    }

    @Override
    public long countPokemon() {
        return pokemonRepository.count();
    }

    private Specification<Pokemon> hasQuery(String query) {
        if (query == null || query.isBlank()) {
            return noFilter();
        }

        return (root, criteriaQuery, criteriaBuilder) -> {
            String loweredQuery = query.toLowerCase(Locale.ROOT);
            Predicate nameMatches = criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("name")),
                    loweredQuery + "%"
            );

            if (query.chars().allMatch(Character::isDigit)) {
                try {
                    int pokedexNumber = Integer.parseInt(query);
                    Predicate numberMatches = criteriaBuilder.equal(root.get("number"), pokedexNumber);
                    return criteriaBuilder.or(nameMatches, numberMatches);
                } catch (NumberFormatException ignored) {
                    return nameMatches;
                }
            }

            return nameMatches;
        };
    }

    private Specification<Pokemon> hasAnyType(List<String> typeCodes) {
        if (typeCodes == null || typeCodes.isEmpty()) {
            return noFilter();
        }

        return (root, criteriaQuery, criteriaBuilder) -> {
            if (criteriaQuery != null) {
                criteriaQuery.distinct(true);
            }

            Join<Object, Object> primaryType = root.join("primaryType");
            Join<Object, Object> secondaryType = root.join("secondaryType", JoinType.LEFT);

            return criteriaBuilder.or(
                    primaryType.get("code").in(typeCodes),
                    secondaryType.get("code").in(typeCodes)
            );
        };
    }

    private Specification<Pokemon> hasAbility(String ability) {
        if (ability == null || ability.isBlank()) {
            return noFilter();
        }

        return (root, criteriaQuery, criteriaBuilder) -> {
            String loweredAbility = ability.toLowerCase(Locale.ROOT);
            String abilityPrefix = loweredAbility + "%";
            String secondaryAbilityPrefix = "%, " + loweredAbility + "%";

            Predicate mainAbilityMatches = criteriaBuilder.like(
                    criteriaBuilder.lower(criteriaBuilder.coalesce(root.get("abilities"), "")),
                    abilityPrefix
            );

            Predicate secondaryAbilityMatches = criteriaBuilder.like(
                    criteriaBuilder.lower(criteriaBuilder.coalesce(root.get("abilities"), "")),
                    secondaryAbilityPrefix
            );

            Predicate hiddenAbilityMatches = criteriaBuilder.like(
                    criteriaBuilder.lower(criteriaBuilder.coalesce(root.get("hiddenAbility"), "")),
                    abilityPrefix
            );

            return criteriaBuilder.or(mainAbilityMatches, secondaryAbilityMatches, hiddenAbilityMatches);
        };
    }

    private String sanitizeText(String value) {
        return value == null ? "" : value.trim();
    }

    private List<String> sanitizeTypeCodes(List<String> typeCodes) {
        if (typeCodes == null) {
            return List.of();
        }

        return typeCodes.stream()
                .filter(typeCode -> typeCode != null && !typeCode.isBlank())
                .map(typeCode -> typeCode.trim().toUpperCase(Locale.ROOT))
                .distinct()
                .toList();
    }

    private Specification<Pokemon> noFilter() {
        return (root, criteriaQuery, criteriaBuilder) -> criteriaBuilder.conjunction();
    }
}
