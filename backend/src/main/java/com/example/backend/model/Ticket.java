package com.example.backend.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonBackReference;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tickets")
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "purchase_time", nullable = false)
    private LocalDateTime purchaseTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seance_id")
    @JsonBackReference(value = "seance-tickets")
    private Seance seance;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seat_id")
    @JsonBackReference(value = "seat-tickets")
    private Seat seat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonBackReference(value = "user-tickets")
    private User user;

    @Column(name = "price")
    private BigDecimal price;

    public Ticket() {

    }

    public Ticket(Integer id) {
        this.id = id;
        this.purchaseTime = LocalDateTime.now();
    }

    public Ticket(Integer id, LocalDateTime purchaseTime) {
        this.id = id;
        this.purchaseTime = purchaseTime;
    }

    public Ticket(Integer id, LocalDateTime purchaseTime, BigDecimal price) {
        this.id = id;
        this.purchaseTime = purchaseTime;
        this.price = price;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setPurchaseTime(LocalDateTime purchaseTime) {
        this.purchaseTime = purchaseTime;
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

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getId() {
        return id;
    }

    public LocalDateTime getPurchaseTime() {
        return purchaseTime;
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

    public BigDecimal getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return "Ticket{" +
                "id=" + id +
                ", purchaseTime=" + purchaseTime +
                ", seat=" + seat +
                ", user=" + user +
                ", price=" + price +
                '}';
    }
}
