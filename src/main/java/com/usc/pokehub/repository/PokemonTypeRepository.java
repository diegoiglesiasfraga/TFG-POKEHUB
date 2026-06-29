package com.usc.pokehub.repository;

import com.usc.pokehub.domain.PokemonType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PokemonTypeRepository extends JpaRepository<PokemonType, String> {
}
