package com.example.backend.repository;

import com.example.backend.model.SeatReservation;
import com.example.backend.model.Seance;
import com.example.backend.model.Seat;
import com.example.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SeatReservationRepository extends JpaRepository<SeatReservation, Integer> {
    @Query("SELECT r FROM SeatReservation r WHERE r.user = :user AND r.seance.startTime > :now")
    List<SeatReservation> findActiveByUser(@Param("user") User user, @Param("now") LocalDateTime now);

    boolean existsBySeanceAndSeat(Seance seance, Seat seat);
    Optional<SeatReservation> findBySeanceAndSeatAndUser(Seance seance, Seat seat, User user);
    List<SeatReservation> findBySeance(Seance seance);

    // Поиск бронирований по сеансу и пользователю
    List<SeatReservation> findBySeanceAndUser(Seance seance, User user);
    
    // Поиск всех бронирований пользователя
    List<SeatReservation> findByUser(User user);
}
