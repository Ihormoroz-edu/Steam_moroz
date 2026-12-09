package com.ua.steam.web.dto;

import jakarta.validation.constraints.NotBlank;

public record ReviewReplyRequest(
        @NotBlank(message = "Нікнейм автора відповіді не може бути порожнім")
        String nickname,

        @NotBlank(message = "Текст відповіді не може бути порожнім")
        String text
) {
}
