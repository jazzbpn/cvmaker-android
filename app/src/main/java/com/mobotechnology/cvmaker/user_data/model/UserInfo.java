package com.mobotechnology.cvmaker.user_data.model;

import com.google.firebase.database.IgnoreExtraProperties;

@IgnoreExtraProperties
public class UserInfo {

    private String user_info, signed_user_info, user_profile, user_cover_letter, user_settings;

    public UserInfo() {
    }

    public UserInfo(String user_info, String signed_user_info, String user_profile, String user_cover_letter, String user_settings) {
        this.user_info = user_info;
        this.signed_user_info = signed_user_info;
        this.user_profile = user_profile;
        this.user_cover_letter = user_cover_letter;
        this.user_settings = user_settings;
    }

    public String getUser_info() {
        return user_info;
    }

    public void setUser_info(String user_info) {
        this.user_info = user_info;
    }

    public String getSigned_user_info() {
        return signed_user_info;
    }

    public void setSigned_user_info(String signed_user_info) {
        this.signed_user_info = signed_user_info;
    }

    public String getUser_profile() {
        return user_profile;
    }

    public void setUser_profile(String user_profile) {
        this.user_profile = user_profile;
    }

    public String getUser_cover_letter() {
        return user_cover_letter;
    }

    public void setUser_cover_letter(String user_cover_letter) {
        this.user_cover_letter = user_cover_letter;
    }

    public String getUser_settings() {
        return user_settings;
    }

    public void setUser_settings(String user_settings) {
        this.user_settings = user_settings;
    }
}
