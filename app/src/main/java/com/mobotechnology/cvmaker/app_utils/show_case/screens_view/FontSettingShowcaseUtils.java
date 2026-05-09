//package com.mobotechnology.cvmaker.app_utils.show_case.screens_view;
//
//import android.view.Gravity;
//import android.view.View;
//
//import com.mobotechnology.cvmaker.R;
//import com.mobotechnology.cvmaker.module.settings.settings_fonts.FontsSettingActivity;
//import com.mobotechnology.cvmaker.app_utils.show_case.ShowcaseSingleton;
//import com.mobotechnology.cvmaker.app_utils.show_case.constants.ShowCaseConstants;
//import com.mobotechnology.cvmaker.app_utils.show_case.utils.ShowCaseUtils;
//
//import outlander.showcaseview.ShowcaseViewBuilder;
//
//public class FontSettingShowcaseUtils {
//
//    public static void showFontSettingFontSize(final FontsSettingActivity activity, View targetView) {
//
//        if (!ShowCaseUtils.isShowCaseAlreadyShown(activity, ShowCaseConstants.FONT_SETTING_SHOWCASE_DONE)) {
//
//            final ShowcaseViewBuilder showcaseViewBuilder;
////            showcaseViewBuilder = ShowcaseViewBuilder.init(activity)
////                    .setTargetView(targetView)
////                    .setBackgroundOverlayColor(activity.getResources().getColor(R.color.primary_dark_transparent))
////                    .setRingColor(activity.getResources().getColor(R.color.primary_transparent))
////                    .setRingWidth((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20,
////                            activity.getResources().getDisplayMetrics()))
////                    .addCustomView(R.layout.show_case_font_set_all_font_size, Gravity.BOTTOM)
////                    .setCustomViewMargin((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 40,
////                            activity.getResources().getDisplayMetrics()));
////            showcaseViewBuilder.show();
//
//            showcaseViewBuilder = ShowcaseSingleton.getInstance(activity)
//                    .setTargetView(targetView)
//                    .addCustomView(R.layout.show_case_font_set_all_font_size, Gravity.BOTTOM);
//            showcaseViewBuilder.show();
//
//            showcaseViewBuilder.setClickListenerOnView(R.id.next, new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    showcaseViewBuilder.hide();
//                    activity.showFontSettingTypeface();
//                }
//            });
//            showcaseViewBuilder.setClickListenerOnView(R.id.skip, new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    ShowCaseUtils.saveDoneShowCaseFlags(activity, ShowCaseConstants.FONT_SETTING_SHOWCASE_DONE);
//                    showcaseViewBuilder.hide();
//                }
//            });
//
//        }
//
//    }
//
//    public static void showFontSettingTypeface(final FontsSettingActivity activity, View targetView) {
//
//        final ShowcaseViewBuilder showcaseViewBuilder;
////        showcaseViewBuilder = ShowcaseViewBuilder.init(activity)
////                .setTargetView(targetView)
////                .setBackgroundOverlayColor(activity.getResources().getColor(R.color.primary_dark_transparent))
////                .setRingColor(activity.getResources().getColor(R.color.primary_transparent))
////                .setRingWidth((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20,
////                        activity.getResources().getDisplayMetrics()))
////                .addCustomView(R.layout.show_case_font_set_font_typeface, Gravity.CENTER)
////                .setCustomViewMargin((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 40,
////                        activity.getResources().getDisplayMetrics()));
////        showcaseViewBuilder.show();
//        showcaseViewBuilder = ShowcaseSingleton.getInstance(activity)
//                .setTargetView(targetView)
//                .addCustomView(R.layout.show_case_font_set_font_typeface, Gravity.CENTER);
//        showcaseViewBuilder.show();
//
//        showcaseViewBuilder.setClickListenerOnView(R.id.next, new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                showcaseViewBuilder.hide();
//                activity.showFontSettingUndo();
//            }
//        });
//        showcaseViewBuilder.setClickListenerOnView(R.id.previous, new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                showcaseViewBuilder.hide();
//                activity.showFontSettingFontSize();
//            }
//        });
//        showcaseViewBuilder.setClickListenerOnView(R.id.skip, new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                showcaseViewBuilder.hide();
//            }
//        });
//    }
//
//
//    public static void showFontSettingUndo(final FontsSettingActivity activity, View targetView) {
//
//        final ShowcaseViewBuilder showcaseViewBuilder;
////        showcaseViewBuilder = ShowcaseViewBuilder.init(activity)
////                .setTargetView(targetView)
////                .setBackgroundOverlayColor(activity.getResources().getColor(R.color.primary_dark_transparent))
////                .setRingColor(activity.getResources().getColor(R.color.primary_transparent))
////                .setRingWidth((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20,
////                        activity.getResources().getDisplayMetrics()))
////                .addCustomView(R.layout.show_case_font_set_undo, Gravity.BOTTOM)
////                .setCustomViewMargin((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 40,
////                        activity.getResources().getDisplayMetrics()));
////        showcaseViewBuilder.show();
//
//        showcaseViewBuilder = ShowcaseSingleton.getInstance(activity)
//                .setTargetView(targetView)
//                .addCustomView(R.layout.show_case_font_set_undo, Gravity.BOTTOM);
//        showcaseViewBuilder.show();
//
//        showcaseViewBuilder.setClickListenerOnView(R.id.next, new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                ShowCaseUtils.saveDoneShowCaseFlags(activity, ShowCaseConstants.FONT_SETTING_SHOWCASE_DONE);
//                showcaseViewBuilder.hide();
//            }
//        });
//        showcaseViewBuilder.setClickListenerOnView(R.id.previous, new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                showcaseViewBuilder.hide();
//                activity.showFontSettingTypeface();
//            }
//        });
//        showcaseViewBuilder.setClickListenerOnView(R.id.skip, new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                showcaseViewBuilder.hide();
//            }
//        });
//    }
//
//}
