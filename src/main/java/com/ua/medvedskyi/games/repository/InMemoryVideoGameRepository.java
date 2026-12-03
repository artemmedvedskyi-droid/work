package com.ua.medvedskyi.games.repository;

import com.ua.medvedskyi.games.domain.VideoGame;
import org.springframework.stereotype.Repository;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.math.BigDecimal;
import java.util.ArrayList;

import java.util.Comparator;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Profile("inmemory")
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
    public Page<VideoGame> findAll(Pageable pageable) {
        return paginate(findAll(), pageable);
    }

    @Override
    public Page<VideoGame> findByGenre(String genre, Pageable pageable) {
        return paginate(findByGenre(genre), pageable);
    }

    private Page<VideoGame> paginate(List<VideoGame> games, Pageable pageable) {
        List<VideoGame> sorted = new ArrayList<>(games);
        Comparator<VideoGame> comparator = (a, b) -> 0;
        for (Sort.Order order : pageable.getSort()) {
            Comparator<VideoGame> next = switch (order.getProperty()) {
                case "id" -> Comparator.comparing(VideoGame::getId);
                case "title" -> Comparator.comparing(VideoGame::getTitle);
                case "studio" -> Comparator.comparing(VideoGame::getStudio);
                case "platform" -> Comparator.comparing(VideoGame::getPlatform);
                case "genre" -> Comparator.comparing(VideoGame::getGenre);
                case "releaseYear" -> Comparator.comparing(VideoGame::getReleaseYear);
                case "ageRating" -> Comparator.comparing(VideoGame::getAgeRating);
                case "price" -> Comparator.comparing(VideoGame::getPrice);
                case "coverUrl" -> Comparator.comparing(VideoGame::getCoverUrl);
                case "description" -> Comparator.comparing(VideoGame::getDescription);
                default -> throw new IllegalArgumentException("Unknown sort property");
            };
            comparator = comparator.thenComparing(order.isAscending() ? next : next.reversed());
        }
        sorted.sort(comparator);
        if (pageable.isUnpaged()) return new PageImpl<>(sorted);
        int start = (int) Math.min(pageable.getOffset(), sorted.size());
        int end = (int) Math.min((long) start + pageable.getPageSize(), sorted.size());
        return new PageImpl<>(sorted.subList(start, end), pageable, sorted.size());
    }

    // Спрощений пошук для старого профілю inmemory; PostgreSQL використовує справжній FTS.
    private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{N}]+");

    private List<String> words(String text) {
        return WORD.matcher(text.toLowerCase(Locale.ROOT)).results()
                .map(java.util.regex.MatchResult::group).toList();
    }

    private long relevance(VideoGame game, List<String> terms) {
        List<String> title = words(game.getTitle());
        List<String> description = words(game.getDescription());
        return terms.stream().mapToLong(term ->
                10 * title.stream().filter(term::equals).count()
                        + description.stream().filter(term::equals).count()).sum();
    }

    @Override
    public List<VideoGame> searchFullText(String q) {
        List<String> terms = words(q).stream().distinct().toList();
        if (terms.isEmpty()) return List.of();
        return findAll().stream()
                .filter(game -> words(game.getTitle() + " " + game.getDescription()).containsAll(terms))
                .sorted(Comparator.<VideoGame>comparingLong(game -> relevance(game, terms))
                        .reversed().thenComparing(VideoGame::getId))
                .toList();
    }

    @Override
    public List<VideoGame> findAffordable() {
        return findAll().stream()
                .filter(game -> game.getPrice().compareTo(new BigDecimal("700.00")) <= 0)
                .sorted(Comparator.comparing(VideoGame::getPrice).thenComparing(VideoGame::getId))
                .toList();
    }

    @Override
    public long countByGenre(String genre) {
        return findByGenre(genre).size();
    }

    @Override
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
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
