package com.example.backend.service;

import com.example.backend.model.CinemaRoom;
import com.example.backend.model.Seat;
import com.example.backend.repository.CinemaRoomRepository;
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
import static org.mockito.Mockito.*;

public class CinemaRoomServiceTest {

    @Mock
    private CinemaRoomRepository cinemaRoomRepository;

    @InjectMocks
    private CinemaRoomService cinemaRoomService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testFindCinemaRoomById() {
        // Подготовка тестовых данных
        CinemaRoom cinemaRoom = new CinemaRoom();
        cinemaRoom.setId(1);
        cinemaRoom.setCinemaRoomName("Зал 1");
        
        // Настройка поведения мока
        when(cinemaRoomRepository.findById(1)).thenReturn(Optional.of(cinemaRoom));
        
        // Вызов тестируемого метода
        Optional<CinemaRoom> result = cinemaRoomService.findById(1);
        
        // Проверка результатов
        assertTrue(result.isPresent());
        assertEquals(1, result.get().getId());
        assertEquals("Зал 1", result.get().getCinemaRoomName());
        
        // Проверка вызова метода репозитория
        verify(cinemaRoomRepository, times(1)).findById(1);
    }

    @Test
    public void testSaveCinemaRoom() {
        // Подготовка тестовых данных
        CinemaRoom cinemaRoom = new CinemaRoom();
        cinemaRoom.setCinemaRoomName("Новый зал");
        
        CinemaRoom savedCinemaRoom = new CinemaRoom();
        savedCinemaRoom.setId(1);
        savedCinemaRoom.setCinemaRoomName("Новый зал");
        
        // Настройка поведения мока
        when(cinemaRoomRepository.save(any(CinemaRoom.class))).thenReturn(savedCinemaRoom);
        
        // Вызов тестируемого метода
        CinemaRoom result = cinemaRoomService.save(cinemaRoom);
        
        // Проверка результатов
        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Новый зал", result.getCinemaRoomName());
        
        // Проверка вызова метода репозитория
        verify(cinemaRoomRepository, times(1)).save(cinemaRoom);
    }

    @Test
    public void testGetSeatsForCinemaRoom() {
        // Подготовка тестовых данных
        CinemaRoom cinemaRoom = new CinemaRoom();
        cinemaRoom.setId(1);
        cinemaRoom.setCinemaRoomName("Зал 1");
        
        List<Seat> seats = new ArrayList<>();
        Seat seat1 = new Seat();
        seat1.setId(1);
        seat1.setRow('A');
        seat1.setSeatNumber(1);
        seat1.setCinemaRoom(cinemaRoom);
        
        Seat seat2 = new Seat();
        seat2.setId(2);
        seat2.setRow('A');
        seat2.setSeatNumber(2);
        seat2.setCinemaRoom(cinemaRoom);
        
        seats.add(seat1);
        seats.add(seat2);
        
        cinemaRoom.setSeats(seats);
        
        // Настройка поведения мока
        when(cinemaRoomRepository.findById(1)).thenReturn(Optional.of(cinemaRoom));
        
        // Вызов тестируемого метода
        List<Seat> result = cinemaRoomService.getSeatsForCinemaRoom(1);
        
        // Проверка результатов
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals('A', result.get(0).getRow());
        assertEquals(1, result.get(0).getSeatNumber());
        assertEquals('A', result.get(1).getRow());
        assertEquals(2, result.get(1).getSeatNumber());
        
        // Проверка вызова метода репозитория
        verify(cinemaRoomRepository, times(1)).findById(1);
    }
}
