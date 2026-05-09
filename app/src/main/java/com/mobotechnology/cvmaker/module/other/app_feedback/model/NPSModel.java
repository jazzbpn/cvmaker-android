package com.mobotechnology.cvmaker.module.other.app_feedback.model;

/**
 * Created by bpn on 1/31/18.
 */

public class NPSModel {

    private String number;
    private int backgroundColor, textColor;

    public NPSModel(String number, int backgroundColor, int textColor) {
        this.number = number;
        this.backgroundColor = backgroundColor;
        this.textColor = textColor;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public int getBackgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(int backgroundColor) {
        this.backgroundColor = backgroundColor;
    }

    public int getTextColor() {
        return textColor;
    }

    public void setTextColor(int textColor) {
        this.textColor = textColor;
    }
}
