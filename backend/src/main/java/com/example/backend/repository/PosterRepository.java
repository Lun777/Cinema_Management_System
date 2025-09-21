package com.example.backend.repository;

import com.example.backend.model.Poster;
import com.example.backend.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PosterRepository extends JpaRepository<Poster, Integer> {
    Optional<Poster> findByMovie(Movie movie);
    
    /**
     * Загружает все постеры вместе с фильмами, жанрами и режиссерами одним запросом
     * @return список постеров с загруженными связанными данными
     */
    @Query("SELECT p FROM Poster p JOIN FETCH p.movie m JOIN FETCH m.genre g JOIN FETCH m.director d")
    List<Poster> findAllWithMoviesAndGenresAndDirectors();
}
