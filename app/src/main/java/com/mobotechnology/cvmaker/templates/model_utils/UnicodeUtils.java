package com.mobotechnology.cvmaker.templates.model_utils;

import android.content.Context;

import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;

public class UnicodeUtils {

    public static final String ENGLISH = "lng-en";
    public static final String INDONESIAN = "lng-id";
    public static final String SPANISH = "lng-es";
    public static final String GERMAN = "lng-de";
    public static final String PROTUGUESE = "lng-pt";
    public static final String FRENCH = "lng-fr";
    public static final String DUTCH = "lng-da";
    public static final String ITALIAN = "lng-it";
    public static final String NORWEGIAN = "lng-no";
    public static final String SWEDISH = "lng-sw";
    public static final String TURKISH = "lng-tr";
    public static final String MALAYSIA = "lng-ml";
    public static final String Philippines = "lng-fil";

    // todo we can change the font style using this same way --> Font Style
    public static String getFontName(Context context) {

//        String assetFileLocation = "/assets/A-DEFAULT-Roboto-Regular.ttf"; /** @see this is default value */
//        String assetFileLocation = null;
        String assetFileLocation = "assets/fonts/NotoSans.ttf";
//        String assetFileLocation = "/assets/Sary-Soft-Light.otf";
//        String assetFileLocation = "/assets/no_name_Regular.otf";
//        String assetFileLocation = "/assets/Subjectivity-Medium.otf";
//        String assetFileLocation = "/assets/Arial-Regular.ttf";
//        String assetFileLocation = "/assets/calibri.ttf";
//        String assetFileLocation = "/assets/cambria.ttf";
//        String assetFileLocation = "/assets/Didot.ttf";
//        String assetFileLocation = "/assets/Georgia-Regular-font.ttf";
//        String assetFileLocation = "/assets/Times-New-Roman.ttf";
//        String assetFileLocation = "/assets/Trebuchet-MS-Regular.ttf";
//        String assetFileLocation = "/assets/Verdana-Regular.ttf";


        String lang = AppUtils.getDataFromPreferences(context, AppConstants.SELECTED_FONT_STYLE);
        if (lang != null) {
            if (lang.isEmpty() || lang.equalsIgnoreCase("-1")) {
                return assetFileLocation;
            } else {
                return lang;
            }
        } else {
            return assetFileLocation;
        }
    }
}
