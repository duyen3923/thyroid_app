package com.example.benh_tuyen_giap.knowledge;

public class QuestionAnswer {
    public String question;
    public String answer;
    public boolean expanded;

    public QuestionAnswer(String question, String answer) {
        this.question = question;
        this.answer = answer;
        this.expanded = false;
    }
}

