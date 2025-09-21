package com.example.backend.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "seats")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Seat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "seat_number", nullable = false)
    private Integer seatNumber;

    @Column(name = "row", nullable = false)
    private Character row;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cinema_room_id")
    @JsonBackReference(value = "cinemaRoom-seats")
    private CinemaRoom cinemaRoom;

    @OneToMany(mappedBy = "seat", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "seat-reservations")
    private List<SeatReservation> seatReservations;

    @OneToMany(mappedBy = "seat", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "seat-tickets")
    private List<Ticket> tickets;

    public Seat() {
        this.seatReservations = new ArrayList<>();
        this.tickets = new ArrayList<>();
    }

    public Seat(Integer seatNumber, Character row) {
        this.seatNumber = seatNumber;
        this.row = row;
        this.seatReservations = new ArrayList<>();
        this.tickets = new ArrayList<>();
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setSeatNumber(Integer seatNumber) {
        this.seatNumber = seatNumber;
    }

    public void setRow(Character row) {
        this.row = row;
    }

    public void setCinemaRoom(CinemaRoom cinemaRoom) {
        this.cinemaRoom = cinemaRoom;
    }

    public void setSeatReservations(List<SeatReservation> seatReservations) {
        this.seatReservations = seatReservations;
    }

    public void addSeatReservation(SeatReservation seatReservation) {
        seatReservation.setSeat(this);
        seatReservations.add(seatReservation);
    }

    public void setTickets(List<Ticket> tickets) {
        this.tickets = tickets;
    }

    public void addTicket(Ticket ticket) {
        ticket.setSeat(this);
        tickets.add(ticket);
    }

    public Integer getId() {
        return id;
    }

    public Integer getSeatNumber() {
        return seatNumber;
    }

    public Character getRow() {
        return row;
    }

    public CinemaRoom getCinemaRoom() {
        return cinemaRoom;
    }

    public List<SeatReservation> getSeatReservations() {
        return seatReservations;
    }

    public List<Ticket> getTickets() {
        return tickets;
    }

    @Override
    public String toString() {
        return "Seat{" +
                "id=" + id +
                ", seatNumber=" + seatNumber +
                ", row=" + row +
                '}';
    }
}
