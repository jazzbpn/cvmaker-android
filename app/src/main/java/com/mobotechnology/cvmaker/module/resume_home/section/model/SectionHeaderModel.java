package com.mobotechnology.cvmaker.module.resume_home.section.model;

public class SectionHeaderModel {
    private String title;
    private String buttonText;

    public SectionHeaderModel(String title, String buttonText) {
        this.title = title;
        this.buttonText = buttonText;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getButtonText() {
        return buttonText;
    }

    public void setButtonText(String buttonText) {
        this.buttonText = buttonText;
    }
}