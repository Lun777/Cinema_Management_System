package com.example.backend.service;

import com.example.backend.model.*;
import com.example.backend.repository.SeatRepository;
import com.example.backend.repository.SeanceRepository;
import com.example.backend.repository.TicketRepository;
import com.example.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.io.IOException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private SeanceRepository seanceRepository;

    @Mock
    private SeatRepository seatRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TicketService ticketService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testBuyTicket() {
        // Подготовка тестовых данных
        LocalDateTime futureTime = LocalDateTime.now().plusDays(1);
        
        Movie movie = new Movie();
        movie.setId(1);
        movie.setTitle("Тестовый фильм");
        movie.setDuration(120);
        
        CinemaRoom cinemaRoom = new CinemaRoom();
        cinemaRoom.setId(1);
        cinemaRoom.setCinemaRoomName("Зал 1");
        
        Seance seance = new Seance();
        seance.setId(1);
        seance.setMovie(movie);
        seance.setCinemaRoom(cinemaRoom);
        seance.setStartTime(futureTime);
        seance.setPrice(new BigDecimal("15.0"));
        
        Seat seat = new Seat();
        seat.setId(1);
        seat.setRow('A');
        seat.setSeatNumber(1);
        seat.setCinemaRoom(cinemaRoom);
        
        UserData userData = new UserData();
        userData.setId(1);
        userData.setCash(100.0);
        
        User user = new User();
        user.setId(1);
        user.setEmail("user@example.com");
        user.setUserData(userData);
        
        Ticket ticket = new Ticket();
        ticket.setId(1);
        ticket.setSeance(seance);
        ticket.setSeat(seat);
        ticket.setUser(user);
        ticket.setPrice(new BigDecimal("15.0"));
        ticket.setPurchaseTime(LocalDateTime.now());
        
        // Настройка поведения моков
        when(seanceRepository.findById(1)).thenReturn(Optional.of(seance));
        when(seatRepository.findById(1)).thenReturn(Optional.of(seat));
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(ticketRepository.existsBySeanceAndSeat(seance, seat)).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(ticketRepository.save(any(Ticket.class))).thenReturn(ticket);
        
        // Вызов тестируемого метода
        Ticket result = ticketService.buyTicket(1, 1, "user@example.com");
        
        // Проверка результатов
        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals(seance, result.getSeance());
        assertEquals(seat, result.getSeat());
        assertEquals(user, result.getUser());
        assertEquals(new BigDecimal("15.0"), result.getPrice());
        
        // Проверка вызова методов репозитория
        verify(seanceRepository, times(1)).findById(1);
        verify(seatRepository, times(1)).findById(1);
        verify(userRepository, times(1)).findByEmail("user@example.com");
        verify(ticketRepository, times(1)).existsBySeanceAndSeat(seance, seat);
        verify(userRepository, times(1)).save(user);
        verify(ticketRepository, times(1)).save(any(Ticket.class));
    }

    @Test
    public void testBuyTicketSeatAlreadyOccupied() {
        // Подготовка тестовых данных
        LocalDateTime futureTime = LocalDateTime.now().plusDays(1);
        
        Seance seance = new Seance();
        seance.setId(1);
        seance.setStartTime(futureTime);
        seance.setPrice(new BigDecimal("15.0"));
        
        Seat seat = new Seat();
        seat.setId(1);
        
        UserData userData = new UserData();
        userData.setCash(100.0);
        
        User user = new User();
        user.setId(1);
        user.setEmail("user@example.com");
        user.setUserData(userData);
        
        // Настройка поведения моков
        when(seanceRepository.findById(1)).thenReturn(Optional.of(seance));
        when(seatRepository.findById(1)).thenReturn(Optional.of(seat));
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(ticketRepository.existsBySeanceAndSeat(seance, seat)).thenReturn(true); // Место уже занято
        
        // Вызов тестируемого метода
        Ticket result = ticketService.buyTicket(1, 1, "user@example.com");
        
        // Проверка результатов
        assertNull(result);
        
        // Проверка вызова методов репозитория
        verify(seanceRepository, times(1)).findById(1);
        verify(seatRepository, times(1)).findById(1);
        verify(userRepository, times(1)).findByEmail("user@example.com");
        verify(ticketRepository, times(1)).existsBySeanceAndSeat(seance, seat);
        verify(userRepository, never()).save(any(User.class));
        verify(ticketRepository, never()).save(any(Ticket.class));
    }

    @Test
    public void testCancelTicket() {
        // Подготовка тестовых данных
        LocalDateTime futureTime = LocalDateTime.now().plusDays(1);
        
        Seance seance = new Seance();
        seance.setId(1);
        seance.setStartTime(futureTime);
        seance.setPrice(new BigDecimal("15.0"));
        
        Seat seat = new Seat();
        seat.setId(1);
        
        UserData userData = new UserData();
        userData.setId(1);
        userData.setCash(85.0); // После покупки билета
        
        User user = new User();
        user.setId(1);
        user.setEmail("user@example.com");
        user.setUserData(userData);
        
        Ticket ticket = new Ticket();
        ticket.setId(1);
        ticket.setSeance(seance);
        ticket.setSeat(seat);
        ticket.setUser(user);
        ticket.setPrice(new BigDecimal("15.0"));
        
        // Настройка поведения моков
        when(ticketRepository.findById(1)).thenReturn(Optional.of(ticket));
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);
        doNothing().when(ticketRepository).delete(ticket);
        
        // Вызов тестируемого метода
        boolean result = ticketService.cancelTicket(1, "user@example.com");
        
        // Проверка результатов
        assertTrue(result);
        assertEquals(100.0, user.getUserData().getCash()); // Деньги возвращены
        
        // Проверка вызова методов репозитория
        verify(ticketRepository, times(1)).findById(1);
        verify(userRepository, times(1)).findByEmail("user@example.com");
        verify(userRepository, times(1)).save(user);
        verify(ticketRepository, times(1)).delete(ticket);
    }

    @Test
    public void testCancelTicketAfterSeanceStart() {
        // Подготовка тестовых данных
        LocalDateTime pastTime = LocalDateTime.now().minusHours(1); // Сеанс уже начался
        
        Seance seance = new Seance();
        seance.setId(1);
        seance.setStartTime(pastTime);
        
        User user = new User();
        user.setId(1);
        user.setEmail("user@example.com");
        
        Ticket ticket = new Ticket();
        ticket.setId(1);
        ticket.setSeance(seance);
        ticket.setUser(user);
        
        // Настройка поведения моков
        when(ticketRepository.findById(1)).thenReturn(Optional.of(ticket));
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        
        // Вызов тестируемого метода
        boolean result = ticketService.cancelTicket(1, "user@example.com");
        
        // Проверка результатов
        assertFalse(result); // Отмена невозможна, так как сеанс уже начался
        
        // Проверка вызова методов репозитория
        verify(ticketRepository, times(1)).findById(1);
        verify(userRepository, times(1)).findByEmail("user@example.com");
        verify(userRepository, never()).save(any(User.class));
        verify(ticketRepository, never()).delete(any(Ticket.class));
    }

    @Test
    public void testFindByUser() {
        // Подготовка тестовых данных
        User user = new User();
        user.setId(1);
        user.setEmail("user@example.com");
        
        Movie movie = new Movie();
        movie.setId(1);
        movie.setTitle("Тестовый фильм");
        
        CinemaRoom cinemaRoom = new CinemaRoom();
        cinemaRoom.setId(1);
        cinemaRoom.setCinemaRoomName("Зал 1");
        
        Seance seance1 = new Seance();
        seance1.setId(1);
        seance1.setMovie(movie);
        seance1.setCinemaRoom(cinemaRoom);
        seance1.setStartTime(LocalDateTime.now().plusDays(1));
        
        Seance seance2 = new Seance();
        seance2.setId(2);
        seance2.setMovie(movie);
        seance2.setCinemaRoom(cinemaRoom);
        seance2.setStartTime(LocalDateTime.now().plusDays(2));
        
        Seat seat1 = new Seat();
        seat1.setId(1);
        seat1.setRow('A');
        seat1.setSeatNumber(1);
        
        Seat seat2 = new Seat();
        seat2.setId(2);
        seat2.setRow('A');
        seat2.setSeatNumber(2);
        
        List<Ticket> tickets = new ArrayList<>();
        
        Ticket ticket1 = new Ticket();
        ticket1.setId(1);
        ticket1.setSeance(seance1);
        ticket1.setSeat(seat1);
        ticket1.setUser(user);
        ticket1.setPrice(new BigDecimal("15.0"));
        ticket1.setPurchaseTime(LocalDateTime.now());
        
        Ticket ticket2 = new Ticket();
        ticket2.setId(2);
        ticket2.setSeance(seance2);
        ticket2.setSeat(seat2);
        ticket2.setUser(user);
        ticket2.setPrice(new BigDecimal("15.0"));
        ticket2.setPurchaseTime(LocalDateTime.now());
        
        tickets.add(ticket1);
        tickets.add(ticket2);
        
        // Настройка поведения моков
        when(ticketRepository.findByUser(user)).thenReturn(tickets);
        
        // Вызов тестируемого метода
        List<Ticket> result = ticketService.findByUser(user);
        
        // Проверка результатов
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(1, result.get(0).getId());
        assertEquals(2, result.get(1).getId());
        assertEquals(seance1, result.get(0).getSeance());
        assertEquals(seance2, result.get(1).getSeance());
        
        // Проверка вызова методов репозитория
        verify(ticketRepository, times(1)).findByUser(user);
    }
}
