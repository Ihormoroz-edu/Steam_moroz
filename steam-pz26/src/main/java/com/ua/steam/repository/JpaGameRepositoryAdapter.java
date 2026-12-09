package com.ua.steam.repository;

import com.ua.steam.domain.Game;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class JpaGameRepositoryAdapter implements GameRepository {

    private final GameJpaRepository jpaRepository;

    public JpaGameRepositoryAdapter(GameJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Game> findAll() {
        return jpaRepository.findAll(Sort.by("id"));
    }

    @Override
    public Page<Game> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    public Optional<Game> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public Game save(Game game) {
        return jpaRepository.save(game);
    }

    @Override
    public List<Game> findByGenre(String genre) {
        return jpaRepository.findByGenreIgnoreCaseOrderByIdAsc(genre.trim());
    }

    @Override
    public Page<Game> findByGenreContainingIgnoreCase(String genre, Pageable pageable) {
        return jpaRepository.findByGenreContainingIgnoreCase(genre.trim(), pageable);
    }

    @Override
    public boolean deleteById(Long id) {
        if (!jpaRepository.existsById(id)) {
            return false;
        }
        jpaRepository.deleteById(id);
        return true;
    }

    @Override
    public List<Game> findBudgetGames() {
        return jpaRepository.findBudgetGames();
    }

    @Override
    public long countByGenreFunction(String genre) {
        return jpaRepository.countByGenreFunction(genre.trim());
    }

    @Override
    public List<Game> searchFullText(String query) {
        return jpaRepository.searchFullText(query.trim());
    }
}
