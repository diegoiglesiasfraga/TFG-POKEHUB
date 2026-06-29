package com.usc.pokehub.repository;

import com.usc.pokehub.domain.Move;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface MoveRepository extends JpaRepository<Move, Long>, JpaSpecificationExecutor<Move> {

    List<Move> findAllByOrderByNameAsc();

    List<Move> findByNameContainingIgnoreCaseOrderByNameAsc(String name);
}
