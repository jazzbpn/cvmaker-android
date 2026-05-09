package com.mobotechnology.cvmaker.module.settings;

import android.content.Context;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.templates.model_utils.ResumeConstants;

/**
 * Created by bpn on 2/12/18.
 */

public class ResumeSettingsPreferences {

    /**
     * TODO USED DEFAULT KEY FOR SETTINGS
     * <p>
     * setting_about_me
     * setting_contact_me
     * setting_education
     * setting_experience
     * setting_projects
     * setting_skills
     * setting_interest
     * setting_languages
     * setting_awards
     * setting_others
     * setting_references
     * setting_social_profile
     * <p>
     * setting_address
     * setting_detail_info
     * setting_birth_date
     * setting_summary
     * setting_other_info
     */
    public static final String SETTING_ABOUT_ME = "setting_about_me";
    public static final String SETTING_CONTACT_ME = "setting_contact_me";
    public static final String SETTING_EDUCATION = "setting_education";
    public static final String SETTING_EXPERIENCE = "setting_experience";
    public static final String SETTING_PROJECTS = "setting_projects";
    public static final String SETTING_SKILLS = "setting_skills";
    public static final String SETTING_INTEREST = "setting_interest";
    public static final String SETTING_LANGUAGES = "setting_languages";
    public static final String SETTING_AWARDS = "setting_awards";
    public static final String SETTING_OTHERS = "setting_others";
    public static final String SETTING_REFERENCES = "setting_references";
    public static final String SETTING_SOCIAL_PROFILE = "setting_social_profile";

    public static final String SETTING_ADDRESS = "setting_address";
    public static final String SETTING_DETAIL_INFO = "setting_detail_info";
    public static final String SETTING_BIRTH_DATE = "setting_birth_date";
    public static final String SETTING_SUMMARY = "setting_summary";
    public static final String SETTING_OTHER_INFO = "setting_other_info";
    public static final String SETTING_DATE_SEPARATOR = "setting_date_separator";
    public static final String SETTING_TITLE_SEPARATOR = "setting_title_separator";

    private static String getDataFromPreferenceManager(Context context, String key) {
//        return PreferenceManager.getDefaultSharedPreferences(context).getString(key, "");
        return AppUtils.getDataFromPreferences(context, key);
    }

    public static String getUserDefaultOrPrefsValues(Context context, String app_default_string, String key) {

        String prefsValue = getDataFromPreferenceManager(context, key);
        if (prefsValue.isEmpty() || prefsValue.equalsIgnoreCase(app_default_string)) {

            return app_default_string;

        } else {

            return prefsValue;
        }
    }

    public static String getAboutMe(Context context) {

        return ResumeSettingsPreferences.getUserDefaultOrPrefsValues(context,
                context.getResources().getString(R.string.aboutMe),
                ResumeSettingsPreferences.SETTING_ABOUT_ME);

    }

    public static String getContactMe(Context context) {

        return ResumeSettingsPreferences.getUserDefaultOrPrefsValues(context,
                context.getResources().getString(R.string.contact_me),
                ResumeSettingsPreferences.SETTING_CONTACT_ME);

    }

    public static String getEducation(Context context) {

        return ResumeSettingsPreferences.getUserDefaultOrPrefsValues(context,
                context.getResources().getString(R.string.education),
                ResumeSettingsPreferences.SETTING_EDUCATION);

    }

    public static String getExperience(Context context) {

        return ResumeSettingsPreferences.getUserDefaultOrPrefsValues(context,
                context.getResources().getString(R.string.experience),
                ResumeSettingsPreferences.SETTING_EXPERIENCE);

    }

    public static String getProjects(Context context) {

        return ResumeSettingsPreferences.getUserDefaultOrPrefsValues(context,
                context.getResources().getString(R.string.projects),
                ResumeSettingsPreferences.SETTING_PROJECTS);

    }

    public static String getSkills(Context context) {

        return ResumeSettingsPreferences.getUserDefaultOrPrefsValues(context,
                context.getResources().getString(R.string.skills),
                ResumeSettingsPreferences.SETTING_SKILLS);

    }

    public static String getInterest(Context context) {

        return ResumeSettingsPreferences.getUserDefaultOrPrefsValues(context,
                context.getResources().getString(R.string.interest),
                ResumeSettingsPreferences.SETTING_INTEREST);

    }

    public static String getLanguage(Context context) {

        return ResumeSettingsPreferences.getUserDefaultOrPrefsValues(context,
                context.getResources().getString(R.string.languages),
                ResumeSettingsPreferences.SETTING_LANGUAGES);

    }

    public static String getAwards(Context context) {

        return ResumeSettingsPreferences.getUserDefaultOrPrefsValues(context,
                context.getResources().getString(R.string.awards),
                ResumeSettingsPreferences.SETTING_AWARDS);

    }

    public static String getOthers(Context context) {

        return ResumeSettingsPreferences.getUserDefaultOrPrefsValues(context,
                context.getResources().getString(R.string.others),
                ResumeSettingsPreferences.SETTING_OTHERS);

    }

    public static String getReference(Context context) {

        return ResumeSettingsPreferences.getUserDefaultOrPrefsValues(context,
                context.getResources().getString(R.string.references),
                ResumeSettingsPreferences.SETTING_REFERENCES);

    }

    public static String getSocialProfile(Context context) {

        return ResumeSettingsPreferences.getUserDefaultOrPrefsValues(context,
                context.getResources().getString(R.string.socialProfile),
                ResumeSettingsPreferences.SETTING_SOCIAL_PROFILE);

    }

    public static String getAddress(Context context) {

        return ResumeSettingsPreferences.getUserDefaultOrPrefsValues(context,
                context.getResources().getString(R.string.address),
                ResumeSettingsPreferences.SETTING_ADDRESS);

    }

    public static String getDetailInfo(Context context) {

        return ResumeSettingsPreferences.getUserDefaultOrPrefsValues(context,
                context.getResources().getString(R.string.detailInfo),
                ResumeSettingsPreferences.SETTING_DETAIL_INFO);

    }

    public static String getBirthDate(Context context) {

        return ResumeSettingsPreferences.getUserDefaultOrPrefsValues(context,
                context.getResources().getString(R.string.birthDate),
                ResumeSettingsPreferences.SETTING_BIRTH_DATE);

    }

    public static String getSummary(Context context) {

        return ResumeSettingsPreferences.getUserDefaultOrPrefsValues(context,
                context.getResources().getString(R.string.summary),
                ResumeSettingsPreferences.SETTING_SUMMARY);

    }

    public static String getOtherInfo(Context context) {

        return ResumeSettingsPreferences.getUserDefaultOrPrefsValues(context,
                context.getResources().getString(R.string.otherInfo),
                ResumeSettingsPreferences.SETTING_OTHER_INFO);

    }

    public static String getDateSeparator(Context context) {

        return ResumeSettingsPreferences.getUserDefaultOrPrefsValues(context,
                ResumeConstants.DATE_SEPARATOR,
                ResumeSettingsPreferences.SETTING_DATE_SEPARATOR);

    }

    public static String getTitleSeparator(Context context) {

        return ResumeSettingsPreferences.getUserDefaultOrPrefsValues(context,
                ResumeConstants.TITLE_SEPARATOR,
                ResumeSettingsPreferences.SETTING_TITLE_SEPARATOR);

    }
}
