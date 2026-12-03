package com.ua.medvedskyi.games.web.dto;

import java.math.BigDecimal;

/** Коротка картка гри для переліку. */
public record VideoGameCardDto(Long id, String title, String studio,
                               String platform, BigDecimal price, String coverUrl) {
}
