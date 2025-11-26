package com.example.benh_tuyen_giap.models;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

public class Prediction implements Serializable {
    @SerializedName("id")
    private int id;

    private String userId;
    private Profile user;

    private boolean on_thyroxine;
    private boolean pregnant;
    private boolean thyroid_surgery;
    private boolean I131_treatment;
    private boolean query_hypothyroid;
    private boolean query_hyperthyroid;
    private boolean tumor;
    private boolean psych;
    private boolean tsh_measured;
    private Float tsh;
    private boolean t3_measured;
    private Float t3;
    private boolean tt4_measured;
    private Float tt4;
    private Float tfi;
    private String result;
    private String createdAt;


    // === Constructors ===
    public Prediction() {}

    public Prediction(int id, String userId, Profile user, boolean onThyroxine, boolean pregnant, boolean thyroidSurgery,
                      boolean i131Treatment, boolean queryHypothyroid, boolean queryHyperthyroid, boolean tumor,
                      boolean psych, boolean tshMeasured, Float tsh, boolean t3Measured, Float t3,
                      boolean tt4Measured, Float tt4, Float tfi, String result, String createdAt) {
        this.id = id;
        this.userId = userId;
        this.user = user;
        this.on_thyroxine = onThyroxine;
        this.pregnant = pregnant;
        this.thyroid_surgery = thyroidSurgery;
        this.I131_treatment = i131Treatment;
        this.query_hypothyroid = queryHypothyroid;
        this.query_hyperthyroid = queryHyperthyroid;
        this.tumor = tumor;
        this.psych = psych;
        this.tsh_measured = tshMeasured;
        this.tsh = tsh;
        this.t3_measured = t3Measured;
        this.t3 = t3;
        this.tt4_measured = tt4Measured;
        this.tt4 = tt4;
        this.tfi = tfi;
        this.result = result;
        this.createdAt = createdAt;
    }

    // === Getters & Setters ===
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public Profile getUser() { return user; }
    public void setUser(Profile user) { this.user = user; }

    public boolean isOnThyroxine() { return on_thyroxine; }
    public void setOnThyroxine(boolean onThyroxine) { this.on_thyroxine = onThyroxine; }

    public boolean isPregnant() { return pregnant; }
    public void setPregnant(boolean pregnant) { this.pregnant = pregnant; }

    public boolean isThyroidSurgery() { return thyroid_surgery; }
    public void setThyroidSurgery(boolean thyroidSurgery) { this.thyroid_surgery = thyroidSurgery; }

    public boolean isI131Treatment() { return I131_treatment; }
    public void setI131Treatment(boolean i131Treatment) { this.I131_treatment = i131Treatment; }

    public boolean isQueryHypothyroid() { return query_hypothyroid; }
    public void setQueryHypothyroid(boolean queryHypothyroid) { this.query_hypothyroid = queryHypothyroid; }

    public boolean isQueryHyperthyroid() { return query_hyperthyroid; }
    public void setQueryHyperthyroid(boolean queryHyperthyroid) { this.query_hyperthyroid = queryHyperthyroid; }

    public boolean isTumor() { return tumor; }
    public void setTumor(boolean tumor) { this.tumor = tumor; }

    public boolean isPsych() { return psych; }
    public void setPsych(boolean psych) { this.psych = psych; }

    public boolean isTshMeasured() { return tsh_measured; }
    public void setTshMeasured(boolean tshMeasured) { this.tsh_measured = tshMeasured; }

    public Float getTsh() { return tsh; }
    public void setTsh(Float tsh) { this.tsh = tsh; }

    public boolean isT3Measured() { return t3_measured; }
    public void setT3Measured(boolean t3Measured) { this.t3_measured = t3Measured; }

    public Float getT3() { return t3; }
    public void setT3(Float t3) { this.t3 = t3; }

    public boolean isTt4Measured() { return tt4_measured; }
    public void setTt4Measured(boolean tt4Measured) { this.tt4_measured = tt4Measured; }

    public Float getTt4() { return tt4; }
    public void setTt4(Float tt4) { this.tt4 = tt4; }

    public Float getTfi() { return tfi; }
    public void setTfi(Float tfi) { this.tfi = tfi; }

    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

}
