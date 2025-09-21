package com.example.backend.controller;

import com.example.backend.dto.ChangePasswordDto;
import com.example.backend.dto.TicketBookingDto;
import com.example.backend.dto.UserProfileDto;
import com.example.backend.model.SeatReservation;
import com.example.backend.model.Ticket;
import com.example.backend.model.User;
import com.example.backend.model.UserData;
import com.example.backend.repository.SeatReservationRepository;
import com.example.backend.repository.TicketRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.repository.UserDataRepository;
import com.example.backend.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseCookie;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/account")
public class AccountController {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SeatReservationRepository seatReservationRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private UserDataRepository userDataRepository;
    
    @Autowired
    private TicketService ticketService;

    @GetMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserProfileDto> getProfile(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return ResponseEntity.status(401).build();
        UserProfileDto dto = new UserProfileDto();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getUserType().name());
        if (user.getUserData() != null) {
            dto.setFirstName(user.getUserData().getFirstName());
            dto.setLastName(user.getUserData().getLastName());
            dto.setAvatarUrl(user.getUserData().getIconURL());
            dto.setPhone(user.getUserData().getPhone());
            dto.setGender(user.getUserData().getGender());
            dto.setCash(user.getUserData().getCash());
        } else {
            dto.setFirstName(null);
            dto.setLastName(null);
            dto.setAvatarUrl(null);
            dto.setPhone(null);
            dto.setGender(null);
            dto.setCash(null);
        }
        return ResponseEntity.ok(dto);
    }
    
    @PutMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserProfileDto> updateProfile(@RequestBody UserProfileDto profileDto, Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return ResponseEntity.status(401).build();
        
        // Проверка уникальности телефона
        if (profileDto.getPhone() != null && !profileDto.getPhone().isEmpty()) {
            UserData existingUserData = userDataRepository.findByPhone(profileDto.getPhone());
            if (existingUserData != null && existingUserData.getUser() != null && 
                existingUserData.getUser().getId() != user.getId()) {
                return ResponseEntity.status(400).body(null); // Телефон уже используется
            }
        }
        
        UserData userData = user.getUserData();
        if (userData == null) {
            userData = new UserData();
            userData.setUser(user);
            user.setUserData(userData);
        }
        
        // Обновляем данные пользователя
        userData.setFirstName(profileDto.getFirstName());
        userData.setLastName(profileDto.getLastName());
        userData.setPhone(profileDto.getPhone());
        userData.setGender(profileDto.getGender());
        
        // Сохраняем изменения
        userDataRepository.save(userData);
        
        // Возвращаем обновленные данные
        UserProfileDto updatedDto = new UserProfileDto();
        updatedDto.setId(user.getId());
        updatedDto.setEmail(user.getEmail());
        updatedDto.setRole(user.getUserType().name());
        updatedDto.setFirstName(userData.getFirstName());
        updatedDto.setLastName(userData.getLastName());
        updatedDto.setAvatarUrl(userData.getIconURL());
        updatedDto.setPhone(userData.getPhone());
        updatedDto.setGender(userData.getGender());
        
        return ResponseEntity.ok(updatedDto);
    }

    @GetMapping("/reservations")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<TicketBookingDto>> getReservations(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return ResponseEntity.status(401).build();
        List<SeatReservation> reservations = seatReservationRepository.findActiveByUser(user, LocalDateTime.now());
        List<TicketBookingDto> dtos = reservations.stream().map(reservation -> {
            TicketBookingDto dto = new TicketBookingDto();
            dto.setBookingId(reservation.getId());
            if (reservation.getSeance() != null && reservation.getSeance().getMovie() != null) {
                dto.setMovieTitle(reservation.getSeance().getMovie().getTitle());
            }
            if (reservation.getSeance() != null) {
                dto.setSessionTime(reservation.getSeance().getStartTime().toString());
                if (reservation.getSeance().getCinemaRoom() != null) {
                    dto.setHallName(reservation.getSeance().getCinemaRoom().getCinemaRoomName());
                }
                if (reservation.getSeance().getPrice() != null) {
                    dto.setPrice(reservation.getSeance().getPrice().doubleValue());
                }
            }
            if (reservation.getSeat() != null) {
                dto.setSeatRow(reservation.getSeat().getRow() != null ? reservation.getSeat().getRow().toString() : null);
                dto.setSeatNumber(reservation.getSeat().getSeatNumber() != null ? reservation.getSeat().getSeatNumber().toString() : null);
            }
            dto.setPurchased(false);
            return dto;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/tickets")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<TicketBookingDto>> getTickets(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return ResponseEntity.status(401).build();
        List<Ticket> tickets = ticketRepository.findFutureByUser(user, LocalDateTime.now());
        List<TicketBookingDto> dtos = tickets.stream().map(ticket -> {
            TicketBookingDto dto = new TicketBookingDto();
            dto.setBookingId(ticket.getId());
            if (ticket.getSeance() != null && ticket.getSeance().getMovie() != null) {
                dto.setMovieTitle(ticket.getSeance().getMovie().getTitle());
            }
            if (ticket.getSeance() != null) {
                dto.setSessionTime(ticket.getSeance().getStartTime().toString());
                if (ticket.getSeance().getCinemaRoom() != null) {
                    dto.setHallName(ticket.getSeance().getCinemaRoom().getCinemaRoomName());
                }
            }
            if (ticket.getSeat() != null) {
                dto.setSeatRow(ticket.getSeat().getRow() != null ? ticket.getSeat().getRow().toString() : null);
                dto.setSeatNumber(ticket.getSeat().getSeatNumber() != null ? ticket.getSeat().getSeatNumber().toString() : null);
            }
            dto.setPrice(null); // Для купленных билетов цена не выводится
            dto.setPurchased(true);
            return dto;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/tickets/{id}/pdf")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<byte[]> downloadTicketPdf(@PathVariable Integer id, Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return ResponseEntity.status(401).build();
        Ticket ticket = ticketRepository.findById(id).orElse(null);
        if (ticket == null || ticket.getUser() == null || ticket.getUser().getId() != user.getId()) {
            return ResponseEntity.status(403).build();
        }
        
        // Используем сервис для генерации PDF билета
        return ticketService.generateTicketPdf(ticket, user);
    }

    @PostMapping("/avatar")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> uploadAvatar(@RequestParam("avatar") MultipartFile avatar, Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return ResponseEntity.status(401).body("User not found");
        if (avatar == null || avatar.isEmpty()) return ResponseEntity.badRequest().body("No file uploaded");
        try {
            // Сохраняем старый URL аватара, чтобы удалить его позже
            String oldAvatarUrl = null;
            if (user.getUserData() != null) {
                oldAvatarUrl = user.getUserData().getIconURL();
            }
            
            // Создаем директорию для аватаров, если её нет
            Path uploadDir = Paths.get("uploads/avatars");
            Files.createDirectories(uploadDir);
            
            // Создаем имя файла и сохраняем новый аватар
            String filename = "user-" + user.getId() + "-" + System.currentTimeMillis() + "-" + avatar.getOriginalFilename();
            Path filePath = uploadDir.resolve(filename);
            Files.copy(avatar.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            
            // Обновляем URL аватара в профиле пользователя
            if (user.getUserData() != null) {
                user.getUserData().setIconURL("/uploads/avatars/" + filename);
            }
            userRepository.save(user);
            
            // Удаляем старый аватар, если он был
            if (oldAvatarUrl != null && oldAvatarUrl.startsWith("/uploads/avatars/")) {
                try {
                    String oldFilename = oldAvatarUrl.substring("/uploads/avatars/".length());
                    Path oldFilePath = uploadDir.resolve(oldFilename);
                    Files.deleteIfExists(oldFilePath);
                } catch (IOException e) {
                    // Игнорируем ошибку удаления старого файла
                }
            }
            
            // Возвращаем сам файл как бинарные данные
            return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(Files.readAllBytes(filePath));
        } catch (IOException e) {
            return ResponseEntity.status(500).body("Avatar upload failed");
        }
    }
    
    @GetMapping("/avatar/{filename:.+}")
    public ResponseEntity<?> getAvatar(@PathVariable String filename) {
        try {
            Path filePath = Paths.get("uploads/avatars").resolve(filename);
            if (!Files.exists(filePath)) {
                return ResponseEntity.notFound().build();
            }
            
            // Определяем MIME-тип по расширению файла
            String contentType = "image/jpeg";
            if (filename.endsWith(".png")) {
                contentType = "image/png";
            } else if (filename.endsWith(".gif")) {
                contentType = "image/gif";
            }
            
            return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(Files.readAllBytes(filePath));
        } catch (IOException e) {
            return ResponseEntity.status(500).body("Error loading avatar");
        }
    }

    @DeleteMapping("/reservations/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> cancelReservation(@PathVariable Integer id, Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return ResponseEntity.status(401).build();
        SeatReservation reservation = seatReservationRepository.findById(id).orElse(null);
        if (reservation == null || reservation.getUser() == null || reservation.getUser().getId() != user.getId()) {
            return ResponseEntity.status(403).build();
        }
        seatReservationRepository.delete(reservation);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordDto dto, Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null || user.getPassword() == null || !passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            return ResponseEntity.status(403).body("Invalid credentials");
        }
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(user);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> deleteAccount(Authentication authentication, HttpServletResponse response) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return ResponseEntity.status(401).build();
        
        try {
            // Сохраняем ссылку на UserData перед удалением пользователя
            UserData userData = user.getUserData();
            
            // Удаляем все бронирования пользователя
            List<SeatReservation> reservations = seatReservationRepository.findByUser(user);
            seatReservationRepository.deleteAll(reservations);
            
            // Удаляем все билеты пользователя, с возвратом денег за будущие сеансы
            List<Ticket> tickets = ticketRepository.findByUser(user);
            if (!tickets.isEmpty()) {
                // Возвращаем деньги за билеты на будущие сеансы
                LocalDateTime currentTime = LocalDateTime.now();
                for (Ticket ticket : tickets) {
                    if (ticket.getSeance().getStartTime().isAfter(currentTime)) {
                        // Добавляем деньги на счет пользователя
                        double currentCash = userData.getCash();
                        double ticketPrice = ticket.getPrice().doubleValue();
                        userData.setCash(currentCash + ticketPrice);
                        userDataRepository.save(userData);
                    }
                }
                ticketRepository.deleteAll(tickets);
            }
            
            // Удаляем пользователя
            userRepository.delete(user);
            
            // Если есть UserData, удаляем его и файл аватара
            if (userData != null) {
                // Удаляем файл аватара, если он есть
                if (userData.getIconURL() != null && userData.getIconURL().startsWith("/uploads/avatars/")) {
                    try {
                        String filename = userData.getIconURL().substring("/uploads/avatars/".length());
                        Path filePath = Paths.get("uploads/avatars").resolve(filename);
                        Files.deleteIfExists(filePath);
                    } catch (IOException e) {
                        // Игнорируем ошибку удаления файла
                    }
                }
                
                // Явно удаляем UserData
                userDataRepository.delete(userData);
            }
            
            // Очищаем токены в куках
            ResponseCookie accessCookie = ResponseCookie.from("access_token", "")
                    .httpOnly(true).path("/").maxAge(0).sameSite("Strict").build();
            ResponseCookie refreshCookie = ResponseCookie.from("refresh_token", "")
                    .httpOnly(true).path("/").maxAge(0).sameSite("Strict").build();
            response.addHeader("Set-Cookie", accessCookie.toString());
            response.addHeader("Set-Cookie", refreshCookie.toString());
            
            return ResponseEntity.ok().body("Account successfully deleted");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error deleting account: " + e.getMessage());
        }
    }
}
