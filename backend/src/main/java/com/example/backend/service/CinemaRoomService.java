package com.example.backend.service;

import com.example.backend.model.CinemaRoom;
import com.example.backend.model.Seat;
import com.example.backend.repository.CinemaRoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CinemaRoomService {

    @Autowired
    private CinemaRoomRepository cinemaRoomRepository;

    /**
     * Получить все кинозалы
     */
    public List<CinemaRoom> findAll() {
        return cinemaRoomRepository.findAll();
    }

    /**
     * Найти кинозал по ID
     */
    public Optional<CinemaRoom> findById(Integer id) {
        return cinemaRoomRepository.findById(id);
    }

    /**
     * Сохранить кинозал
     */
    public CinemaRoom save(CinemaRoom cinemaRoom) {
        return cinemaRoomRepository.save(cinemaRoom);
    }

    /**
     * Получить места для кинозала
     */
    public List<Seat> getSeatsForCinemaRoom(Integer cinemaRoomId) {
        Optional<CinemaRoom> cinemaRoom = cinemaRoomRepository.findById(cinemaRoomId);
        return cinemaRoom.map(CinemaRoom::getSeats).orElse(null);
    }
}
