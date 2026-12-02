package com.ua.medvedskyi.games.repository;

import com.ua.medvedskyi.games.domain.VideoGame;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryVideoGameRepository implements VideoGameRepository {
    private final Map<Long, VideoGame> storage = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(0);

    @Override
    public List<VideoGame> findAll() {
        return storage.values().stream()
                .sorted(Comparator.comparing(VideoGame::getId)).toList();
    }

    @Override
    public Optional<VideoGame> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }
    @Override
    public List<VideoGame> findByGenre(String genre) {
        return findAll().stream()
                .filter(game -> genre.equalsIgnoreCase(game.getGenre()))
                .toList();
    }

    @Override
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }

    @Override
    public void deleteAll() {
        storage.clear();
    }

    @Override
    public VideoGame save(VideoGame game) {
        if (game.getId() == null) {
            game.setId(nextId.incrementAndGet());
        }
        storage.put(game.getId(), game);
        return game;
    }
}
