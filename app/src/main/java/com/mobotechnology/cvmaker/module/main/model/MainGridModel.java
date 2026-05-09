package com.mobotechnology.cvmaker.module.main.model;

import java.io.Serializable;

/**
 * Created by bpn on 12/15/18.
 */
public class MainGridModel implements Serializable {

    private String viewId, title;
    private int background, icon;

    public MainGridModel() {
    }

    public MainGridModel(String viewId, String title, int background, int icon) {
        this.viewId = viewId;
        this.title = title;
        this.background = background;
        this.icon = icon;
    }

    public String getViewId() {
        return viewId;
    }

    public void setViewId(String viewId) {
        this.viewId = viewId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getBackground() {
        return background;
    }

    public void setBackground(int background) {
        this.background = background;
    }

    public int getIcon() {
        return icon;
    }

    public void setIcon(int icon) {
        this.icon = icon;
    }
}
