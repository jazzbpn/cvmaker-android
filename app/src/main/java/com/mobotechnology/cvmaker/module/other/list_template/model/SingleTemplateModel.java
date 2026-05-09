package com.mobotechnology.cvmaker.module.other.list_template.model;

/**
 * Created by bpn on 12/19/17.
 */

public class SingleTemplateModel {

    private String title;
    private String skuName;
    private String image;
    private boolean showIndicator;

    public SingleTemplateModel(String title, String skuName, String image, boolean showIndicator) {
        this.title = title;
        this.skuName = skuName;
        this.image = image;
        this.showIndicator = showIndicator;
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

    public boolean isShowIndicator() {
        return showIndicator;
    }

    public void setShowIndicator(boolean showIndicator) {
        this.showIndicator = showIndicator;
    }
}
