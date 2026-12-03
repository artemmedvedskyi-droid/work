package com.ua.medvedskyi.games.repository;

import com.ua.medvedskyi.games.domain.VideoGame;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface VideoGameRepository {
    List<VideoGame> findAll();
    Optional<VideoGame> findById(Long id);
    List<VideoGame> findByGenre(String genre);
    Page<VideoGame> findAll(Pageable pageable);
    Page<VideoGame> findByGenre(String genre, Pageable pageable);
    List<VideoGame> searchFullText(String q);
    List<VideoGame> findAffordable();
    long countByGenre(String genre);
    VideoGame save(VideoGame game);
    boolean deleteById(Long id);
}
