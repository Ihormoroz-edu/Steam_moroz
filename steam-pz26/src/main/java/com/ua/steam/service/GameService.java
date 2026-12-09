package com.ua.steam.service;

import com.ua.steam.web.dto.GameCardDto;
import com.ua.steam.web.dto.GameDetailDto;
import com.ua.steam.web.dto.GameRequest;
import com.ua.steam.web.dto.PageDto;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface GameService {

    List<GameCardDto> findAll(String genre);

    PageDto<GameCardDto> findPage(String genre, Pageable pageable);

    GameDetailDto findById(Long id);

    GameDetailDto create(GameRequest request);

    GameDetailDto update(Long id, GameRequest request);

    void delete(Long id);

    List<GameCardDto> findBudgetGames();

    long countByGenre(String genre);

    List<GameCardDto> search(String query);
}
