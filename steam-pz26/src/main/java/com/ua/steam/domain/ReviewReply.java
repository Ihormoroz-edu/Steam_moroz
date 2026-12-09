package com.ua.steam.domain;

import java.time.Instant;

public record ReviewReply(
        String nickname,
        String text,
        Instant createdAt
) {
}
