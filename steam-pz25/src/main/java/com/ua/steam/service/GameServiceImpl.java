package com.ua.steam.service;

import com.ua.steam.domain.Game;
import com.ua.steam.exception.GameNotFoundException;
import com.ua.steam.repository.GameRepository;
import com.ua.steam.service.mapper.GameMapper;
import com.ua.steam.web.dto.GameCardDto;
import com.ua.steam.web.dto.GameDetailDto;
import com.ua.steam.web.dto.GameRequest;
import com.ua.steam.web.dto.PageDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GameServiceImpl implements GameService {

    private final GameRepository repository;
    private final GameMapper mapper;

    public GameServiceImpl(GameRepository repository, GameMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<GameCardDto> findAll(String genre) {
        List<Game> games = (genre == null || genre.isBlank())
                ? repository.findAll()
                : repository.findByGenre(genre);
        return games.stream().map(mapper::toCard).toList();
    }

    @Override
    public PageDto<GameCardDto> findPage(String genre, Pageable pageable) {
        Page<Game> gamesPage = (genre == null || genre.isBlank())
                ? repository.findAll(pageable)
                : repository.findByGenreContainingIgnoreCase(genre, pageable);
        return PageDto.from(gamesPage.map(mapper::toCard));
    }

    @Override
    public GameDetailDto findById(Long id) {
        Game game = repository.findById(id)
                .orElseThrow(() -> new GameNotFoundException(id));
        return mapper.toDetail(game);
    }

    @Override
    public GameDetailDto create(GameRequest request) {
        Game game = mapper.toDomain(request);
        game.setId(null);
        return mapper.toDetail(repository.save(game));
    }

    @Override
    public GameDetailDto update(Long id, GameRequest request) {
        repository.findById(id).orElseThrow(() -> new GameNotFoundException(id));
        Game game = mapper.toDomain(request);
        game.setId(id);
        return mapper.toDetail(repository.save(game));
    }

    @Override
    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new GameNotFoundException(id);
        }
    }

    @Override
    public List<GameCardDto> findBudgetGames() {
        return repository.findBudgetGames().stream()
                .map(mapper::toCard)
                .toList();
    }

    @Override
    public long countByGenre(String genre) {
        return repository.countByGenreFunction(genre);
    }

    @Override
    public List<GameCardDto> search(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        return repository.searchFullText(query).stream()
                .map(mapper::toCard)
                .toList();
    }
}
