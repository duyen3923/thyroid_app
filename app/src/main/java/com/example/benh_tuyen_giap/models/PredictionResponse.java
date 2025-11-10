package com.example.benh_tuyen_giap.models;

import java.util.List;

public class PredictionResponse {
    private boolean success;
    private String message;
    private List<Prediction> data;

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public List<Prediction> getData() {
        return data;
    }
}
