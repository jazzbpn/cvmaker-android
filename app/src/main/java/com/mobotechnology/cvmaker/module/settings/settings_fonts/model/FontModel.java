package com.mobotechnology.cvmaker.module.settings.settings_fonts.model;

/**
 * Created by bpn on 12/31/17.
 */

public class FontModel {

    private String title, message, fontStyle;

    public FontModel() {
    }

    public FontModel(String title, String message, String fontStyle) {
        this.title = title;
        this.message = message;
        this.fontStyle = fontStyle;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getFontStyle() {
        return fontStyle;
    }

    public void setFontStyle(String fontStyle) {
        this.fontStyle = fontStyle;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
