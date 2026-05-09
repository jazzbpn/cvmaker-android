package com.mobotechnology.cvmaker.module.premium.model;

/**
 * Created by bpn on 12/31/17.
 */

public class StoreModel {

    private String title, skuName;
    private String image_id, saved_bitmap_id;

    public StoreModel(String title, String skuName, String image_id, String saved_bitmap_id) {
        this.title = title;
        this.skuName = skuName;
        this.image_id = image_id;
        this.saved_bitmap_id = saved_bitmap_id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSkuName() {
        return skuName;
    }

    public void setSkuName(String skuName) {
        this.skuName = skuName;
    }

    public String getImage_id() {
        return image_id;
    }

    public void setImage_id(String image_id) {
        this.image_id = image_id;
    }

    public String getSaved_bitmap_id() {
        return saved_bitmap_id;
    }

    public void setSaved_bitmap_id(String saved_bitmap_id) {
        this.saved_bitmap_id = saved_bitmap_id;
    }
}
