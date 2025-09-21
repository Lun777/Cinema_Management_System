package com.example.backend.service;

import com.example.backend.model.CinemaRoom;
import com.example.backend.model.Movie;
import com.example.backend.model.Seance;
import com.example.backend.repository.CinemaRoomRepository;
import com.example.backend.repository.MovieRepository;
import com.example.backend.repository.SeanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class SeanceService {

    @Autowired
    private SeanceRepository seanceRepository;
    
    @Autowired
    private MovieRepository movieRepository;
    
    @Autowired
    private CinemaRoomRepository cinemaRoomRepository;
    
    /**
     * Получить все сеансы
     */
    public List<Seance> findAll() {
        return seanceRepository.findAll();
    }
    
    /**
     * Найти сеанс по ID
     */
    public Optional<Seance> findById(Integer id) {
        return seanceRepository.findById(id);
    }
    
    /**
     * Создать новый сеанс
     */
    public Seance create(Seance seance, Integer movieId, Integer cinemaRoomId) {
        Optional<Movie> movieOpt = movieRepository.findById(movieId);
        Optional<CinemaRoom> cinemaRoomOpt = cinemaRoomRepository.findById(cinemaRoomId);
        
        if (!movieOpt.isPresent() || !cinemaRoomOpt.isPresent()) {
            return null;
        }
        
        Movie movie = movieOpt.get();
        CinemaRoom cinemaRoom = cinemaRoomOpt.get();
        
        // Установка времени окончания сеанса на основе продолжительности фильма
        LocalDateTime startTime = seance.getStartTime();
        LocalDateTime endTime = startTime.plusMinutes(movie.getDuration());
        
        seance.setMovie(movie);
        seance.setCinemaRoom(cinemaRoom);
        seance.setEndTime(endTime);
        
        return seanceRepository.save(seance);
    }
    
    /**
     * Обновить сеанс
     */
    public Seance update(Integer id, Seance seanceDetails, Integer movieId, Integer cinemaRoomId) {
        Optional<Seance> seanceOpt = seanceRepository.findById(id);
        if (!seanceOpt.isPresent()) {
            return null;
        }
        
        Seance existingSeance = seanceOpt.get();
        
        // Обновляем фильм, если указан новый ID
        if (movieId != null) {
            Optional<Movie> movieOpt = movieRepository.findById(movieId);
            if (movieOpt.isPresent()) {
                existingSeance.setMovie(movieOpt.get());
                
                // Пересчитываем время окончания сеанса
                if (existingSeance.getStartTime() != null) {
                    existingSeance.setEndTime(existingSeance.getStartTime()
                            .plusMinutes(movieOpt.get().getDuration()));
                }
            }
        }
        
        // Обновляем кинозал, если указан новый ID
        if (cinemaRoomId != null) {
            Optional<CinemaRoom> cinemaRoomOpt = cinemaRoomRepository.findById(cinemaRoomId);
            if (cinemaRoomOpt.isPresent()) {
                existingSeance.setCinemaRoom(cinemaRoomOpt.get());
            }
        }
        
        // Обновляем время начала, если указано новое
        if (seanceDetails.getStartTime() != null) {
            existingSeance.setStartTime(seanceDetails.getStartTime());
            
            // Пересчитываем время окончания сеанса
            if (existingSeance.getMovie() != null) {
                existingSeance.setEndTime(existingSeance.getStartTime()
                        .plusMinutes(existingSeance.getMovie().getDuration()));
            }
        }
        
        // Обновляем цену, если указана новая
        if (seanceDetails.getPrice() != null) {
            existingSeance.setPrice(seanceDetails.getPrice());
        }
        
        return seanceRepository.save(existingSeance);
    }
    
    /**
     * Удалить сеанс
     */
    public boolean deleteById(Integer id) {
        Optional<Seance> seanceOpt = seanceRepository.findById(id);
        if (!seanceOpt.isPresent()) {
            return false;
        }
        seanceRepository.deleteById(id);
        return true;
    }
    
    /**
     * Найти сеансы по ID фильма
     */
    public List<Seance> findByMovieId(Integer movieId) {
        Optional<Movie> movieOpt = movieRepository.findById(movieId);
        if (!movieOpt.isPresent()) {
            return List.of();
        }
        return seanceRepository.findByMovie(movieOpt.get());
    }
    
    /**
     * Найти сеансы по дате
     */
    public List<Seance> findByDate(LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.plusDays(1).atStartOfDay().minusSeconds(1);
        return seanceRepository.findByStartTimeBetween(startOfDay, endOfDay);
    }
    
    /**
     * Найти предстоящие сеансы
     */
    public List<Seance> findUpcoming() {
        LocalDateTime now = LocalDateTime.now();
        return seanceRepository.findByStartTimeAfterOrderByStartTimeAsc(now);
    }
}
