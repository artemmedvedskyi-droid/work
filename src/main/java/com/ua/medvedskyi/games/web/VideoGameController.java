package com.ua.medvedskyi.games.web;

import com.ua.medvedskyi.games.service.VideoGameService;
import com.ua.medvedskyi.games.web.dto.VideoGameCardDto;
import com.ua.medvedskyi.games.web.dto.VideoGameDetailDto;
import com.ua.medvedskyi.games.web.dto.VideoGameRequest;
import com.ua.medvedskyi.games.web.dto.PageDto;
import com.ua.medvedskyi.games.web.dto.GenreCountDto;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/games")
public class VideoGameController {
    private final VideoGameService service;

    public VideoGameController(VideoGameService service) {
        this.service = service;
    }

    @GetMapping
    public List<VideoGameCardDto> list(@RequestParam(required = false) String genre) {
        return service.findAll(genre);
    }

    @GetMapping("/page")
    public PageDto<VideoGameCardDto> page(@RequestParam(required = false) String genre,
                                        @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return service.findPage(genre, pageable);
    }

    @GetMapping("/affordable")
    public List<VideoGameCardDto> affordable() {
        return service.findAffordable();
    }

    @GetMapping("/count-by-genre")
    public GenreCountDto countByGenre(@RequestParam String genre) {
        return service.countByGenre(genre);
    }

    @GetMapping("/search")
    public List<VideoGameCardDto> search(@RequestParam String q) {
        return service.search(q);
    }

    @GetMapping("/{id}")
    public VideoGameDetailDto one(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VideoGameDetailDto create(@Valid @RequestBody VideoGameRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public VideoGameDetailDto update(@PathVariable Long id,
                                     @Valid @RequestBody VideoGameRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
