package com.ua.steam.web.dto;

import com.ua.steam.domain.GameReview;
import com.ua.steam.domain.ReviewReply;

import java.time.Instant;
import java.util.List;

public record GameReviewDto(
        String id,
        Long gameId,
        String nickname,
        boolean recommended,
        Integer hoursPlayed,
        String text,
        List<ReviewReply> replies,
        Instant createdAt
) {
    public static GameReviewDto from(GameReview review) {
        return new GameReviewDto(
                review.getId(),
                review.getGameId(),
                review.getNickname(),
                review.isRecommended(),
                review.getHoursPlayed(),
                review.getText(),
                review.getReplies(),
                review.getCreatedAt()
        );
    }
}
