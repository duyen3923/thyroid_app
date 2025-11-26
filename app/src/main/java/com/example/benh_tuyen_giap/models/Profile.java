package com.example.benh_tuyen_giap.models;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

public class Profile implements Serializable {
    private String id;
    private String name;
    private String phone;
    private String password;
    private String email;
    private UserRole role;
    private Boolean gender;
    private String createdAt;

    private List<Prediction> predictions;

    // === Constructors ===
    public Profile() {}

    public Profile(String id, String name, String phone, String password, String email, UserRole role, Boolean gender, String createdAt) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.password = password;
        this.email = email;
        this.role = role;
        this.gender = gender;
        this.createdAt = createdAt;
    }

    // === Getters & Setters ===
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }

    public Boolean getGender() { return gender; }
    public void setGender(Boolean gender) { this.gender = gender; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public List<Prediction> getPredictions() { return predictions; }
    public void setPredictions(List<Prediction> predictions) { this.predictions = predictions; }

}
