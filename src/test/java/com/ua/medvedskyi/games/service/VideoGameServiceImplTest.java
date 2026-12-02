package com.ua.medvedskyi.games.service;

import com.ua.medvedskyi.games.domain.VideoGame;
import com.ua.medvedskyi.games.exception.GameNotFoundException;
import com.ua.medvedskyi.games.repository.VideoGameRepository;
import com.ua.medvedskyi.games.service.mapper.VideoGameMapper;
import com.ua.medvedskyi.games.web.dto.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class VideoGameServiceImplTest {
    private VideoGameRepository repository;
    private VideoGameMapper mapper;
    private VideoGameServiceImpl service;
    private VideoGame game;
    private VideoGameRequest request;
    private VideoGameDetailDto detail;
    private VideoGameCardDto card;

    @BeforeEach
    void setUp() {
        repository = mock(VideoGameRepository.class);
        mapper = mock(VideoGameMapper.class);
        service = new VideoGameServiceImpl(repository, mapper);
        BigDecimal price = new BigDecimal("199.00");
        request = new VideoGameRequest("New Game", "Studio", "PC", "RPG", 2026,
                "12+", price, "/cover.png", "Test game");
        game = new VideoGame(1L, request.title(), request.studio(), request.platform(),
                request.genre(), request.releaseYear(), request.ageRating(), request.price(),
                request.coverUrl(), request.description());
        detail = new VideoGameDetailDto(1L, game.getTitle(), game.getStudio(), game.getPlatform(),
                game.getGenre(), game.getReleaseYear(), game.getAgeRating(), game.getPrice(),
                game.getCoverUrl(), game.getDescription());
        card = new VideoGameCardDto(1L, game.getTitle(), game.getStudio(), game.getPlatform(),
                game.getPrice(), game.getCoverUrl());
    }

    @Test
    void findAllReturnsCards() {
        when(repository.findAll()).thenReturn(List.of(game));
        when(mapper.toCard(game)).thenReturn(card);
        assertThat(service.findAll(null)).containsExactly(card);
        verify(repository).findAll();
        verify(mapper).toCard(game);
    }

    @Test
    void findAllFiltersByGenre() {
        when(repository.findByGenre("RPG")).thenReturn(List.of(game));
        when(mapper.toCard(game)).thenReturn(card);
        assertThat(service.findAll(" RPG ")).containsExactly(card);
        verify(repository).findByGenre("RPG");
        verify(repository, never()).findAll();
    }

    @Test
    void findByIdReturnsDetail() {
        when(repository.findById(1L)).thenReturn(Optional.of(game));
        when(mapper.toDetail(game)).thenReturn(detail);
        assertThat(service.findById(1L)).isEqualTo(detail);
        verify(repository).findById(1L);
        verify(mapper).toDetail(game);
    }

    @Test
    void findMissingThrowsException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(99L)).isInstanceOf(GameNotFoundException.class)
                .hasMessageContaining("99");
        verifyNoInteractions(mapper);
    }

    @Test
    void createSavesAndReturnsAssignedId() {
        VideoGame unsaved = new VideoGame();
        when(mapper.toDomain(request)).thenReturn(unsaved);
        when(repository.save(unsaved)).thenAnswer(invocation -> {
            unsaved.setId(1L);
            return unsaved;
        });
        when(mapper.toDetail(unsaved)).thenReturn(detail);
        assertThat(service.create(request).id()).isEqualTo(1L);
        assertThat(unsaved.getId()).isEqualTo(1L);
        verify(repository).save(unsaved);
        verify(mapper).toDetail(unsaved);
    }

    @Test
    void updateKeepsIdAndSaves() {
        VideoGame changed = new VideoGame();
        when(repository.findById(1L)).thenReturn(Optional.of(game));
        when(mapper.toDomain(request)).thenReturn(changed);
        when(repository.save(changed)).thenReturn(changed);
        when(mapper.toDetail(changed)).thenReturn(detail);
        assertThat(service.update(1L, request)).isEqualTo(detail);
        assertThat(changed.getId()).isEqualTo(1L);
        verify(repository).save(changed);
    }

    @Test
    void updateMissingDoesNotSave() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.update(99L, request)).isInstanceOf(GameNotFoundException.class);
        verify(repository, never()).save(any());
        verifyNoInteractions(mapper);
    }

    @Test
    void deleteExisting() {
        when(repository.deleteById(1L)).thenReturn(true);
        assertThatCode(() -> service.delete(1L)).doesNotThrowAnyException();
        verify(repository).deleteById(1L);
    }

    @Test
    void deleteMissingThrowsException() {
        when(repository.deleteById(99L)).thenReturn(false);
        assertThatThrownBy(() -> service.delete(99L)).isInstanceOf(GameNotFoundException.class);
        verify(repository).deleteById(99L);
    }
}
