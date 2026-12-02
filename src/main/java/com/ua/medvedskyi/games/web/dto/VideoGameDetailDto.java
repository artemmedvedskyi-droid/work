package com.ua.medvedskyi.games.web.dto;

import java.math.BigDecimal;

/** Детальна інформація про одну гру. */
public record VideoGameDetailDto(Long id, String title, String studio, String platform,
                                 String genre, Integer releaseYear, String ageRating,
                                 BigDecimal price, String coverUrl, String description) {
}
