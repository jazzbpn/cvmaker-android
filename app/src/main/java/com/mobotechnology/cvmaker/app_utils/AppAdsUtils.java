package com.mobotechnology.cvmaker.app_utils;

import android.app.Activity;

import com.mobotechnology.cvmaker.singleton.AppSingleton;

public class AppAdsUtils {

    private void showInterestitialAds(Activity context) {

        Boolean isAppUsedOnce = AppUtils.isAppAlreadyUsedOnce(context);
        Boolean isAppRatedOnce = AppUtils.isAppRatedOnce(context);
        Boolean isPoorCountry = AppUtils.isCountryPoor(context);

        if (AppUtils.getRandomValueWithBound(2) == 1) {

            AppSingleton.getInstance().showInterstitialAds(context);

        }

    }

}
