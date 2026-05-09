package com.mobotechnology.cvmaker.module.premium.model;

/**
 * Created by bpn on 12/31/17.
 */

public class SubscribeModel {

    private String title, title2, message, message2, skuSubscriptionName, btnTitle, discount;
    private boolean isClickable;

    public SubscribeModel() {
    }

//    public SubscribeModel(String title, String message, String skuSubscriptionName, String btnTitle, boolean isClickable) {
//        this.title = title;
//        this.message = message;
//        this.skuSubscriptionName = skuSubscriptionName;
//        this.btnTitle = btnTitle;
//        this.isClickable = isClickable;
//    }

    public SubscribeModel(String title, String title2, String message, String message2, String skuSubscriptionName, String btnTitle,String discount, boolean isClickable) {
        this.title = title;
        this.title2 = title2;
        this.message = message;
        this.message2 = message2;
        this.skuSubscriptionName = skuSubscriptionName;
        this.btnTitle = btnTitle;
        this.discount = discount;
        this.isClickable = isClickable;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSkuSubscriptionName() {
        return skuSubscriptionName;
    }

    public void setSkuSubscriptionName(String skuSubscriptionName) {
        this.skuSubscriptionName = skuSubscriptionName;
    }

    public String getBtnTitle() {
        return btnTitle;
    }

    public void setBtnTitle(String btnTitle) {
        this.btnTitle = btnTitle;
    }

    public boolean isClickable() {
        return isClickable;
    }

    public void setClickable(boolean clickable) {
        isClickable = clickable;
    }

    public String getTitle2() {
        return title2;
    }

    public void setTitle2(String title2) {
        this.title2 = title2;
    }

    public String getMessage2() {
        return message2;
    }

    public void setMessage2(String message2) {
        this.message2 = message2;
    }

    public String getDiscount() {
        return discount;
    }

    public void setDiscount(String discount) {
        this.discount = discount;
    }

}
