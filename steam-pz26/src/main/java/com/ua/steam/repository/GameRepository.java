package com.ua.steam.repository;

import com.ua.steam.domain.Game;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface GameRepository {

    List<Game> findAll();

    Page<Game> findAll(Pageable pageable);

    Optional<Game> findById(Long id);

    boolean existsById(Long id);

    Game save(Game game);

    List<Game> findByGenre(String genre);

    Page<Game> findByGenreContainingIgnoreCase(String genre, Pageable pageable);

    boolean deleteById(Long id);

    List<Game> findBudgetGames();

    long countByGenreFunction(String genre);

    List<Game> searchFullText(String query);
}
