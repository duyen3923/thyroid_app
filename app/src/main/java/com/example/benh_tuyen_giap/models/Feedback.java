package com.example.benh_tuyen_giap.models;

import java.util.Date;

public class Feedback {
    private int id;
    private int userId;
    private User user;
    private int predictionId;
    private Prediction prediction;
    private String content;
    private int rating;
    private Date createdAt;

    // === Constructors ===
    public Feedback() {}

    public Feedback(int id, int userId, User user, int predictionId, Prediction prediction,
                    String content, int rating, Date createdAt) {
        this.id = id;
        this.userId = userId;
        this.user = user;
        this.predictionId = predictionId;
        this.prediction = prediction;
        this.content = content;
        this.rating = rating;
        this.createdAt = createdAt;
    }

    // === Getters & Setters ===
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public int getPredictionId() { return predictionId; }
    public void setPredictionId(int predictionId) { this.predictionId = predictionId; }

    public Prediction getPrediction() { return prediction; }
    public void setPrediction(Prediction prediction) { this.prediction = prediction; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}
