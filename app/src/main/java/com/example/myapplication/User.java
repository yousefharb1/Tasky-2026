package com.example.myapplication;

import java.io.Serializable;

public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private String email;
    private String username;
    private String password;
    private String phone;
    private String birthDate;
    private String address;
    private String imageUri;

    public User() {
    }

    public User(
            int id,
            String name,
            String email,
            String username,
            String password,
            String phone,
            String birthDate,
            String address,
            String imageUri
    ) {
        this.id = id;
        this.name = safe(name);
        this.email = safe(email);
        this.username = safe(username);
        this.password = safe(password);
        this.phone = safe(phone);
        this.birthDate = safe(birthDate);
        this.address = safe(address);
        this.imageUri = safe(imageUri);
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = safe(name);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = safe(email);
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = safe(username);
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = safe(password);
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = safe(phone);
    }

    public String getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(String birthDate) {
        this.birthDate = safe(birthDate);
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = safe(address);
    }

    public String getImageUri() {
        return imageUri;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = safe(imageUri);
    }
}