package com.ua.steam.web;

import com.ua.steam.service.GameReviewService;
import com.ua.steam.web.dto.GameReviewDto;
import com.ua.steam.web.dto.GameReviewRequest;
import com.ua.steam.web.dto.ReviewReplyRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class GameReviewController {

    private final GameReviewService reviewService;

    public GameReviewController(GameReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/games/{gameId}/reviews")
    public List<GameReviewDto> listByGame(
            @PathVariable Long gameId,
            @RequestParam(required = false) Boolean recommended) {
        return reviewService.listByGame(gameId, recommended);
    }

    @PostMapping("/games/{gameId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public GameReviewDto add(
            @PathVariable Long gameId,
            @Valid @RequestBody GameReviewRequest request) {
        return reviewService.add(gameId, request);
    }

    @PostMapping("/reviews/{reviewId}/replies")
    @ResponseStatus(HttpStatus.CREATED)
    public GameReviewDto addReply(
            @PathVariable String reviewId,
            @Valid @RequestBody ReviewReplyRequest request) {
        return reviewService.addReply(reviewId, request);
    }

    @GetMapping("/reviews/by-reply-author")
    public List<GameReviewDto> findByReplyAuthor(@RequestParam String nickname) {
        return reviewService.findByReplyAuthor(nickname);
    }

    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<Void> delete(@PathVariable String reviewId) {
        reviewService.delete(reviewId);
        return ResponseEntity.noContent().build();
    }
}
