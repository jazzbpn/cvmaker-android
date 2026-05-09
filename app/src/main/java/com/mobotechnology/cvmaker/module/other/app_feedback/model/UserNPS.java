package com.mobotechnology.cvmaker.module.other.app_feedback.model;

import com.google.firebase.database.IgnoreExtraProperties;

@IgnoreExtraProperties
public class UserNPS {

    /**
     * Net Promoter Scale
     */
    public int nps;
    public String app_version;
    public String android_version;
    public String language;
    public String device_name;
    public String country;
    public String template_used;
    public String last_active;


    public UserNPS(int nps) {
        this.nps = nps;
    }

    public UserNPS() {
    }

    public int getNps() {
        return nps;
    }

    public void setNps(int nps) {
        this.nps = nps;
    }

    public String getApp_version() {
        return app_version;
    }

    public void setApp_version(String app_version) {
        this.app_version = app_version;
    }

    public String getAndroid_version() {
        return android_version;
    }

    public void setAndroid_version(String android_version) {
        this.android_version = android_version;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getDevice_name() {
        return device_name;
    }

    public void setDevice_name(String device_name) {
        this.device_name = device_name;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getTemplate_used() {
        return template_used;
    }

    public void setTemplate_used(String template_used) {
        this.template_used = template_used;
    }

    public UserNPS(int nps, String app_version, String android_version, String language, String device_name, String country, String template_used, String last_active) {
        this.nps = nps;
        this.app_version = app_version;
        this.android_version = android_version;
        this.language = language;
        this.device_name = device_name;
        this.country = country;
        this.template_used = template_used;
        this.last_active = last_active;
    }

    public String getLast_active() {
        return last_active;
    }

    public void setLast_active(String last_active) {
        this.last_active = last_active;
    }
}