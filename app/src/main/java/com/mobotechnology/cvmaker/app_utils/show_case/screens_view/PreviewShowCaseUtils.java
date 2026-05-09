package com.mobotechnology.cvmaker.app_utils.show_case.screens_view;

import android.view.Gravity;
import android.view.View;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.module.resume_home.resume_preview.PDFPreviewActivity;
import com.mobotechnology.cvmaker.app_utils.show_case.ShowcaseSingleton;
import com.mobotechnology.cvmaker.app_utils.show_case.constants.ShowCaseConstants;
import com.mobotechnology.cvmaker.app_utils.show_case.utils.ShowCaseUtils;

import outlander.showcaseview.ShowcaseViewBuilder;

public class PreviewShowCaseUtils {

    public static void showResumeSettingsShowcaseView(final PDFPreviewActivity activity, View targetView) {

        if (!ShowCaseUtils.isShowCaseAlreadyShown(activity, ShowCaseConstants.PREVIEW_SHOWCASE_DONE)) {

            final ShowcaseViewBuilder showcaseViewBuilder;
//            showcaseViewBuilder = ShowcaseViewBuilder.init(activity)
//                    .setTargetView(targetView)
//                    .setBackgroundOverlayColor(activity.getResources().getColor(R.color.primary_dark_transparent))
//                    .setRingColor(activity.getResources().getColor(R.color.primary_transparent))
//                    .setRingWidth((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20,
//                            activity.getResources().getDisplayMetrics()))
//                    .addCustomView(R.layout.show_case_preview_settings, Gravity.BOTTOM)
//                    .setCustomViewMargin((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 40,
//                            activity.getResources().getDisplayMetrics()));
//            showcaseViewBuilder.show();

            showcaseViewBuilder = ShowcaseSingleton.getInstance(activity)
                    .setTargetView(targetView)
                    .addCustomView(R.layout.show_case_preview_settings, Gravity.BOTTOM);
            showcaseViewBuilder.show();

            showcaseViewBuilder.setClickListenerOnView(R.id.next, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showcaseViewBuilder.hide();
                    activity.showTemplateChooserShowcaseView();
                }
            });
            showcaseViewBuilder.setClickListenerOnView(R.id.skip, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ShowCaseUtils.saveDoneShowCaseFlags(activity, ShowCaseConstants.PREVIEW_SHOWCASE_DONE);
                    showcaseViewBuilder.hide();
                }
            });

        }

    }

    public static void showTemplateChooserShowcaseView(final PDFPreviewActivity activity, View targetView) {

        final ShowcaseViewBuilder showcaseViewBuilder;
//        showcaseViewBuilder = ShowcaseViewBuilder.init(activity)
//                .setTargetView(targetView)
//                .setBackgroundOverlayColor(activity.getResources().getColor(R.color.primary_dark_transparent))
//                .setRingColor(activity.getResources().getColor(R.color.primary_transparent))
//                .setRingWidth((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20,
//                        activity.getResources().getDisplayMetrics()))
//                .addCustomView(R.layout.show_case_preview_choose_template, Gravity.CENTER)
//                .setCustomViewMargin((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 40,
//                        activity.getResources().getDisplayMetrics()));
//        showcaseViewBuilder.show();

        showcaseViewBuilder = ShowcaseSingleton.getInstance(activity)
                .setTargetView(targetView)
                .addCustomView(R.layout.show_case_preview_choose_template, Gravity.CENTER);
        showcaseViewBuilder.show();


        showcaseViewBuilder.setClickListenerOnView(R.id.next, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showcaseViewBuilder.hide();
                activity.showThemeColorSelectorShowcaseView();
            }
        });
        showcaseViewBuilder.setClickListenerOnView(R.id.previous, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showcaseViewBuilder.hide();
                activity.showResumeSettingsShowcaseView();
            }
        });
        showcaseViewBuilder.setClickListenerOnView(R.id.skip, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showcaseViewBuilder.hide();
            }
        });
    }

    public static void showTemplateChooserShowcaseView2(final PDFPreviewActivity activity, View targetView) {

        final ShowcaseViewBuilder showcaseViewBuilder;
//        showcaseViewBuilder = ShowcaseViewBuilder.init(activity)
//                .setTargetView(targetView)
//                .setBackgroundOverlayColor(activity.getResources().getColor(R.color.primary_dark_transparent))
//                .setRingColor(activity.getResources().getColor(R.color.primary_transparent))
//                .setRingWidth((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20,
//                        activity.getResources().getDisplayMetrics()))
//                .addCustomView(R.layout.show_case_preview_choose_template, Gravity.CENTER)
//                .setCustomViewMargin((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 40,
//                        activity.getResources().getDisplayMetrics()));
//        showcaseViewBuilder.show();

        showcaseViewBuilder = ShowcaseSingleton.getInstance(activity)
                .setTargetView(targetView)
                .addCustomView(R.layout.show_case_preview_choose_template2, Gravity.AXIS_Y_SHIFT);
        showcaseViewBuilder.show();


        showcaseViewBuilder.setClickListenerOnView(R.id.next, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showcaseViewBuilder.hide();
            }
        });

    }

    public static void showThemeColorSelectorShowcaseView(final PDFPreviewActivity activity, View targetView) {

        final ShowcaseViewBuilder showcaseViewBuilder;
//        showcaseViewBuilder = ShowcaseViewBuilder.init(activity)
//                .setTargetView(targetView)
//                .setBackgroundOverlayColor(activity.getResources().getColor(R.color.primary_dark_transparent))
//                .setRingColor(activity.getResources().getColor(R.color.primary_transparent))
//                .setRingWidth((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20,
//                        activity.getResources().getDisplayMetrics()))
//                .addCustomView(R.layout.show_case_preview_theme_color, Gravity.TOP)
//                .setCustomViewMargin((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 40,
//                        activity.getResources().getDisplayMetrics()));
//        showcaseViewBuilder.show();

        showcaseViewBuilder = ShowcaseSingleton.getInstance(activity)
                .setTargetView(targetView)
                .addCustomView(R.layout.show_case_preview_theme_color, Gravity.TOP);
        showcaseViewBuilder.show();

        showcaseViewBuilder.setClickListenerOnView(R.id.next, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showcaseViewBuilder.hide();
                activity.showSendShowcaseView();
            }
        });
        showcaseViewBuilder.setClickListenerOnView(R.id.previous, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showcaseViewBuilder.hide();
                activity.showTemplateChooserShowcaseView();
            }
        });
        showcaseViewBuilder.setClickListenerOnView(R.id.skip, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showcaseViewBuilder.hide();
            }
        });
    }

    public static void showSendShowcaseView(final PDFPreviewActivity activity, View targetView) {

        final ShowcaseViewBuilder showcaseViewBuilder;
//        showcaseViewBuilder = ShowcaseViewBuilder.init(activity)
//                .setTargetView(targetView)
//                .setBackgroundOverlayColor(activity.getResources().getColor(R.color.primary_dark_transparent))
//                .setRingColor(activity.getResources().getColor(R.color.primary_transparent))
//                .setRingWidth((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20,
//                        activity.getResources().getDisplayMetrics()))
//                .addCustomView(R.layout.show_case_preview_send, Gravity.TOP)
//                .setCustomViewMargin((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 40,
//                        activity.getResources().getDisplayMetrics()));
//        showcaseViewBuilder.show();
        showcaseViewBuilder = ShowcaseSingleton.getInstance(activity)
                .setTargetView(targetView)
                .addCustomView(R.layout.show_case_preview_send, Gravity.TOP);
        showcaseViewBuilder.show();

        showcaseViewBuilder.setClickListenerOnView(R.id.next, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ShowCaseUtils.saveDoneShowCaseFlags(activity, ShowCaseConstants.PREVIEW_SHOWCASE_DONE);
                showcaseViewBuilder.hide();
            }
        });
        showcaseViewBuilder.setClickListenerOnView(R.id.previous, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showcaseViewBuilder.hide();
                activity.showThemeColorSelectorShowcaseView();
            }
        });
        showcaseViewBuilder.setClickListenerOnView(R.id.skip, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showcaseViewBuilder.hide();
            }
        });
    }

}
