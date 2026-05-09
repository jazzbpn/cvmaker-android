package com.mobotechnology.cvmaker.module.resume_home.unlock_template.model;

/**
 * Created by bpn on 12/19/17.
 */

public class UTSingleTemplateModel {

    private String title;
    private String skuName;
    private String image;
    private boolean isUnlocked;

    public UTSingleTemplateModel(String title, String skuName, String image, boolean isUnlocked) {
        this.title = title;
        this.skuName = skuName;
        this.image = image;
        this.isUnlocked = isUnlocked;
    }

    public String getSkuName() {
        return skuName;
    }

    public void setSkuName(String skuName) {
        this.skuName = skuName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public boolean isUnlocked() {
        return isUnlocked;
    }

    public void setUnlocked(boolean unlocked) {
        this.isUnlocked = unlocked;
    }
}
