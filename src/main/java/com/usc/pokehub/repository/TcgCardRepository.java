package com.usc.pokehub.repository;

import com.usc.pokehub.domain.TcgCard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TcgCardRepository extends JpaRepository<TcgCard, String> {

    List<TcgCard> findAllByOrderByDisplayOrderAsc();

    Optional<TcgCard> findBySlug(String slug);
}
