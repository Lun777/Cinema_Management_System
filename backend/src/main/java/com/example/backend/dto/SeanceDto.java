package com.example.backend.dto;

import java.time.LocalDateTime;

public class SeanceDto {
    private Integer id;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Double price;
    private CinemaRoomDto cinemaRoom;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public CinemaRoomDto getCinemaRoom() {
        return cinemaRoom;
    }

    public void setCinemaRoom(CinemaRoomDto cinemaRoom) {
        this.cinemaRoom = cinemaRoom;
    }
}
