package com.example.backend.repository;

import com.example.backend.model.CinemaRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CinemaRoomRepository extends JpaRepository<CinemaRoom, Integer> {
    Optional<CinemaRoom> findByCinemaRoomName(String cinemaRoomName);
    boolean existsByCinemaRoomName(String cinemaRoomName);
}
