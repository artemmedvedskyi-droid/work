package com.ua.medvedskyi.games.service;

import com.ua.medvedskyi.games.web.dto.VideoGameCardDto;
import com.ua.medvedskyi.games.web.dto.VideoGameDetailDto;
import com.ua.medvedskyi.games.web.dto.VideoGameRequest;
import java.util.List;

public interface VideoGameService {
    List<VideoGameCardDto> findAll(String genre);
    VideoGameDetailDto findById(Long id);
    VideoGameDetailDto create(VideoGameRequest request);
    VideoGameDetailDto update(Long id, VideoGameRequest request);
    void delete(Long id);
}
