package com.example.backend.controller;

import com.example.backend.model.Movie;
import com.example.backend.model.Genre;
import com.example.backend.model.Director;
import com.example.backend.repository.MovieRepository;
import com.example.backend.repository.GenreRepository;
import com.example.backend.repository.DirectorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/movies")
@PreAuthorize("hasRole('ADMIN')")
public class MovieController {
    @Autowired
    private MovieRepository movieRepository;
    @Autowired
    private GenreRepository genreRepository;
    @Autowired
    private DirectorRepository directorRepository;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Movie movie) {
        // Проверка уникальности названия фильма
        if (movieRepository.findAll().stream().anyMatch(m -> m.getTitle().equalsIgnoreCase(movie.getTitle()))) {
            return ResponseEntity.badRequest().body("Movie title already exists");
        }
        // Привязка жанра
        if (movie.getGenre() != null && movie.getGenre().getId() != null) {
            Optional<Genre> genreOpt = genreRepository.findById(movie.getGenre().getId());
            if (genreOpt.isPresent()) {
                movie.setGenre(genreOpt.get());
            } else {
                return ResponseEntity.badRequest().body("Genre not found");
            }
        } else {
            movie.setGenre(null);
        }
        // Привязка режиссера
        if (movie.getDirector() != null && movie.getDirector().getId() != null) {
            Optional<Director> directorOpt = directorRepository.findById(movie.getDirector().getId());
            if (directorOpt.isPresent()) {
                movie.setDirector(directorOpt.get());
            } else {
                return ResponseEntity.badRequest().body("Director not found");
            }
        } else {
            movie.setDirector(null);
        }
        return ResponseEntity.ok(movieRepository.save(movie));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Integer id, @RequestBody Movie updated) {
        return movieRepository.findById(id)
                .map(movie -> {
                    // Проверка уникальности названия (кроме текущего фильма)
                    if (movieRepository.findAll().stream().anyMatch(m -> !m.getId().equals(id) && m.getTitle().equalsIgnoreCase(updated.getTitle()))) {
                        return ResponseEntity.badRequest().body("Movie title already exists");
                    }
                    movie.setTitle(updated.getTitle());
                    movie.setDuration(updated.getDuration());
                    movie.setReleaseDate(updated.getReleaseDate());
                    // Привязка жанра
                    if (updated.getGenre() != null && updated.getGenre().getId() != null) {
                        Optional<Genre> genreOpt = genreRepository.findById(updated.getGenre().getId());
                        if (genreOpt.isPresent()) {
                            movie.setGenre(genreOpt.get());
                        } else {
                            return ResponseEntity.badRequest().body("Genre not found");
                        }
                    } else {
                        movie.setGenre(null);
                    }
                    // Привязка режиссера
                    if (updated.getDirector() != null && updated.getDirector().getId() != null) {
                        Optional<Director> directorOpt = directorRepository.findById(updated.getDirector().getId());
                        if (directorOpt.isPresent()) {
                            movie.setDirector(directorOpt.get());
                        } else {
                            return ResponseEntity.badRequest().body("Director not found");
                        }
                    } else {
                        movie.setDirector(null);
                    }
                    return ResponseEntity.ok(movieRepository.save(movie));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        if (!movieRepository.existsById(id)) return ResponseEntity.notFound().build();
        movieRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}