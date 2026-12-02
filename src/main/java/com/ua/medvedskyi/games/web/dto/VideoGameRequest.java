package com.ua.medvedskyi.games.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/** Дані для створення й оновлення гри. ID завжди призначає сервер. */
public record VideoGameRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 255) String studio,
        @NotBlank @Size(max = 255) String platform,
        @NotBlank @Size(max = 255) String genre,
        @NotNull @Min(1970) @Max(2100) Integer releaseYear,
        @NotBlank @Size(max = 20) String ageRating,
        @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal price,
        @NotBlank @Size(max = 1000) String coverUrl,
        @NotBlank @Size(max = 2000) String description
) {
}
