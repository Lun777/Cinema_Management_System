package com.example.backend.controller;

import com.example.backend.dto.SeanceHallDto;
import com.example.backend.dto.SeatStatusDto;
import com.example.backend.dto.SeatReservationRequest;
import com.example.backend.dto.MovieWithSeancesDto;
import com.example.backend.dto.SeanceDto;
import com.example.backend.dto.CinemaRoomDto;
import com.example.backend.dto.GenreDto;
import com.example.backend.model.*;
import com.example.backend.repository.SeanceRepository;
import com.example.backend.repository.SeatRepository;
import com.example.backend.repository.SeatReservationRepository;
import com.example.backend.repository.TicketRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.repository.MovieRepository;
import com.example.backend.repository.CinemaRoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import com.example.backend.service.TicketService;

import org.springframework.web.bind.annotation.CookieValue;
import com.example.backend.security.JwtTokenProvider;

@RestController
@RequestMapping("/api/seances")
public class SeanceController {
    @Autowired
    private SeanceRepository seanceRepository;
    @Autowired
    private SeatRepository seatRepository;
    @Autowired
    private SeatReservationRepository seatReservationRepository;
    @Autowired
    private TicketRepository ticketRepository;
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private TicketService ticketService;
    @Autowired
    private MovieRepository movieRepository;
    @Autowired
    private CinemaRoomRepository cinemaRoomRepository;
    @Autowired
    private JwtTokenProvider tokenProvider;

    // Получить схему зала и статус мест для сеанса
    @GetMapping("/{seanceId}/hall")
    public ResponseEntity<SeanceHallDto> getSeanceHall(@PathVariable Integer seanceId, 
                                                     Authentication authentication, 
                                                     @CookieValue(value = "access_token", required = false) String accessToken) {
        Optional<Seance> seanceOpt = seanceRepository.findById(seanceId);
        if (!seanceOpt.isPresent()) return ResponseEntity.notFound().build();
        Seance seance = seanceOpt.get();
        // --- ОЧИСТКА ПРОСРОЧЕННЫХ РЕЗЕРВАЦИЙ ---
        List<SeatReservation> seatReservations = seatReservationRepository.findBySeance(seance);
        LocalDateTime now = LocalDateTime.now();
        for (SeatReservation reservation : seatReservations) {
            if (reservation.getEndReservation() != null && reservation.getEndReservation().isBefore(now)) {
                seatReservationRepository.delete(reservation);
            }
        }
        // --- КОНЕЦ ОЧИСТКИ ---
        CinemaRoom room = seance.getCinemaRoom();
        List<Seat> seats = seatRepository.findByCinemaRoom(room);
        seatReservations = seatReservationRepository.findBySeance(seance); // обновляем после удаления
        List<Ticket> tickets = ticketRepository.findBySeance(seance);
        String username = null;
        if (authentication != null && authentication.isAuthenticated()) {
            username = authentication.getName();
        } else if (accessToken != null && tokenProvider.validateToken(accessToken)) {
            username = tokenProvider.getUsernameFromJWT(accessToken);
        }

        Map<Integer, SeatReservation> seatIdToReservation = seatReservations.stream().collect(Collectors.toMap(r -> r.getSeat().getId(), r -> r));
        Map<Integer, Ticket> seatIdToTicket = tickets.stream().collect(Collectors.toMap(t -> t.getSeat().getId(), t -> t));
        List<SeatStatusDto> seatStatuses = new ArrayList<>();
        for (Seat seat : seats) {
            SeatStatusDto dto = new SeatStatusDto();
            dto.setSeatId(seat.getId());
            dto.setRow(seat.getRow());
            dto.setNumber(seat.getSeatNumber());
            Ticket ticket = seatIdToTicket.get(seat.getId());
            SeatReservation reservation = seatIdToReservation.get(seat.getId());
            boolean boughtByUser = false;
            boolean reservedByUser = false;
            boolean reservedByOther = false;
            if (ticket != null) {
                dto.setReserved(true); // место куплено
                boolean owned = ticket.getUser() != null && ticket.getUser().getEmail().equals(username);
                dto.setOwnedByUser(owned);
                boughtByUser = owned;
                reservedByOther = !owned;
            } else if (reservation != null) {
                dto.setReserved(true); // место только зарезервировано
                boolean owned = reservation.getUser() != null && reservation.getUser().getEmail().equals(username);
                dto.setOwnedByUser(owned);
                reservedByUser = owned;
                reservedByOther = !owned;
            } else {
                dto.setReserved(false);
                dto.setOwnedByUser(false);
            }
            dto.setBoughtByUser(boughtByUser);
            dto.setReservedByUser(reservedByUser);
            dto.setReservedByOther(reservedByOther);
            seatStatuses.add(dto);
        }
        SeanceHallDto hallDto = new SeanceHallDto();
        hallDto.setSeanceId(seance.getId());
        hallDto.setHallName(room.getCinemaRoomName());
        hallDto.setRows(room.getTotalSeats() / 10);
        hallDto.setSeatsPerRow(10);
        hallDto.setSeats(seatStatuses);
        hallDto.setStartTime(seance.getStartTime() != null ? seance.getStartTime().toString() : null);
        hallDto.setEndTime(seance.getEndTime() != null ? seance.getEndTime().toString() : null);
        hallDto.setPrice(seance.getPrice() != null ? seance.getPrice().doubleValue() : null);
        return ResponseEntity.ok(hallDto);
    }

    // Бронь места
    @PostMapping("/{seanceId}/reserve")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> reserveSeat(@PathVariable Integer seanceId, @RequestBody SeatReservationRequest req, Authentication authentication) {
        Optional<Seance> seanceOpt = seanceRepository.findById(seanceId);
        if (!seanceOpt.isPresent()) return ResponseEntity.notFound().build();
        Seance seance = seanceOpt.get();
        Optional<Seat> seatOpt = seatRepository.findById(req.getSeatId());
        if (!seatOpt.isPresent()) return ResponseEntity.badRequest().body("Seat not found");
        Seat seat = seatOpt.get();
        // Проверяем, что место не забронировано и не куплено
        if (seatReservationRepository.existsBySeanceAndSeat(seance, seat)) {
            return ResponseEntity.badRequest().body("Seat already reserved");
        }
        if (ticketRepository.existsBySeanceAndSeat(seance, seat)) {
            return ResponseEntity.badRequest().body("Seat already purchased");
        }
        // Получить пользователя из authentication
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return ResponseEntity.status(401).body("User not found");
        
        // Проверяем количество уже забронированных мест пользователем для этого сеанса
        List<SeatReservation> userReservations = seatReservationRepository.findBySeanceAndUser(seance, user);
        if (userReservations.size() >= 5) {
            return ResponseEntity.badRequest().body("You can reserve maximum 5 seats at once");
        }
        
        // Создаём бронь на 15 минут
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endReservation = now.plusMinutes(15);
        
        // Если у пользователя уже есть брони, обновляем время для всех
        if (!userReservations.isEmpty()) {
            for (SeatReservation reservation : userReservations) {
                reservation.setEndReservation(endReservation);
                seatReservationRepository.save(reservation);
            }
        }
        
        SeatReservation reservation = new SeatReservation();
        reservation.setSeance(seance);
        reservation.setSeat(seat);
        reservation.setUser(user);
        reservation.setStartReservation(now);
        reservation.setEndReservation(endReservation);
        seatReservationRepository.save(reservation);
        
        // Возвращаем информацию о времени окончания брони и количестве забронированных мест
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Seat reserved successfully");
        response.put("endTime", endReservation.toString());
        response.put("reservationsCount", userReservations.size() + 1);
        
        return ResponseEntity.ok(response);
    }

    // Покупка билета (подтверждение брони)
    @PostMapping("/{seanceId}/buy")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> buyTicket(@PathVariable Integer seanceId, @RequestBody SeatReservationRequest req, Authentication authentication) {
        Optional<Seance> seanceOpt = seanceRepository.findById(seanceId);
        if (!seanceOpt.isPresent()) return ResponseEntity.notFound().build();
        Seance seance = seanceOpt.get();
        Optional<Seat> seatOpt = seatRepository.findById(req.getSeatId());
        if (!seatOpt.isPresent()) return ResponseEntity.badRequest().body("Seat not found");
        Seat seat = seatOpt.get();
        // Получить пользователя из authentication
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return ResponseEntity.status(401).body("User not found");
        
        // Проверяем, что есть бронь на это место для пользователя
        Optional<SeatReservation> reservationOpt = seatReservationRepository.findBySeanceAndSeatAndUser(seance, seat, user);
        if (!reservationOpt.isPresent()) return ResponseEntity.badRequest().body("Reservation not found");
        
        // Проверяем, хватает ли денег у пользователя
        double ticketPrice = seance.getPrice() != null ? seance.getPrice().doubleValue() : 0;
        UserData userData = user.getUserData();
        
        if (userData == null || userData.getCash() < ticketPrice) {
            return ResponseEntity.badRequest().body("Insufficient funds");
        }
        
        // Списываем деньги
        userData.setCash(userData.getCash() - ticketPrice);
        user.setUserData(userData);
        userRepository.save(user);
        
        // Создаём билет
        Ticket ticket = new Ticket();
        ticket.setSeance(seance);
        ticket.setSeat(seat);
        ticket.setUser(user);
        ticket.setPurchaseTime(java.time.LocalDateTime.now());
        ticket.setPrice(seance.getPrice());
        ticketRepository.save(ticket);
        
        // Удаляем бронь
        seatReservationRepository.delete(reservationOpt.get());
        
        return ResponseEntity.ok(Map.of(
            "message", "Ticket purchased successfully",
            "ticketId", ticket.getId(),
            "remainingBalance", userData.getCash()
        ));
    }
    
    // Покупка всех забронированных билетов
    @PostMapping("/{seanceId}/buy-all")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> buyAllTickets(
            @PathVariable Integer seanceId, 
            @RequestParam(required = false) Boolean cashier,
            Authentication authentication) {
        Optional<Seance> seanceOpt = seanceRepository.findById(seanceId);
        if (!seanceOpt.isPresent()) return ResponseEntity.notFound().build();
        Seance seance = seanceOpt.get();
        
        // Получить пользователя из authentication
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return ResponseEntity.status(401).body("User not found");
        
        // Проверяем, является ли пользователь кассиром
        boolean isCashier = Boolean.TRUE.equals(cashier) || (user.getUserType() != null && user.getUserType().name().equals("CASHIER"));
        
        // Находим все брони пользователя для этого сеанса
        List<SeatReservation> reservations = seatReservationRepository.findBySeanceAndUser(seance, user);
        if (reservations.isEmpty()) {
            return ResponseEntity.badRequest().body("No reservations found");
        }
        
        // Считаем общую стоимость
        double totalPrice = seance.getPrice() != null ? seance.getPrice().doubleValue() * reservations.size() : 0;
        UserData userData = user.getUserData();
        
        // Проверяем, хватает ли денег (только для обычных пользователей)
        if (!isCashier && (userData == null || userData.getCash() < totalPrice)) {
            return ResponseEntity.badRequest().body(Map.of(
                "message", "Insufficient funds",
                "required", totalPrice,
                "available", userData != null ? userData.getCash() : 0
            ));
        }
        
        // Списываем деньги (только для обычных пользователей)
        if (!isCashier) {
            userData.setCash(userData.getCash() - totalPrice);
            user.setUserData(userData);
            userRepository.save(user);
        }
        
        // Создаём билеты и удаляем брони
        List<Integer> ticketIds = new ArrayList<>();
        for (SeatReservation reservation : reservations) {
            Ticket ticket = new Ticket();
            ticket.setSeance(seance);
            ticket.setSeat(reservation.getSeat());
            
            // Если это кассир, то не привязываем билет к пользователю
            if (!isCashier) {
                ticket.setUser(user);
            }
            
            ticket.setPurchaseTime(java.time.LocalDateTime.now());
            ticket.setPrice(seance.getPrice());
            ticketRepository.save(ticket);
            ticketIds.add(ticket.getId());
            
            // Удаляем бронь
            seatReservationRepository.delete(reservation);
        }
        
        // Формируем ответ в зависимости от роли
        if (isCashier) {
            return ResponseEntity.ok(Map.of(
                "message", "Tickets sold successfully",
                "ticketCount", ticketIds.size(),
                "ticketIds", ticketIds,
                "totalPrice", totalPrice
            ));
        } else {
            return ResponseEntity.ok(Map.of(
                "message", "All tickets purchased successfully",
                "ticketCount", ticketIds.size(),
                "ticketIds", ticketIds,
                "totalPrice", totalPrice,
                "remainingBalance", userData.getCash()
            ));
        }
    }
    
    // Скачать билеты после покупки кассиром
    @GetMapping("/{seanceId}/download-tickets")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<byte[]> downloadTickets(
            @PathVariable Integer seanceId, 
            @RequestParam List<Integer> ticketIds,
            Authentication authentication) {
        
        // Проверяем пользователя
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return ResponseEntity.status(401).build();
        
        // Проверяем, является ли пользователь кассиром
        boolean isCashier = user.getUserType() != null && user.getUserType().name().equals("CASHIER");
        if (!isCashier) {
            return ResponseEntity.status(403).body(null);
        }
        
        // Получаем билеты по ID
        List<Ticket> tickets = ticketRepository.findAllById(ticketIds);
        if (tickets.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        
        // Проверяем, что все билеты относятся к указанному сеансу
        for (Ticket ticket : tickets) {
            if (ticket.getSeance() == null || !ticket.getSeance().getId().equals(seanceId)) {
                return ResponseEntity.badRequest().build();
            }
        }
        
        // Генерируем PDF с билетами
        return ticketService.generateMultipleTicketsPdf(tickets);
    }
    
    // Получить общую стоимость забронированных мест
    @GetMapping("/{seanceId}/reservation-price")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getReservationPrice(@PathVariable Integer seanceId, Authentication authentication) {
        Optional<Seance> seanceOpt = seanceRepository.findById(seanceId);
        if (!seanceOpt.isPresent()) return ResponseEntity.notFound().build();
        Seance seance = seanceOpt.get();
        
        // Получить пользователя из authentication
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return ResponseEntity.status(401).body("User not found");
        
        // Находим все брони пользователя для этого сеанса
        List<SeatReservation> reservations = seatReservationRepository.findBySeanceAndUser(seance, user);
        
        // Считаем общую стоимость
        double pricePerSeat = seance.getPrice() != null ? seance.getPrice().doubleValue() : 0;
        double totalPrice = pricePerSeat * reservations.size();
        
        // Получаем текущий баланс пользователя
        UserData userData = user.getUserData();
        double balance = userData != null ? userData.getCash() : 0;
        
        return ResponseEntity.ok(Map.of(
            "reservationsCount", reservations.size(),
            "pricePerSeat", pricePerSeat,
            "totalPrice", totalPrice,
            "userBalance", balance,
            "canPurchase", balance >= totalPrice && !reservations.isEmpty()
        ));
    }

    // Отмена брони места
    @DeleteMapping("/{seanceId}/reserve/{seatId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> cancelReservation(@PathVariable Integer seanceId, 
                                             @PathVariable Integer seatId, 
                                             Authentication authentication) {
        Optional<Seance> seanceOpt = seanceRepository.findById(seanceId);
        if (!seanceOpt.isPresent()) return ResponseEntity.notFound().build();
        Seance seance = seanceOpt.get();
        
        Optional<Seat> seatOpt = seatRepository.findById(seatId);
        if (!seatOpt.isPresent()) return ResponseEntity.badRequest().body("Seat not found");
        Seat seat = seatOpt.get();
        
        // Получить пользователя из authentication
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return ResponseEntity.status(401).body("User not found");
        
        // Найти бронь для этого места и пользователя
        Optional<SeatReservation> reservationOpt = seatReservationRepository.findBySeanceAndSeatAndUser(seance, seat, user);
        if (!reservationOpt.isPresent()) {
            return ResponseEntity.badRequest().body("Reservation not found or not yours");
        }
        
        // Удаляем бронь
        seatReservationRepository.delete(reservationOpt.get());
        
        return ResponseEntity.ok().build();
    }

    // Получить время до конца резервации
    @GetMapping("/{seanceId}/reservation-time")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getReservationTime(@PathVariable Integer seanceId, Authentication authentication) {
        Optional<Seance> seanceOpt = seanceRepository.findById(seanceId);
        if (!seanceOpt.isPresent()) return ResponseEntity.notFound().build();
        Seance seance = seanceOpt.get();
        
        // Получить пользователя из authentication
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return ResponseEntity.status(401).body("User not found");
        
        // Найти все брони пользователя для этого сеанса
        List<SeatReservation> reservations = seatReservationRepository.findBySeanceAndUser(seance, user);
        if (reservations.isEmpty()) {
            return ResponseEntity.ok(Map.of("hasReservations", false));
        }
        
        // Берем время окончания первой брони (они все должны быть одинаковыми)
        LocalDateTime endTime = reservations.get(0).getEndReservation();
        
        return ResponseEntity.ok(Map.of(
            "hasReservations", true,
            "endTime", endTime.toString(),
            "reservationsCount", reservations.size()
        ));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> create(@RequestBody Seance seance) {
        // Проверка пересечения времени в зале
        if (seance.getCinemaRoom() == null || seance.getCinemaRoom().getId() == null) {
            return ResponseEntity.badRequest().body("Cinema room must be specified");
        }
        if (seance.getStartTime() == null || seance.getEndTime() == null) {
            return ResponseEntity.badRequest().body("Start and end time must be specified");
        }
        if (!checkNoOverlap(seance.getCinemaRoom().getId(), seance.getStartTime(), seance.getEndTime(), null)) {
            return ResponseEntity.badRequest().body("Seance time overlaps with another seance in this room");
        }
        // Привязка фильма
        if (seance.getMovie() != null && seance.getMovie().getId() != null) {
            Optional<Movie> movieOpt = movieRepository.findById(seance.getMovie().getId());
            if (movieOpt.isPresent()) {
                seance.setMovie(movieOpt.get());
            } else {
                return ResponseEntity.badRequest().body("Movie not found");
            }
        } else {
            seance.setMovie(null);
        }
        // Привязка зала
        Optional<CinemaRoom> roomOpt = cinemaRoomRepository.findById(seance.getCinemaRoom().getId());
        if (roomOpt.isPresent()) {
            seance.setCinemaRoom(roomOpt.get());
        } else {
            return ResponseEntity.badRequest().body("Cinema room not found");
        }
        return ResponseEntity.ok(seanceRepository.save(seance));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> update(@PathVariable Integer id, @RequestBody Seance updated) {
        return seanceRepository.findById(id)
                .map(seance -> {
                    if (updated.getStartTime() == null || updated.getEndTime() == null) {
                        return ResponseEntity.badRequest().body("Start and end time must be specified");
                    }
                    Integer roomId = updated.getCinemaRoom() != null ? updated.getCinemaRoom().getId() : (seance.getCinemaRoom() != null ? seance.getCinemaRoom().getId() : null);
                    if (roomId == null) {
                        return ResponseEntity.badRequest().body("Cinema room must be specified");
                    }
                    if (!checkNoOverlap(roomId, updated.getStartTime(), updated.getEndTime(), id)) {
                        return ResponseEntity.badRequest().body("Seance time overlaps with another seance in this room");
                    }
                    seance.setStartTime(updated.getStartTime());
                    seance.setEndTime(updated.getEndTime());
                    seance.setPrice(updated.getPrice());
                    // Привязка фильма
                    if (updated.getMovie() != null && updated.getMovie().getId() != null) {
                        Optional<Movie> movieOpt = movieRepository.findById(updated.getMovie().getId());
                        if (movieOpt.isPresent()) {
                            seance.setMovie(movieOpt.get());
                        } else {
                            return ResponseEntity.badRequest().body("Movie not found");
                        }
                    } else {
                        seance.setMovie(null);
                    }
                    // Привязка зала
                    Optional<CinemaRoom> roomOpt = cinemaRoomRepository.findById(roomId);
                    if (roomOpt.isPresent()) {
                        seance.setCinemaRoom(roomOpt.get());
                    } else {
                        return ResponseEntity.badRequest().body("Cinema room not found");
                    }
                    return ResponseEntity.ok(seanceRepository.save(seance));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        if (!seanceRepository.existsById(id)) return ResponseEntity.notFound().build();
        seanceRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    private boolean checkNoOverlap(Integer cinemaRoomId, LocalDateTime start, LocalDateTime end, Integer ignoreSeanceId) {
        // Оптимизировано: ищем только сеансы этого зала и дня
        LocalDate date = start.toLocalDate();
        List<Seance> seances = seanceRepository.findByCinemaRoomAndDate(cinemaRoomId, date);
        for (Seance s : seances) {
            if (ignoreSeanceId != null && s.getId().equals(ignoreSeanceId)) continue;
            // Проверка на пересечение интервалов
            if (start.isBefore(s.getEndTime()) && end.isAfter(s.getStartTime())) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * Получить фильмы с сеансами на конкретную дату
     * @param dateStr Дата в формате yyyy-MM-dd
     * @return Список фильмов с сеансами на указанную дату
     */
    @GetMapping("/date/{dateStr}")
    public ResponseEntity<List<MovieWithSeancesDto>> getMoviesWithSeancesByDate(@PathVariable String dateStr) {
        try {
            // Парсим дату из строки
            LocalDate date = LocalDate.parse(dateStr);
            
            // Получаем все сеансы на указанную дату
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.plusDays(1).atStartOfDay().minusSeconds(1);
            List<Seance> seances = seanceRepository.findByStartTimeBetween(startOfDay, endOfDay);
            
            // Группируем сеансы по фильмам
            Map<Movie, List<Seance>> movieSeancesMap = new HashMap<>();
            for (Seance seance : seances) {
                if (seance.getMovie() != null) {
                    movieSeancesMap.computeIfAbsent(seance.getMovie(), k -> new ArrayList<>()).add(seance);
                }
            }
            
            // Преобразуем в DTO
            List<MovieWithSeancesDto> result = new ArrayList<>();
            for (Map.Entry<Movie, List<Seance>> entry : movieSeancesMap.entrySet()) {
                Movie movie = entry.getKey();
                List<Seance> movieSeances = entry.getValue();
                
                // Создаем DTO для фильма
                MovieWithSeancesDto movieDto = new MovieWithSeancesDto();
                movieDto.setId(movie.getId());
                movieDto.setTitle(movie.getTitle());
                
                // Получаем описание из постера, если он есть
                if (movie.getPoster() != null) {
                    movieDto.setDescription(movie.getPoster().getDescription());
                    movieDto.setPosterUrl(movie.getPoster().getPosterURL());
                } else {
                    movieDto.setDescription("");
                    movieDto.setPosterUrl("");
                }
                
                // Добавляем жанр
                List<GenreDto> genreDtos = new ArrayList<>();
                if (movie.getGenre() != null) {
                    GenreDto genreDto = new GenreDto();
                    genreDto.setId(movie.getGenre().getId());
                    genreDto.setGenreName(movie.getGenre().getGenreName());
                    genreDtos.add(genreDto);
                }
                movieDto.setGenres(genreDtos);
                
                // Добавляем сеансы
                List<SeanceDto> seanceDtos = new ArrayList<>();
                for (Seance seance : movieSeances) {
                    SeanceDto seanceDto = new SeanceDto();
                    seanceDto.setId(seance.getId());
                    seanceDto.setStartTime(seance.getStartTime());
                    seanceDto.setEndTime(seance.getEndTime());
                    seanceDto.setPrice(seance.getPrice() != null ? seance.getPrice().doubleValue() : null);
                    
                    // Добавляем информацию о зале
                    if (seance.getCinemaRoom() != null) {
                        CinemaRoomDto roomDto = new CinemaRoomDto();
                        roomDto.setId(seance.getCinemaRoom().getId());
                        roomDto.setCinemaRoomName(seance.getCinemaRoom().getCinemaRoomName());
                        seanceDto.setCinemaRoom(roomDto);
                    }
                    
                    seanceDtos.add(seanceDto);
                }
                
                // Сортируем сеансы по времени начала
                seanceDtos.sort(Comparator.comparing(SeanceDto::getStartTime));
                movieDto.setSeances(seanceDtos);
                
                result.add(movieDto);
            }
            
            // Сортируем фильмы по названию
            result.sort(Comparator.comparing(MovieWithSeancesDto::getTitle));
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }
}
