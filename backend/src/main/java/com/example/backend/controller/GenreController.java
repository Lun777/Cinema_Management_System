package com.example.backend.controller;

import com.example.backend.model.Genre;
import com.example.backend.repository.GenreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.cache.annotation.Cacheable;

@RestController
@RequestMapping("/api/genres")
public class GenreController {
    @Autowired
    private GenreRepository genreRepository;
    
    @GetMapping
    @Cacheable("genres")
    public ResponseEntity<?> getAllGenres() {
        return ResponseEntity.ok(genreRepository.findAll().stream()
            .map(genre -> {
                return Map.of(
                    "id", genre.getId(),
                    "genreName", genre.getGenreName()
                );
            })
            .collect(Collectors.toList()));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> create(@RequestBody Genre genre) {
        // Проверка уникальности имени жанра
        if (genreRepository.findAll().stream().anyMatch(g -> g.getGenreName().equalsIgnoreCase(genre.getGenreName()))) {
            return ResponseEntity.badRequest().body("Genre name already exists");
        }
        Genre newGenre = new Genre();
        newGenre.setGenreName(genre.getGenreName());
        return ResponseEntity.ok(genreRepository.save(newGenre));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Genre> update(@PathVariable Integer id, @RequestBody Genre updated) {
        return genreRepository.findById(id)
                .map(genre -> {
                    genre.setGenreName(updated.getGenreName());
                    return ResponseEntity.ok(genreRepository.save(genre));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        if (!genreRepository.existsById(id)) return ResponseEntity.notFound().build();
        genreRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}