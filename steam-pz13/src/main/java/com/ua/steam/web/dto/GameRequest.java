package com.ua.steam.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record GameRequest(
        @NotBlank(message = "Назва гри не може бути порожньою")
        String title,

        @NotBlank(message = "Розробник не може бути порожнім")
        String developer,

        @NotNull(message = "Ціна обов'язкова")
        @Positive(message = "Ціна має бути більшою за 0")
        BigDecimal price,

        @NotNull(message = "Рік виходу обов'язковий")
        @Positive(message = "Рік виходу має бути додатним")
        Integer releaseYear,

        @NotBlank(message = "Жанр не може бути порожнім")
        String genre,

        String coverUrl,
        String description
) {
}
