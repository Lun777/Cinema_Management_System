package com.example.backend.repository;

import com.example.backend.model.Seance;
import com.example.backend.model.CinemaRoom;
import com.example.backend.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface SeanceRepository extends JpaRepository<Seance, Integer> {
    @Query("SELECT s FROM Seance s WHERE FUNCTION('DATE', s.startTime) = :date")
    List<Seance> findByDate(@Param("date") LocalDate date);

    @Query("SELECT s FROM Seance s WHERE s.cinemaRoom.id = :roomId AND FUNCTION('DATE', s.startTime) = :date")
    List<Seance> findByCinemaRoomAndDate(@Param("roomId") Integer roomId, @Param("date") LocalDate date);
    
    List<Seance> findByStartTimeBetween(LocalDateTime start, LocalDateTime end);
    
    List<Seance> findByMovieId(Integer movieId);
    
    List<Seance> findByCinemaRoomId(Integer cinemaRoomId);
    
    // Найти сеансы по фильму
    List<Seance> findByMovie(Movie movie);
    
    // Найти предстоящие сеансы, отсортированные по времени начала
    List<Seance> findByStartTimeAfterOrderByStartTimeAsc(LocalDateTime startTime);
}