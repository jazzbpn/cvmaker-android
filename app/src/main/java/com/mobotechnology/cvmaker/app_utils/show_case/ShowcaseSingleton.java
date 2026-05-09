package com.mobotechnology.cvmaker.app_utils.show_case;

import android.app.Activity;
import android.util.TypedValue;

import com.mobotechnology.cvmaker.R;

import outlander.showcaseview.ShowcaseViewBuilder;

public class ShowcaseSingleton {

    public static ShowcaseViewBuilder getInstance(final Activity activity){

        final ShowcaseViewBuilder showcaseViewBuilder;
        showcaseViewBuilder = ShowcaseViewBuilder.init(activity)
                .setBackgroundOverlayColor(activity.getResources().getColor(R.color.primary_dark_transparent))
                .setRingColor(activity.getResources().getColor(R.color.transparent_accent))
                .setRingWidth((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20,
                        activity.getResources().getDisplayMetrics()))
                .setCustomViewMargin((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 40,
                        activity.getResources().getDisplayMetrics()));
        return showcaseViewBuilder;

    }

}
