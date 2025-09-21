package com.example.backend.service;

import com.example.backend.model.Movie;
import com.example.backend.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MovieService {

    @Autowired
    private MovieRepository movieRepository;
    
    /**
     * Получить все фильмы
     */
    public List<Movie> findAll() {
        return movieRepository.findAll();
    }
    
    /**
     * Найти фильм по ID
     */
    public Optional<Movie> findById(Integer id) {
        return movieRepository.findById(id);
    }
    
    /**
     * Сохранить фильм
     */
    public Movie save(Movie movie) {
        return movieRepository.save(movie);
    }
    
    /**
     * Удалить фильм по ID
     */
    public boolean deleteById(Integer id) {
        Optional<Movie> movieOpt = movieRepository.findById(id);
        if (!movieOpt.isPresent()) {
            return false;
        }
        movieRepository.deleteById(id);
        return true;
    }
    
    /**
     * Найти фильмы по названию (поиск)
     */
    public List<Movie> findByTitleContaining(String title) {
        return movieRepository.findByTitleContainingIgnoreCase(title);
    }
    
    /**
     * Найти фильмы по жанру
     */
    public List<Movie> findByGenreId(Integer genreId) {
        return movieRepository.findByGenreId(genreId);
    }
    
    /**
     * Обновить фильм
     */
    public Movie update(Integer id, Movie movieDetails) {
        Optional<Movie> movieOpt = movieRepository.findById(id);
        if (!movieOpt.isPresent()) {
            return null;
        }
        
        Movie existingMovie = movieOpt.get();
        existingMovie.setTitle(movieDetails.getTitle());
        existingMovie.setDuration(movieDetails.getDuration());
        
        // Обновляем только если новые значения не null
        if (movieDetails.getReleaseDate() != null) {
            existingMovie.setReleaseDate(movieDetails.getReleaseDate());
        }
        if (movieDetails.getGenre() != null) {
            existingMovie.setGenre(movieDetails.getGenre());
        }
        if (movieDetails.getDirector() != null) {
            existingMovie.setDirector(movieDetails.getDirector());
        }
        if (movieDetails.getPoster() != null) {
            existingMovie.setPoster(movieDetails.getPoster());
        }
        
        return movieRepository.save(existingMovie);
    }
}
