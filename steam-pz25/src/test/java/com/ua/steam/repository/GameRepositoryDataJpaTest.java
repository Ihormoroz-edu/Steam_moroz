package com.ua.steam.repository;

import com.ua.steam.domain.Game;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class GameRepositoryDataJpaTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private GameJpaRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
        entityManager.flush();
    }

    @Test
    void searchFindsByWholeWordNotSubstring() {
        entityManager.persist(new Game(null, "Hollow Knight", "Team Cherry",
                new BigDecimal("14.99"), 2017, null, "Підземна пригода.", "Metroidvania"));
        entityManager.persist(new Game(null, "Knighthood", "Midoki",
                new BigDecimal("9.99"), 2020, null, "Пригода про лицарів.", "RPG"));
        entityManager.flush();

        List<Game> results = repository.searchFullText("knight");

        assertThat(results)
                .extracting(Game::getTitle)
                .containsExactly("Hollow Knight");
    }

    @Test
    void searchMultipleWordsNarrowsResults() {
        entityManager.persist(new Game(null, "The Witcher 3", "CD Projekt Red",
                new BigDecimal("39.99"), 2015, null, "Рольова гра з відкритим світом.", "RPG"));
        entityManager.persist(new Game(null, "Elden Ring", "FromSoftware",
                new BigDecimal("59.99"), 2022, null, "Action RPG з відкритим світом.", "RPG"));
        entityManager.flush();

        List<Game> results = repository.searchFullText("witcher світом");

        assertThat(results)
                .extracting(Game::getTitle)
                .containsExactly("The Witcher 3");
    }

    @Test
    void searchRanksTitleMatchHigherThanDescriptionMatch() {
        entityManager.persist(new Game(null, "Dark Fantasy", "Studio A",
                new BigDecimal("29.99"), 2021, null, "Історія про битву з dragon у горах.", "RPG"));
        entityManager.persist(new Game(null, "Dragon Age", "BioWare",
                new BigDecimal("19.99"), 2009, null, "Класична рольова пригода.", "RPG"));
        entityManager.flush();

        List<Game> results = repository.searchFullText("dragon");

        assertThat(results)
                .extracting(Game::getTitle)
                .containsExactly("Dragon Age", "Dark Fantasy");
    }

    @Test
    void pageReturnsRequestedSizeAndTotalElements() {
        for (int i = 1; i <= 25; i++) {
            entityManager.persist(new Game(
                    null,
                    "Game " + i,
                    "Studio " + i,
                    BigDecimal.valueOf(i * 10L).setScale(2),
                    2000 + i,
                    null,
                    "Опис " + i,
                    "Action"
            ));
        }
        entityManager.flush();

        Page<Game> page = repository.findAll(PageRequest.of(0, 10, Sort.by("price").ascending()));

        assertThat(page.getContent()).hasSize(10);
        assertThat(page.getTotalElements()).isEqualTo(25);
        assertThat(page.getTotalPages()).isEqualTo(3);
        assertThat(page.getContent().get(0).getTitle()).isEqualTo("Game 1");
        assertThat(page.getContent().get(9).getTitle()).isEqualTo("Game 10");
    }

    @Test
    void filterByGenreWithPaginationReturnsMatchingGames() {
        entityManager.persist(new Game(null, "Witcher 3", "CDPR", new BigDecimal("39.99"), 2015, null, null, "RPG"));
        entityManager.persist(new Game(null, "Elden Ring", "FromSoftware", new BigDecimal("59.99"), 2022, null, null, "RPG"));
        entityManager.persist(new Game(null, "Disco Elysium", "ZA/UM", new BigDecimal("19.99"), 2019, null, null, "RPG"));
        entityManager.persist(new Game(null, "Portal 2", "Valve", new BigDecimal("9.99"), 2011, null, null, "Puzzle"));
        entityManager.flush();

        Page<Game> page = repository.findByGenreContainingIgnoreCase(
                "rpg", PageRequest.of(0, 2, Sort.by("price").ascending()));

        assertThat(page.getContent())
                .extracting(Game::getTitle)
                .containsExactly("Disco Elysium", "Witcher 3");
        assertThat(page.getTotalElements()).isEqualTo(3);
        assertThat(page.getTotalPages()).isEqualTo(2);
    }
}
