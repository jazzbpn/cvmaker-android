package com.mobotechnology.cvmaker.module.other.app_feedback.model;

import com.google.firebase.database.IgnoreExtraProperties;

@IgnoreExtraProperties
public class UserReview {

    public String name;
    public String email;
    public String rating;
    public String user_message;
    public String template_used;
    public String app_version;
    public String android_version;
    public String language;
    public String device_name;
    public String country;
    public String phone;
    public String last_active;

    public UserReview() {
    }

    public UserReview(String name, String email, String user_message, String template_used, String app_version, String android_version, String language, String device_name, String country, String last_active) {
        this.name = name;
        this.email = email;
        this.user_message = user_message;
        this.template_used = template_used;
        this.app_version = app_version;
        this.android_version = android_version;
        this.language = language;
        this.device_name = device_name;
        this.country = country;
        this.last_active = last_active;
    }

    public String getLast_active() {
        return last_active;
    }

    public void setLast_active(String last_active) {
        this.last_active = last_active;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRating() {
        return rating;
    }

    public void setRating(String rating) {
        this.rating = rating;
    }

    public String getUser_message() {
        return user_message;
    }

    public void setUser_message(String user_message) {
        this.user_message = user_message;
    }

    public String getTemplate_used() {
        return template_used;
    }

    public void setTemplate_used(String template_used) {
        this.template_used = template_used;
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
