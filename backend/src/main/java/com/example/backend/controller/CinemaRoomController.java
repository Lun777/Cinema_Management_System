package com.example.backend.controller;

import com.example.backend.model.CinemaRoom;
import com.example.backend.repository.CinemaRoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cinema-rooms")
@PreAuthorize("hasRole('ADMIN')")
public class CinemaRoomController {
    @Autowired
    private CinemaRoomRepository cinemaRoomRepository;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CinemaRoom room) {
        if (room.getTotalSeats() == null || room.getTotalSeats() % 10 != 0) {
            return ResponseEntity.badRequest().body("Total seats must be a multiple of 10");
        }
        if (room.getCinemaRoomName() == null || room.getCinemaRoomName().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Cinema room name must not be empty");
        }
        if (cinemaRoomRepository.existsByCinemaRoomName(room.getCinemaRoomName())) {
            return ResponseEntity.badRequest().body("Cinema room name must be unique");
        }
        CinemaRoom newRoom = new CinemaRoom();
        newRoom.setCinemaRoomName(room.getCinemaRoomName());
        newRoom.setTotalSeats(room.getTotalSeats());
        return ResponseEntity.ok(cinemaRoomRepository.save(newRoom));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Integer id, @RequestBody CinemaRoom updated) {
        return cinemaRoomRepository.findById(id)
                .map(room -> {
                    if (updated.getTotalSeats() == null || updated.getTotalSeats() % 10 != 0) {
                        return ResponseEntity.badRequest().body("Total seats must be a multiple of 10");
                    }
                    if (updated.getCinemaRoomName() == null || updated.getCinemaRoomName().trim().isEmpty()) {
                        return ResponseEntity.badRequest().body("Cinema room name must not be empty");
                    }
                    // Проверка уникальности имени (разрешить если имя не меняется)
                    if (!room.getCinemaRoomName().equals(updated.getCinemaRoomName()) && cinemaRoomRepository.existsByCinemaRoomName(updated.getCinemaRoomName())) {
                        return ResponseEntity.badRequest().body("Cinema room name must be unique");
                    }
                    room.setCinemaRoomName(updated.getCinemaRoomName());
                    room.setTotalSeats(updated.getTotalSeats());
                    return ResponseEntity.ok(cinemaRoomRepository.save(room));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        if (!cinemaRoomRepository.existsById(id)) return ResponseEntity.notFound().build();
        cinemaRoomRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
