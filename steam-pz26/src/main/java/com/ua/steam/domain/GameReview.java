package com.ua.steam.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document("reviews")
public class GameReview {

    @Id
    private String id;

    private Long gameId;
    private String nickname;
    private boolean recommended;
    private Integer hoursPlayed;
    private String text;
    private List<ReviewReply> replies = new ArrayList<>();
    private Instant createdAt;

    public GameReview() {
    }

    public GameReview(Long gameId, String nickname, boolean recommended,
                      Integer hoursPlayed, String text, Instant createdAt) {
        this.gameId = gameId;
        this.nickname = nickname;
        this.recommended = recommended;
        this.hoursPlayed = hoursPlayed;
        this.text = text;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getGameId() {
        return gameId;
    }

    public void setGameId(Long gameId) {
        this.gameId = gameId;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public boolean isRecommended() {
        return recommended;
    }

    public void setRecommended(boolean recommended) {
        this.recommended = recommended;
    }

    public Integer getHoursPlayed() {
        return hoursPlayed;
    }

    public void setHoursPlayed(Integer hoursPlayed) {
        this.hoursPlayed = hoursPlayed;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public List<ReviewReply> getReplies() {
        return replies;
    }

    public void setReplies(List<ReviewReply> replies) {
        this.replies = replies == null ? new ArrayList<>() : replies;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
