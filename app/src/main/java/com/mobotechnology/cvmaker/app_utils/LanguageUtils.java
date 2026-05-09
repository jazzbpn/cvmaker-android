package com.mobotechnology.cvmaker.app_utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Build;
import android.os.LocaleList;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.text.TextUtilsCompat;
import androidx.core.view.ViewCompat;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_analytics.FirebaseUserAnalytics;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.module.main.fragment.LanguageDialogFragment;
import com.mobotechnology.cvmaker.module.settings.ResumeSettingsPreferences;
import com.mobotechnology.cvmaker.singleton.AppSingleton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LanguageUtils {
    private static final String L_ENGLISH = "English";
    private static final String L_AFRICAN = "Afrikaans";
    private static final String L_ARABIC = "Arabic";
    private static final String L_URDU = "Urdu";
    private static final String L_ZULU = "Zulu";
    private static final String L_SPANISH = "Spanish";
    private static final String L_PORTUGUESE = "Portuguese";
    private static final String L_INDONESIAN = "Indonesian";
    private static final String L_GERMAN = "German";
    private static final String L_FRENCH = "French";
    private static final String L_MALAY = "Malay";
    private static final String L_TURKISH = "Turkish";
    private static final String L_ITALIAN = "Italian";
    private static final String L_ROMANIAN = "Romanian";
    private static final String L_VIETNAMESE = "Vietnamese";
    private static final String L_RUSSIAN = "Russian";
    //    private static final String L_CHINESE_CN = "Chinese-(Simplified)";
//    private static final String L_CHINESE_TW = "Chinese-(Traditional)";
    private static final String L_BENGALI = "Bengali";
    private static final String L_HINDI = "Hindi";
    private static final String L_JAPANESE = "Japanese";
    private static final String L_JAVANESE = "Javanese";
    private static final String L_KOREAN = "Korean";
    private static final String L_MARATHI = "Marathi";
    private static final String L_TAMIL = "Tamil";
    private static final String L_TELUGU = "Telugu";
    private static final String L_THAI = "Thai";

    private static final String LNG_AFRICAN = "af";
    private static final String LNG_ENGLISH = "en";
    private static final String LNG_SPANISH = "es";
    private static final String LNG_PORTUGUESE = "pt";
    private static final String LNG_INDONESIAN = "in";
    private static final String LNG_GERMAN = "de";
    private static final String LNG_FRENCH = "fr";
    private static final String LNG_MALAY = "ms";
    private static final String LNG_TURKISH = "tr";
    private static final String LNG_ITALIAN = "it";
    private static final String LNG_ROMANIAN = "ro";

    private static final String LNG_ARABIC = "ar";
    private static final String LNG_BENGALI = "bn";
    private static final String LNG_THAI = "th";
    private static final String LNG_HINDI = "hi";
    private static final String LNG_JAPANESE = "ja";
    private static final String LNG_JAVANESE = "jv";
    private static final String LNG_KOREAN = "ko";
    private static final String LNG_MARATHI = "mr";
    private static final String LNG_RUSSIAN = "ru";
    private static final String LNG_TAMIL = "ta";
    private static final String LNG_TELUGU = "te";
    private static final String LNG_URDU = "ur";
    private static final String LNG_VIETNAMESE = "vi";
    private static final String LNG_ZULU = "zu";
//    private static final String LNG_CHINESE_CN = "zh";
//    private static final String LNG_CHINESE_TW = "tw";

    public static boolean checkIfFontIsEnglish(Context context) {
        String languageCode = AppUtils.getDataFromPreferences(context, AppConstants.SELECTED_LANGUAGE);
        if (languageCode.isEmpty() ||
                languageCode.equals(LNG_ENGLISH) ||
                languageCode.equals(LNG_SPANISH) ||
                languageCode.equals(LNG_PORTUGUESE) ||
                languageCode.equals(LNG_INDONESIAN) ||
                languageCode.equals(LNG_GERMAN) ||
                languageCode.equals(LNG_FRENCH) ||
                languageCode.equals(LNG_MALAY) ||
                languageCode.equals(LNG_TURKISH) ||
                languageCode.equals(LNG_ITALIAN) ||
                languageCode.equals(LNG_ROMANIAN) ||
                languageCode.equals(LNG_JAVANESE) ||
                languageCode.equals(LNG_AFRICAN) ||
                languageCode.equals(LNG_ZULU) ||
                languageCode.equals(LNG_VIETNAMESE)
//                || languageCode.equals(LNG_RUSSIAN)
        ) return true;
        return false;
    }

    public static String getDefaultDeviceLanguageCode() {

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                return LocaleList.getDefault().get(0).getLanguage();
            } else {
                return Locale.getDefault().getLanguage();
            }


        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return LNG_ENGLISH;
    }

    List<String> getLanguageNames() {
        List<String> langList = new ArrayList<>();
        langList.add(L_ENGLISH);
        langList.add(L_BENGALI);
        langList.add(L_FRENCH);
        langList.add(L_GERMAN);
        langList.add(L_HINDI);
        langList.add(L_INDONESIAN);
        langList.add(L_ITALIAN);
        langList.add(L_JAPANESE);
        langList.add(L_JAVANESE);
        langList.add(L_KOREAN);
        langList.add(L_MALAY);
        langList.add(L_MARATHI);
        langList.add(L_PORTUGUESE);
        langList.add(L_ROMANIAN);
        langList.add(L_RUSSIAN);
        langList.add(L_SPANISH);
        langList.add(L_TAMIL);
        langList.add(L_TELUGU);
        langList.add(L_THAI);
        langList.add(L_TURKISH);
        langList.add(L_VIETNAMESE);
        langList.add(L_AFRICAN);
        langList.add(L_ZULU);
        langList.add(L_ARABIC);
        langList.add(L_URDU);
        return langList;

    }

    private static boolean isLanguageCodeAvailable(String langCode) {
        List<String> langList = new ArrayList<>();
        langList.add(LNG_ENGLISH);
        langList.add(LNG_SPANISH);
        langList.add(LNG_PORTUGUESE);
        langList.add(LNG_INDONESIAN);
        langList.add(LNG_GERMAN);
        langList.add(LNG_FRENCH);
        langList.add(LNG_MALAY);
        langList.add(LNG_TURKISH);
        langList.add(LNG_ITALIAN);
        langList.add(LNG_ROMANIAN);
        langList.add(LNG_BENGALI);
        langList.add(LNG_THAI);
        langList.add(LNG_HINDI);
        langList.add(LNG_JAPANESE);
        langList.add(LNG_JAVANESE);
        langList.add(LNG_KOREAN);
        langList.add(LNG_MARATHI);
        langList.add(LNG_RUSSIAN);
        langList.add(LNG_TAMIL);
        langList.add(LNG_TELUGU);
        langList.add(LNG_VIETNAMESE);
        langList.add(LNG_AFRICAN);
        langList.add(LNG_ZULU);
        langList.add(LNG_ARABIC);
        langList.add(LNG_URDU);
//        langList.add(LNG_CHINESE_CN);
//        langList.add(LNG_CHINESE_TW);
        if (langList.contains(langCode)) return true;
        return false;
    }

    private static String getLanguageNameViaLangCode(String languageCode) {
        switch (languageCode) {
            case LNG_SPANISH:
                return L_SPANISH;
            case LNG_PORTUGUESE:
                return L_PORTUGUESE;
            case LNG_INDONESIAN:
                return L_INDONESIAN;
            case LNG_GERMAN:
                return L_GERMAN;
            case LNG_FRENCH:
                return L_FRENCH;
            case LNG_MALAY:
                return L_MALAY;
            case LNG_TURKISH:
                return L_TURKISH;
            case LNG_ITALIAN:
                return L_ITALIAN;
            case LNG_ROMANIAN:
                return L_ROMANIAN;
            case LNG_BENGALI:
                return L_BENGALI;
            case LNG_THAI:
                return L_THAI;
            case LNG_HINDI:
                return L_HINDI;
            case LNG_JAPANESE:
                return L_JAPANESE;
            case LNG_JAVANESE:
                return L_JAVANESE;
            case LNG_KOREAN:
                return L_KOREAN;
            case LNG_MARATHI:
                return L_MARATHI;
            case LNG_RUSSIAN:
                return L_RUSSIAN;
            case LNG_TAMIL:
                return L_TAMIL;
            case LNG_TELUGU:
                return L_TELUGU;
            case LNG_VIETNAMESE:
                return L_VIETNAMESE;
            case LNG_AFRICAN:
                return L_AFRICAN;
            case LNG_ZULU:
                return L_ZULU;
            case LNG_ARABIC:
                return L_ARABIC;
            case LNG_URDU:
                return L_URDU;
//            case LNG_CHINESE_CN:
//                return L_CHINESE_CN;
//            case LNG_CHINESE_TW:
//                return L_CHINESE_TW;
            default:
                return L_ENGLISH;
        }
    }

    public static boolean isRightToLeft(Context context) {
        try {
            String languageCode = AppUtils.getDataFromPreferences(context, AppConstants.SELECTED_LANGUAGE);
            AppUtils.showLog("isRightToLeft ", languageCode + "");

            if(TextUtilsCompat.getLayoutDirectionFromLocale(Locale.getDefault()) == ViewCompat.LAYOUT_DIRECTION_RTL){
                return true;
            }

            if (languageCode.equalsIgnoreCase(LNG_ARABIC) ||
                    languageCode.equalsIgnoreCase(LNG_URDU)) {
                return true;
            }
        }catch (Exception ex){
            ex.printStackTrace();
        }
        return false;
    }

    public static void setLocaleLanguage(Context context) {

//        List<String> langList = new ArrayList<>();

        String selectedLangCode = LNG_ENGLISH;
        String languageCode = AppUtils.getDataFromPreferences(context, AppConstants.SELECTED_LANGUAGE);
        if (!languageCode.isEmpty() || languageCode.equalsIgnoreCase("-1")) {
            selectedLangCode = languageCode;
        } else {
            // @READ Handling the first time install case
            // TODO check if language is available and need to change the TTF too
            selectedLangCode = getDefaultDeviceLanguageCode();
            if (isLanguageCodeAvailable(selectedLangCode)) {
                String langName = getLanguageNameViaLangCode(selectedLangCode);
                saveFontAndStyleWithLanguageName(langName, context);
            } else {
                selectedLangCode = LNG_ENGLISH;
            }
        }

        Locale locale = new Locale(selectedLangCode);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.locale = locale;
        context.getResources().updateConfiguration(config, context.getResources().getDisplayMetrics());

    }


    public static void showInitialLanguageDialog(final AppCompatActivity context) {

        String languageCode = AppUtils.getDataFromPreferences(context, AppConstants.SELECTED_LANGUAGE);

        if (languageCode.isEmpty()) {

            showLanguageDialog(context);

        }


    }



    public static void showLanguageDialog(final AppCompatActivity context) {
//      @TODO @MUST_READ  NotoSans.ttf has been replaced by NotoSans.ttf in font folder

        AppUtils.showLog("","");
        new MaterialDialog.Builder(context)
                .title(R.string.selectLanguage)
                .items(R.array.languageItems)
                .titleColor(context.getResources().getColor(R.color.primary))
                .itemsCallbackSingleChoice(getSelectedIndex(context), new MaterialDialog.ListCallbackSingleChoice() {
                    @Override
                    public boolean onSelection(MaterialDialog dialog, View view, int which, CharSequence text) {

                        return onLanguageSelected(text, context);
                    }
                })
                .positiveText(context.getResources().getString(R.string.choose))
                .negativeText(context.getResources().getString(R.string.read) + "?").negativeColor(context.getResources().getColor(R.color.light_grey4))
                .onNegative(new MaterialDialog.SingleButtonCallback() {
                    @Override
                    public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
                        LanguageDialogFragment.newInstance().show(context.getSupportFragmentManager(), "");
                    }
                })
                .show();
    }

    public static boolean onLanguageSelected(CharSequence text, AppCompatActivity context) {
        final String savedLanguageCode = AppUtils.getDataFromPreferences(context, AppConstants.SELECTED_LANGUAGE);
        saveFontAndStyleWithLanguageName(text, context);

        String newLanguageCode = AppUtils.getDataFromPreferences(context, AppConstants.SELECTED_LANGUAGE);
        FirebaseUserAnalytics.logFirebaseEvent("LANGUAGE",newLanguageCode);
        AppSingleton.getInstance().getFirebaseAnalyticsInstance().setUserProperty("LANGUAGE_USED", newLanguageCode);
        AppSingleton.getInstance().getFirebaseAnalyticsInstance().setUserProperty("LANGUAGE_DISPLAY", Locale.getDefault().getDisplayLanguage());

        /**
         *  If savedLanguageCode is empty and selectedLanguage is english no need to restart
         **/
        if (savedLanguageCode.isEmpty() && newLanguageCode.equalsIgnoreCase(LNG_ENGLISH)) {
            return true;
        }

        /**
         * If selected language is same as previously selected language
         * */
        if (!savedLanguageCode.equalsIgnoreCase(newLanguageCode)) {
            restartApp(context);
        }

        return true;
    }

    private static void saveFontAndStyleWithLanguageName(CharSequence langChar, Context context) {
        String dirFont = "fonts/";
        String dirLang = "fonts/lang/";

        if (langChar.toString().equalsIgnoreCase(L_ENGLISH)) {

            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_ENGLISH);
            saveSelectedFontTTF(context, dirFont + "NotoSans.ttf"); //

        } else if (langChar.toString().equalsIgnoreCase(L_SPANISH)) {

            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_SPANISH);
            saveSelectedFontTTF(context, dirFont + "NotoSans.ttf"); //

        } else if (langChar.toString().equalsIgnoreCase(L_PORTUGUESE)) {

            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_PORTUGUESE);
            saveSelectedFontTTF(context, dirFont + "NotoSans.ttf"); //

        } else if (langChar.toString().equalsIgnoreCase(L_INDONESIAN)) {

            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_INDONESIAN);
            saveSelectedFontTTF(context, dirFont + "NotoSans.ttf"); //

        } else if (langChar.toString().equalsIgnoreCase(L_GERMAN)) {

            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_GERMAN);
            saveSelectedFontTTF(context, dirFont + "NotoSans.ttf"); //

        } else if (langChar.toString().equalsIgnoreCase(L_FRENCH)) {


            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_FRENCH);
            saveSelectedFontTTF(context, dirFont + "NotoSans.ttf"); //

        } else if (langChar.toString().equalsIgnoreCase(L_MALAY)) {

            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_MALAY);
            saveSelectedFontTTF(context, dirFont + "NotoSans.ttf"); //

        } else if (langChar.toString().equalsIgnoreCase(L_TURKISH)) {


            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_TURKISH);
            saveSelectedFontTTF(context, dirFont + "NotoSans.ttf"); //

        } else if (langChar.toString().equalsIgnoreCase(L_ITALIAN)) {

            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_ITALIAN);
            saveSelectedFontTTF(context, dirFont + "NotoSans.ttf"); //

        } else if (langChar.toString().equalsIgnoreCase(L_ROMANIAN)) {

            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_ROMANIAN);
            saveSelectedFontTTF(context, dirFont + "NotoSans.ttf"); //

        } else if (langChar.toString().equalsIgnoreCase(L_JAVANESE)) {

            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_JAVANESE);
            saveSelectedFontTTF(context, dirFont + "NotoSans.ttf");

        } else if (langChar.toString().equalsIgnoreCase(L_VIETNAMESE)) {

            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_VIETNAMESE);
            saveSelectedFontTTF(context, dirFont + "NotoSans.ttf");

        } else if (langChar.toString().equalsIgnoreCase(L_RUSSIAN)) {

            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_RUSSIAN);
            saveSelectedFontTTF(context, dirFont + "NotoSans.ttf");

        } else if (langChar.toString().equalsIgnoreCase(L_AFRICAN)) {

            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_AFRICAN);
            saveSelectedFontTTF(context, dirFont + "NotoSans.ttf");

        } else if (langChar.toString().equalsIgnoreCase(L_ZULU)) {

            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_ZULU);
            saveSelectedFontTTF(context, dirFont + "NotoSans.ttf");

//        } else if (langChar.toString().equalsIgnoreCase(L_CHINESE_CN)) {
//
//            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_CHINESE_CN);
//            saveSelectedFontTTF(context, dirLang + "chinese_cn.ttf");
//
//        } else if (langChar.toString().equalsIgnoreCase(L_CHINESE_TW)) {
//
//            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_CHINESE_TW);
//            saveSelectedFontTTF(context, dirLang + "chinese_tw.ttf");

        } else if (langChar.toString().equalsIgnoreCase(L_ARABIC)) {

            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_ARABIC);
            saveSelectedFontTTF(context, dirLang + "arabic.ttf");
            AppUtils.showLog("isRightToLeft",dirLang + "arabic.ttf" );

        } else if (langChar.toString().equalsIgnoreCase(L_BENGALI)) {

            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_BENGALI);
            saveSelectedFontTTF(context, dirLang + "bengali.ttf");

        } else if (langChar.toString().equalsIgnoreCase(L_HINDI)) {

            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_HINDI);
            saveSelectedFontTTF(context, dirLang + "hindi.ttf");

        } else if (langChar.toString().equalsIgnoreCase(L_JAPANESE)) {

            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_JAPANESE);
            saveSelectedFontTTF(context, dirLang + "japanese.ttf");

        } else if (langChar.toString().equalsIgnoreCase(L_KOREAN)) {

            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_KOREAN);
            saveSelectedFontTTF(context, dirLang + "korean.ttf");

        } else if (langChar.toString().equalsIgnoreCase(L_MARATHI)) {

            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_MARATHI);
            saveSelectedFontTTF(context, dirLang + "marathi.ttf");

        } else if (langChar.toString().equalsIgnoreCase(L_TAMIL)) {

            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_TAMIL);
            saveSelectedFontTTF(context, dirLang + "tamil.ttf");

        } else if (langChar.toString().equalsIgnoreCase(L_TELUGU)) {

            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_TELUGU);
            saveSelectedFontTTF(context, dirLang + "telugu.ttf");

        } else if (langChar.toString().equalsIgnoreCase(L_THAI)) {

            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_THAI);
            saveSelectedFontTTF(context, dirLang + "thai.ttf");

        } else if (langChar.toString().equalsIgnoreCase(L_URDU)) {

            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_URDU);
            saveSelectedFontTTF(context, dirLang + "arabic.ttf");
            // todo urdu font not working as expected. So replace by arabic for now!!
//            saveSelectedFontTTF(context, dirLang + "urdu.ttf");

        } else {

            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_LANGUAGE, LNG_ENGLISH);
            saveSelectedFontTTF(context, dirFont + "NotoSans.ttf");

        }
    }


    private static int getSelectedIndex(Context context) {

        // todo please be careful on this index cause this indexing is based on strings and index no
        String languageCode = AppUtils.getDataFromPreferences(context, AppConstants.SELECTED_LANGUAGE);

        if (languageCode.equalsIgnoreCase(LNG_ENGLISH)) {

            return 0;

        } else if (languageCode.equalsIgnoreCase(LNG_AFRICAN)) {

            return 1;

        } else if (languageCode.equalsIgnoreCase(LNG_ARABIC)) {

            return 2;

        } else if (languageCode.equalsIgnoreCase(LNG_BENGALI)) {

            return 3;

//        } else if (languageCode.equalsIgnoreCase(LNG_CHINESE_CN)) {
//
//            return 2;
//
//        } else if (languageCode.equalsIgnoreCase(LNG_CHINESE_TW)) {
//
//            return 3;

        } else if (languageCode.equalsIgnoreCase(LNG_FRENCH)) {

            return 4;

        } else if (languageCode.equalsIgnoreCase(LNG_GERMAN)) {

            return 5;

        } else if (languageCode.equalsIgnoreCase(LNG_HINDI)) {

            return 6;

        } else if (languageCode.equalsIgnoreCase(LNG_INDONESIAN)) {

            return 7;

        } else if (languageCode.equalsIgnoreCase(LNG_ITALIAN)) {

            return 8;

        } else if (languageCode.equalsIgnoreCase(LNG_JAPANESE)) {

            return 9;

        } else if (languageCode.equalsIgnoreCase(LNG_JAVANESE)) {

            return 10;

        }  else if (languageCode.equalsIgnoreCase(LNG_KOREAN)) {

            return 11;

        } else if (languageCode.equalsIgnoreCase(LNG_MALAY)) {

            return 12;

        }   else if (languageCode.equalsIgnoreCase(LNG_MARATHI)) {

            return 13;

        }  else if (languageCode.equalsIgnoreCase(LNG_PORTUGUESE)) {

            return 14;

        } else if (languageCode.equalsIgnoreCase(LNG_ROMANIAN)) {

            return 15;

        }  else if (languageCode.equalsIgnoreCase(LNG_RUSSIAN)) {

            return 16;

        }  else if (languageCode.equalsIgnoreCase(LNG_SPANISH)) {

            return 17;

        }  else if (languageCode.equalsIgnoreCase(LNG_TAMIL)) {

            return 18;

        }  else if (languageCode.equalsIgnoreCase(LNG_TELUGU)) {

            return 19;

        }  else if (languageCode.equalsIgnoreCase(LNG_THAI)) {

            return 20;

        }  else if (languageCode.equalsIgnoreCase(LNG_TURKISH)) {

            return 21;

        }   else if (languageCode.equalsIgnoreCase(LNG_URDU)) {

            return 22;

        }   else if (languageCode.equalsIgnoreCase(LNG_VIETNAMESE)) {

            return 23;

        } else if (languageCode.equalsIgnoreCase(LNG_ZULU)) {

            return 24;

        } else {

            return 0;

        }

    }


    private static void restartApp(Activity context) {

        clearDefaultTitleEditTextWhenLanguageChanged(context);
        Intent i = context.getPackageManager()
                .getLaunchIntentForPackage(context.getPackageName());
        if (i != null) {
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        }
        context.finish();
        context.startActivity(i);
    }

    private static void clearDefaultTitleEditTextWhenLanguageChanged(Context context) {
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_ABOUT_ME);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_CONTACT_ME);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_EDUCATION);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_EXPERIENCE);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_PROJECTS);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_SKILLS);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_INTEREST);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_LANGUAGES);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_AWARDS);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_REFERENCES);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_SOCIAL_PROFILE);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_ADDRESS);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_DETAIL_INFO);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_BIRTH_DATE);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_SUMMARY);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_OTHERS);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_OTHER_INFO);

    }

    public static void saveSelectedFontTTF(Context context, String fontName) {
        // fontName will be like fonts/Poppins.ttf
        AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_FONT_STYLE, "/assets/" + fontName);
    }

}
