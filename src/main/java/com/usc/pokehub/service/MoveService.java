package com.usc.pokehub.service;

import com.usc.pokehub.domain.Move;
import com.usc.pokehub.domain.MoveCategory;

import java.util.List;

public interface MoveService {

    List<Move> findMoves(String name);

    List<Move> findMoves(String name,
                         List<String> typeCodes,
                         List<MoveCategory> categories,
                         Integer minPower,
                         Integer maxPower,
                         Integer minAccuracy,
                         Integer maxAccuracy);
}
