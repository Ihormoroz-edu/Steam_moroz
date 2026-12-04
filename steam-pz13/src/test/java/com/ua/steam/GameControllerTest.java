package com.ua.steam;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class GameControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listReturnsSeededGamesAsCardDtos() throws Exception {
        mockMvc.perform(get("/api/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].title", is("The Witcher 3: Wild Hunt")))
                .andExpect(jsonPath("$[0].description").doesNotExist());
    }

    @Test
    void listFiltersByGenreCaseInsensitive() throws Exception {
        mockMvc.perform(get("/api/games").param("genre", "rpg"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("The Witcher 3: Wild Hunt")));
    }

    @Test
    void getOneReturnsDetailDto() throws Exception {
        mockMvc.perform(get("/api/games/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.title", is("The Witcher 3: Wild Hunt")))
                .andExpect(jsonPath("$.genre", is("RPG")))
                .andExpect(jsonPath("$.releaseYear", is(2015)))
                .andExpect(jsonPath("$.description", not(emptyOrNullString())));
    }

    @Test
    void getOneNotFoundReturns404() throws Exception {
        mockMvc.perform(get("/api/games/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createValidGameReturns201() throws Exception {
        String body = """
                {
                  "title": "Hollow Knight",
                  "developer": "Team Cherry",
                  "price": 14.99,
                  "releaseYear": 2017,
                  "genre": "Metroidvania",
                  "coverUrl": "/covers/hollow-knight.jpg",
                  "description": "Підземна пригода."
                }
                """;

        mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(6)))
                .andExpect(jsonPath("$.title", is("Hollow Knight")))
                .andExpect(jsonPath("$.genre", is("Metroidvania")));
    }

    @Test
    void createInvalidGameReturns400() throws Exception {
        String invalidBody = """
                {
                  "title": "   ",
                  "developer": "Team Cherry",
                  "price": -5.00,
                  "releaseYear": 2017,
                  "genre": "Metroidvania"
                }
                """;

        mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateExistingGameReturns200() throws Exception {
        String body = """
                {
                  "title": "The Witcher 3: Complete Edition",
                  "developer": "CD Projekt Red",
                  "price": 49.99,
                  "releaseYear": 2015,
                  "genre": "RPG",
                  "coverUrl": "/covers/witcher3-complete.jpg",
                  "description": "Повне видання."
                }
                """;

        mockMvc.perform(put("/api/games/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.title", is("The Witcher 3: Complete Edition")))
                .andExpect(jsonPath("$.price", is(49.99)));
    }

    @Test
    void updateNotFoundReturns404() throws Exception {
        String body = """
                {
                  "title": "Unknown",
                  "developer": "Studio",
                  "price": 19.99,
                  "releaseYear": 2024,
                  "genre": "RPG"
                }
                """;

        mockMvc.perform(put("/api/games/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateInvalidGameReturns400() throws Exception {
        String invalidBody = """
                {
                  "title": "",
                  "developer": "CD Projekt Red",
                  "price": 0,
                  "releaseYear": -1,
                  "genre": ""
                }
                """;

        mockMvc.perform(put("/api/games/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteExistingGameReturns204AndRemovesIt() throws Exception {
        mockMvc.perform(delete("/api/games/2"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/games/2"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteNotFoundReturns404() throws Exception {
        mockMvc.perform(delete("/api/games/999"))
                .andExpect(status().isNotFound());
    }
}
