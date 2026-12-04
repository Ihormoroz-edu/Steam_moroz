package com.ua.steam;

import com.jayway.jsonpath.JsonPath;
import com.ua.steam.domain.Game;
import com.ua.steam.repository.GameJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
class GamePostgresIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GameJpaRepository jpaRepository;

    @BeforeEach
    void cleanDatabase() {
        jpaRepository.deleteAll();
    }

    @Test
    void crudLifecycleWorksWithPostgres() throws Exception {
        String createBody = """
                {
                  "title": "Hollow Knight",
                  "developer": "Team Cherry",
                  "price": 14.99,
                  "releaseYear": 2017,
                  "genre": "Metroidvania",
                  "coverUrl": "/covers/hk.jpg",
                  "description": "Підземна пригода."
                }
                """;

        String createdResponse = mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Hollow Knight"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Integer id = JsonPath.read(createdResponse, "$.id");

        mockMvc.perform(get("/api/games/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Hollow Knight"))
                .andExpect(jsonPath("$.price").value(14.99));

        String updateBody = """
                {
                  "title": "Hollow Knight: Voidheart",
                  "developer": "Team Cherry",
                  "price": 19.99,
                  "releaseYear": 2018,
                  "genre": "Metroidvania",
                  "coverUrl": "/covers/hk.jpg",
                  "description": "Оновлене видання."
                }
                """;

        mockMvc.perform(put("/api/games/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Hollow Knight: Voidheart"))
                .andExpect(jsonPath("$.price").value(19.99));

        mockMvc.perform(delete("/api/games/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/games/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void paginationAndSortingReturnsExpectedPages() throws Exception {
        for (int i = 1; i <= 25; i++) {
            jpaRepository.save(new Game(
                    null,
                    "Game " + i,
                    "Studio " + i,
                    BigDecimal.valueOf(i * 10L).setScale(2),
                    2000 + i,
                    "/covers/g" + i + ".jpg",
                    "Опис " + i,
                    i % 2 == 0 ? "RPG" : "Action"
            ));
        }

        mockMvc.perform(get("/api/games/page")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "price,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(10)))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(25))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.content[0].title").value("Game 1"))
                .andExpect(jsonPath("$.content[9].title").value("Game 10"));

        mockMvc.perform(get("/api/games/page")
                        .param("page", "2")
                        .param("size", "10")
                        .param("sort", "price,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(5)))
                .andExpect(jsonPath("$.page").value(2))
                .andExpect(jsonPath("$.totalElements").value(25))
                .andExpect(jsonPath("$.content[0].title").value("Game 21"));

        mockMvc.perform(get("/api/games/page")
                        .param("page", "0")
                        .param("size", "5")
                        .param("sort", "price,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Game 25"))
                .andExpect(jsonPath("$.content[0].price").value(250.00));
    }

    @Test
    void paginationWithGenreFilterReturnsFilteredPage() throws Exception {
        jpaRepository.save(new Game(null, "Witcher 3", "CDPR", new BigDecimal("39.99"), 2015, null, null, "RPG"));
        jpaRepository.save(new Game(null, "Elden Ring", "FromSoftware", new BigDecimal("59.99"), 2022, null, null, "RPG"));
        jpaRepository.save(new Game(null, "Disco Elysium", "ZA/UM", new BigDecimal("19.99"), 2019, null, null, "RPG"));
        jpaRepository.save(new Game(null, "Portal 2", "Valve", new BigDecimal("9.99"), 2011, null, null, "Puzzle"));

        mockMvc.perform(get("/api/games/page")
                        .param("genre", "rpg")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sort", "price,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content[0].title").value("Disco Elysium"))
                .andExpect(jsonPath("$.content[1].title").value("Witcher 3"));
    }

    @Test
    void budgetViewReturnsOnlyGamesUpTo20() throws Exception {
        jpaRepository.save(new Game(null, "Portal 2", "Valve", new BigDecimal("9.99"), 2011, null, null, "Puzzle"));
        jpaRepository.save(new Game(null, "Celeste", "Maddy", new BigDecimal("20.00"), 2018, null, null, "Platformer"));
        jpaRepository.save(new Game(null, "Elden Ring", "FromSoftware", new BigDecimal("59.99"), 2022, null, null, "RPG"));

        mockMvc.perform(get("/api/games/budget"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title").value("Portal 2"))
                .andExpect(jsonPath("$[1].title").value("Celeste"));
    }

    @Test
    void countByGenreStoredFunctionReturnsExactCount() throws Exception {
        jpaRepository.save(new Game(null, "Witcher 3", "CDPR", new BigDecimal("39.99"), 2015, null, null, "RPG"));
        jpaRepository.save(new Game(null, "Elden Ring", "FromSoftware", new BigDecimal("59.99"), 2022, null, null, "RPG"));
        jpaRepository.save(new Game(null, "Portal 2", "Valve", new BigDecimal("9.99"), 2011, null, null, "Puzzle"));

        mockMvc.perform(get("/api/games/count").param("genre", "rpg"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.genre").value("rpg"))
                .andExpect(jsonPath("$.count").value(2));
    }

    @Test
    void searchEndpointReturnsRankedMatches() throws Exception {
        jpaRepository.save(new Game(null, "Dark Fantasy", "Studio A", new BigDecimal("29.99"), 2021, null, "Гра про dragon.", "RPG"));
        jpaRepository.save(new Game(null, "Dragon Age", "BioWare", new BigDecimal("19.99"), 2009, null, "Класична RPG.", "RPG"));
        jpaRepository.save(new Game(null, "Portal 2", "Valve", new BigDecimal("9.99"), 2011, null, "Головоломка.", "Puzzle"));

        mockMvc.perform(get("/api/games/search").param("q", "dragon"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title").value("Dragon Age"))
                .andExpect(jsonPath("$[1].title").value("Dark Fantasy"));
    }
}
