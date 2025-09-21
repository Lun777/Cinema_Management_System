package com.example.backend.dto;

import com.example.backend.model.User;
import com.example.backend.model.UserData;
import com.example.backend.model.UserRole;

public class UserDTO {
    private Integer id;
    private String email;
    private UserRole userType;
    private Boolean isBlocked;
    private String firstName;
    private String lastName;
    private String iconUrl;
    private String gender;
    private String phone;
    private Double cash;

    public UserDTO(User user) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.userType = user.getUserType();
        this.isBlocked = user.isBlocked();
        UserData data = user.getUserData();
        if (data != null) {
            this.firstName = data.getFirstName();
            this.lastName = data.getLastName();
            this.iconUrl = data.getIconURL();
            this.gender = data.getGender();
            this.phone = data.getPhone();
            this.cash = data.getCash();
        }
    }

    // Геттеры и сеттеры (можно сгенерировать автоматически)
    public Integer getId() { return id; }
    public String getEmail() { return email; }
    public UserRole getUserType() { return userType; }
    public Boolean getIsBlocked() { return isBlocked; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getIconUrl() { return iconUrl; }
    public String getGender() { return gender; }
    public String getPhone() { return phone; }
    public Double getCash() { return cash; }
}
