package com.ua.steam.service;

import com.ua.steam.web.dto.GameReviewDto;
import com.ua.steam.web.dto.GameReviewRequest;
import com.ua.steam.web.dto.ReviewReplyRequest;

import java.util.List;

public interface GameReviewService {

    List<GameReviewDto> listByGame(Long gameId, Boolean recommended);

    GameReviewDto add(Long gameId, GameReviewRequest request);

    GameReviewDto addReply(String reviewId, ReviewReplyRequest request);

    List<GameReviewDto> findByReplyAuthor(String nickname);

    void delete(String reviewId);
}
