package com.ua.steam.repository;

import com.ua.steam.domain.Game;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Profile("inmemory")
public class InMemoryGameRepository implements GameRepository {

    private static final BigDecimal BUDGET_LIMIT = new BigDecimal("20.00");

    private final Map<Long, Game> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public List<Game> findAll() {
        return storage.values().stream()
                .sorted(Comparator.comparing(Game::getId))
                .toList();
    }

    @Override
    public Page<Game> findAll(Pageable pageable) {
        return toPage(findAll(), pageable);
    }

    @Override
    public Optional<Game> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public boolean existsById(Long id) {
        return storage.containsKey(id);
    }

    @Override
    public Game save(Game game) {
        if (game.getId() == null) {
            game.setId(sequence.incrementAndGet());
        }
        storage.put(game.getId(), game);
        return game;
    }

    @Override
    public List<Game> findByGenre(String genre) {
        String normalized = genre.trim();
        return storage.values().stream()
                .filter(g -> g.getGenre() != null && normalized.equalsIgnoreCase(g.getGenre().trim()))
                .sorted(Comparator.comparing(Game::getId))
                .toList();
    }

    @Override
    public Page<Game> findByGenreContainingIgnoreCase(String genre, Pageable pageable) {
        String normalized = genre.trim().toLowerCase();
        List<Game> filtered = storage.values().stream()
                .filter(g -> g.getGenre() != null && g.getGenre().toLowerCase().contains(normalized))
                .sorted(Comparator.comparing(Game::getId))
                .toList();
        return toPage(filtered, pageable);
    }

    @Override
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }

    @Override
    public List<Game> findBudgetGames() {
        return storage.values().stream()
                .filter(g -> g.getPrice() != null && g.getPrice().compareTo(BUDGET_LIMIT) <= 0)
                .sorted(Comparator.comparing(Game::getPrice).thenComparing(Game::getId))
                .toList();
    }

    @Override
    public long countByGenreFunction(String genre) {
        return findByGenre(genre).size();
    }

    @Override
    public List<Game> searchFullText(String query) {
        String[] words = query.trim().toLowerCase().split("\\s+");
        return storage.values().stream()
                .filter(g -> {
                    String text = String.join(" ",
                            g.getTitle() == null ? "" : g.getTitle(),
                            g.getDeveloper() == null ? "" : g.getDeveloper(),
                            g.getGenre() == null ? "" : g.getGenre(),
                            g.getDescription() == null ? "" : g.getDescription()).toLowerCase();
                    for (String word : words) {
                        if (!text.contains(word)) {
                            return false;
                        }
                    }
                    return true;
                })
                .sorted(Comparator.comparing(Game::getId))
                .toList();
    }

    private Page<Game> toPage(List<Game> items, Pageable pageable) {
        int start = (int) pageable.getOffset();
        if (start >= items.size()) {
            return new PageImpl<>(List.of(), pageable, items.size());
        }
        int end = Math.min(start + pageable.getPageSize(), items.size());
        return new PageImpl<>(items.subList(start, end), pageable, items.size());
    }
}
