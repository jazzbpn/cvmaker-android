package com.mobotechnology.cvmaker.app_utils.view_utils;

import android.app.Activity;
import android.content.Context;
import android.view.View;

import androidx.coordinatorlayout.widget.CoordinatorLayout;

import com.mobotechnology.cvmaker.app_utils.SkuUtils;
import com.mobotechnology.cvmaker.singleton.AppSingleton;

//import androidx.coordinatorlayout.widget.CoordinatorLayout;

public class AdsUtils {

    public static int FRAME_LAYOUT_ADVIEW_ID = 2345241;

    /**
     * Google-Ads might block the ads-usage cause the ads is hide by another view
     */
    public static void removeBannerAds(Context context, CoordinatorLayout coordinatorLayout) {

        try {
            if (SkuUtils.checkIfAlreadySubscribed(context)) {
                if (coordinatorLayout.getPaddingBottom() > 0) {

                    View rootView = ((Activity) context).getWindow().getDecorView().findViewById(android.R.id.content);
                    rootView.findViewById(AdsUtils.FRAME_LAYOUT_ADVIEW_ID).setVisibility(View.GONE);

                    AppSingleton.getInstance().getBannerAdsReference().setVisibility(View.GONE);
                    coordinatorLayout.setPadding(0, 0, 0, 0);

                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }

}
