package com.ua.steam.service;

import com.ua.steam.domain.GameReview;
import com.ua.steam.domain.ReviewReply;
import com.ua.steam.exception.GameNotFoundException;
import com.ua.steam.exception.ReviewNotFoundException;
import com.ua.steam.repository.GameRepository;
import com.ua.steam.repository.GameReviewRepository;
import com.ua.steam.web.dto.GameReviewDto;
import com.ua.steam.web.dto.GameReviewRequest;
import com.ua.steam.web.dto.ReviewReplyRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class GameReviewServiceImpl implements GameReviewService {

    private final GameRepository gameRepository;
    private final GameReviewRepository reviewRepository;

    public GameReviewServiceImpl(GameRepository gameRepository, GameReviewRepository reviewRepository) {
        this.gameRepository = gameRepository;
        this.reviewRepository = reviewRepository;
    }

    @Override
    public List<GameReviewDto> listByGame(Long gameId, Boolean recommended) {
        if (!gameRepository.existsById(gameId)) {
            throw new GameNotFoundException(gameId);
        }
        List<GameReview> reviews = (recommended == null)
                ? reviewRepository.findByGameIdOrderByCreatedAtDesc(gameId)
                : reviewRepository.findByGameIdAndRecommendedOrderByCreatedAtDesc(gameId, recommended);
        return reviews.stream().map(GameReviewDto::from).toList();
    }

    @Override
    public GameReviewDto add(Long gameId, GameReviewRequest request) {
        if (!gameRepository.existsById(gameId)) {
            throw new GameNotFoundException(gameId);
        }
        GameReview review = new GameReview(
                gameId,
                request.nickname().trim(),
                request.recommended(),
                request.hoursPlayed(),
                request.text().trim(),
                Instant.now()
        );
        return GameReviewDto.from(reviewRepository.save(review));
    }

    @Override
    public GameReviewDto addReply(String reviewId, ReviewReplyRequest request) {
        GameReview review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ReviewNotFoundException(reviewId));
        review.getReplies().add(new ReviewReply(
                request.nickname().trim(),
                request.text().trim(),
                Instant.now()
        ));
        return GameReviewDto.from(reviewRepository.save(review));
    }

    @Override
    public List<GameReviewDto> findByReplyAuthor(String nickname) {
        return reviewRepository.findByRepliesNicknameIgnoreCase(nickname.trim()).stream()
                .map(GameReviewDto::from)
                .toList();
    }

    @Override
    public void delete(String reviewId) {
        if (!reviewRepository.existsById(reviewId)) {
            throw new ReviewNotFoundException(reviewId);
        }
        reviewRepository.deleteById(reviewId);
    }
}
