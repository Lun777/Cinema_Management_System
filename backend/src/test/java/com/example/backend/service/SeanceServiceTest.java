package com.example.backend.service;

import com.example.backend.model.CinemaRoom;
import com.example.backend.model.Movie;
import com.example.backend.model.Seance;
import com.example.backend.repository.CinemaRoomRepository;
import com.example.backend.repository.MovieRepository;
import com.example.backend.repository.SeanceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class SeanceServiceTest {

    @Mock
    private SeanceRepository seanceRepository;

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private CinemaRoomRepository cinemaRoomRepository;

    @InjectMocks
    private SeanceService seanceService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testCreateSeance() {
        // u041fu043eu0434u0433u043eu0442u043eu0432u043au0430 u0442u0435u0441u0442u043eu0432u044bu0445 u0434u0430u043du043du044bu0445
        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
        
        Movie movie = new Movie();
        movie.setId(1);
        movie.setTitle("u0422u0435u0441u0442u043eu0432u044bu0439 u0444u0438u043bu044cu043c");
        movie.setDuration(120);
        
        CinemaRoom cinemaRoom = new CinemaRoom();
        cinemaRoom.setId(1);
        cinemaRoom.setCinemaRoomName("u0417u0430u043b 1");
        
        Seance seance = new Seance();
        seance.setStartTime(startTime);
        seance.setPrice(new BigDecimal("15.0"));
        
        Seance savedSeance = new Seance();
        savedSeance.setId(1);
        savedSeance.setMovie(movie);
        savedSeance.setCinemaRoom(cinemaRoom);
        savedSeance.setStartTime(startTime);
        savedSeance.setEndTime(startTime.plusMinutes(movie.getDuration()));
        savedSeance.setPrice(new BigDecimal("15.0"));
        
        // u041du0430u0441u0442u0440u043eu0439u043au0430 u043fu043eu0432u0435u0434u0435u043du0438u044f u043cu043eu043au043eu0432
        when(movieRepository.findById(1)).thenReturn(Optional.of(movie));
        when(cinemaRoomRepository.findById(1)).thenReturn(Optional.of(cinemaRoom));
        when(seanceRepository.save(any(Seance.class))).thenReturn(savedSeance);
        
        // u0412u044bu0437u043eu0432 u0442u0435u0441u0442u0438u0440u0443u0435u043cu043eu0433u043e u043cu0435u0442u043eu0434u0430
        Seance result = seanceService.create(seance, 1, 1);
        
        // u041fu0440u043eu0432u0435u0440u043au0430 u0440u0435u0437u0443u043bu044cu0442u0430u0442u043eu0432
        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals(movie, result.getMovie());
        assertEquals(cinemaRoom, result.getCinemaRoom());
        assertEquals(startTime, result.getStartTime());
        assertEquals(startTime.plusMinutes(movie.getDuration()), result.getEndTime());
        assertEquals(new BigDecimal("15.0"), result.getPrice());
        
        // u041fu0440u043eu0432u0435u0440u043au0430 u0432u044bu0437u043eu0432u0430 u043cu0435u0442u043eu0434u043eu0432 u0440u0435u043fu043eu0437u0438u0442u043eu0440u0438u044f
        verify(movieRepository, times(1)).findById(1);
        verify(cinemaRoomRepository, times(1)).findById(1);
        verify(seanceRepository, times(1)).save(any(Seance.class));
    }

    @Test
    public void testCreateSeanceWithInvalidMovieId() {
        // u041fu043eu0434u0433u043eu0442u043eu0432u043au0430 u0442u0435u0441u0442u043eu0432u044bu0445 u0434u0430u043du043du044bu0445
        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
        
        CinemaRoom cinemaRoom = new CinemaRoom();
        cinemaRoom.setId(1);
        
        Seance seance = new Seance();
        seance.setStartTime(startTime);
        seance.setPrice(new BigDecimal("15.0"));
        
        // u041du0430u0441u0442u0440u043eu0439u043au0430 u043fu043eu0432u0435u0434u0435u043du0438u044f u043cu043eu043au043eu0432
        when(movieRepository.findById(999)).thenReturn(Optional.empty());
        when(cinemaRoomRepository.findById(1)).thenReturn(Optional.of(cinemaRoom));
        
        // u0412u044bu0437u043eu0432 u0442u0435u0441u0442u0438u0440u0443u0435u043cu043eu0433u043e u043cu0435u0442u043eu0434u0430
        Seance result = seanceService.create(seance, 999, 1);
        
        // u041fu0440u043eu0432u0435u0440u043au0430 u0440u0435u0437u0443u043bu044cu0442u0430u0442u043eu0432
        assertNull(result);
        
        // u041fu0440u043eu0432u0435u0440u043au0430 u0432u044bu0437u043eu0432u0430 u043cu0435u0442u043eu0434u043eu0432 u0440u0435u043fu043eu0437u0438u0442u043eu0440u0438u044f
        verify(movieRepository, times(1)).findById(999);
        verify(cinemaRoomRepository, times(1)).findById(1);
        verify(seanceRepository, never()).save(any(Seance.class));
    }

    @Test
    public void testFindByDate() {
        // u041fu043eu0434u0433u043eu0442u043eu0432u043au0430 u0442u0435u0441u0442u043eu0432u044bu0445 u0434u0430u043du043du044bu0445
        LocalDate date = LocalDate.now();
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.plusDays(1).atStartOfDay().minusSeconds(1);
        
        List<Seance> seances = new ArrayList<>();
        Seance seance1 = new Seance();
        seance1.setId(1);
        seance1.setStartTime(startOfDay.plusHours(10));
        
        Seance seance2 = new Seance();
        seance2.setId(2);
        seance2.setStartTime(startOfDay.plusHours(14));
        
        seances.add(seance1);
        seances.add(seance2);
        
        // u041du0430u0441u0442u0440u043eu0439u043au0430 u043fu043eu0432u0435u0434u0435u043du0438u044f u043cu043eu043au043eu0432
        when(seanceRepository.findByStartTimeBetween(startOfDay, endOfDay)).thenReturn(seances);
        
        // u0412u044bu0437u043eu0432 u0442u0435u0441u0442u0438u0440u0443u0435u043cu043eu0433u043e u043cu0435u0442u043eu0434u0430
        List<Seance> result = seanceService.findByDate(date);
        
        // u041fu0440u043eu0432u0435u0440u043au0430 u0440u0435u0437u0443u043bu044cu0442u0430u0442u043eu0432
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(1, result.get(0).getId());
        assertEquals(2, result.get(1).getId());
        
        // u041fu0440u043eu0432u0435u0440u043au0430 u0432u044bu0437u043eu0432u0430 u043cu0435u0442u043eu0434u043eu0432 u0440u0435u043fu043eu0437u0438u0442u043eu0440u0438u044f
        verify(seanceRepository, times(1)).findByStartTimeBetween(startOfDay, endOfDay);
    }

    @Test
    public void testFindUpcoming() {
        // u041fu043eu0434u0433u043eu0442u043eu0432u043au0430 u0442u0435u0441u0442u043eu0432u044bu0445 u0434u0430u043du043du044bu0445
        LocalDateTime now = LocalDateTime.now();
        
        List<Seance> seances = new ArrayList<>();
        Seance seance1 = new Seance();
        seance1.setId(1);
        seance1.setStartTime(now.plusHours(1));
        
        Seance seance2 = new Seance();
        seance2.setId(2);
        seance2.setStartTime(now.plusHours(3));
        
        seances.add(seance1);
        seances.add(seance2);
        
        // u041du0430u0441u0442u0440u043eu0439u043au0430 u043fu043eu0432u0435u0434u0435u043du0438u044f u043cu043eu043au043eu0432
        when(seanceRepository.findByStartTimeAfterOrderByStartTimeAsc(any(LocalDateTime.class))).thenReturn(seances);
        
        // u0412u044bu0437u043eu0432 u0442u0435u0441u0442u0438u0440u0443u0435u043cu043eu0433u043e u043cu0435u0442u043eu0434u0430
        List<Seance> result = seanceService.findUpcoming();
        
        // u041fu0440u043eu0432u0435u0440u043au0430 u0440u0435u0437u0443u043bu044cu0442u0430u0442u043eu0432
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(1, result.get(0).getId());
        assertEquals(2, result.get(1).getId());
        
        // u041fu0440u043eu0432u0435u0440u043au0430 u0432u044bu0437u043eu0432u0430 u043cu0435u0442u043eu0434u043eu0432 u0440u0435u043fu043eu0437u0438u0442u043eu0440u0438u044f
        verify(seanceRepository, times(1)).findByStartTimeAfterOrderByStartTimeAsc(any(LocalDateTime.class));
    }

    @Test
    public void testDeleteSeance() {
        // u041fu043eu0434u0433u043eu0442u043eu0432u043au0430 u0442u0435u0441u0442u043eu0432u044bu0445 u0434u0430u043du043du044bu0445
        Seance seance = new Seance();
        seance.setId(1);
        
        // u041du0430u0441u0442u0440u043eu0439u043au0430 u043fu043eu0432u0435u0434u0435u043du0438u044f u043cu043eu043au043eu0432
        when(seanceRepository.findById(1)).thenReturn(Optional.of(seance));
        doNothing().when(seanceRepository).deleteById(1);
        
        // u0412u044bu0437u043eu0432 u0442u0435u0441u0442u0438u0440u0443u0435u043cu043eu0433u043e u043cu0435u0442u043eu0434u0430
        boolean result = seanceService.deleteById(1);
        
        // u041fu0440u043eu0432u0435u0440u043au0430 u0440u0435u0437u0443u043bu044cu0442u0430u0442u043eu0432
        assertTrue(result);
        
        // u041fu0440u043eu0432u0435u0440u043au0430 u0432u044bu0437u043eu0432u0430 u043cu0435u0442u043eu0434u043eu0432 u0440u0435u043fu043eu0437u0438u0442u043eu0440u0438u044f
        verify(seanceRepository, times(1)).findById(1);
        verify(seanceRepository, times(1)).deleteById(1);
    }
    
    @Test
    public void testFindByMovie() {
        // u041fu043eu0434u0433u043eu0442u043eu0432u043au0430 u0442u0435u0441u0442u043eu0432u044bu0445 u0434u0430u043du043du044bu0445
        Movie movie = new Movie();
        movie.setId(1);
        movie.setTitle("u0422u0435u0441u0442u043eu0432u044bu0439 u0444u0438u043bu044cu043c");
        
        CinemaRoom cinemaRoom = new CinemaRoom();
        cinemaRoom.setId(1);
        cinemaRoom.setCinemaRoomName("u0417u0430u043b 1");
        
        List<Seance> seances = new ArrayList<>();
        Seance seance1 = new Seance();
        seance1.setId(1);
        seance1.setMovie(movie);
        seance1.setCinemaRoom(cinemaRoom);
        seance1.setStartTime(LocalDateTime.now().plusDays(1));
        seance1.setEndTime(LocalDateTime.now().plusDays(1).plusHours(2));
        seance1.setPrice(new BigDecimal("15.0"));
        
        Seance seance2 = new Seance();
        seance2.setId(2);
        seance2.setMovie(movie);
        seance2.setCinemaRoom(cinemaRoom);
        seance2.setStartTime(LocalDateTime.now().plusDays(2));
        seance2.setEndTime(LocalDateTime.now().plusDays(2).plusHours(2));
        seance2.setPrice(new BigDecimal("15.0"));
        
        seances.add(seance1);
        seances.add(seance2);
        
        // u041du0430u0441u0442u0440u043eu0439u043au0430 u043fu043eu0432u0435u0434u0435u043du0438u044f u043cu043eu043au043eu0432
        when(movieRepository.findById(1)).thenReturn(Optional.of(movie));
        when(seanceRepository.findByMovie(movie)).thenReturn(seances);
        
        // u0412u044bu0437u043eu0432 u0442u0435u0441u0442u0438u0440u0443u0435u043cu043eu0433u043e u043cu0435u0442u043eu0434u0430
        List<Seance> result = seanceService.findByMovieId(movie.getId());
        
        // u041fu0440u043eu0432u0435u0440u043au0430 u0440u0435u0437u0443u043bu044cu0442u0430u0442u043eu0432
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(1, result.get(0).getId());
        assertEquals(2, result.get(1).getId());
        assertEquals(movie, result.get(0).getMovie());
        assertEquals(movie, result.get(1).getMovie());
        
        // u041fu0440u043eu0432u0435u0440u043au0430 u0432u044bu0437u043eu0432u0430 u043cu0435u0442u043eu0434u043eu0432 u0440u0435u043fu043eu0437u0438u0442u043eu0440u0438u044f
        verify(movieRepository, times(1)).findById(1);
        verify(seanceRepository, times(1)).findByMovie(movie);
    }
    
    @Test
    public void testUpdateSeance() {
        // u041fu043eu0434u0433u043eu0442u043eu0432u043au0430 u0442u0435u0441u0442u043eu0432u044bu0445 u0434u0430u043du043du044bu0445
        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
        
        Movie movie = new Movie();
        movie.setId(1);
        movie.setTitle("u0422u0435u0441u0442u043eu0432u044bu0439 u0444u0438u043bu044cu043c");
        movie.setDuration(120);
        
        Movie newMovie = new Movie();
        newMovie.setId(2);
        newMovie.setTitle("u041du043eu0432u044bu0439 u0444u0438u043bu044cu043c");
        newMovie.setDuration(150);
        
        CinemaRoom cinemaRoom = new CinemaRoom();
        cinemaRoom.setId(1);
        cinemaRoom.setCinemaRoomName("u0417u0430u043b 1");
        
        CinemaRoom newCinemaRoom = new CinemaRoom();
        newCinemaRoom.setId(2);
        newCinemaRoom.setCinemaRoomName("u0417u0430u043b 2");
        
        Seance seance = new Seance();
        seance.setId(1);
        seance.setMovie(movie);
        seance.setCinemaRoom(cinemaRoom);
        seance.setStartTime(startTime);
        seance.setEndTime(startTime.plusMinutes(movie.getDuration()));
        seance.setPrice(new BigDecimal("15.0"));
        
        Seance updatedSeance = new Seance();
        updatedSeance.setId(1);
        updatedSeance.setMovie(newMovie);
        updatedSeance.setCinemaRoom(newCinemaRoom);
        updatedSeance.setStartTime(startTime.plusHours(1));
        updatedSeance.setEndTime(startTime.plusHours(1).plusMinutes(newMovie.getDuration()));
        updatedSeance.setPrice(new BigDecimal("20.0"));
        
        // u041du0430u0441u0442u0440u043eu0439u043au0430 u043fu043eu0432u0435u0434u0435u043du0438u044f u043cu043eu043au043eu0432
        when(seanceRepository.findById(1)).thenReturn(Optional.of(seance));
        when(movieRepository.findById(2)).thenReturn(Optional.of(newMovie));
        when(cinemaRoomRepository.findById(2)).thenReturn(Optional.of(newCinemaRoom));
        when(seanceRepository.save(any(Seance.class))).thenReturn(updatedSeance);
        
        // u0412u044bu0437u043eu0432 u0442u0435u0441u0442u0438u0440u0443u0435u043cu043eu0433u043e u043cu0435u0442u043eu0434u0430
        Seance result = seanceService.update(1, updatedSeance, 2, 2);
        
        // u041fu0440u043eu0432u0435u0440u043au0430 u0440u0435u0437u0443u043bu044cu0442u0430u0442u043eu0432
        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals(newMovie, result.getMovie());
        assertEquals(newCinemaRoom, result.getCinemaRoom());
        assertEquals(startTime.plusHours(1), result.getStartTime());
        assertEquals(new BigDecimal("20.0"), result.getPrice());
        
        // u041fu0440u043eu0432u0435u0440u043au0430 u0432u044bu0437u043eu0432u0430 u043cu0435u0442u043eu0434u043eu0432 u0440u0435u043fu043eu0437u0438u0442u043eu0440u0438u044f
        verify(seanceRepository, times(1)).findById(1);
        verify(movieRepository, times(1)).findById(2);
        verify(cinemaRoomRepository, times(1)).findById(2);
        verify(seanceRepository, times(1)).save(any(Seance.class));
    }
}
