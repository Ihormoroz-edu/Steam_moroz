package com.ua.steam;

import com.jayway.jsonpath.JsonPath;
import com.ua.steam.domain.Game;
import com.ua.steam.repository.GameJpaRepository;
import com.ua.steam.repository.GameReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.Random.class)
class GameReviewApiIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GameJpaRepository gameJpaRepository;

    @Autowired
    private GameReviewRepository reviewRepository;

    @BeforeEach
    void cleanDatabases() {
        reviewRepository.deleteAll();
        gameJpaRepository.deleteAll();
    }

    @Test
    void addAndListRoundTripReturnsNewestFirst() throws Exception {
        Game game = saveSampleGame("The Witcher 3");

        String firstReview = """
                {
                  "nickname": "GeraltFan",
                  "recommended": true,
                  "hoursPlayed": 120,
                  "text": "Чудовий сюжет і музика."
                }
                """;
        String secondReview = """
                {
                  "nickname": "RoachRider",
                  "recommended": true,
                  "hoursPlayed": 45,
                  "text": "Найкраща RPG, у яку грав."
                }
                """;

        mockMvc.perform(post("/api/games/{id}/reviews", game.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstReview))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isString())
                .andExpect(jsonPath("$.gameId").value(game.getId()))
                .andExpect(jsonPath("$.nickname").value("GeraltFan"));

        Thread.sleep(20);

        mockMvc.perform(post("/api/games/{id}/reviews", game.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(secondReview))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nickname").value("RoachRider"));

        mockMvc.perform(get("/api/games/{id}/reviews", game.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nickname").value("RoachRider"))
                .andExpect(jsonPath("$[1].nickname").value("GeraltFan"));
    }

    @Test
    void filterByRecommendedReturnsOnlyMatchingReviews() throws Exception {
        Game game = saveSampleGame("Cyberpunk 2077");

        mockMvc.perform(post("/api/games/{id}/reviews", game.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nickname": "PlayerOne",
                                  "recommended": true,
                                  "hoursPlayed": 80,
                                  "text": "Після патчів гра супер."
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/games/{id}/reviews", game.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nickname": "Critic99",
                                  "recommended": false,
                                  "hoursPlayed": 5,
                                  "text": "Не зайшов сеттінг."
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/games/{id}/reviews", game.getId())
                        .param("recommended", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nickname").value("PlayerOne"))
                .andExpect(jsonPath("$[0].recommended").value(true));
    }

    @Test
    void addReviewToMissingGameReturns404AndDoesNotSaveInMongo() throws Exception {
        String body = """
                {
                  "nickname": "GhostPlayer",
                  "recommended": true,
                  "hoursPlayed": 10,
                  "text": "Відгук до неіснуючої гри."
                }
                """;

        mockMvc.perform(post("/api/games/99999/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        assertThat(reviewRepository.count()).isZero();
    }

    @Test
    void addInvalidReviewReturns400WithDetails() throws Exception {
        Game game = saveSampleGame("Hades");

        String invalidBody = """
                {
                  "nickname": "",
                  "recommended": true,
                  "hoursPlayed": -3,
                  "text": "   "
                }
                """;

        mockMvc.perform(post("/api/games/{id}/reviews", game.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details", hasSize(3)));

        assertThat(reviewRepository.count()).isZero();
    }

    @Test
    void deleteReviewRemovesItAndMissingReturns404() throws Exception {
        Game game = saveSampleGame("Portal 2");

        String response = mockMvc.perform(post("/api/games/{id}/reviews", game.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nickname": "Chell",
                                  "recommended": true,
                                  "hoursPlayed": 18,
                                  "text": "Геніальні головоломки."
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String reviewId = JsonPath.read(response, "$.id");

        mockMvc.perform(delete("/api/reviews/{reviewId}", reviewId))
                .andExpect(status().isNoContent());

        assertThat(reviewRepository.existsById(reviewId)).isFalse();

        mockMvc.perform(delete("/api/reviews/{reviewId}", reviewId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void nestedRepliesAndQueryByReplyAuthorWork() throws Exception {
        Game game = saveSampleGame("Hollow Knight");

        String created = mockMvc.perform(post("/api/games/{id}/reviews", game.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nickname": "KnightPlayer",
                                  "recommended": true,
                                  "hoursPlayed": 60,
                                  "text": "Складні боси, але дуже атмосферно."
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String reviewId = JsonPath.read(created, "$.id");

        mockMvc.perform(post("/api/reviews/{reviewId}/replies", reviewId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nickname": "HornetFan",
                                  "text": "Повністю згоден, саундтрек топ!"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.replies", hasSize(1)))
                .andExpect(jsonPath("$.replies[0].nickname").value("HornetFan"));

        mockMvc.perform(get("/api/reviews/by-reply-author")
                        .param("nickname", "hornetfan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(reviewId))
                .andExpect(jsonPath("$[0].replies[0].nickname").value("HornetFan"));
    }

    private Game saveSampleGame(String title) {
        return gameJpaRepository.save(new Game(
                null, title, "Studio", new BigDecimal("29.99"),
                2020, "/covers/sample.jpg", "Опис гри", "RPG"
        ));
    }
}
