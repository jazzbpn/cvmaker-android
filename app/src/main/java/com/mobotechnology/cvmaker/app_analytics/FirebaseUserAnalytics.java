package com.mobotechnology.cvmaker.app_analytics;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.mobotechnology.cvmaker.BuildConfig;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.singleton.AppSingleton;

import java.util.Locale;

/**
 * Created by bpn on 1/21/18.
 */

public class FirebaseUserAnalytics {

    public static final String APP_OPENED = "app_opened";
    public static final String COVER_LETTER = "cover_letter";
    public static final String USER_SIGNATURE = "user_sign";
    public static String TUTORIAL_START = "tour_start";
    public static String TUTORIAL_END = "tour_end";

    public static final String CLICK_PURCHASE = "purchase_click";
    public static final String CANCLE_PURCHASE = "purchase_cancel";
    public static final String PURCHASED_TEMPLATE = "purchased_success";

    public static final String CLICK_SUBSCRIBE = "purchase_subs_click";
    public static final String CANCLE_SUBSCRIPTION = "purchase_subs_cancel";
    public static final String PURCHASED_SUBSCRIPTION = "purchased_subs_success";

    public static void setUserPropertiesToFirebaseAnalytics(Context context) {

        try {
            /** User and device info */
            // TODO user_gender and user_age
            String deviceModel = android.os.Build.MODEL;
            String deviceBrand = Build.BRAND;
            String androidVersion = Build.VERSION.RELEASE;
            String appVersion = BuildConfig.VERSION_NAME;
            String language = Locale.getDefault().getDisplayLanguage();
            String country = AppUtils.getLocale(context).getDisplayCountry();

            AppSingleton.getInstance().getFirebaseAnalyticsInstance().setUserProperty("Device_Brand", deviceBrand);
            AppSingleton.getInstance().getFirebaseAnalyticsInstance().setUserProperty("Device_Model", deviceModel);
            AppSingleton.getInstance().getFirebaseAnalyticsInstance().setUserProperty("OS_Version", androidVersion);
            AppSingleton.getInstance().getFirebaseAnalyticsInstance().setUserProperty("App_Version", appVersion);
            AppSingleton.getInstance().getFirebaseAnalyticsInstance().setUserProperty("Language", language);
            AppSingleton.getInstance().getFirebaseAnalyticsInstance().setUserProperty("Country", country);
            String templateUsed = AppUtils.getDataFromPreferences(context, AppConstants.SELECTED_SKU_NAME);
            AppSingleton.getInstance().getFirebaseAnalyticsInstance().setUserProperty("TemplateUsed", templateUsed);

        } catch (Exception ex) {
            AppUtils.logFirebaseNoFatalException(ex);
            ex.printStackTrace();
        }

    }

    /**
     * Use Firebase Events if event type match else use your custom event one
     */
    public static void logFirebaseEvent(String eventName, String paramValue) {

        try {
            Bundle bundle = new Bundle();
            bundle.putString(FirebaseAnalytics.Param.VALUE, paramValue);
            AppSingleton.getInstance().getFirebaseAnalyticsInstance().logEvent(eventName, bundle);
        } catch (Exception ex) {
            ex.printStackTrace();
            AppUtils.logFirebaseNoFatalException(ex);
        }

    }

}
