package com.mobotechnology.cvmaker.singleton.utils;

import com.mobotechnology.cvmaker.BuildConfig;

public class FireBaseDbConstants {

    public static String getSignedUserDataBaseUrl() {

        if (BuildConfig.PLAYSTORE_MODE) {
            return "https://cv-maker-7077c-99d59.firebaseio.com/";
        } else {
            return "https://debug-resume-builder-paid-3a6a7.firebaseio.com/";
        }

    }


    public static String getAppSettingsDataBaseUrl() {

        if (BuildConfig.PLAYSTORE_MODE) {
            return "https://cv-maker-7077c-5188e.firebaseio.com/";
        } else {
            return "https://debug-resume-builder-paid-15f9c.firebaseio.com/";
        }

    }


    public static String getAppReviewDataBaseUrl() {

        if (BuildConfig.PLAYSTORE_MODE) {
            return "https://cv-maker-7077c-26783.firebaseio.com/";
        } else {
            return "https://debug-resume-builder-paid-14e8b.firebaseio.com/";
        }

    }

    public static String getTutorialDataBaseUrl() {

        if (BuildConfig.PLAYSTORE_MODE) {
            return "https://cv-maker-video.firebaseio.com/";
        } else {
            return "https://debug-resume-video.firebaseio.com/";
        }

    }

}
