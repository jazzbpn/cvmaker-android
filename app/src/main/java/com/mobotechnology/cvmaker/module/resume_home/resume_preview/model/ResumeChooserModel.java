package com.mobotechnology.cvmaker.module.resume_home.resume_preview.model;

public class ResumeChooserModel {

    private String imageId;
    private String skuName, skuNo, templateName;

    public ResumeChooserModel(String imageId, String skuName, String skuNo) {
        this.imageId = imageId;
        this.skuName = skuName;
        this.skuNo = skuNo;
    }

    public ResumeChooserModel(String imageId, String skuName, String skuNo, String templateName) {
        this.imageId = imageId;
        this.skuName = skuName;
        this.skuNo = skuNo;
        this.templateName = templateName;
    }

    public ResumeChooserModel() {
    }

    public String getImageId() {
        return imageId;
    }

    public void setImageId(String imageId) {
        this.imageId = imageId;
    }

    public String getSkuName() {
        return skuName;
    }

    public void setSkuName(String skuName) {
        this.skuName = skuName;
    }

    public String getSkuNo() {
        return skuNo;
    }

    public void setSkuNo(String skuNo) {
        this.skuNo = skuNo;
    }

    public String getTemplateName() {
        return templateName;
    }

    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }
}
