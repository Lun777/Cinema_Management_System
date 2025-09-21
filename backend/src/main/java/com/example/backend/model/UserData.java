package com.example.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "user_data")
public class UserData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(nullable = false, unique = true)
    private String phone;

    @Column(nullable = false)
    private String gender;

    @Column(name = "icon_URL")
    private String iconURL;

    @Column(name = "cash")
    private Double cash;

    @OneToOne(mappedBy = "userData", cascade = CascadeType.ALL, orphanRemoval = true)
    private User user;

    public UserData() {

    }

    public UserData(int id, String firstName, String lastName, String phone, String gender) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.gender = gender;
        iconURL = "https://t3.ftcdn.net/jpg/03/53/11/00/360_F_353110097_nbpmfn9iHlxef4EDIhXB1tdTD0lcWhG9.jpg";
        user = new User();
    }

    public UserData(int id, String firstName, String lastName, String phone, String gender, String iconURL) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.gender = gender;
        this.iconURL = iconURL;
        user = new User();
    }

    public UserData(UserData userData) {
        this.id = userData.id;
        this.firstName = userData.firstName;
        this.lastName = userData.lastName;
        this.phone = userData.phone;
        this.gender = userData.gender;
        this.iconURL = userData.iconURL;
        this.cash = userData.cash;
        this.user = userData.user;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public void setIconURL(String iconURL) {
        this.iconURL = iconURL;
    }

    public void setCash(double cash) {
        this.cash = cash;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void addUser(User newUser) {
        newUser.setUserData(this);
        user = newUser;
    }

    public int getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPhone() {
        return phone;
    }

    public String getGender() {
        return gender;
    }

    public String getIconURL() {
        return iconURL;
    }

    public double getCash() {
        return cash;
    }

    public User getUser() {
        return user;
    }

    @Override
    public String toString() {
        return "UserData{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", phone='" + phone + '\'' +
                ", gender='" + gender + '\'' +
                ", iconURL='" + iconURL + '\'' +
                ", cash='" + cash + '\'' +
                '}';
    }
}
