package com.example.backend.dto;

public class SeatReservationRequest {
    private Integer seatId;
    // Optionally, you may add userId or let it be determined from authentication context

    public Integer getSeatId() {
        return seatId;
    }
    public void setSeatId(Integer seatId) {
        this.seatId = seatId;
    }
}
