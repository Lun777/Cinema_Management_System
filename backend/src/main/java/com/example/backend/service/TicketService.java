package com.example.backend.service;

import com.example.backend.model.Movie;
import com.example.backend.model.Seance;
import com.example.backend.model.Seat;
import com.example.backend.model.Ticket;
import com.example.backend.model.User;
import com.example.backend.model.UserData;
import com.example.backend.repository.SeatRepository;
import com.example.backend.repository.SeanceRepository;
import com.example.backend.repository.TicketRepository;
import com.example.backend.repository.UserRepository;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.BarcodeQRCode;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfWriter;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import java.io.File;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TicketService {

    @Autowired
    private TicketRepository ticketRepository;
    
    @Autowired
    private SeanceRepository seanceRepository;
    
    @Autowired
    private SeatRepository seatRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * Получить все билеты пользователя
     */
    public List<Ticket> findByUser(User user) {
        return ticketRepository.findByUser(user);
    }
    
    /**
     * Найти билет по ID
     */
    public Optional<Ticket> findById(Integer id) {
        return ticketRepository.findById(id);
    }
    
    /**
     * Купить билет
     */
    @Transactional
    public Ticket buyTicket(Integer seanceId, Integer seatId, String userEmail) {
        Optional<Seance> seanceOpt = seanceRepository.findById(seanceId);
        Optional<Seat> seatOpt = seatRepository.findById(seatId);
        Optional<User> userOpt = userRepository.findByEmail(userEmail);
        
        if (!seanceOpt.isPresent() || !seatOpt.isPresent() || !userOpt.isPresent()) {
            return null;
        }
        
        Seance seance = seanceOpt.get();
        Seat seat = seatOpt.get();
        User user = userOpt.get();
        
        // Проверяем, что место не занято
        if (ticketRepository.existsBySeanceAndSeat(seance, seat)) {
            return null; // Место уже занято
        }
        
        // Проверяем, что у пользователя достаточно денег
        UserData userData = user.getUserData();
        if (userData == null || userData.getCash() < seance.getPrice().doubleValue()) {
            return null; // Недостаточно средств
        }
        
        // Списываем деньги
        userData.setCash(userData.getCash() - seance.getPrice().doubleValue());
        user.setUserData(userData);
        userRepository.save(user);
        
        // Создаем билет
        Ticket ticket = new Ticket();
        ticket.setSeance(seance);
        ticket.setSeat(seat);
        ticket.setUser(user);
        ticket.setPurchaseTime(LocalDateTime.now());
        ticket.setPrice(seance.getPrice());
        
        return ticketRepository.save(ticket);
    }
    
    /**
     * Отменить билет
     */
    @Transactional
    public boolean cancelTicket(Integer ticketId, String userEmail) {
        Optional<Ticket> ticketOpt = ticketRepository.findById(ticketId);
        Optional<User> userOpt = userRepository.findByEmail(userEmail);
        
        if (!ticketOpt.isPresent() || !userOpt.isPresent()) {
            return false;
        }
        
        Ticket ticket = ticketOpt.get();
        User user = userOpt.get();
        
        // Проверяем, что билет принадлежит пользователю
        if (ticket.getUser().getId() != user.getId()) {
            return false;
        }
        
        // Проверяем, что сеанс еще не начался
        if (ticket.getSeance().getStartTime().isBefore(LocalDateTime.now())) {
            return false; // Сеанс уже начался, отмена невозможна
        }
        
        // Возвращаем деньги пользователю
        UserData userData = user.getUserData();
        userData.setCash(userData.getCash() + ticket.getPrice().doubleValue());
        user.setUserData(userData);
        userRepository.save(user);
        
        // Удаляем билет
        ticketRepository.delete(ticket);
        
        return true;
    }
    
    /**
     * Проверить, занято ли место на сеансе
     */
    public boolean isSeatOccupied(Integer seanceId, Integer seatId) {
        Optional<Seance> seanceOpt = seanceRepository.findById(seanceId);
        Optional<Seat> seatOpt = seatRepository.findById(seatId);
        
        if (!seanceOpt.isPresent() || !seatOpt.isPresent()) {
            return false;
        }
        
        return ticketRepository.existsBySeanceAndSeat(seanceOpt.get(), seatOpt.get());
    }
    
    /**
     * Получить все занятые места на сеансе
     */
    public List<Seat> getOccupiedSeats(Integer seanceId) {
        Optional<Seance> seanceOpt = seanceRepository.findById(seanceId);
        if (!seanceOpt.isPresent()) {
            return List.of();
        }
        
        List<Ticket> tickets = ticketRepository.findBySeance(seanceOpt.get());
        return tickets.stream().map(Ticket::getSeat).toList();
    }

    /**
     * Generates a PDF ticket for a single ticket
     * @param ticket The ticket to generate a PDF for
     * @param user The user who purchased the ticket (can be null for cashier purchases)
     * @return ResponseEntity with PDF content
     */
    public ResponseEntity<byte[]> generateTicketPdf(Ticket ticket, User user) {
        try (PDDocument document = new PDDocument(); 
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            
            PDPage page = new PDPage(PDRectangle.A6);
            document.addPage(page);
            PDPageContentStream content = new PDPageContentStream(document, page);
            
            // Загружаем шрифт, поддерживающий кириллицу (использует системный шрифт Arial)
            PDType0Font fontBold = PDType0Font.load(document, new File(System.getenv("WINDIR") + "\\Fonts\\arialbd.ttf"));
            PDType0Font fontRegular = PDType0Font.load(document, new File(System.getenv("WINDIR") + "\\Fonts\\arial.ttf"));
            
            // Title
            content.setFont(fontBold, 16);
            content.beginText();
            content.newLineAtOffset(30, page.getMediaBox().getHeight() - 40);
            content.showText("Кинотеатр: CinemaApp");
            content.endText();
            
            // Ticket details
            content.setFont(fontRegular, 12);
            float y = page.getMediaBox().getHeight() - 70;
            
            // Movie title
            content.beginText();
            content.newLineAtOffset(30, y);
            content.showText("Фильм: " + (ticket.getSeance() != null && ticket.getSeance().getMovie() != null 
                ? ticket.getSeance().getMovie().getTitle() : ""));
            content.endText();
            
            // Hall name
            y -= 20;
            content.beginText();
            content.newLineAtOffset(30, y);
            content.showText("Зал: " + (ticket.getSeance() != null && ticket.getSeance().getCinemaRoom() != null 
                ? ticket.getSeance().getCinemaRoom().getCinemaRoomName() : ""));
            content.endText();
            
            // Session time
            y -= 20;
            content.beginText();
            content.newLineAtOffset(30, y);
            content.showText("Время: " + (ticket.getSeance() != null 
                ? ticket.getSeance().getStartTime().toString() : ""));
            content.endText();
            
            // Seat row
            y -= 20;
            content.beginText();
            content.newLineAtOffset(30, y);
            content.showText("Ряд: " + (ticket.getSeat() != null && ticket.getSeat().getRow() != null 
                ? ticket.getSeat().getRow().toString() : ""));
            content.endText();
            
            // Seat number
            y -= 20;
            content.beginText();
            content.newLineAtOffset(30, y);
            content.showText("Место: " + (ticket.getSeat() != null && ticket.getSeat().getSeatNumber() != null 
                ? ticket.getSeat().getSeatNumber().toString() : ""));
            content.endText();
            
            // Buyer info (if available)
            if (user != null) {
                y -= 20;
                content.beginText();
                content.newLineAtOffset(30, y);
                content.showText("Покупатель: " + user.getEmail());
                content.endText();
            }
            
            // Close and save
            content.close();
            document.save(baos);
            byte[] pdf = baos.toByteArray();
            
            // Set headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "ticket-" + ticket.getId() + ".pdf");
            
            return ResponseEntity.ok().headers(headers).body(pdf);
        } catch (IOException e) {
            return ResponseEntity.status(500).build();
        }
    }
    
    /**
     * Generates a PDF with multiple tickets (for cashier purchases)
     * @param tickets List of tickets to include in the PDF
     * @return ResponseEntity with PDF content
     */
    public ResponseEntity<byte[]> generateMultipleTicketsPdf(List<Ticket> tickets) {
        try {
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
            Font idFont = new Font(baseFont, 12, Font.BOLD);
            
            // Создаем отдельную страницу для каждого билета
            for (int i = 0; i < tickets.size(); i++) {
                Ticket ticket = tickets.get(i);
                Seance seance = ticket.getSeance();
                Seat seat = ticket.getSeat();
                Movie movie = seance.getMovie();
                
                // Если это не первый билет, добавляем новую страницу
                if (i > 0) {
                    document.newPage();
                }
                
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
                Paragraph id = new Paragraph("ID: TICKET-" + ticket.getId(), idFont);
                id.setAlignment(Element.ALIGN_CENTER);
                document.add(id);
            }
            
            document.close();

            byte[] pdfBytes = baos.toByteArray();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "tickets.pdf");

            return ResponseEntity.ok().headers(headers).body(pdfBytes);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }
}
