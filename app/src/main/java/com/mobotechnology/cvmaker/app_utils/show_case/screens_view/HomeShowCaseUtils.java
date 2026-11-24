package com.mobotechnology.cvmaker.app_utils.show_case.screens_view;

import android.view.Gravity;
import android.view.View;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.module.resume_home.section.SectionActivity;
import com.mobotechnology.cvmaker.app_utils.show_case.ShowcaseSingleton;
import com.mobotechnology.cvmaker.app_utils.show_case.constants.ShowCaseConstants;
import com.mobotechnology.cvmaker.app_utils.show_case.utils.ShowCaseUtils;

import outlander.showcaseview.ShowcaseViewBuilder;

public class HomeShowCaseUtils {


    public static void showProfileShowcaseView(final SectionActivity activity, View targetView) {
        if (targetView == null || activity.isFinishing() || activity.isDestroyed()) return;


        if (!ShowCaseUtils.isShowCaseAlreadyShown(activity, ShowCaseConstants.HOME_SHOWCASE_DONE)) {

            final ShowcaseViewBuilder showcaseViewBuilder;
//            showcaseViewBuilder = ShowcaseViewBuilder.init(activity)
//                    .setTargetView(targetView)
//                    .setBackgroundOverlayColor(activity.getResources().getColor(R.color.primary_dark_transparent))
//                    .setRingColor(activity.getResources().getColor(R.color.primary_transparent))
//                    .setRingWidth((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20,
//                            activity.getResources().getDisplayMetrics()))
//                    .setCustomViewMargin((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 40,
//                            activity.getResources().getDisplayMetrics()));
//            showcaseViewBuilder.show();

            showcaseViewBuilder = ShowcaseSingleton.getInstance(activity)
                    .setTargetView(targetView)
                    .addCustomView(R.layout.show_case_home_profile, Gravity.BOTTOM);
            showcaseViewBuilder.show();

            showcaseViewBuilder.setClickListenerOnView(R.id.next, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showcaseViewBuilder.hide();
                    activity.showTemplateShowcaseView();
                }
            });
            showcaseViewBuilder.setClickListenerOnView(R.id.skip, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ShowCaseUtils.saveDoneShowCaseFlags(activity, ShowCaseConstants.HOME_SHOWCASE_DONE);
                    showcaseViewBuilder.hide();
                }
            });

        }

    }


    public static void showTemplatesShowcaseView(final SectionActivity activity, View targetView) {
        if (targetView == null || activity.isFinishing() || activity.isDestroyed()) return;


        final ShowcaseViewBuilder showcaseViewBuilder;
//        showcaseViewBuilder = ShowcaseViewBuilder.init(activity)
//                .setTargetView(targetView)
//                .setBackgroundOverlayColor(activity.getResources().getColor(R.color.primary_dark_transparent))
//                .setRingColor(activity.getResources().getColor(R.color.primary_transparent))
//                .setRingWidth((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20,
//                        activity.getResources().getDisplayMetrics()))
//                .addCustomView(R.layout.show_case_home_templates, Gravity.BOTTOM)
//                .setCustomViewMargin((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 40,
//                        activity.getResources().getDisplayMetrics()));
//        showcaseViewBuilder.show();

        showcaseViewBuilder = ShowcaseSingleton.getInstance(activity)
                .setTargetView(targetView)
                .addCustomView(R.layout.show_case_home_templates, Gravity.BOTTOM);
        showcaseViewBuilder.show();

        showcaseViewBuilder.setClickListenerOnView(R.id.next, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showcaseViewBuilder.hide();
                activity.showPersonalInfoShowcaseView();
            }
        });
        showcaseViewBuilder.setClickListenerOnView(R.id.previous, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showcaseViewBuilder.hide();
                activity.showProfileShowcaseView();
            }
        });
        showcaseViewBuilder.setClickListenerOnView(R.id.skip, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showcaseViewBuilder.hide();
            }
        });
    }

    public static void showCoverLetterShowcaseView(final SectionActivity activity, View targetView) {
        if (targetView == null || activity.isFinishing() || activity.isDestroyed()) return;


        final ShowcaseViewBuilder showcaseViewBuilder;
//        showcaseViewBuilder = ShowcaseViewBuilder.init(activity)
//                .setTargetView(targetView)
//                .setBackgroundOverlayColor(activity.getResources().getColor(R.color.primary_dark_transparent))
//                .setRingColor(activity.getResources().getColor(R.color.primary_transparent))
//                .setRingWidth((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20,
//                        activity.getResources().getDisplayMetrics()))
//                .addCustomView(R.layout.show_case_home_cover_letter, Gravity.BOTTOM)
//                .setCustomViewMargin((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 40,
//                        activity.getResources().getDisplayMetrics()));
//        showcaseViewBuilder.show();

        showcaseViewBuilder = ShowcaseSingleton.getInstance(activity)
                .setTargetView(targetView)
                .addCustomView(R.layout.show_case_home_cover_letter, Gravity.TOP);
        showcaseViewBuilder.show();

        showcaseViewBuilder.setClickListenerOnView(R.id.next, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showcaseViewBuilder.hide();
                activity.showSignatureShowcaseView();
            }
        });
        showcaseViewBuilder.setClickListenerOnView(R.id.previous, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showcaseViewBuilder.hide();
                activity.showPersonalInfoShowcaseView();
            }
        });
        showcaseViewBuilder.setClickListenerOnView(R.id.skip, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showcaseViewBuilder.hide();
            }
        });
    }

    public static void showPersonalInfoShowcaseView(final SectionActivity activity, View targetView) {
        if (targetView == null || activity.isFinishing() || activity.isDestroyed()) return;


        final ShowcaseViewBuilder showcaseViewBuilder;
//        showcaseViewBuilder = ShowcaseViewBuilder.init(activity)
//                .setTargetView(targetView)
//                .setBackgroundOverlayColor(activity.getResources().getColor(R.color.primary_dark_transparent))
//                .setRingColor(activity.getResources().getColor(R.color.primary_transparent))
//                .setRingWidth((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20,
//                        activity.getResources().getDisplayMetrics()))
//                .addCustomView(R.layout.show_case_home_personal_info, Gravity.BOTTOM)
//                .setCustomViewMargin((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 40,
//                        activity.getResources().getDisplayMetrics()));
//        showcaseViewBuilder.show();

        showcaseViewBuilder = ShowcaseSingleton.getInstance(activity)
                .setTargetView(targetView)
                .addCustomView(R.layout.show_case_home_personal_info, Gravity.BOTTOM);
        showcaseViewBuilder.show();

        showcaseViewBuilder.setClickListenerOnView(R.id.next, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showcaseViewBuilder.hide();
                activity.showCoverLetterShowcaseView();
            }
        });
        showcaseViewBuilder.setClickListenerOnView(R.id.previous, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showcaseViewBuilder.hide();
                activity.showTemplateShowcaseView();
            }
        });
        showcaseViewBuilder.setClickListenerOnView(R.id.skip, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showcaseViewBuilder.hide();
            }
        });
    }

    public static void showSignatureShowcaseView(final SectionActivity activity, View targetView) {
        if (targetView == null || activity.isFinishing() || activity.isDestroyed()) return;


        final ShowcaseViewBuilder showcaseViewBuilder;
//        showcaseViewBuilder = ShowcaseViewBuilder.init(activity)
//                .setTargetView(targetView)
//                .setHideOnTouchOutside(true)
//                .setBackgroundOverlayColor(activity.getResources().getColor(R.color.primary_dark_transparent))
//                .setRingColor(activity.getResources().getColor(R.color.primary_transparent))
//                .setRingWidth((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20,
//                        activity.getResources().getDisplayMetrics()))
//                .addCustomView(R.layout.show_case_home_signature, Gravity.TOP)
//                .setCustomViewMargin((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 40,
//                        activity.getResources().getDisplayMetrics()));
//        showcaseViewBuilder.show();

        showcaseViewBuilder = ShowcaseSingleton.getInstance(activity)
                .setTargetView(targetView)
                .addCustomView(R.layout.show_case_home_signature, Gravity.TOP);
        showcaseViewBuilder.show();

        showcaseViewBuilder.setClickListenerOnView(R.id.next, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showcaseViewBuilder.hide();
//                activity.showStylesMarginShowcaseView();
                activity.showFabShowcaseView();
            }
        });
        showcaseViewBuilder.setClickListenerOnView(R.id.previous, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showcaseViewBuilder.hide();
                activity.showCoverLetterShowcaseView();
            }
        });
        showcaseViewBuilder.setClickListenerOnView(R.id.skip, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showcaseViewBuilder.hide();
            }
        });
    }


    // TODO show showing this showcase for now
    public static void showStylesAndMarginShowcaseView(final SectionActivity activity, View targetView) {
        if (targetView == null || activity.isFinishing() || activity.isDestroyed()) return;


        final ShowcaseViewBuilder showcaseViewBuilder;
//        showcaseViewBuilder = ShowcaseViewBuilder.init(activity)
//                .setTargetView(targetView)
//                .setHideOnTouchOutside(true)
//                .setBackgroundOverlayColor(activity.getResources().getColor(R.color.primary_dark_transparent))
//                .setRingColor(activity.getResources().getColor(R.color.primary_transparent))
//                .setRingWidth((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20,
//                        activity.getResources().getDisplayMetrics()))
//                .addCustomView(R.layout.show_case_home_styles_margin, Gravity.TOP)
//                .setCustomViewMargin((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 40,
//                        activity.getResources().getDisplayMetrics()));
//        showcaseViewBuilder.show();

        showcaseViewBuilder = ShowcaseSingleton.getInstance(activity)
                .setTargetView(targetView)
                .addCustomView(R.layout.show_case_home_styles_margin, Gravity.TOP);
        showcaseViewBuilder.show();

        showcaseViewBuilder.setClickListenerOnView(R.id.next, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showcaseViewBuilder.hide();
                activity.showFabShowcaseView();
            }
        });
        showcaseViewBuilder.setClickListenerOnView(R.id.previous, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showcaseViewBuilder.hide();
                activity.showSignatureShowcaseView();
            }
        });
        showcaseViewBuilder.setClickListenerOnView(R.id.skip, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showcaseViewBuilder.hide();
            }
        });
    }


    public static void showFabShowcaseView(final SectionActivity activity, View targetView) {
        if (targetView == null || activity.isFinishing() || activity.isDestroyed()) return;


        final ShowcaseViewBuilder showcaseViewBuilder;
//        showcaseViewBuilder = ShowcaseViewBuilder.init(activity)
//                .setTargetView(targetView)
//                .setBackgroundOverlayColor(activity.getResources().getColor(R.color.primary_dark_transparent))
//                .setRingColor(activity.getResources().getColor(R.color.primary_transparent))
//                .setRingWidth((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20,
//                        activity.getResources().getDisplayMetrics()))
//                .addCustomView(R.layout.show_case_home_fab, Gravity.TOP)
//                .setCustomViewMargin((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 40,
//                        activity.getResources().getDisplayMetrics()));
//        showcaseViewBuilder.show();

        showcaseViewBuilder = ShowcaseSingleton.getInstance(activity)
                .setTargetView(targetView)
                .addCustomView(R.layout.show_case_home_fab, Gravity.TOP);
        showcaseViewBuilder.show();

        showcaseViewBuilder.setClickListenerOnView(R.id.next, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ShowCaseUtils.saveDoneShowCaseFlags(activity, ShowCaseConstants.HOME_SHOWCASE_DONE);
                showcaseViewBuilder.hide();
            }
        });
        showcaseViewBuilder.setClickListenerOnView(R.id.previous, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showcaseViewBuilder.hide();
                activity.showSignatureShowcaseView();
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
