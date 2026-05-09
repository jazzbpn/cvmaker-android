package com.mobotechnology.cvmaker.module.other.tutorial.model;

public class VideoModel {

    private String title, link;

    public VideoModel() {
    }

    public VideoModel(String title, String link) {
        this.title = title;
        this.link = link;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }
}
