package com.mobotechnology.cvmaker.module.letters.letter_grid.model;

import java.io.Serializable;

/**
 * Created by bpn on 12/15/16.
 */
public class LetterListModel implements Serializable {

    private String letterId, title, content;
    private int backgroundColor;

    public LetterListModel() {
    }

    public LetterListModel(String letterId, String title, String content, int backgroundColor) {
        this.letterId = letterId;
        this.title = title;
        this.content = content;
        this.backgroundColor = backgroundColor;
    }

    public int getBackgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(int backgroundColor) {
        this.backgroundColor = backgroundColor;
    }

    public String getLetterId() {
        return letterId;
    }

    public void setLetterId(String letterId) {
        this.letterId = letterId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
