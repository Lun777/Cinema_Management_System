package com.example.backend.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "is_blocked", nullable = false)
    private Boolean isBlocked;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_type")
    private UserRole userType;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_data_id")
    private UserData userData;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "user-ratings")
    private List<Rating> ratings;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "user-comments")
    private List<Comment> comments;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "user-reservations")
    private List<SeatReservation> seatReservations;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "user-tickets")
    private List<Ticket> tickets;

    public User() {

    }

    public User(int id, String email, String password, UserRole userType) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.userType = userType;
        isBlocked = false;
        ratings = new ArrayList<>();
        comments = new ArrayList<>();
        seatReservations = new ArrayList<>();
        tickets = new ArrayList<>();
    }

    public User(int id, String email, String password, UserRole userType, boolean isBlocked) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.userType = userType;
        this.isBlocked = isBlocked;
        ratings = new ArrayList<>();
        comments = new ArrayList<>();
        seatReservations = new ArrayList<>();
        tickets = new ArrayList<>();
    }

    public User(User user) {
        this.id = user.id;
        this.email = user.email;
        this.password = user.password;
        this.userType = user.userType;
        this.isBlocked = user.isBlocked;
        this.userData = user.userData;
        this.ratings = user.ratings;
        this.comments = user.comments;
        this.seatReservations = user.seatReservations;
        this.tickets = user.tickets;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setUserType(UserRole userType) {
        this.userType = userType;
    }

    public void setBlocked(boolean blocked) {
        isBlocked = blocked;
    }

    public void setUserData(UserData userData) {
        this.userData = userData;
    }

    public void setRatings(List<Rating> ratings) {
        this.ratings = ratings;
    }

    public void addRating(Rating rating) {
        rating.setUser(this);
        ratings.add(rating);
    }

    public void setComments(List<Comment> comments) {
        this.comments = comments;
    }

    public void addComment(Comment comment) {
        comment.setUser(this);
        comments.add(comment);
    }

    public void setSeatReservations(List<SeatReservation> seatReservations) {
        this.seatReservations = seatReservations;
    }

    public void addSeatReservation(SeatReservation seatReservation) {
        seatReservation.setUser(this);
        seatReservations.add(seatReservation);
    }

    public void setTickets(List<Ticket> tickets) {
        this.tickets = tickets;
    }

    public void addTicket(Ticket ticket) {
        ticket.setUser(this);
        tickets.add(ticket);
    }

    public int getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public UserRole getUserType() {
        return userType;
    }

    public boolean isBlocked() {
        return isBlocked;
    }

    public UserData getUserData() {
        return userData;
    }

    public List<Rating> getRatings() {
        return ratings;
    }

    public List<Comment> getComments() {
        return comments;
    }

    public List<SeatReservation> getSeatReservations() {
        return seatReservations;
    }

    public List<Ticket> getTickets() {
        return tickets;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", email='" + email + '\'' +
                ", password='" + password + '\'' +
                ", userType='" + userType + '\'' +
                ", isBlocked=" + isBlocked +
                ", userData=" + userData +
                '}';
    }
}
