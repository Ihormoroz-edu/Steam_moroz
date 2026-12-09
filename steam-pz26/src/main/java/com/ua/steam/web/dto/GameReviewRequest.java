package com.ua.steam.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record GameReviewRequest(
        @NotBlank(message = "Нікнейм гравця не може бути порожнім")
        String nickname,

        @NotNull(message = "Потрібно вказати, чи рекомендуєте гру")
        Boolean recommended,

        @NotNull(message = "Вкажіть кількість награних годин")
        @PositiveOrZero(message = "Кількість годин не може бути від'ємною")
        Integer hoursPlayed,

        @NotBlank(message = "Текст відгуку не може бути порожнім")
        String text
) {
}
