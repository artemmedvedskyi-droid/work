package com.ua.medvedskyi.games.repository;

import com.ua.medvedskyi.games.domain.VideoGame;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
@Primary
@Profile("!inmemory")
public class JpaVideoGameRepositoryAdapter implements VideoGameRepository {
    private final VideoGameJpaRepository jpa;

    public JpaVideoGameRepositoryAdapter(VideoGameJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override public List<VideoGame> findAll() {
        return jpa.findAll(Sort.by("id"));
    }
    @Override public Optional<VideoGame> findById(Long id) {
        return jpa.findById(id);
    }
    @Override public List<VideoGame> findByGenre(String genre) {
        return jpa.findByGenreIgnoreCaseOrderByIdAsc(genre);
    }
    @Override public Page<VideoGame> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }
    @Override public Page<VideoGame> findByGenre(String genre, Pageable pageable) {
        return jpa.findByGenreIgnoreCase(genre, pageable);
    }
    @Override public VideoGame save(VideoGame game) {
        return jpa.save(game);
    }
    @Override @Transactional
    public boolean deleteById(Long id) {
        if (!jpa.existsById(id)) return false;
        jpa.deleteById(id);
        return true;
    }
    @Override public List<VideoGame> searchFullText(String q) {
        return jpa.searchFullText(q);
    }
    @Override public List<VideoGame> findAffordable() {
        return jpa.findAffordable();
    }
    @Override public long countByGenre(String genre) {
        return jpa.countUsingFunction(genre);
    }
}
