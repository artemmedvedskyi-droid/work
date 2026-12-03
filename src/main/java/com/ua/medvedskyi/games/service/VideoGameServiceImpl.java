package com.ua.medvedskyi.games.service;

import com.ua.medvedskyi.games.domain.VideoGame;
import com.ua.medvedskyi.games.exception.GameNotFoundException;
import com.ua.medvedskyi.games.repository.VideoGameRepository;
import com.ua.medvedskyi.games.service.mapper.VideoGameMapper;
import com.ua.medvedskyi.games.web.dto.VideoGameCardDto;
import com.ua.medvedskyi.games.web.dto.VideoGameDetailDto;
import com.ua.medvedskyi.games.web.dto.VideoGameRequest;
import org.springframework.stereotype.Service;

import com.ua.medvedskyi.games.web.dto.PageDto;
import com.ua.medvedskyi.games.web.dto.GenreCountDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.Set;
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
    public PageDto<VideoGameCardDto> findPage(String genre, Pageable pageable) {
        Set<String> allowed = Set.of("id", "title", "studio", "platform", "genre",
                "releaseYear", "ageRating", "price", "coverUrl", "description");
        Sort sort = pageable.getSort();
        for (Sort.Order order : sort) {
            if (!allowed.contains(order.getProperty())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown sort property");
            }
        }
        // ID гарантує стабільний порядок, якщо ціни або назви збігаються.
        if (sort.getOrderFor("id") == null) sort = sort.and(Sort.by("id"));
        Pageable stable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        Page<VideoGame> result = (genre == null || genre.isBlank())
                ? repository.findAll(stable)
                : repository.findByGenre(genre.trim(), stable);
        return PageDto.from(result.map(mapper::toCard));
    }

    @Override
    public List<VideoGameCardDto> search(String q) {
        if (q == null || q.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Search query is required");
        }
        return repository.searchFullText(q.trim()).stream().map(mapper::toCard).toList();
    }

    @Override
    public List<VideoGameCardDto> findAffordable() {
        return repository.findAffordable().stream().map(mapper::toCard).toList();
    }

    @Override
    public GenreCountDto countByGenre(String genre) {
        if (genre.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Genre is required");
        String value = genre.trim();
        return new GenreCountDto(value, repository.countByGenre(value));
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
