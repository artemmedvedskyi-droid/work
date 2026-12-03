package com.ua.medvedskyi.games.web;

import com.ua.medvedskyi.games.GamesApplication;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import com.ua.medvedskyi.games.AbstractPostgresTest;
import com.ua.medvedskyi.games.domain.VideoGame;
import com.ua.medvedskyi.games.repository.VideoGameJpaRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.IntStream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = GamesApplication.class)
@AutoConfigureMockMvc
class VideoGameControllerTest extends AbstractPostgresTest {
    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper json;

    @Autowired
    VideoGameJpaRepository repository;

    @BeforeEach
    void clearDatabase() {
        repository.deleteAllInBatch();
    }

    private VideoGame game(String title, String genre, int price) {
        return new VideoGame(null, title, "Test Studio", "PC", genre, 2024,
                "12+", BigDecimal.valueOf(price), "/covers/test.png", "Test game");
    }

    private static final String NEW_GAME = """
            {"title":"New Game","studio":"Student Studio","platform":"PC",
             "genre":"RPG","releaseYear":2026,"ageRating":"12+",
             "price":199.00,"coverUrl":"/images/new.png","description":"Game for CRUD test"}
            """;

    @Test
    void savedGameCanBeRead() throws Exception {
        var saved = repository.save(game("Зоряний маршрут", "RPG", 899));
        mvc.perform(get("/api/games/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Зоряний маршрут"));
    }

    @Test
    void filterByGenreIsCaseInsensitive() throws Exception {
        repository.saveAll(List.of(game("Зоряний маршрут", "RPG", 899),
                game("Неоновий трек", "Гонки", 649)));
        mvc.perform(get("/api/games").param("genre", "  rpg  "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].title", hasItem("Зоряний маршрут")))
                .andExpect(jsonPath("$[*].title", not(hasItem("Неоновий трек"))));
    }

    @Test
    void completeCreateUpdateDeleteLifecycle() throws Exception {
        MvcResult result = mvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NEW_GAME))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("New Game"))
                .andReturn();
        JsonNode created = json.readTree(result.getResponse().getContentAsString());
        long id = created.get("id").asLong();

        mvc.perform(get("/api/games/" + id))
                .andExpect(status().isOk());

        String changed = NEW_GAME.replace("New Game", "Updated Game");
        mvc.perform(put("/api/games/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(changed))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value((int) id))
                .andExpect(jsonPath("$.title").value("Updated Game"));

        mvc.perform(delete("/api/games/" + id))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/games/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateMissingGameReturns404() throws Exception {
        mvc.perform(put("/api/games/-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NEW_GAME))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteMissingGameReturns404() throws Exception {
        mvc.perform(delete("/api/games/-1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidRequestReturns400() throws Exception {
        mvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NEW_GAME.replace("New Game", "")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void paginationReturnsTwoDifferentSortedPages() throws Exception {
        repository.saveAll(IntStream.rangeClosed(1, 25)
                .mapToObj(i -> game("Game " + i, "RPG", i * 100)).toList());

        mvc.perform(get("/api/games/page").param("page", "0").param("size", "10")
                        .param("sort", "price,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(10))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(25))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.content[0].price").value(100))
                .andExpect(jsonPath("$.content[9].price").value(1000));

        mvc.perform(get("/api/games/page").param("page", "1").param("size", "10")
                        .param("sort", "price,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(10))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.totalElements").value(25))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.content[0].price").value(1100))
                .andExpect(jsonPath("$.content[9].price").value(2000));

        mvc.perform(get("/api/games/page").param("size", "10").param("sort", "price,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].price").value(2500));
    }

    @Test
    void paginationCanBeFilteredByGenre() throws Exception {
        repository.saveAll(List.of(game("First", "RPG", 100), game("Second", "rpg", 200),
                game("Race", "Гонки", 300)));
        mvc.perform(get("/api/games/page").param("genre", "  rpg  ").param("size", "1")
                        .param("sort", "price,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Second"))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void viewAndFunctionReadCurrentDatabase() throws Exception {
        repository.saveAll(List.of(game("Cheap", "RPG", 300), game("Border", "rpg", 700),
                game("Expensive", "RPG", 701), game("Race", "Гонки", 900)));
        mvc.perform(get("/api/games/affordable"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Cheap"))
                .andExpect(jsonPath("$[1].title").value("Border"));
        mvc.perform(get("/api/games/count-by-genre").param("genre", "rpg"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(3));
    }

    @Test
    void searchReturnsRankedCards() throws Exception {
        var low = game("Подорож", "RPG", 100);
        low.setDescription("Космос");
        var high = game("Космос", "RPG", 200);
        high.setDescription("Подорож");
        repository.saveAllAndFlush(List.of(low, high));
        mvc.perform(get("/api/games/search").param("q", "космос"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Космос"))
                .andExpect(jsonPath("$[1].title").value("Подорож"));
    }

    @Test
    void blankSearchReturns400() throws Exception {
        mvc.perform(get("/api/games/search").param("q", "  "))
                .andExpect(status().isBadRequest());
    }

    @Test
    void missingSearchParamReturns400() throws Exception {
        mvc.perform(get("/api/games/search"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void invalidSortPropertyReturns400() throws Exception {
        mvc.perform(get("/api/games/page").param("sort", "unknown,asc"))
                .andExpect(status().isBadRequest());
    }
}
