package com.example.backend.repository;

import com.example.backend.model.Seat;
import com.example.backend.model.CinemaRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Integer> {
    List<Seat> findByCinemaRoom(CinemaRoom cinemaRoom);
}
