package com.ua.medvedskyi.games.service;

import com.ua.medvedskyi.games.domain.VideoGame;
import com.ua.medvedskyi.games.exception.GameNotFoundException;
import com.ua.medvedskyi.games.repository.VideoGameRepository;
import com.ua.medvedskyi.games.service.mapper.VideoGameMapper;
import com.ua.medvedskyi.games.web.dto.VideoGameCardDto;
import com.ua.medvedskyi.games.web.dto.VideoGameDetailDto;
import com.ua.medvedskyi.games.web.dto.VideoGameRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VideoGameServiceImpl implements VideoGameService {
    private final VideoGameRepository repository;
    private final VideoGameMapper mapper;

    public VideoGameServiceImpl(VideoGameRepository repository, VideoGameMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<VideoGameCardDto> findAll(String genre) {
        List<VideoGame> games = (genre == null || genre.isBlank())
                ? repository.findAll()
                : repository.findByGenre(genre.trim());
        return games.stream().map(mapper::toCard).toList();
    }

    @Override
    public VideoGameDetailDto findById(Long id) {
        VideoGame game = repository.findById(id)
                .orElseThrow(() -> new GameNotFoundException(id));
        return mapper.toDetail(game);
    }

    @Override
    public VideoGameDetailDto create(VideoGameRequest request) {
        VideoGame game = mapper.toDomain(request);
        return mapper.toDetail(repository.save(game));
    }

    @Override
    public VideoGameDetailDto update(Long id, VideoGameRequest request) {
        repository.findById(id).orElseThrow(() -> new GameNotFoundException(id));
        VideoGame game = mapper.toDomain(request);
        game.setId(id);
        return mapper.toDetail(repository.save(game));
    }

    @Override
    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new GameNotFoundException(id);
        }
    }
}
