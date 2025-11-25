package com.example.benh_tuyen_giap.models;

public class Information {
    public String id;
    public String question;
    public String answer;
    public String createdAt;
    public boolean expanded;

    public Information(String question, String answer) {
        this.question = question;
        this.answer = answer;
        this.expanded = false;
    }
}
