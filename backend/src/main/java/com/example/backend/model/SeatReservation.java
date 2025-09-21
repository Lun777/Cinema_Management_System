package com.example.backend.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonBackReference;

import java.time.LocalDateTime;

@Entity
@Table(name = "seat_reservations")
public class SeatReservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "end_reservation", nullable = false)
    private LocalDateTime endReservation;

    @Column(name = "start_reservation", nullable = false)
    private LocalDateTime startReservation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seance_id")
    @JsonBackReference(value = "seance-reservations")
    private Seance seance;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seat_id")
    @JsonBackReference(value = "seat-reservations")
    private Seat seat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonBackReference(value = "user-reservations")
    private User user;

    public SeatReservation() {

    }

    public SeatReservation(Integer id) {
        this.id = id;
        this.startReservation = LocalDateTime.now();
        this.endReservation = LocalDateTime.now().plusMinutes(15);
    }

    public SeatReservation(Integer id, LocalDateTime endReservation) {
        this.id = id;
        this.startReservation = LocalDateTime.now();
        this.endReservation = endReservation;
    }

    public SeatReservation(Integer id, LocalDateTime startReservation, LocalDateTime endReservation) {
        this.id = id;
        this.startReservation = startReservation;
        this.endReservation = endReservation;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setEndReservation(LocalDateTime endReservation) {
        this.endReservation = endReservation;
    }

    public void setStartReservation(LocalDateTime startReservation) {
        this.startReservation = startReservation;
    }

    public void setSeance(Seance seance) {
        this.seance = seance;
    }

    public void setSeat(Seat seat) {
        this.seat = seat;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Integer getId() {
        return id;
    }

    public LocalDateTime getEndReservation() {
        return endReservation;
    }

    public LocalDateTime getStartReservation() {
        return startReservation;
    }

    public Seance getSeance() {
        return seance;
    }

    public Seat getSeat() {
        return seat;
    }

    public User getUser() {
        return user;
    }

    @Override
    public String toString() {
        return "SeatReservation{" +
                "id=" + id +
                ", startReservation=" + startReservation +
                ", endReservation=" + endReservation +
                ", seat=" + seat +
                ", user=" + user +
                '}';
    }
}
