package com.mobotechnology.cvmaker.user_data;

import android.content.Context;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.SkuUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.constants.FirebaseConstants;
import com.mobotechnology.cvmaker.app_utils.date_utils.DateUtils;
import com.mobotechnology.cvmaker.app_utils.show_case.constants.ShowCaseConstants;
import com.mobotechnology.cvmaker.database.MySQLiteAdapter;
import com.mobotechnology.cvmaker.module.form.about.model.AboutModel;
import com.mobotechnology.cvmaker.module.settings.ResumeSettingsPreferences;
import com.mobotechnology.cvmaker.module.sign_in.utils.SigningUtils;
import com.mobotechnology.cvmaker.singleton.AppSingleton;
import com.mobotechnology.cvmaker.singleton.UserJsonObject;
import com.mobotechnology.cvmaker.user_data.model.UserDetailsModel;
import com.mobotechnology.cvmaker.user_data.model.UserInfo;

import org.json.JSONException;
import org.json.JSONObject;

//import android.support.annotation.NonNull;

/**
 * Created by bpn on 5/30/17.
 */

public class SaveUserData {

    private static final String TAG = SaveUserData.class.getSimpleName();

    private static String apis_name = "apis_name";
    private static String apis_email = "apis_email";
    private static String apis_phone = "apis_phone";
    private static String apis_country = "apis_country";
    private static String apis_dob = "apis_dob";

    public static final String SETTINGS_TOUR = "settings_tour";
    public static final String SETTINGS_RESUME = "settings_resume";
    public static final String SETTINGS_STYLES_MARGIN = "settings_styles_margin";
    public static final String SETTINGS_DEFAULT_VALUES = "settings_default_values";


    /**
     * Save user data to firebase db accordingly
     */
    public static void saveUserDataToDb(final Context context) {

        UserDetailsModel userDetailsModel = UserJsonObject.getUserDetailDetainModelJson(MySQLiteAdapter.getUserDataFromTable());
        final AboutModel aboutModel = userDetailsModel.getAboutModel();

        final String signedUserJsonString = AppUtils.getDataFromPreferences(context, AppConstants.USER_JSON_OBJECT);
        if (isDataValid(aboutModel, context)) {

            String userEmail = aboutModel.getEmail();

            if (!userEmail.isEmpty() && !userEmail.trim().equalsIgnoreCase(AppConstants.DEFAULT_EMAIL)) {
                try {

                    String signedUserId = SigningUtils.getSignedUserId(context);
                    if (!signedUserId.equalsIgnoreCase("null")) {

                        writeToSignedUserDB(context, signedUserJsonString, signedUserId);

                    } else {


                    }

                    AppUtils.showLog(TAG, "Send user data to server");

                } catch (Exception ex) {
                    AppUtils.logFirebaseNoFatalException(ex);
                    ex.printStackTrace();
                }
            } else {
                AppUtils.showLog(TAG, "Do not send user data to server");
            }


        }
    }


    /**
     * Save signed user data
     */
    private static void writeToSignedUserDB(Context context, String signedUserJsonString, String signedUserId) {

        /** Signed user other info */
        String signedUserInfo = getSignedUserRealInfoJsonObj(context);

        /**
         *
         * TODO
         * @ read The data payload increasing day by day so we need not to sent this optional fields in firebase DB
         * But we will uncomment this task as soon as our server is ready
         * Directly sync data to our server. Better not to be dependent with firebase cloud
         *
         * */
//        String signedUserCoverLetter = getSignedUserCoverLetterJsonObj(context);
//        String user_profile = getSignedUserProfileBitmap(context);
//        String user_settings = getSignedUserAppSettings(context);

//        UserInfo userInfo = new UserInfo(
//                signedUserJsonString,
//                signedUserInfo,
//                user_profile,
//                signedUserCoverLetter,
//                user_settings);

        UserInfo userInfo = new UserInfo(
                signedUserJsonString,
                signedUserInfo,
                "",
                "",
                "");

        AppSingleton.getInstance().getFirebaseDatabaseSignedUserReference().
                child(FirebaseConstants.USER_INFO).child(signedUserId).setValue(userInfo)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        AppUtils.showLog(TAG, "success");
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        AppUtils.showLog(TAG, e.getLocalizedMessage());
                    }
                });
    }

    /**
     * Get signed user app-settings data
     */
    private static String getSignedUserAppSettings(Context context) {

        /**
         *
         * ****** App Tour ***** ShowCaseConstants.java
         * HOME_SHOWCASE_DONE
         * PREVIEW_SHOWCASE_DONE
         * SEND_SHOWCASE_DONE
         *
         * ****** Section Enabled ***** AppConstants.java
         * SIGNATURE_RESUME_ENABLED
         * SINGLE_PAGE_RESUME_ENABLED
         * COVER_LETTER_SECTION_ENABLED
         *
         * ****** Selected SKU ****** AppConstants.java
         * SELECTED_SKU_NAME
         * SELECTED_THEME_COLOR
         *
         * ****** Styles and Margin ***** SettingConstants.java
         * SEEK_BAR_PAGE_MARGIN
         * SEEK_BAR_FONT_SIZE
         * SEEK_BAR_FONT_SIZE_PROGRESS
         * SEEK_BAR_FONT_SIZE_NAME
         * SEEK_BAR_FONT_SIZE_NAME_PROGRESS
         *
         * ****** Default Values ***** ResumeSettingsPreferences.java
         * SETTING_ABOUT_ME
         * SETTING_CONTACT_ME
         * SETTING_EDUCATION
         * SETTING_EXPERIENCE
         * SETTING_PROJECTS
         * SETTING_SKILLS
         * SETTING_INTEREST
         * SETTING_LANGUAGES
         * SETTING_AWARDS
         * SETTING_OTHERS
         * SETTING_REFERENCES
         * SETTING_SOCIAL_PROFILE
         * SETTING_ADDRESS
         * SETTING_DETAIL_INFO
         * SETTING_BIRTH_DATE
         * SETTING_SUMMARY
         * SETTING_OTHER_INFO
         *
         * */

        String jsonString = "";
        JSONObject jsonObject = new JSONObject();

        try {

            JSONObject jsonObjectAppTour = new JSONObject();
            jsonObjectAppTour.put(ShowCaseConstants.HOME_SHOWCASE_DONE, AppUtils.getDataFromPreferences(context, ShowCaseConstants.HOME_SHOWCASE_DONE));
            jsonObjectAppTour.put(ShowCaseConstants.PREVIEW_SHOWCASE_DONE, AppUtils.getDataFromPreferences(context, ShowCaseConstants.PREVIEW_SHOWCASE_DONE));
//            jsonObjectAppTour.put(ShowCaseConstants.SEND_SHOWCASE_DONE, AppUtils.getDataFromPreferences(context, ShowCaseConstants.SEND_SHOWCASE_DONE));

            JSONObject jsonObjectApppResumeSettings = new JSONObject();
            jsonObjectApppResumeSettings.put(AppConstants.SIGNATURE_RESUME_ENABLED, AppUtils.getDataFromPreferences(context, AppConstants.SIGNATURE_RESUME_ENABLED));
            jsonObjectApppResumeSettings.put(AppConstants.SINGLE_PAGE_RESUME_ENABLED, AppUtils.getDataFromPreferences(context, AppConstants.SINGLE_PAGE_RESUME_ENABLED));
            jsonObjectApppResumeSettings.put(AppConstants.COVER_LETTER_SECTION_ENABLED, AppUtils.getDataFromPreferences(context, AppConstants.COVER_LETTER_SECTION_ENABLED));

//            jsonObjectApppResumeSettings.put(AppConstants.SELECTED_SKU_NAME, AppUtils.getDataFromPreferences(context, AppConstants.SELECTED_SKU_NAME));
//            jsonObjectApppResumeSettings.put(AppConstants.SELECTED_TEMPLATE_NAME, AppUtils.getDataFromPreferences(context, AppConstants.SELECTED_TEMPLATE_NAME));
//            jsonObjectApppResumeSettings.put(AppConstants.SELECTED_THEME_COLOR, AppUtils.getDataFromPreferences(context, AppConstants.SELECTED_THEME_COLOR));

//            JSONObject jsonObjectAppStylesAndMargin = new JSONObject();
//            jsonObjectAppStylesAndMargin.put(SettingConstants.SEEK_BAR_PAGE_MARGIN, AppUtils.getDataFromPreferences(context, SettingConstants.SEEK_BAR_PAGE_MARGIN));
//            jsonObjectAppStylesAndMargin.put(SettingConstants.SEEK_BAR_FONT_SIZE, AppUtils.getDataFromPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE));
//            jsonObjectAppStylesAndMargin.put(SettingConstants.SEEK_BAR_FONT_SIZE_PROGRESS, AppUtils.getDataFromPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_PROGRESS));
//            jsonObjectAppStylesAndMargin.put(SettingConstants.SEEK_BAR_FONT_SIZE_NAME, AppUtils.getDataFromPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_NAME));
//            jsonObjectAppStylesAndMargin.put(SettingConstants.SEEK_BAR_FONT_SIZE_NAME_PROGRESS, AppUtils.getDataFromPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_NAME_PROGRESS));

            JSONObject jsonObjResumeDefaultValue = new JSONObject();
            jsonObjResumeDefaultValue.put(ResumeSettingsPreferences.SETTING_ABOUT_ME, AppUtils.getDataFromPreferences(context, ResumeSettingsPreferences.SETTING_ABOUT_ME));
            jsonObjResumeDefaultValue.put(ResumeSettingsPreferences.SETTING_CONTACT_ME, AppUtils.getDataFromPreferences(context, ResumeSettingsPreferences.SETTING_CONTACT_ME));
            jsonObjResumeDefaultValue.put(ResumeSettingsPreferences.SETTING_EDUCATION, AppUtils.getDataFromPreferences(context, ResumeSettingsPreferences.SETTING_EDUCATION));
            jsonObjResumeDefaultValue.put(ResumeSettingsPreferences.SETTING_EXPERIENCE, AppUtils.getDataFromPreferences(context, ResumeSettingsPreferences.SETTING_EXPERIENCE));
            jsonObjResumeDefaultValue.put(ResumeSettingsPreferences.SETTING_PROJECTS, AppUtils.getDataFromPreferences(context, ResumeSettingsPreferences.SETTING_PROJECTS));
            jsonObjResumeDefaultValue.put(ResumeSettingsPreferences.SETTING_SKILLS, AppUtils.getDataFromPreferences(context, ResumeSettingsPreferences.SETTING_SKILLS));
            jsonObjResumeDefaultValue.put(ResumeSettingsPreferences.SETTING_INTEREST, AppUtils.getDataFromPreferences(context, ResumeSettingsPreferences.SETTING_INTEREST));
            jsonObjResumeDefaultValue.put(ResumeSettingsPreferences.SETTING_LANGUAGES, AppUtils.getDataFromPreferences(context, ResumeSettingsPreferences.SETTING_LANGUAGES));
            jsonObjResumeDefaultValue.put(ResumeSettingsPreferences.SETTING_AWARDS, AppUtils.getDataFromPreferences(context, ResumeSettingsPreferences.SETTING_AWARDS));
            jsonObjResumeDefaultValue.put(ResumeSettingsPreferences.SETTING_OTHERS, AppUtils.getDataFromPreferences(context, ResumeSettingsPreferences.SETTING_OTHERS));
            jsonObjResumeDefaultValue.put(ResumeSettingsPreferences.SETTING_REFERENCES, AppUtils.getDataFromPreferences(context, ResumeSettingsPreferences.SETTING_REFERENCES));
            jsonObjResumeDefaultValue.put(ResumeSettingsPreferences.SETTING_SOCIAL_PROFILE, AppUtils.getDataFromPreferences(context, ResumeSettingsPreferences.SETTING_SOCIAL_PROFILE));
            jsonObjResumeDefaultValue.put(ResumeSettingsPreferences.SETTING_ADDRESS, AppUtils.getDataFromPreferences(context, ResumeSettingsPreferences.SETTING_ADDRESS));
            jsonObjResumeDefaultValue.put(ResumeSettingsPreferences.SETTING_DETAIL_INFO, AppUtils.getDataFromPreferences(context, ResumeSettingsPreferences.SETTING_DETAIL_INFO));
            jsonObjResumeDefaultValue.put(ResumeSettingsPreferences.SETTING_BIRTH_DATE, AppUtils.getDataFromPreferences(context, ResumeSettingsPreferences.SETTING_BIRTH_DATE));
            jsonObjResumeDefaultValue.put(ResumeSettingsPreferences.SETTING_SUMMARY, AppUtils.getDataFromPreferences(context, ResumeSettingsPreferences.SETTING_SUMMARY));
            jsonObjResumeDefaultValue.put(ResumeSettingsPreferences.SETTING_OTHER_INFO, AppUtils.getDataFromPreferences(context, ResumeSettingsPreferences.SETTING_OTHER_INFO));

            jsonObject.put(SETTINGS_TOUR, jsonObjectAppTour);
            jsonObject.put(SETTINGS_RESUME, jsonObjectApppResumeSettings);
//            jsonObject.put(SETTINGS_STYLES_MARGIN, jsonObjectAppStylesAndMargin);
            jsonObject.put(SETTINGS_DEFAULT_VALUES, jsonObjResumeDefaultValue);

        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            jsonString = jsonObject.toString();
        }

        return jsonString;
    }


    /**
     * Get Signed user profile bitmap as String
     */
    private static String getSignedUserProfileBitmap(Context context) {

        String bitmapString = AppUtils.getDataFromPreferences(context, AppConstants.PROFILE_PIC_BITMAP);
        if (bitmapString.isEmpty()) {
            return "";
        } else {
            return bitmapString;
        }

    }

    /**
     * Get signed user cover letter
     */
    private static String getSignedUserCoverLetterJsonObj(Context context) {

        String jsonObjAsString = ""; // todo check if values are default else enabole and disable doesn't matters

        JSONObject jsonObject = new JSONObject();

        String header = AppUtils.getDataFromPreferences(context, AppConstants.COVER_LETTER_HEADER);
        String body = AppUtils.getDataFromPreferences(context, AppConstants.COVER_LETTER_BODY);

        if (header.equalsIgnoreCase(context.getResources().getString(R.string.addressed_to_message))) {
            header = "";
        }
        if (body.equalsIgnoreCase(context.getResources().getString(R.string.body_message))) {
            body = "";
        }

        try {
            jsonObject.put(AppConstants.COVER_LETTER_HEADER, header);
            jsonObject.put(AppConstants.COVER_LETTER_BODY, body);
        } catch (JSONException e) {
            e.printStackTrace();
        } finally {
            jsonObjAsString = jsonObject.toString();
        }

        return jsonObjAsString;
    }

    /**
     * Get signed user real email and full-name
     */
    private static String getSignedUserRealInfoJsonObj(Context context) {

        String jsonObjAsString = "";
        JSONObject jsonObject = new JSONObject();
        try {
            String signedUserName = SigningUtils.getSignedUserFirstName(context) + " " + SigningUtils.getSignedUserLastName(context);
            String signedUserEmail = SigningUtils.getSignedUserEmail(context);
            jsonObject.put("user_name", signedUserName);
            jsonObject.put("email", signedUserEmail);
            jsonObject.put("last_active", DateUtils.getUnixEpochTimestamp());
            jsonObject.put("user_type", getUserType(context));
        } catch (JSONException e) {
            e.printStackTrace();
        } finally {
            jsonObjAsString = jsonObject.toString();
        }
        return jsonObjAsString;

    }


    /**
     * empty validation
     */
    private static boolean isDataValid(AboutModel aboutModel, Context context) {

        try {

            String name = AppUtils.getDataFromPreferences(context, apis_name);
            String email = AppUtils.getDataFromPreferences(context, apis_email);
            String phone = AppUtils.getDataFromPreferences(context, apis_phone);
            String country = AppUtils.getDataFromPreferences(context, apis_country);
            String dob = AppUtils.getDataFromPreferences(context, apis_dob);

            if (aboutModel.getName().trim().equalsIgnoreCase(name)
                    && aboutModel.getCountry().trim().equalsIgnoreCase(country)
                    && (aboutModel.getYear().trim() + "-" +
                    getMonthNumber(aboutModel.getMonth()) + "-" +
                    aboutModel.getDay()).equalsIgnoreCase(dob)
                    && aboutModel.getEmail().trim().equalsIgnoreCase(email)
                    && aboutModel.getPhone().trim().equalsIgnoreCase(phone)
            ) {

                return false;

            } else {

                return true;

            }

        } catch (Exception ex) {
            return false;
        }

    }

    /**
     * Get month-number from month-name
     */
    private static String getMonthNumber(String monthName) {

        try {

            switch (monthName) {

                case "Jan":
                    return "1";
                case "Feb":
                    return "2";
                case "Mar":
                    return "3";
                case "Apr":
                    return "4";
                case "May":
                    return "5";
                case "June":
                    return "6";
                case "July":
                    return "7";
                case "Aug":
                    return "8";
                case "Sept":
                    return "9";
                case "Oct":
                    return "10";
                case "Nov":
                    return "11";
                case "Dec":
                    return "12";
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return monthName;
    }

    /**
     * Sync user data with firebase
     */
    public static void syncUserDataToServer(Context context) {
        saveUserDataToDb(context);
    }

    public static String getUserType(Context context) {
        /**
         * 0 --> Free user
         * 1 --> Single Template Purchase User
         * 2 --> Subscribed User
         * */

        if (SkuUtils.checkIfAlreadySubscribed(context)) {
            return "2";
        } else if (SkuUtils.isUserHasBoughtAtLeastOneTemplate(context)) {
            return "1";
        } else {
            return "0";
        }

    }
}
