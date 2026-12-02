package com.ua.medvedskyi.games.web;

import com.ua.medvedskyi.games.GamesApplication;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import com.ua.medvedskyi.games.repository.VideoGameRepository;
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
class VideoGameApiIntegrationTest {
    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper json;

    @Autowired
    VideoGameRepository repository;

    @BeforeEach
    void clearState() {
        repository.deleteAll();
    }

    private static final String NEW_GAME = """
            {"title":"New Game","studio":"Student Studio","platform":"PC",
             "genre":"RPG","releaseYear":2026,"ageRating":"12+",
             "price":199.00,"coverUrl":"/images/new.png","description":"Game for CRUD test"}
            """;

    private long givenGame(String title, String genre) throws Exception {
        String body = NEW_GAME.replace("New Game", title).replace("RPG", genre);
        String response = mvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return json.readTree(response).get("id").asLong();
    }

    @Test
    void listReturnsOnlyCreatedCards() throws Exception {
        givenGame("Game A", "RPG");
        givenGame("Game B", "Racing");
        mvc.perform(get("/api/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Game A"))
                .andExpect(jsonPath("$[0].description").doesNotExist());
    }

    @Test
    void emptyListReturns200() throws Exception {
        mvc.perform(get("/api/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void missingGameReturns404() throws Exception {
        mvc.perform(get("/api/games/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    void negativePriceReturns400() throws Exception {
        mvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NEW_GAME.replace("199.00", "-1.00")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void createdGameCanBeRead() throws Exception {
        long id = givenGame("Game A", "RPG");
        mvc.perform(get("/api/games/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value((int) id))
                .andExpect(jsonPath("$.title").value("Game A"))
                .andExpect(jsonPath("$.description").value("Game for CRUD test"));
    }

    @Test
    void filterByGenreIsCaseInsensitive() throws Exception {
        givenGame("Game A", "RPG");
        givenGame("Game B", "Racing");
        mvc.perform(get("/api/games").param("genre", "  rpg  "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[*].title", hasItem("Game A")))
                .andExpect(jsonPath("$[*].title", not(hasItem("Game B"))));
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
        mvc.perform(put("/api/games/999999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NEW_GAME))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteMissingGameReturns404() throws Exception {
        mvc.perform(delete("/api/games/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidRequestReturns400() throws Exception {
        mvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NEW_GAME.replace("New Game", "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details").isArray());
    }
}
