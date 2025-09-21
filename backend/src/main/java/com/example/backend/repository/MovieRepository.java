package com.example.backend.repository;

import com.example.backend.model.Genre;
import com.example.backend.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Integer> {
    List<Movie> findByDirectorId(Integer directorId);
    List<Movie> findByGenreId(Integer genreId);
    
    // Поиск фильмов по названию (без учета регистра)
    List<Movie> findByTitleContainingIgnoreCase(String title);
    
    // Поиск фильмов по жанру
    List<Movie> findByGenre(Genre genre);
}
