package com.ua.medvedskyi.games.repository;

import com.ua.medvedskyi.games.domain.VideoGame;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;

class VideoGameCrudRepositoryTest {
    @Test
    void filtersAndDeletes() {
        var repo = new InMemoryVideoGameRepository();
        var one = new VideoGame(null, "Перша", "Studio", "PC", "RPG", 2024,
                "12+", new BigDecimal("100"), "x", "x");
        var two = new VideoGame(null, "Друга", "Studio", "PC", "Стратегія", 2023,
                "12+", new BigDecimal("100"), "x", "x");
        repo.save(one);
        repo.save(two);
        assertThat(repo.findByGenre("rpg")).hasSize(1);
        assertThat(repo.deleteById(one.getId())).isTrue();
        assertThat(repo.deleteById(one.getId())).isFalse();
        assertThat(repo.findAll()).hasSize(1);
    }
}
