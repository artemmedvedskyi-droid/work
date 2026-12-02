package com.ua.medvedskyi.games.service.mapper;

import com.ua.medvedskyi.games.domain.VideoGame;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;

class VideoGameMapperTest {
    private final VideoGameMapper mapper = new VideoGameMapper();

    @Test
    void cardContainsOnlyCatalogFields() {
        VideoGame game = sample();
        var dto = mapper.toCard(game);
        assertThat(dto.id()).isEqualTo(7L);
        assertThat(dto.title()).isEqualTo("Зоряний маршрут");
        assertThat(dto.price()).isEqualByComparingTo("899.00");
    }

    @Test
    void detailContainsAdditionalFields() {
        var dto = mapper.toDetail(sample());
        assertThat(dto.genre()).isEqualTo("RPG");
        assertThat(dto.description()).isEqualTo("Навчальна гра");
    }

    private VideoGame sample() {
        return new VideoGame(7L, "Зоряний маршрут", "Orion Byte", "PC", "RPG", 2024,
                "12+", new BigDecimal("899.00"), "/covers/star.svg", "Навчальна гра");
    }
}
