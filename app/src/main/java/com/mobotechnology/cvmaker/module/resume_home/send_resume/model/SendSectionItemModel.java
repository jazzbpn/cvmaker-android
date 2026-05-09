package com.mobotechnology.cvmaker.module.resume_home.send_resume.model;

public class SendSectionItemModel {

    private String title;
    private int imageIcon;

    public SendSectionItemModel(String title, int imageIcon) {
        this.title = title;
        this.imageIcon = imageIcon;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getImageIcon() {
        return imageIcon;
    }

    public void setImageIcon(int imageIcon) {
        this.imageIcon = imageIcon;
    }

}