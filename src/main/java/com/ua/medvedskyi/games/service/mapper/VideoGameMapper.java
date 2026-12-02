package com.ua.medvedskyi.games.service.mapper;

import com.ua.medvedskyi.games.domain.VideoGame;
import com.ua.medvedskyi.games.web.dto.VideoGameCardDto;
import com.ua.medvedskyi.games.web.dto.VideoGameDetailDto;
import com.ua.medvedskyi.games.web.dto.VideoGameRequest;
import org.springframework.stereotype.Component;

@Component
public class VideoGameMapper {
    public VideoGameCardDto toCard(VideoGame game) {
        return new VideoGameCardDto(game.getId(), game.getTitle(), game.getStudio(),
                game.getPlatform(), game.getPrice(), game.getCoverUrl());
    }

    public VideoGameDetailDto toDetail(VideoGame game) {
        return new VideoGameDetailDto(game.getId(), game.getTitle(), game.getStudio(),
                game.getPlatform(), game.getGenre(), game.getReleaseYear(),
                game.getAgeRating(), game.getPrice(), game.getCoverUrl(),
                game.getDescription());
    }

    public VideoGame toDomain(VideoGameRequest request) {
        return new VideoGame(null, request.title(), request.studio(),
                request.platform(), request.genre(), request.releaseYear(),
                request.ageRating(), request.price(), request.coverUrl(),
                request.description());
    }
}
