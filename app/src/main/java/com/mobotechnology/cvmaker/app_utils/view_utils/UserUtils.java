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

    public static AboutModel getAboutModelFromDatabase() {

        return UserJsonObject.getUserDetailDetainModelJson(
                MySQLiteAdapter.getUserDataFromTable(), AppConstants.ABOUT_MODEL).getAboutModel();

    }

    public static String getUserFullName() {

        AboutModel aboutModel = UserUtils.getAboutModelFromDatabase();
        return aboutModel.getName() + " " + aboutModel.getLastName();

    }
}
