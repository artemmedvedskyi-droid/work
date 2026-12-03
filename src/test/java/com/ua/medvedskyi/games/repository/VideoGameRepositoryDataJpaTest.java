package com.ua.medvedskyi.games.repository;

import com.ua.medvedskyi.games.domain.VideoGame;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class VideoGameRepositoryDataJpaTest {
    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> db = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired VideoGameJpaRepository repository;
    @Autowired TestEntityManager em;

    @BeforeEach
    void clearState() {
        // Видаляємо також записи Liquibase. Після тесту транзакція відкочується.
        repository.deleteAllInBatch();
        em.clear();
    }

    private VideoGame game(String title, String genre, int price, String description) {
        return new VideoGame(null, title, "Test Studio", "PC", genre, 2024,
                "12+", BigDecimal.valueOf(price), "/covers/test.png", description);
    }

    private VideoGame save(String title, String genre, int price, String description) {
        return repository.saveAndFlush(game(title, genre, price, description));
    }

    @Test
    void pageReturnsRequestedSizeAndTotals() {
        repository.saveAllAndFlush(IntStream.rangeClosed(1, 25)
                .mapToObj(i -> game("Game " + i, "RPG", i * 10, "Test description"))
                .toList());
        em.clear();
        Sort order = Sort.by("price").ascending();
        var first = repository.findAll(PageRequest.of(0, 10, order));
        var second = repository.findAll(PageRequest.of(1, 10, order));
        assertThat(first.getContent()).hasSize(10);
        assertThat(first.getTotalElements()).isEqualTo(25);
        assertThat(first.getTotalPages()).isEqualTo(3);
        assertThat(first.getContent()).extracting(VideoGame::getTitle).containsExactlyElementsOf(
                IntStream.rangeClosed(1, 10).mapToObj(i -> "Game " + i).toList());
        assertThat(second.getContent()).hasSize(10);
        assertThat(second.getContent().get(0).getTitle()).isEqualTo("Game 11");
        var last = repository.findAll(PageRequest.of(2, 10, order));
        assertThat(last.getContent()).hasSize(5);
    }

    @Test
    void sortDescendingAndFilterByGenre() {
        save("First", "RPG", 100, "Adventure");
        save("Second", "rpg", 200, "Adventure");
        save("Race", "Racing", 300, "Track");
        em.clear();
        var page = repository.findByGenreIgnoreCase("rPg",
                PageRequest.of(0, 1, Sort.by("price").descending()));
        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent()).extracting(VideoGame::getTitle).containsExactly("Second");
    }

    @Test
    void searchFindsWordNotSubstring() {
        var target = save("Космос", "RPG", 100, "Подорож між планетами");
        save("Мікрокосмос", "RPG", 200, "Інший світ");
        em.clear();
        assertThat(repository.searchFullText("КОСМОС")).extracting(VideoGame::getId)
                .containsExactly(target.getId());
        assertThat(repository.searchFullText("косм")).isEmpty();
    }

    @Test
    void searchSeveralWordsRequiresAllWords() {
        var target = save("Космос", "RPG", 100, "Подорож на станцію");
        save("Космос", "RPG", 200, "Зорі і планети");
        save("Подорож", "RPG", 300, "Гори і річки");
        em.clear();
        assertThat(repository.searchFullText("космос подорож"))
                .extracting(VideoGame::getId).containsExactly(target.getId());
    }

    @Test
    void searchRanksTitleAboveDescription() {
        var low = save("Подорож", "RPG", 100, "Космос");
        var high = save("Космос", "RPG", 100, "Подорож");
        em.clear();
        assertThat(repository.searchFullText("космос")).extracting(VideoGame::getId)
                .containsExactly(high.getId(), low.getId());
    }

    @Test
    void equalRankUsesIdOrder() {
        var first = save("Космос", "RPG", 100, "Подорож");
        var second = save("Космос", "RPG", 200, "Подорож");
        em.clear();
        assertThat(repository.searchFullText("космос")).extracting(VideoGame::getId)
                .containsExactly(first.getId(), second.getId());
    }

    @Test
    void triggerRefreshesVectorOnUpdate() {
        var game = save("Космос", "RPG", 100, "Подорож");
        Long id = game.getId();
        assertThat(repository.searchFullText("космос")).hasSize(1);
        game.setTitle("Океан");
        game.setDescription("Підводна станція");
        repository.saveAndFlush(game);
        em.clear();
        assertThat(repository.searchFullText("космос")).isEmpty();
        assertThat(repository.searchFullText("океан станція")).extracting(VideoGame::getId)
                .containsExactly(id);
    }

    @Test
    void searchReturnsEmptyWhenNothingMatches() {
        save("Подорож", "RPG", 100, "Острови");
        em.clear();
        assertThat(repository.searchFullText("космос")).isEmpty();
    }

    @Test
    void flatModelLoadsListAndStudioWithoutExtraQueries() {
        save("First", "RPG", 100, "Adventure");
        save("Second", "RPG", 200, "Adventure");
        em.clear();
        var statistics = em.getEntityManager().getEntityManagerFactory()
                .unwrap(SessionFactory.class).getStatistics();
        statistics.clear();
        var games = repository.findAll(Sort.by("id"));
        assertThat(games).extracting(VideoGame::getStudio)
                .containsExactly("Test Studio", "Test Studio");
        // studio — звичайна колонка, не лінивий зв'язок. Очікуємо лише один SELECT.
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);
    }
}
