package com.example.backend.service;

import com.example.backend.model.Movie;
import com.example.backend.repository.GenreRepository;
import com.example.backend.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

public class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private GenreRepository genreRepository;

    @InjectMocks
    private MovieService movieService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testFindMovieById() {
        // Подготовка тестовых данных
        Movie movie = new Movie();
        movie.setId(1);
        movie.setTitle("Тестовый фильм");
        
        // Настройка поведения мока
        when(movieRepository.findById(1)).thenReturn(Optional.of(movie));
        
        // Вызов тестируемого метода
        Optional<Movie> result = movieService.findById(1);
        
        // Проверка результатов
        assertTrue(result.isPresent());
        assertEquals(1, result.get().getId());
        assertEquals("Тестовый фильм", result.get().getTitle());
        
        // Проверка вызова метода репозитория
        verify(movieRepository, times(1)).findById(1);
    }

    @Test
    public void testFindMovieByIdNotFound() {
        // Настройка поведения мока
        when(movieRepository.findById(999)).thenReturn(Optional.empty());
        
        // Вызов тестируемого метода
        Optional<Movie> result = movieService.findById(999);
        
        // Проверка результатов
        assertFalse(result.isPresent());
        
        // Проверка вызова метода репозитория
        verify(movieRepository, times(1)).findById(999);
    }

    @Test
    public void testSaveMovie() {
        // Подготовка тестовых данных
        Movie movie = new Movie();
        movie.setTitle("Новый фильм");
        
        Movie savedMovie = new Movie();
        savedMovie.setId(1);
        savedMovie.setTitle("Новый фильм");
        
        // Настройка поведения мока
        when(movieRepository.save(any(Movie.class))).thenReturn(savedMovie);
        
        // Вызов тестируемого метода
        Movie result = movieService.save(movie);
        
        // Проверка результатов
        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Новый фильм", result.getTitle());
        
        // Проверка вызова метода репозитория
        verify(movieRepository, times(1)).save(movie);
    }

    @Test
    public void testDeleteMovie() {
        // Подготовка тестовых данных
        Movie movie = new Movie();
        movie.setId(1);
        movie.setTitle("Фильм для удаления");
        
        // Настройка поведения мока
        when(movieRepository.findById(1)).thenReturn(Optional.of(movie));
        doNothing().when(movieRepository).deleteById(1);
        
        // Вызов тестируемого метода
        boolean result = movieService.deleteById(1);
        
        // Проверка результатов
        assertTrue(result);
        
        // Проверка вызова методов репозитория
        verify(movieRepository, times(1)).findById(1);
        verify(movieRepository, times(1)).deleteById(1);
    }

    @Test
    public void testDeleteMovieNotFound() {
        // Настройка поведения мока
        when(movieRepository.findById(999)).thenReturn(Optional.empty());
        
        // Вызов тестируемого метода
        boolean result = movieService.deleteById(999);
        
        // Проверка результатов
        assertFalse(result);
        
        // Проверка вызова методов репозитория
        verify(movieRepository, times(1)).findById(999);
        verify(movieRepository, never()).deleteById(anyInt());
    }
}
