package com.mobotechnology.cvmaker.module.other.interview_qn.model;

/**
 * Created by bpn on 12/31/17.
 */

public class InterviewModel {

    private String title, message;

    public InterviewModel() {
    }

    public InterviewModel(String title, String message) {
        this.title = title;
        this.message = message;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
