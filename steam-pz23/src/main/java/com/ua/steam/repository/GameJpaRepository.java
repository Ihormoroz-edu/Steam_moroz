package com.ua.steam.repository;

import com.ua.steam.domain.Game;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface GameJpaRepository extends JpaRepository<Game, Long> {

    List<Game> findByGenreIgnoreCaseOrderByIdAsc(String genre);

    Page<Game> findByGenreContainingIgnoreCase(String genre, Pageable pageable);

    @Query(value = "SELECT * FROM games_budget ORDER BY price ASC, id ASC", nativeQuery = true)
    List<Game> findBudgetGames();

    @Query(value = "SELECT count_games_by_genre(:genre)", nativeQuery = true)
    long countByGenreFunction(@Param("genre") String genre);
}
