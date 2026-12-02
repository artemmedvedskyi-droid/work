package com.ua.medvedskyi.games.repository;

import com.ua.medvedskyi.games.domain.VideoGame;
import java.util.List;
import java.util.Optional;

public interface VideoGameRepository {
    List<VideoGame> findAll();
    Optional<VideoGame> findById(Long id);
    List<VideoGame> findByGenre(String genre);
    VideoGame save(VideoGame game);
    boolean deleteById(Long id);
    void deleteAll();
}
