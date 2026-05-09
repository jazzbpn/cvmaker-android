package com.mobotechnology.cvmaker.module.resume_home.section.model;

public class SectionItemModel {

    private String title;
    private int showDoneIndicator;

    public SectionItemModel(String title, int showDoneIndicator) {
        this.title = title;
        this.showDoneIndicator = showDoneIndicator;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int isShowDoneIndicator() {
        return showDoneIndicator;
    }

    public void setShowDoneIndicator(int showDoneIndicator) {
        this.showDoneIndicator = showDoneIndicator;
    }

}