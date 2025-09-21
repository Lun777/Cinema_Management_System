package com.example.backend.repository;

import com.example.backend.model.Ticket;
import com.example.backend.model.User;
import com.example.backend.model.Seance;
import com.example.backend.model.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Integer> {
    @Query("SELECT t FROM Ticket t WHERE t.user = :user AND t.seance.startTime > :now")
    List<Ticket> findFutureByUser(@Param("user") User user, @Param("now") LocalDateTime now);

    List<Ticket> findBySeance(com.example.backend.model.Seance seance);

    // Проверка существования билета на место и сеанс
    boolean existsBySeanceAndSeat(Seance seance, Seat seat);
    
    // Получить все билеты пользователя
    List<Ticket> findByUser(User user);
}
