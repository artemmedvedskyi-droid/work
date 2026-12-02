package com.ua.medvedskyi.games.repository;

import com.ua.medvedskyi.games.domain.VideoGame;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;

class InMemoryVideoGameRepositoryTest {
    private final InMemoryVideoGameRepository repository = new InMemoryVideoGameRepository();

    @Test
    void saveAssignsIdAndFindsGame() {
        VideoGame game = example();
        repository.save(game);
        assertThat(game.getId()).isEqualTo(1L);
        assertThat(repository.findById(1L).orElseThrow()).isSameAs(game);
    }

    @Test
    void findAllReturnsGamesOrderedById() {
        repository.save(example());
        repository.save(example());
        assertThat(repository.findAll()).extracting(VideoGame::getId)
                .containsExactly(1L, 2L);
    }

    @Test
    void missingGameReturnsEmptyOptional() {
        assertThat(repository.findById(999L)).isEmpty();
    }

    private VideoGame example() {
        return new VideoGame(null, "Тестова гра", "Test Studio", "PC", "RPG", 2024,
                "12+", new BigDecimal("250.00"), "/covers/test.png", "Опис гри");
    }
}
