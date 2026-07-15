package com.example.customer.dto;

public class CustomerRequestDTO {
    private String fullName;
    private String email;
    private String password;
    private String address;

    public CustomerRequestDTO() {
    }

    public CustomerRequestDTO(String fullName, String email, String password, String address) {
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.address = address;
    }

    // Getters and Setters
    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
