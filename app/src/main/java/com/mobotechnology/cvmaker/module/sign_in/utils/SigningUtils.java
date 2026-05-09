package com.mobotechnology.cvmaker.module.sign_in.utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.module.sign_in.account.AccountActivity;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.view_utils.GistRoundedImageView;
import com.mobotechnology.cvmaker.module.sign_in.login.LoginActivity;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.Target;

import java.util.ArrayList;
import java.util.List;

public class SigningUtils {

    public static void saveSigningConstants(Activity context, String user_id, String fullName, String firstName, String lastName, String email, String picUrl) {

        if (user_id == null || user_id.isEmpty()) {
            AppUtils.showAlertDialog(context, context.getResources().getString(R.string.signingError), context.getResources().getString(R.string.idNotFound));
            return;
        }

        if (email == null || email.isEmpty()) {
            AppUtils.showAlertDialog(context, context.getResources().getString(R.string.signingError), context.getResources().getString(R.string.emailNotFound) );
            return;
        }

        if (fullName == null)
            fullName = "";

        if (firstName == null)
            firstName = "";

        if (lastName == null)
            lastName = "";

        if (picUrl == null)
            picUrl = "";

        AppUtils.saveDataInPreferences(context, SignInConstants.SIGNING_USER_FIREBASE_UID, user_id);
        AppUtils.saveDataInPreferences(context, SignInConstants.SIGNING_USER_FULL_NAME, fullName);
        AppUtils.saveDataInPreferences(context, SignInConstants.SIGNING_USER_FIRST_NAME, firstName);
        AppUtils.saveDataInPreferences(context, SignInConstants.SIGNING_USER_LAST_NAME, lastName);
        AppUtils.saveDataInPreferences(context, SignInConstants.SIGNING_USER_EMAIL, email);
        AppUtils.saveDataInPreferences(context, SignInConstants.SIGNING_USER_PHOTO_URL, picUrl);
        AppUtils.saveDataInPreferences(context, SignInConstants.IS_USER_SIGNED_IN, true + "");

        redirectToAccountActivity(context);

    }


    public static void redirectToAccountActivity(Activity activity) {

        Intent sendIntent = new Intent(activity, AccountActivity.class);
        activity.startActivity(sendIntent);
        activity.overridePendingTransition(R.anim.activity_in, R.anim.activity_out);
        activity.finish();

    }

    public static String getSignedUserId(Context context) {

        String userId = AppUtils.getDataFromPreferences(context, SignInConstants.SIGNING_USER_FIREBASE_UID);
        if (!userId.isEmpty()) {
            return userId;
        } else {
            return "null";
        }


    }

    public static void setSignedUserId() {

    }

    public static boolean isUserSignedIn(Context context) {

        String isSignIn = AppUtils.getDataFromPreferences(context, SignInConstants.IS_USER_SIGNED_IN);
        if (!isSignIn.isEmpty()) {
            if (Boolean.parseBoolean(isSignIn)) {
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }

    }

    public static void signOutUser(Context context) {

        AppUtils.removeSingleSharedPreference(context, SignInConstants.SIGNING_USER_FIREBASE_UID);
        AppUtils.removeSingleSharedPreference(context, SignInConstants.SIGNING_USER_FULL_NAME);
        AppUtils.removeSingleSharedPreference(context, SignInConstants.SIGNING_USER_FIRST_NAME);
        AppUtils.removeSingleSharedPreference(context, SignInConstants.SIGNING_USER_LAST_NAME);
        AppUtils.removeSingleSharedPreference(context, SignInConstants.SIGNING_USER_EMAIL);
        AppUtils.removeSingleSharedPreference(context, SignInConstants.SIGNING_USER_PHOTO_URL);
        AppUtils.removeSingleSharedPreference(context, SignInConstants.IS_USER_SIGNED_IN);

    }

    public static String getSignedUserEmail(Context context) {

        String string = AppUtils.getDataFromPreferences(context, SignInConstants.SIGNING_USER_EMAIL);
        if (string.isEmpty()) {
            return AppConstants.DEFAULT_EMAIL;
        } else {
            return string;
        }

    }

    public static boolean isDeveloperEmail(Context context) {
        List<String> devEmail = new ArrayList<>();
        devEmail.add("jazzbpn@gmail.com");
        devEmail.add("profyl.org@gmail.com");
        devEmail.add("jazzbeepen@gmail.com");
        devEmail.add("asmita.b247@gmail.com");
        String signedUserEmail = SigningUtils.getSignedUserEmail(context);
        return devEmail.contains(signedUserEmail);
    }



    public static String getSignedUserName(Context context) {

        String string = AppUtils.getDataFromPreferences(context, SignInConstants.SIGNING_USER_FULL_NAME);
        if (string.isEmpty()) {
            return AppConstants.DEFAULT_NAME;
        } else {
            return string;
        }

    }

    public static String getSignedUserFirstName(Context context) {

        String string = AppUtils.getDataFromPreferences(context, SignInConstants.SIGNING_USER_FIRST_NAME);
        if (string.isEmpty()) {
            return AppConstants.FULL;
        } else {
            return string;
        }

    }

    public static String getSignedUserLastName(Context context) {

        String string = AppUtils.getDataFromPreferences(context, SignInConstants.SIGNING_USER_LAST_NAME);
        if (string.isEmpty()) {
            return AppConstants.NAME;
        } else {
            return string;
        }

    }

    public static String getSignedUserProfileUrl(Context context) {

        String string = AppUtils.getDataFromPreferences(context, SignInConstants.SIGNING_USER_PHOTO_URL);
        if (string.isEmpty()) {
            return "";
        } else {
            return string;
        }

    }

    public static void loadSigningUserImage(Context context, final ImageView user_image) {

        Target mTarget = new Target() {
            @Override
            public void onBitmapLoaded (final Bitmap bitmap, Picasso.LoadedFrom from){

                user_image.setImageBitmap(GistRoundedImageView.getCroppedBitmap(bitmap , 250));

            }

            @Override
            public void onBitmapFailed(Drawable errorDrawable) {

                user_image.setImageResource(R.drawable.ic_account);

            }

            @Override
            public void onPrepareLoad(Drawable placeHolderDrawable) {

            }
        };

        Picasso.with(context).load(SigningUtils.getSignedUserProfileUrl(context)).
                placeholder(R.drawable.ic_account).
                error(R.drawable.ic_account).
                into(mTarget);

    }
}
