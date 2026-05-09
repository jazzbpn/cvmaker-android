package com.mobotechnology.cvmaker.module.sign_in.account.model;

public class AccountItemModel {

    private String title, subTitle;
    private int imageIcon;

    public AccountItemModel(String title, String subTitle, int imageIcon) {
        this.title = title;
        this.imageIcon = imageIcon;
        this.subTitle = subTitle;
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

    public String getSubTitle() {
        return subTitle;
    }

    public void setSubTitle(String subTitle) {
        this.subTitle = subTitle;
    }
}