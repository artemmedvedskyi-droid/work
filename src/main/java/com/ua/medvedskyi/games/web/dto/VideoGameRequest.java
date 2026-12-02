package com.ua.medvedskyi.games.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/** Дані для створення й оновлення гри. ID завжди призначає сервер. */
public record VideoGameRequest(
        @NotBlank String title,
        @NotBlank String studio,
        @NotBlank String platform,
        @NotBlank String genre,
        @NotNull @Min(1970) @Max(2100) Integer releaseYear,
        @NotBlank String ageRating,
        @NotNull @DecimalMin("0.01") BigDecimal price,
        @NotBlank String coverUrl,
        @NotBlank String description
) {
}
