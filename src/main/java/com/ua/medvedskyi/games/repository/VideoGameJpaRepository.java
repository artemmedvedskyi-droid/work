package com.ua.medvedskyi.games.repository;

import com.ua.medvedskyi.games.domain.VideoGame;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface VideoGameJpaRepository extends JpaRepository<VideoGame, Long> {
    List<VideoGame> findByGenreIgnoreCaseOrderByIdAsc(String genre);
    Page<VideoGame> findByGenreIgnoreCase(String genre, Pageable pageable);

    @Query(value = """
            SELECT * FROM video_games
            WHERE search_vector @@ plainto_tsquery('simple', :q)
            ORDER BY ts_rank(search_vector, plainto_tsquery('simple', :q)) DESC, id ASC
            """, nativeQuery = true)
    List<VideoGame> searchFullText(@Param("q") String q);

    @Query(value = "SELECT * FROM affordable_games ORDER BY price, id", nativeQuery = true)
    List<VideoGame> findAffordable();

    @Query(value = "SELECT count_games_by_genre(:genre)", nativeQuery = true)
    long countUsingFunction(@Param("genre") String genre);
}
