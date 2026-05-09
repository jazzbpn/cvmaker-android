package com.mobotechnology.cvmaker.app_utils.show_case.screens_view;

import android.view.View;

import com.mobotechnology.cvmaker.module.resume_home.send_resume.SendActivity;

public class SendShowCaseUtils {

    public static void showEmailShowCaseView(final SendActivity activity, View targetView) {

//        if (!ShowCaseUtils.isShowCaseAlreadyShown(activity, ShowCaseConstants.SEND_SHOWCASE_DONE)) {
//
//            final ShowcaseViewBuilder showcaseViewBuilder;
//
//            showcaseViewBuilder = ShowcaseSingleton.getInstance(activity)
//                    .setTargetView(targetView)
//                    .addCustomView(R.layout.show_case_send_email, Gravity.BOTTOM);
//            showcaseViewBuilder.show();
//
//            showcaseViewBuilder.setClickListenerOnView(R.id.next, new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    showcaseViewBuilder.hide();
//                    activity.showSaveOrExportShowcaseView();
//                }
//            });
//            showcaseViewBuilder.setClickListenerOnView(R.id.skip, new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    ShowCaseUtils.saveDoneShowCaseFlags(activity, ShowCaseConstants.SEND_SHOWCASE_DONE);
//                    showcaseViewBuilder.hide();
//                }
//            });
//
//        }

    }


    public static void showSaveOrExportShowcaseView(final SendActivity activity, View targetView) {

//        final ShowcaseViewBuilder showcaseViewBuilder;
//        showcaseViewBuilder = ShowcaseSingleton.getInstance(activity)
//                .setTargetView(targetView)
//                .addCustomView(R.layout.show_case_send_save_pdf, Gravity.BOTTOM);
//        showcaseViewBuilder.show();
//
//        showcaseViewBuilder.setClickListenerOnView(R.id.next, new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                ShowCaseUtils.saveDoneShowCaseFlags(activity, ShowCaseConstants.SEND_SHOWCASE_DONE);
//                showcaseViewBuilder.hide();
//            }
//        });
//        showcaseViewBuilder.setClickListenerOnView(R.id.previous, new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                showcaseViewBuilder.hide();
//                activity.showEmailShowCaseView();
//            }
//        });

    }

}
