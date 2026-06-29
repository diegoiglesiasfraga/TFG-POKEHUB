package com.usc.pokehub.repository;

import com.usc.pokehub.domain.Pokemon;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface PokemonRepository extends JpaRepository<Pokemon, Integer>, JpaSpecificationExecutor<Pokemon> {

    List<Pokemon> findAllByOrderByNumberAsc(Pageable pageable);

    Optional<Pokemon> findBySlug(String slug);

    Optional<Pokemon> findFirstByNumberLessThanOrderByNumberDesc(int number);

    Optional<Pokemon> findFirstByNumberGreaterThanOrderByNumberAsc(int number);

    Optional<Pokemon> findFirstByOrderByNumberAsc();

    Optional<Pokemon> findFirstByOrderByNumberDesc();

    List<Pokemon> findByEvolutionFamilyIdOrderByEvolutionStageAscNumberAsc(Long evolutionFamilyId);

    long count();
}
