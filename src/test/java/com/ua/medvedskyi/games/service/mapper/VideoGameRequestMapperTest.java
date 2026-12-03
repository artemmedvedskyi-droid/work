package com.ua.medvedskyi.games.service.mapper;

import com.ua.medvedskyi.games.web.dto.VideoGameRequest;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;

class VideoGameRequestMapperTest {
    @Test
    void mapsRequestWithoutId() {
        var request = new VideoGameRequest("Назва", "Студія", "PC", "RPG",
                2025, "12+", new BigDecimal("250.00"), "/cover.png", "Опис");
        var game = new VideoGameMapper().toDomain(request);
        assertThat(game.getId()).isNull();
        assertThat(game.getTitle()).isEqualTo("Назва");
        assertThat(game.getGenre()).isEqualTo("RPG");
    }
}
