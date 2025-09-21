package com.example.backend.dto;

public class SeatStatusDto {
    private Integer seatId;
    private Character row;
    private Integer number;
    private boolean reserved;
    private boolean ownedByUser;
    private boolean boughtByUser; // новое поле: куплено текущим пользователем
    private boolean reservedByUser; // новое поле: зарезервировано текущим пользователем
    private boolean reservedByOther; // новое поле: занято (куплено или зарезервировано) другим

    // getters and setters
    public Integer getSeatId() { return seatId; }
    public void setSeatId(Integer seatId) { this.seatId = seatId; }
    public Character getRow() { return row; }
    public void setRow(Character row) { this.row = row; }
    public Integer getNumber() { return number; }
    public void setNumber(Integer number) { this.number = number; }
    public boolean isReserved() { return reserved; }
    public void setReserved(boolean reserved) { this.reserved = reserved; }
    public boolean isOwnedByUser() { return ownedByUser; }
    public void setOwnedByUser(boolean ownedByUser) { this.ownedByUser = ownedByUser; }
    public boolean isBoughtByUser() { return boughtByUser; }
    public void setBoughtByUser(boolean boughtByUser) { this.boughtByUser = boughtByUser; }
    public boolean isReservedByUser() { return reservedByUser; }
    public void setReservedByUser(boolean reservedByUser) { this.reservedByUser = reservedByUser; }
    public boolean isReservedByOther() { return reservedByOther; }
    public void setReservedByOther(boolean reservedByOther) { this.reservedByOther = reservedByOther; }
}
