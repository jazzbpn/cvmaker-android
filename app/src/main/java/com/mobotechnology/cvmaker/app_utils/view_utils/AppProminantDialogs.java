package com.mobotechnology.cvmaker.app_utils.view_utils;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
//import android.support.v7.app.AlertDialog;


import androidx.appcompat.app.AlertDialog;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.ReviewPrompt;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.module.letters.cover_letter.CoverLetterActivity;
import com.mobotechnology.cvmaker.module.premium.SubscribeActivity;
import com.mobotechnology.cvmaker.module.sign_in.login.LoginActivity;
import com.mobotechnology.cvmaker.module.sign_in.utils.SigningUtils;

/**
 * Created by bpn on 1/27/18.
 */

public class AppProminantDialogs {

    /**
     * Material ENJOYING App Dialog
     */
    public static void showEnjoyingAppDialog(final Context context) {
        if (ReviewPrompt.recentlyPrompted(context)) return; // the Play in-app review already asked this month

        if (AppUtils.isNetworkConnected(context)) {

            if (!AppConstants.isRatingViewShowedOnce) {
                AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.MyDialogTheme)
                        .setMessage(context.getResources().getString(R.string.enjoying_app))
                        .setCancelable(true)
                        .setNegativeButton(context.getResources().getString(R.string.not_really), new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.dismiss();
                                showFeedbackAlertDialog(context);
                            }
                        })
                        .setPositiveButton(context.getResources().getString(R.string.yes), new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                showRatingAppDialog(context);
                                dialog.dismiss();
                                // TODO showRatingDialog
                            }
                        });

                AppConstants.isRatingViewShowedOnce = true;
                AlertDialog dialog = builder.create();
                dialog.show();

                dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(context.getResources().getColor(R.color.light_white));
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(context.getResources().getColor(R.color.white));
            }

        }

    }

    /**
     * Material Rating App Dialog
     */
    public static void showRatingAppDialog(final Context context) {

        AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.MyDialogTheme)
                .setMessage(context.getResources().getString(R.string.ratingAppMessage))
                .setCancelable(true)
                .setNegativeButton(context.getResources().getString(R.string.no_thanks), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                })
                .setPositiveButton(context.getResources().getString(R.string.ok_sure), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        AppUtils.saveDataInPreferences(context, AppConstants.IS_USER_RATED_APP_TO_PLAYSTORE, true + "");
                        AppUtils.openUrlLink(context, context.getResources().getString(R.string.appLink));
                    }
                });

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(context.getResources().getColor(R.color.light_white));
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(context.getResources().getColor(R.color.white));
    }

    /**
     * Material Feedback App Dialog
     */
    public static void showFeedbackAlertDialog(final Context context) {

        AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.MyDialogTheme)
                .setMessage(context.getResources().getString(R.string.feedbackMessage))
                .setCancelable(true)
                .setNegativeButton(context.getResources().getString(R.string.no_thanks), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                })
                .setPositiveButton(context.getResources().getString(R.string.ok_sure), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        AppUtils.sendEmailToDeveloperTask(context, false);
                    }
                });


        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(context.getResources().getColor(R.color.light_white));
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(context.getResources().getColor(R.color.white));
    }


    /**
     * Material Feedback App Dialog
     */
    public static void showLoginAlertDialog(final Activity context) {

        // todo of if user is premium or has purchase one template :: Another option check if app is used once
//        if (SkuUtils.checkIfAlreadySubscribed(context) || SkuUtils.isUserHasBoughtAtLeastOneTemplate(context)) {

        if (AppUtils.getRandomValueWithBound(3) == 6) {

            loginAlertDialogTask(context);

        }


//        }

    }

    public static void loginAlertDialogTask(final Activity context) {

        if (!SigningUtils.isUserSignedIn(context)) {

            AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.MyDialogTheme)
                    .setTitle(context.getResources().getString(R.string.login))
                    .setMessage(context.getResources().getString(R.string.login_message))
                    .setCancelable(true)
                    .setNegativeButton(context.getResources().getString(R.string.no_thanks), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                        }
                    })
                    .setPositiveButton(context.getResources().getString(R.string.ok_sure), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();

                            Intent loginIntent = new Intent(context, LoginActivity.class);
                            context.startActivity(loginIntent);
                            context.overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

                        }
                    });

            AlertDialog dialog = builder.create();
            dialog.show();

            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(context.getResources().getColor(R.color.light_white));
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(context.getResources().getColor(R.color.white));

        }

    }

    /**
     * Material Feedback App Dialog
     */
    public static void showGetPremiumAppDialog(final Activity context) {

        AppConstants.isGetPremiumDialogShowedOnce = true;
        AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.MyDialogTheme)
                .setTitle(context.getResources().getString(R.string.unlockFullVersion))
                .setMessage(context.getResources().getString(R.string.unlockFullVersionMessage))
                .setCancelable(true)
                .setNegativeButton(context.getResources().getString(R.string.no_thanks), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                })
                .setPositiveButton(context.getResources().getString(R.string.ok_sure), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();

                        Intent intent = new Intent(context, SubscribeActivity.class);
                        context.startActivity(intent);
                        context.overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

                    }
                });


        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(context.getResources().getColor(R.color.light_white));
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(context.getResources().getColor(R.color.white));

    }


    /**
     * Leave the fields you don't need App Dialog
     */
    public static void showLeaveFieldsDialog(final Activity context) {

        String isDialogShown = AppUtils.getDataFromPreferences(context, AppConstants.LEAVE_FIELDS_DIALOG);
        if (!Boolean.parseBoolean(isDialogShown)) {

            AppUtils.saveDataInPreferences(context, AppConstants.LEAVE_FIELDS_DIALOG, "true");
            AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.MyDialogTheme)
                    .setTitle(context.getResources().getString(R.string.notice))
                    .setMessage(context.getResources().getString(R.string.emptySectionMessage))
                    .setCancelable(true)
                    .setPositiveButton(context.getResources().getString(R.string.ok_sure), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                        }
                    });

            AlertDialog dialog = builder.create();
            dialog.show();

            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(context.getResources().getColor(R.color.light_white));

        }

    }

    /**
     * Leave the fields you don't need App Dialog
     */
    public static void showDragAndSwipeFeaturesDialog(final Activity context) {

        String isDialogShown = AppUtils.getDataFromPreferences(context, AppConstants.DRAG_FEATURES_DIALOG);
        if (!Boolean.parseBoolean(isDialogShown)) {

            AppUtils.saveDataInPreferences(context, AppConstants.DRAG_FEATURES_DIALOG, "true");
            AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.MyDialogTheme)
                    .setTitle(context.getResources().getString(R.string.drag_swipe_features))
                    .setMessage(context.getResources().getString(R.string.drag_swipe_features_message))
                    .setCancelable(true)
                    .setPositiveButton(context.getResources().getString(R.string.ok_sure), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                        }
                    });


            AlertDialog dialog = builder.create();
            dialog.show();

            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(context.getResources().getColor(R.color.light_white));

        }

    }

    /**
     * Leave the fields you don't need App Dialog
     */
    public static void showCoverLetterListDialog(final CoverLetterActivity context) {

        AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.MyDialogThemeDark)
                .setTitle(context.getResources().getString(R.string.cover_letters_200))
                .setMessage(context.getResources().getString(R.string.cover_letters_200_message))
                .setCancelable(false)
                .setPositiveButton(context.getResources().getString(R.string.lets_see), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        AppUtils.saveDataInPreferences(context, AppConstants.IS_COVERLETTER_DIALOG_SHOWN, "true");
                        context.openLetterListActivity();
                    }
                });

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(context.getResources().getColor(R.color.white));

    }

}

