package com.ua.steam.repository;

import com.ua.steam.domain.GameReview;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface GameReviewRepository extends MongoRepository<GameReview, String> {

    List<GameReview> findByGameIdOrderByCreatedAtDesc(Long gameId);

    List<GameReview> findByGameIdAndRecommendedOrderByCreatedAtDesc(Long gameId, boolean recommended);

    List<GameReview> findByRepliesNicknameIgnoreCase(String nickname);
}
