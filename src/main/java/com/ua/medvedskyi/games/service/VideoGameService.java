package com.ua.medvedskyi.games.service;

import com.ua.medvedskyi.games.web.dto.VideoGameCardDto;
import com.ua.medvedskyi.games.web.dto.VideoGameDetailDto;
import com.ua.medvedskyi.games.web.dto.VideoGameRequest;
import com.ua.medvedskyi.games.web.dto.PageDto;
import com.ua.medvedskyi.games.web.dto.GenreCountDto;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface VideoGameService {
    List<VideoGameCardDto> findAll(String genre);
    PageDto<VideoGameCardDto> findPage(String genre, Pageable pageable);
    List<VideoGameCardDto> search(String q);
    List<VideoGameCardDto> findAffordable();
    GenreCountDto countByGenre(String genre);
    VideoGameDetailDto findById(Long id);
    VideoGameDetailDto create(VideoGameRequest request);
    VideoGameDetailDto update(Long id, VideoGameRequest request);
    void delete(Long id);
}
