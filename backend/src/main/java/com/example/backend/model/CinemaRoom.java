package com.example.backend.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cinema_rooms")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CinemaRoom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "cinema_room_name", nullable = false, unique = true)
    private String cinemaRoomName;

    @Column(name = "total_seats", nullable = false)
    private Integer totalSeats;

    @OneToMany(mappedBy = "cinemaRoom", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "cinemaRoom-seats")
    private List<Seat> seats;

    @OneToMany(mappedBy = "cinemaRoom", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "cinemaRoom-seances")
    private List<Seance> seances;

    public CinemaRoom() {
        seats = new ArrayList<>();
        seances = new ArrayList<>();
    }

    public CinemaRoom(String cinemaRoomName, Integer totalSeats) {
        this.cinemaRoomName = cinemaRoomName;
        this.totalSeats = totalSeats;
        seats = new ArrayList<>();
        seances = new ArrayList<>();
    }

    // This constructor should only be used for testing or data migration
    // Not for regular entity creation through API
    protected CinemaRoom(Integer id, String cinemaRoomName, Integer totalSeats) {
        this.id = id;
        this.cinemaRoomName = cinemaRoomName;
        this.totalSeats = totalSeats;
        seats = new ArrayList<>();
        seances = new ArrayList<>();
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setCinemaRoomName(String cinemaRoomName) {
        this.cinemaRoomName = cinemaRoomName;
    }

    public void setTotalSeats(Integer totalSeats) {
        this.totalSeats = totalSeats;
    }

    public void setSeats(List<Seat> seats) {
        this.seats = seats;
    }

    public void addSeat(Seat seat) {
        seat.setCinemaRoom(this);
        seats.add(seat);
    }

    public void setSeances(List<Seance> sessions) {
        this.seances = sessions;
    }

    public void addSeance(Seance seance) {
        seance.setCinemaRoom(this);
        seances.add(seance);
    }

    public Integer getId() {
        return id;
    }

    public String getCinemaRoomName() {
        return cinemaRoomName;
    }

    public Integer getTotalSeats() {
        return totalSeats;
    }

    public List<Seat> getSeats() {
        return seats;
    }

    public List<Seance> getSeances() {
        return seances;
    }

    @Override
    public String toString() {
        return "CinemaRoom{" +
                "id=" + id +
                ", cinemaRoomName='" + cinemaRoomName + '\'' +
                ", totalSeats=" + totalSeats +
                ", seats=" + seats +
                '}';
    }
}
