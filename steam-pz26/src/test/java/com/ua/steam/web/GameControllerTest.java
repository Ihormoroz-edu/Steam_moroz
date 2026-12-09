package com.ua.steam.web;

import com.ua.steam.exception.GameNotFoundException;
import com.ua.steam.service.GameService;
import com.ua.steam.web.dto.GameCardDto;
import com.ua.steam.web.dto.GameDetailDto;
import com.ua.steam.web.dto.GameRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GameController.class)
class GameControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GameService gameService;

    @Test
    void listReturns200AndCardDtos() throws Exception {
        List<GameCardDto> cards = List.of(
                new GameCardDto(1L, "The Witcher 3: Wild Hunt", "CD Projekt Red", new BigDecimal("39.99"), "/covers/witcher3.jpg"),
                new GameCardDto(2L, "Hades", "Supergiant Games", new BigDecimal("24.99"), "/covers/hades.jpg")
        );
        when(gameService.findAll(null)).thenReturn(cards);

        mockMvc.perform(get("/api/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("The Witcher 3: Wild Hunt"))
                .andExpect(jsonPath("$[1].developer").value("Supergiant Games"));

        verify(gameService).findAll(null);
    }

    @Test
    void listWithGenrePassesFilterToService() throws Exception {
        List<GameCardDto> cards = List.of(
                new GameCardDto(1L, "The Witcher 3: Wild Hunt", "CD Projekt Red", new BigDecimal("39.99"), "/covers/witcher3.jpg")
        );
        when(gameService.findAll("RPG")).thenReturn(cards);

        mockMvc.perform(get("/api/games").param("genre", "RPG"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("The Witcher 3: Wild Hunt"));

        verify(gameService).findAll("RPG");
    }

    @Test
    void getOneReturns200AndDetailDto() throws Exception {
        GameDetailDto detail = new GameDetailDto(
                1L, "The Witcher 3: Wild Hunt", "CD Projekt Red", new BigDecimal("39.99"),
                2015, "/covers/witcher3.jpg", "Рольова гра з відкритим світом.", "RPG"
        );
        when(gameService.findById(1L)).thenReturn(detail);

        mockMvc.perform(get("/api/games/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("The Witcher 3: Wild Hunt"))
                .andExpect(jsonPath("$.genre").value("RPG"))
                .andExpect(jsonPath("$.releaseYear").value(2015));
    }

    @Test
    void getOneNotFoundReturns404WithStructuredErrorResponse() throws Exception {
        when(gameService.findById(999L)).thenThrow(new GameNotFoundException(999L));

        mockMvc.perform(get("/api/games/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Гру з id=999 не знайдено"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details", empty()));
    }

    @Test
    void createValidRequestReturns201AndCreatedGame() throws Exception {
        GameDetailDto created = new GameDetailDto(
                6L, "Hollow Knight", "Team Cherry", new BigDecimal("14.99"),
                2017, "/covers/hollow-knight.jpg", "Підземна пригода.", "Metroidvania"
        );
        when(gameService.create(any(GameRequest.class))).thenReturn(created);

        String json = """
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
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(6))
                .andExpect(jsonPath("$.title").value("Hollow Knight"))
                .andExpect(jsonPath("$.genre").value("Metroidvania"));
    }

    @Test
    void createInvalidRequestReturns400WithValidationDetails() throws Exception {
        String invalidJson = """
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
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Помилка валідації запиту"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details", hasSize(2)))
                .andExpect(jsonPath("$.details", hasItem(containsString("title"))))
                .andExpect(jsonPath("$.details", hasItem(containsString("price"))));

        verifyNoInteractions(gameService);
    }

    @Test
    void createMalformedJsonReturns400WithStructuredErrorResponse() throws Exception {
        mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{broken-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.details").isArray());

        verifyNoInteractions(gameService);
    }

    @Test
    void updateExistingReturns200AndUpdatedDetail() throws Exception {
        GameDetailDto updated = new GameDetailDto(
                1L, "The Witcher 3: Complete Edition", "CD Projekt Red", new BigDecimal("49.99"),
                2015, "/covers/witcher3-complete.jpg", "Повне видання.", "RPG"
        );
        when(gameService.update(eq(1L), any(GameRequest.class))).thenReturn(updated);

        String json = """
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
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("The Witcher 3: Complete Edition"))
                .andExpect(jsonPath("$.price").value(49.99));
    }

    @Test
    void updateNotFoundReturns404WithStructuredErrorResponse() throws Exception {
        when(gameService.update(eq(999L), any(GameRequest.class)))
                .thenThrow(new GameNotFoundException(999L));

        String json = """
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
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Гру з id=999 не знайдено"))
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void updateInvalidRequestReturns400WithValidationDetails() throws Exception {
        String invalidJson = """
                {
                  "title": "",
                  "developer": "",
                  "price": 0,
                  "releaseYear": -2020,
                  "genre": ""
                }
                """;

        mockMvc.perform(put("/api/games/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details", hasSize(5)));

        verifyNoInteractions(gameService);
    }

    @Test
    void deleteExistingReturns204() throws Exception {
        doNothing().when(gameService).delete(2L);

        mockMvc.perform(delete("/api/games/2"))
                .andExpect(status().isNoContent());

        verify(gameService).delete(2L);
    }

    @Test
    void deleteNotFoundReturns404WithStructuredErrorResponse() throws Exception {
        doThrow(new GameNotFoundException(999L)).when(gameService).delete(999L);

        mockMvc.perform(delete("/api/games/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Гру з id=999 не знайдено"))
                .andExpect(jsonPath("$.details").isArray());
    }
}
