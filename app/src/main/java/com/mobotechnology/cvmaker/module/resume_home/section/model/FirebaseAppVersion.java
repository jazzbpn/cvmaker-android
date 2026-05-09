package com.mobotechnology.cvmaker.module.resume_home.section.model;

import com.google.firebase.database.IgnoreExtraProperties;

/**
 * Created by bpn on 1/27/18.
 */

@IgnoreExtraProperties
public class FirebaseAppVersion {

    private Integer app_version_code, compulsory_update_min_ver, isUpdateOrPromo, isFreeCounter, vidAdViewCount, unlock_coins; // todo @see 1 -> update, 2 -> promo
    private Boolean compulsory_update_required, show_ads, show_ads_banner, full_version_special_offer, hackable_enabled, show_water_mark, show_rewarded, isBeta, rating_banner, adinstal;
    private String message, short_message, promo_link, promo_button, message_ad, hacker_app, poor, show_rewarded_url, tList;
    // todo string isHackable string need to deleted after 6 months cause isHackable(String) is replaced by hackable_enabled(boolean)


    /**
     * todo
     * Now I am planning to create a new dynamic var for weather user should visit the add website or not
     * 1. 0 means user is not required to visit the ads and 1 and above means user should visit the ads once
     * 2. Need to change the message accordingly in the dialog three(3) screens
     * 3. Create visitRewardedAdCounter in the firebase
     * 4. visitRewardedAdCounter in the Firebase model class
     * 4. Update in all the place where the FirebaseModel data is saved
     * 6. Save that variable in preference and Get that counter-variable for future use
     */

    public FirebaseAppVersion() {
    }

    public FirebaseAppVersion(Integer app_version_code, Integer compulsory_update_min_ver, Integer isUpdateOrPromo, Integer isFreeCounter, Integer vidAdViewCount, Integer unlock_coins, Boolean compulsory_update_required, Boolean show_ads, Boolean show_ads_banner, Boolean full_version_special_offer, Boolean hackable_enabled, Boolean show_water_mark, String message, String message_ads, String short_message, String promo_link, String promo_button, String message_ad, String hacker_app, Boolean show_rewarded, String show_rewarded_url, Boolean isBeta, Boolean rating_banner, String poor, String tList, Boolean adinstal) {
        this.app_version_code = app_version_code;
        this.compulsory_update_min_ver = compulsory_update_min_ver;
        this.isUpdateOrPromo = isUpdateOrPromo;
        this.isFreeCounter = isFreeCounter;
        this.vidAdViewCount = vidAdViewCount;
        this.unlock_coins = unlock_coins;
        this.compulsory_update_required = compulsory_update_required;
        this.show_ads = show_ads;
        this.show_ads_banner = show_ads_banner;
        this.full_version_special_offer = full_version_special_offer;
        this.hackable_enabled = hackable_enabled;
        this.show_water_mark = show_water_mark;
        this.message = message;
        this.message_ad = message_ad;
        this.short_message = short_message;
        this.promo_link = promo_link;
        this.promo_button = promo_button;
        this.hacker_app = hacker_app;
        this.tList = tList;
        this.show_rewarded = show_rewarded;
        this.show_rewarded_url = show_rewarded_url;
        this.isBeta = isBeta;
        this.rating_banner = rating_banner;
        this.poor = poor;
        this.adinstal = adinstal;
    }

    public Integer getApp_version_code() {
        return app_version_code;
    }

    public void setApp_version_code(Integer app_version_code) {
        this.app_version_code = app_version_code;
    }

    public Integer getCompulsory_update_min_ver() {
        return compulsory_update_min_ver;
    }

    public void setCompulsory_update_min_ver(Integer compulsory_update_min_ver) {
        this.compulsory_update_min_ver = compulsory_update_min_ver;
    }

    public Boolean getCompulsory_update_required() {
        return compulsory_update_required;
    }

    public void setCompulsory_update_required(Boolean compulsory_update_required) {
        this.compulsory_update_required = compulsory_update_required;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getShort_message() {
        return short_message;
    }

    public void setShort_message(String short_message) {
        this.short_message = short_message;
    }


    public Integer getIsUpdateOrPromo() {
        return isUpdateOrPromo;
    }

    public void setIsUpdateOrPromo(Integer isUpdateOrPromo) {
        this.isUpdateOrPromo = isUpdateOrPromo;
    }

    public Integer getIsFreeCounter() {
        return isFreeCounter;
    }

    public void setIsFreeCounter(Integer isFreeCounter) {
        this.isFreeCounter = isFreeCounter;
    }

    public String getPromo_link() {
        return promo_link;
    }

    public void setPromo_link(String promo_link) {
        this.promo_link = promo_link;
    }

    public String getPromo_button() {
        return promo_button;
    }

    public void setPromo_button(String promo_button) {
        this.promo_button = promo_button;
    }

    public String getMessage_ad() {
        return message_ad;
    }

    public void setMessage_ad(String message_ad) {
        this.message_ad = message_ad;
    }

    public Boolean getShow_ads() {
        return show_ads;
    }

    public void setShow_ads(Boolean show_ads) {
        this.show_ads = show_ads;
    }

    public Boolean getFull_version_special_offer() {
        return full_version_special_offer;
    }

    public void setFull_version_special_offer(Boolean full_version_special_offer) {
        this.full_version_special_offer = full_version_special_offer;
    }

    public Boolean getHackable_enabled() {
        return hackable_enabled;
    }

    public void setHackable_enabled(Boolean hackable_enabled) {
        this.hackable_enabled = hackable_enabled;
    }

    public Boolean getShow_water_mark() {
        return show_water_mark;
    }

    public void setShow_water_mark(Boolean show_water_mark) {
        this.show_water_mark = show_water_mark;
    }

    public Boolean getShow_ads_banner() {
        return show_ads_banner;
    }

    public void setShow_ads_banner(Boolean show_ads_banner) {
        this.show_ads_banner = show_ads_banner;
    }

    public String getPoor() {
        return poor;
    }

    public void setPoor(String poor) {
        this.poor = poor;
    }

    public String getHacker_app() {
        return hacker_app;
    }

    public void setHacker_app(String hacker_app) {
        this.hacker_app = hacker_app;
    }

    public Boolean getShow_rewarded() {
        return show_rewarded;
    }

    public void setShow_rewarded(Boolean show_rewarded) {
        this.show_rewarded = show_rewarded;
    }

    public String getShow_rewarded_url() {
        return show_rewarded_url;
    }

    public void setShow_rewarded_url(String show_rewarded_url) {
        this.show_rewarded_url = show_rewarded_url;
    }

    public Boolean getRating_banner() {
        return rating_banner;
    }

    public void setRating_banner(Boolean rating_banner) {
        this.rating_banner = rating_banner;
    }

    public Boolean getBeta() {
        return isBeta;
    }

    public void setBeta(Boolean beta) {
        isBeta = beta;
    }

    public String gettList() {
        return tList;
    }

    public void settList(String tList) {
        this.tList = tList;
    }

    public Integer getVidAdViewCount() {
        return vidAdViewCount;
    }

    public void setVidAdViewCount(Integer vidAdViewCount) {
        this.vidAdViewCount = vidAdViewCount;
    }

    public Integer getUnlock_coins() {
        return unlock_coins;
    }

    public void setUnlock_coins(Integer unlock_coins) {
        this.unlock_coins = unlock_coins;
    }

    public Boolean getAdinstal() {
        return adinstal;
    }

    public void setAdinstal(Boolean adinstal) {
        this.adinstal = adinstal;
    }
}





