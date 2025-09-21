package com.example.backend.dto;

import java.util.List;

public class SeanceHallDto {
    private Integer seanceId;
    private String hallName;
    private Integer rows;
    private Integer seatsPerRow;
    private List<SeatStatusDto> seats;
    private String startTime;
    private String endTime;
    private Double price;

    // getters and setters
    public Integer getSeanceId() { return seanceId; }
    public void setSeanceId(Integer seanceId) { this.seanceId = seanceId; }
    public String getHallName() { return hallName; }
    public void setHallName(String hallName) { this.hallName = hallName; }
    public Integer getRows() { return rows; }
    public void setRows(Integer rows) { this.rows = rows; }
    public Integer getSeatsPerRow() { return seatsPerRow; }
    public void setSeatsPerRow(Integer seatsPerRow) { this.seatsPerRow = seatsPerRow; }
    public List<SeatStatusDto> getSeats() { return seats; }
    public void setSeats(List<SeatStatusDto> seats) { this.seats = seats; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
}
