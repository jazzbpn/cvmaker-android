package com.mobotechnology.cvmaker.app_utils.show_case.utils;

import android.content.Context;

import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.show_case.constants.ShowCaseConstants;
import com.mobotechnology.cvmaker.module.letters.constants.LetterConstants;
import com.mobotechnology.cvmaker.module.main.constants.MainConstants;
import com.mobotechnology.cvmaker.module.main.constants.MainPrefsConstants;
import com.mobotechnology.cvmaker.module.resume_home.resume_preview.constants.ResumePreviewConstants;

public class ShowCaseUtils {

    public static boolean isShowCaseAlreadyShown(Context context, String showCaseKey) {

        String checkString = AppUtils.getDataFromPreferences(context, showCaseKey);
        if (!checkString.isEmpty()) {
            if (Boolean.parseBoolean(checkString)) {
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }

    }

    public static void saveDoneShowCaseFlags(Context context, String showScreenKey) {

        AppUtils.saveDataInPreferences(context, showScreenKey, true + "");

    }

    public static void clearShowCaseFlags(Context context) {

        AppUtils.removeSingleSharedPreference(context, ShowCaseConstants.HOME_SHOWCASE_DONE);
        AppUtils.removeSingleSharedPreference(context, ShowCaseConstants.PREVIEW_SHOWCASE_DONE);
//        AppUtils.removeSingleSharedPreference(context, ShowCaseConstants.SEND_SHOWCASE_DONE);
        AppUtils.removeSingleSharedPreference(context, ShowCaseConstants.FONT_SETTING_SHOWCASE_DONE);

        /** Clear Ripple Effect Prefs */
        AppUtils.removeSingleSharedPreference(context, MainPrefsConstants.IS_RESUME_RIPPLE_SHOWN);
        AppUtils.removeSingleSharedPreference(context, LetterConstants.IS_LETTER_SETTINGS_SHOWN);
        AppUtils.removeSingleSharedPreference(context, ResumePreviewConstants.IS_RESUME_SETTINGS_RIPPLE_SHOWN);

        AppUtils.removeSingleSharedPreference(context, MainConstants.ID_COVER_LETTER);
        AppUtils.removeSingleSharedPreference(context, MainConstants.ID_PROMOTION_LETTER);
        AppUtils.removeSingleSharedPreference(context, MainConstants.ID_RESIGNATION_LETTER);

        AppUtils.removeSingleSharedPreference(context, AppConstants.DRAG_FEATURES_DIALOG);
        AppUtils.removeSingleSharedPreference(context, AppConstants.LEAVE_FIELDS_DIALOG);

        /** Letter Dialog Preferences */
//        AppUtils.removeSingleSharedPreference(context, AppConstants.IS_COVERLETTER_DIALOG_SHOWN);
//        AppUtils.removeSingleSharedPreference(context, AppConstants.IS_OTHER_LETTER_DIALOG_SHOWN);
//        AppUtils.removeSingleSharedPreference(context, AppConstants.IS_RESIGNATION_LETTER_DIALOG_SHOWN);
//        AppUtils.removeSingleSharedPreference(context, AppConstants.IS_PROMOTION_LETTER_DIALOG_SHOWN);


    }


}
