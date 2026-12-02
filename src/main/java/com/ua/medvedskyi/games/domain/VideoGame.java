package com.ua.medvedskyi.games.domain;

import java.math.BigDecimal;
import jakarta.persistence.*;

/** Сутність магазину відеоігор, що зберігається в PostgreSQL. */
@Entity
@Table(name = "video_games")
public class VideoGame {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 255)
    private String title;
    @Column(nullable = false, length = 255)
    private String studio;
    @Column(nullable = false, length = 255)
    private String platform;
    @Column(nullable = false, length = 255)
    private String genre;
    @Column(name = "release_year", nullable = false)
    private Integer releaseYear;
    @Column(name = "age_rating", nullable = false, length = 20)
    private String ageRating;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;
    @Column(name = "cover_url", nullable = false, length = 1000)
    private String coverUrl;
    @Column(nullable = false, length = 2000)
    private String description;

    public VideoGame() {
    }

    public VideoGame(Long id, String title, String studio, String platform,
                     String genre, Integer releaseYear, String ageRating,
                     BigDecimal price, String coverUrl, String description) {
        this.id = id;
        this.title = title;
        this.studio = studio;
        this.platform = platform;
        this.genre = genre;
        this.releaseYear = releaseYear;
        this.ageRating = ageRating;
        this.price = price;
        this.coverUrl = coverUrl;
        this.description = description;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getStudio() { return studio; }
    public void setStudio(String studio) { this.studio = studio; }
    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public Integer getReleaseYear() { return releaseYear; }
    public void setReleaseYear(Integer releaseYear) { this.releaseYear = releaseYear; }
    public String getAgeRating() { return ageRating; }
    public void setAgeRating(String ageRating) { this.ageRating = ageRating; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
