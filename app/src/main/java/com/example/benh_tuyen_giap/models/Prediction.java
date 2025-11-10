package com.example.benh_tuyen_giap.models;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

public class Prediction implements Serializable {
    @SerializedName("id")
    private int id;

    private int userId;
    private User user;

    private boolean onThyroxine;
    private boolean pregnant;
    private boolean thyroidSurgery;
    private boolean i131Treatment;
    private boolean queryHypothyroid;
    private boolean queryHyperthyroid;
    private boolean tumor;
    private boolean psych;
    private boolean tshMeasured;
    private Float tsh;
    private boolean t3Measured;
    private Float t3;
    private boolean tt4Measured;
    private Float tt4;
    private Float tfi;
    private String result;
    private Date createdAt;

    private List<Feedback> feedbacks;

    // === Constructors ===
    public Prediction() {}

    public Prediction(int id, int userId, User user, boolean onThyroxine, boolean pregnant, boolean thyroidSurgery,
                      boolean i131Treatment, boolean queryHypothyroid, boolean queryHyperthyroid, boolean tumor,
                      boolean psych, boolean tshMeasured, Float tsh, boolean t3Measured, Float t3,
                      boolean tt4Measured, Float tt4, Float tfi, String result, Date createdAt) {
        this.id = id;
        this.userId = userId;
        this.user = user;
        this.onThyroxine = onThyroxine;
        this.pregnant = pregnant;
        this.thyroidSurgery = thyroidSurgery;
        this.i131Treatment = i131Treatment;
        this.queryHypothyroid = queryHypothyroid;
        this.queryHyperthyroid = queryHyperthyroid;
        this.tumor = tumor;
        this.psych = psych;
        this.tshMeasured = tshMeasured;
        this.tsh = tsh;
        this.t3Measured = t3Measured;
        this.t3 = t3;
        this.tt4Measured = tt4Measured;
        this.tt4 = tt4;
        this.tfi = tfi;
        this.result = result;
        this.createdAt = createdAt;
    }

    // === Getters & Setters ===
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public boolean isOnThyroxine() { return onThyroxine; }
    public void setOnThyroxine(boolean onThyroxine) { this.onThyroxine = onThyroxine; }

    public boolean isPregnant() { return pregnant; }
    public void setPregnant(boolean pregnant) { this.pregnant = pregnant; }

    public boolean isThyroidSurgery() { return thyroidSurgery; }
    public void setThyroidSurgery(boolean thyroidSurgery) { this.thyroidSurgery = thyroidSurgery; }

    public boolean isI131Treatment() { return i131Treatment; }
    public void setI131Treatment(boolean i131Treatment) { this.i131Treatment = i131Treatment; }

    public boolean isQueryHypothyroid() { return queryHypothyroid; }
    public void setQueryHypothyroid(boolean queryHypothyroid) { this.queryHypothyroid = queryHypothyroid; }

    public boolean isQueryHyperthyroid() { return queryHyperthyroid; }
    public void setQueryHyperthyroid(boolean queryHyperthyroid) { this.queryHyperthyroid = queryHyperthyroid; }

    public boolean isTumor() { return tumor; }
    public void setTumor(boolean tumor) { this.tumor = tumor; }

    public boolean isPsych() { return psych; }
    public void setPsych(boolean psych) { this.psych = psych; }

    public boolean isTshMeasured() { return tshMeasured; }
    public void setTshMeasured(boolean tshMeasured) { this.tshMeasured = tshMeasured; }

    public Float getTsh() { return tsh; }
    public void setTsh(Float tsh) { this.tsh = tsh; }

    public boolean isT3Measured() { return t3Measured; }
    public void setT3Measured(boolean t3Measured) { this.t3Measured = t3Measured; }

    public Float getT3() { return t3; }
    public void setT3(Float t3) { this.t3 = t3; }

    public boolean isTt4Measured() { return tt4Measured; }
    public void setTt4Measured(boolean tt4Measured) { this.tt4Measured = tt4Measured; }

    public Float getTt4() { return tt4; }
    public void setTt4(Float tt4) { this.tt4 = tt4; }

    public Float getTfi() { return tfi; }
    public void setTfi(Float tfi) { this.tfi = tfi; }

    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public List<Feedback> getFeedbacks() { return feedbacks; }
    public void setFeedbacks(List<Feedback> feedbacks) { this.feedbacks = feedbacks; }
}

