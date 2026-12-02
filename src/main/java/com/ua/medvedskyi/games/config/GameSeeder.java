package com.ua.medvedskyi.games.config;

import com.ua.medvedskyi.games.domain.VideoGame;
import com.ua.medvedskyi.games.repository.VideoGameRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;

/** П'ять навчальних вигаданих ігор. Всі записи створюються в пам'яті. */
@Component
@Profile("inmemory")
public class GameSeeder implements ApplicationRunner {
    private final VideoGameRepository repository;

    public GameSeeder(VideoGameRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        add("Зоряний маршрут", "Orion Byte", "PC", "RPG", 2024, "12+",
                "899.00", "Star+Voyage", "Космічна рольова пригода з дослідженням нових планет.");
        add("Неоновий трек", "Night Shift", "PC", "Гонки", 2023, "7+",
                "649.00", "Neon+Track", "Аркадні перегони нічним містом.");
        add("Фортеця туманів", "Northforge", "PlayStation", "Стратегія", 2022, "12+",
                "1099.00", "Mist+Fortress", "Покрокова стратегія з розбудовою фортеці.");
        add("Острів вітрів", "Blue Harbor", "PC", "Пригоди", 2025, "7+",
                "499.00", "Wind+Island", "Історія подорожі островами та пошуку скарбів.");
        add("Лабораторія майбутнього", "Pixel Lab", "Xbox", "Симулятор", 2024, "3+",
                "799.00", "Future+Lab", "Симулятор створення власної наукової лабораторії.");
    }

    private void add(String title, String studio, String platform, String genre,
                     int year, String ageRating, String price, String imageLabel,
                     String description) {
        repository.save(new VideoGame(null, title, studio, platform, genre, year,
                ageRating, new BigDecimal(price),
                "https://placehold.co/400x500?text=" + imageLabel, description));
    }
}
