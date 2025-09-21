package com.example.backend.controller;

import com.example.backend.model.*;
import com.example.backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.BarcodeQRCode;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfWriter;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private SeatReservationRepository seatReservationRepository;

    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            return ResponseEntity.badRequest().body("Email already exists");
        }
        if (user.getUserType() == null) {
            user.setUserType(UserRole.USER); // по умолчанию обычный пользователь
        }
        if (user.isBlocked() == false) {
            user.setBlocked(false);
        }
        // Пароль должен быть захеширован на уровне сервиса/до контроллера!
        return ResponseEntity.ok(userRepository.save(user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Integer id) {
        if (!userRepository.existsById(id)) return ResponseEntity.notFound().build();
        userRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{id}/block")
    public ResponseEntity<?> blockUser(@PathVariable Integer id, @RequestParam boolean block) {
        Optional<User> userOpt = userRepository.findById(id);
        if (!userOpt.isPresent()) return ResponseEntity.notFound().build();
        User user = userOpt.get();
        user.setBlocked(block);
        userRepository.save(user);
        return ResponseEntity.ok().build();
    }

    // Получить билеты пользователя
    @GetMapping("/tickets")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getUserTickets(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return ResponseEntity.status(401).body("User not found");

        List<Ticket> tickets = ticketRepository.findByUser(user);
        List<Map<String, Object>> ticketsData = new ArrayList<>();

        for (Ticket ticket : tickets) {
            Map<String, Object> ticketData = new HashMap<>();
            ticketData.put("id", ticket.getId());
            ticketData.put("movieTitle", ticket.getSeance().getMovie().getTitle());
            ticketData.put("posterUrl", ticket.getSeance().getMovie().getPoster().getPosterURL());
            ticketData.put("date", ticket.getSeance().getStartTime().toLocalDate());
            ticketData.put("startTime", ticket.getSeance().getStartTime().toLocalTime());
            ticketData.put("endTime", ticket.getSeance().getEndTime().toLocalTime());
            ticketData.put("cinemaRoom", ticket.getSeance().getCinemaRoom().getCinemaRoomName());
            ticketData.put("row", ticket.getSeat().getRow());
            ticketData.put("seatNumber", ticket.getSeat().getSeatNumber());
            ticketData.put("price", ticket.getPrice());
            ticketData.put("seanceId", ticket.getSeance().getId());
            ticketsData.add(ticketData);
        }

        return ResponseEntity.ok(ticketsData);
    }

    // Получить резервации пользователя
    @GetMapping("/reservations")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getUserReservations(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return ResponseEntity.status(401).body("User not found");

        List<SeatReservation> reservations = seatReservationRepository.findByUser(user);
        List<Map<String, Object>> reservationsData = new ArrayList<>();

        for (SeatReservation reservation : reservations) {
            Map<String, Object> reservationData = new HashMap<>();
            reservationData.put("id", reservation.getId());
            reservationData.put("movieTitle", reservation.getSeance().getMovie().getTitle());
            reservationData.put("posterUrl", reservation.getSeance().getMovie().getPoster().getPosterURL());
            reservationData.put("date", reservation.getSeance().getStartTime().toLocalDate());
            reservationData.put("startTime", reservation.getSeance().getStartTime().toLocalTime());
            reservationData.put("endTime", reservation.getSeance().getEndTime().toLocalTime());
            reservationData.put("cinemaRoom", reservation.getSeance().getCinemaRoom().getCinemaRoomName());
            reservationData.put("row", reservation.getSeat().getRow());
            reservationData.put("seatNumber", reservation.getSeat().getSeatNumber());
            reservationData.put("price", reservation.getSeance().getPrice());
            reservationData.put("startReservation", reservation.getStartReservation());
            reservationData.put("seanceId", reservation.getSeance().getId());
            reservationsData.add(reservationData);
        }

        return ResponseEntity.ok(reservationsData);
    }

    // Отменить резервацию
    @DeleteMapping("/reservations/{reservationId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> cancelReservation(@PathVariable Integer reservationId, Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return ResponseEntity.status(401).body("User not found");

        SeatReservation reservation = seatReservationRepository.findById(reservationId).orElse(null);
        if (reservation == null) return ResponseEntity.notFound().build();

        if (reservation.getUser().getId() != user.getId()) {
            return ResponseEntity.status(403).body("Not your reservation");
        }

        seatReservationRepository.delete(reservation);
        return ResponseEntity.ok().build();
    }

    // Получить билет в формате PDF
    @GetMapping("/tickets/{ticketId}/pdf")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getTicketPdf(@PathVariable Integer ticketId, Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return ResponseEntity.status(401).body("User not found");

        Optional<Ticket> ticketOpt = ticketRepository.findById(ticketId);
        if (!ticketOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Ticket ticket = ticketOpt.get();
        if (ticket.getUser().getId() != user.getId()) {
            return ResponseEntity.status(403).body("Not your ticket");
        }

        // Генерация PDF-билета
        try {
            Seance seance = ticket.getSeance();
            Seat seat = ticket.getSeat();
            Movie movie = seance.getMovie();

            // Создаем PDF документ
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, baos);
            document.open();

            // Загружаем шрифт Arial для поддержки кириллицы
            BaseFont baseFont = BaseFont.createFont(
                "src/main/resources/static/fonts/Arial.ttf",
                BaseFont.IDENTITY_H,
                BaseFont.EMBEDDED
            );
            
            // Создаем шрифты разных размеров и стилей
            Font titleFont = new Font(baseFont, 18, Font.BOLD);
            Font normalFont = new Font(baseFont, 12, Font.NORMAL);
            
            // Добавляем заголовок
            Paragraph title = new Paragraph("Билет в кино", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" ", normalFont)); // Пустая строка

            // Добавляем информацию о фильме
            document.add(new Paragraph("Фильм: " + movie.getTitle(), normalFont));
            document.add(new Paragraph("Дата: " + seance.getStartTime().toLocalDate(), normalFont));
            document.add(new Paragraph("Время: " + seance.getStartTime().toLocalTime() + " - " + seance.getEndTime().toLocalTime(), normalFont));
            document.add(new Paragraph("Зал: " + seance.getCinemaRoom().getCinemaRoomName(), normalFont));
            document.add(new Paragraph("Ряд: " + seat.getRow(), normalFont));
            document.add(new Paragraph("Место: " + seat.getSeatNumber(), normalFont));
            document.add(new Paragraph("Цена: " + ticket.getPrice() + " BYN", normalFont));
            document.add(new Paragraph(" ", normalFont)); // Пустая строка

            // Добавляем QR-код с ID билета
            BarcodeQRCode qrCode = new BarcodeQRCode("TICKET-" + ticket.getId(), 100, 100, null);
            Image qrCodeImage = qrCode.getImage();
            qrCodeImage.setAlignment(Element.ALIGN_CENTER);
            document.add(qrCodeImage);

            // Добавляем уникальный идентификатор
            Font idFont = new Font(baseFont, 12, Font.BOLD);
            Paragraph id = new Paragraph("ID: TICKET-" + ticket.getId(), idFont);
            id.setAlignment(Element.ALIGN_CENTER);
            document.add(id);

            document.close();

            byte[] pdfBytes = baos.toByteArray();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "ticket-" + ticket.getId() + ".pdf");

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error generating PDF");
        }
    }
}
