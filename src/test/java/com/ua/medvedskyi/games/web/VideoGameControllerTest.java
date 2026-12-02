package com.ua.medvedskyi.games.web;

import com.ua.medvedskyi.games.exception.GameNotFoundException;
import com.ua.medvedskyi.games.service.VideoGameService;
import com.ua.medvedskyi.games.web.dto.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VideoGameController.class)
class VideoGameControllerTest {
    @Autowired
    private MockMvc mvc;
    @MockBean
    private VideoGameService service;

    private static final String BODY = """
            {"title":"New Game","studio":"Studio","platform":"PC","genre":"RPG",
             "releaseYear":2026,"ageRating":"12+","price":199.00,
             "coverUrl":"/cover.png","description":"Test game"}
            """;
    private static final BigDecimal PRICE = new BigDecimal("199.00");
    private static final VideoGameDetailDto DETAIL = new VideoGameDetailDto(1L, "New Game",
            "Studio", "PC", "RPG", 2026, "12+", PRICE, "/cover.png", "Test game");
    private static final VideoGameCardDto CARD = new VideoGameCardDto(1L, "New Game", "Studio",
            "PC", PRICE, "/cover.png");

    @Test
    void getListReturnsCards() throws Exception {
        when(service.findAll(null)).thenReturn(List.of(CARD));
        mvc.perform(get("/api/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("New Game"))
                .andExpect(jsonPath("$[0].description").doesNotExist());
    }

    @Test
    void getListPassesGenre() throws Exception {
        when(service.findAll("RPG")).thenReturn(List.of(CARD));
        mvc.perform(get("/api/games").param("genre", "RPG"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(1));
        verify(service).findAll("RPG");
    }

    @Test
    void getOneReturnsDetails() throws Exception {
        when(service.findById(1L)).thenReturn(DETAIL);
        mvc.perform(get("/api/games/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.genre").value("RPG"))
                .andExpect(jsonPath("$.description").value("Test game"));
    }

    @Test
    void getMissingReturnsStructured404() throws Exception {
        when(service.findById(99L)).thenThrow(new GameNotFoundException(99L));
        mvc.perform(get("/api/games/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value(containsString("99")))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details").isEmpty());
    }

    @Test
    void createReturns201() throws Exception {
        when(service.create(any(VideoGameRequest.class))).thenReturn(DETAIL);
        mvc.perform(post("/api/games").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(1));
        verify(service).create(any(VideoGameRequest.class));
    }

    @Test
    void updateReturns200() throws Exception {
        when(service.update(eq(1L), any(VideoGameRequest.class))).thenReturn(DETAIL);
        mvc.perform(put("/api/games/1").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("New Game"));
        verify(service).update(eq(1L), any(VideoGameRequest.class));
    }

    @Test
    void updateMissingReturns404() throws Exception {
        when(service.update(eq(99L), any(VideoGameRequest.class))).thenThrow(new GameNotFoundException(99L));
        mvc.perform(put("/api/games/99").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void deleteReturns204() throws Exception {
        mvc.perform(delete("/api/games/1")).andExpect(status().isNoContent())
                .andExpect(content().string(""));
        verify(service).delete(1L);
    }

    @Test
    void deleteMissingReturns404() throws Exception {
        doThrow(new GameNotFoundException(99L)).when(service).delete(99L);
        mvc.perform(delete("/api/games/99")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void invalidCreateReturnsStructured400() throws Exception {
        mvc.perform(post("/api/games").contentType(MediaType.APPLICATION_JSON)
                        .content(BODY.replace("New Game", "").replace("199.00", "-1.00")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details", hasItem(startsWith("title:"))))
                .andExpect(jsonPath("$.details", hasItem(startsWith("price:"))));
        verifyNoInteractions(service);
    }

    @Test
    void invalidUpdateReturns400() throws Exception {
        mvc.perform(put("/api/games/1").contentType(MediaType.APPLICATION_JSON)
                        .content(BODY.replace("199.00", "0")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details", hasItem(startsWith("price:"))));
        verifyNoInteractions(service);
    }

    @Test
    void malformedJsonReturns400() throws Exception {
        mvc.perform(post("/api/games").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.details").isArray());
        verifyNoInteractions(service);
    }

    @Test
    void invalidIdReturns400() throws Exception {
        mvc.perform(get("/api/games/abc"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details", hasItem(startsWith("id:"))));
        verifyNoInteractions(service);
    }
    @Test
    void corsAllowsLocalFrontend() throws Exception {
        mvc.perform(options("/api/games")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }
}
