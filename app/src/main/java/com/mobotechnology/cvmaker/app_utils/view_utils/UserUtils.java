package com.mobotechnology.cvmaker.app_utils.view_utils;

import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.database.MySQLiteAdapter;
import com.mobotechnology.cvmaker.module.form.about.model.AboutModel;
import com.mobotechnology.cvmaker.singleton.UserJsonObject;

public class UserUtils {

    public static String getAboutModelStringFromDatabase() {

        String aboutMe = "";
        try {
            AboutModel aboutModel = UserJsonObject.getUserDetailDetainModelJson(
                    MySQLiteAdapter.getUserDataFromTable(), AppConstants.ABOUT_MODEL).getAboutModel();
            aboutMe = aboutModel.getName() + " " + aboutModel.getLastName() + "\n" +
                    aboutModel.getStreetAddress() + ", " + aboutModel.getCity() + ", " + aboutModel.getCountry() + "\n" +
                    aboutModel.getPhone() + "\n" +
                    aboutModel.getEmail();
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return aboutMe;

    }

    /** Never null: a user who has not filled in Personal Info yet gets an empty model (this was a crash). */
    public static AboutModel getAboutModelFromDatabase() {
        try {
            AboutModel model = UserJsonObject.getUserDetailDetainModelJson(
                    MySQLiteAdapter.getUserDataFromTable(), AppConstants.ABOUT_MODEL).getAboutModel();
            if (model != null) return model;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return new AboutModel();
    }

    public static String getUserFullName() {
        AboutModel aboutModel = UserUtils.getAboutModelFromDatabase();
        return (nonNull(aboutModel.getName()) + " " + nonNull(aboutModel.getLastName())).trim();
    }

    private static String nonNull(String s) {
        return s == null ? "" : s;
    }
}
