package com.mobotechnology.cvmaker.app_utils;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatImageButton;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.android.ads.nativetemplates.NativeTemplateStyle;
import com.google.android.ads.nativetemplates.TemplateView;
import com.google.android.gms.ads.nativead.NativeAd;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.mobotechnology.cvmaker.BuildConfig;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.constants.AppLinks;
import com.mobotechnology.cvmaker.app_utils.constants.FirebaseConstants;
import com.mobotechnology.cvmaker.app_utils.date_utils.DateUtils;
import com.mobotechnology.cvmaker.app_utils.show_case.constants.ShowCaseConstants;
import com.mobotechnology.cvmaker.module.other.app_feedback.model.UserReview;
import com.mobotechnology.cvmaker.module.other.open_website.WebsiteActivity;
import com.mobotechnology.cvmaker.singleton.AppSingleton;

import org.json.JSONArray;

import java.io.File;
import java.lang.reflect.Constructor;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

//import com.crashlytics.android.Crashlytics;

//import android.support.design.widget.Snackbar;
//import android.support.v4.app.ActivityCompat;
//import android.support.v4.content.ContextCompat;
//import android.support.v4.content.FileProvider;
//import android.support.v7.app.AlertDialog;

/**
 * Created by Dell on 12/22/2015.
 */
public class AppUtils {


    private static final String TAG = AppUtils.class.getSimpleName();

    public static void showSnackBar(View view, String message, Context context) {

        if (view != null) {
            Snackbar.make(view, message, Snackbar.LENGTH_LONG).show();
        } else {
            Toast.makeText(context, message, Toast.LENGTH_LONG).show();
        }

        /**
         *  Snackbar snackbar = Snackbar.make(view, message, Snackbar.LENGTH_LONG);
         View snackBarView = snackbar.getView();
         snackBarView.setBackgroundColor(ContextCompat.getColor(context, colorId));
         snackbar.show();
         */
    }


    public static void showToast(Context context, String message) {
        Toast toast = Toast.makeText(context, message, Toast.LENGTH_LONG);
        if (toast.getView() != null) {
            TextView toastMessage = toast.getView().findViewById(android.R.id.message);
            toastMessage.setTextColor(Color.WHITE);
            int color = ContextCompat.getColor(context, R.color.primary);
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    toast.getView().setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.primary));
                }
                toast.getView().getBackground().setColorFilter(color, PorterDuff.Mode.SRC_IN);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        toast.show();
    }

    public static void showToast2(Context context, String message) {
        Toast toast = Toast.makeText(context, message, Toast.LENGTH_SHORT);
        if (toast.getView() != null) {
            TextView toastMessage = toast.getView().findViewById(android.R.id.message);
            toastMessage.setTextColor(Color.WHITE);
            int color = ContextCompat.getColor(context, R.color.primary);
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    toast.getView().setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.primary));
                }
                toast.getView().getBackground().setColorFilter(color, PorterDuff.Mode.SRC_IN);

            } catch (Exception ex) {
                ex.printStackTrace();
            }

        }
        toast.show();
    }


    public static void showLog(String tag, String message) {
        if (tag != null && message != null)
//            if (BuildConfig.DEBUG) {
                Log.i("APP_FLOW--->" + tag, message);
//            }
    }

    public static void showLogReleaseMode(String tag, String message) {
        if (tag != null && message != null)
            Log.i("APP_FLOW--->" + tag, message);
    }

    public static void showLogBuildConfig(String tag, String message) {
        if (tag != null && message != null)
            if (BuildConfig.DEBUG) {
                Log.v("APP_FLOW--->" + tag, message);
            }
    }

    public static boolean isNetworkConnected(final Context context) {
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo networkInfo = connectivityManager.getActiveNetworkInfo();

        if (networkInfo == null) {
            showToast(context, context.getResources().getString(R.string.checkInternetConnectivityMesz));

            return false;
        } else {
            return networkInfo.getType() == ConnectivityManager.TYPE_WIFI ||
                    networkInfo.getType() == ConnectivityManager.TYPE_MOBILE ||
                    networkInfo.getType() == ConnectivityManager.TYPE_WIMAX;
        }
    }


    public static void saveDataInPreferences(Context context, String key, String value) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("APP_PREFS", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(key, value);
        editor.apply();
    }


    public static String getDataFromPreferences(Context context, String key) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("APP_PREFS", Context.MODE_PRIVATE);
        String result = sharedPreferences.getString(key, "");
        return result;
    }

    public static void editDataOfPreferences(Context context, String key, String value) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("APP_PREFS", Context.MODE_PRIVATE);
        sharedPreferences.edit().putString(key, value).apply();
    }


    public static void removeSingleSharedPreference(Context context, String key) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("APP_PREFS", Context.MODE_PRIVATE);
        sharedPreferences.edit().remove(key).apply();
    }


    public static void removeAllSavedPreference(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("APP_PREFS", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear().apply();
    }


    public static void hideKeyboard(Activity activity) {
        try {
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
            //Find the currently focused view, so we can grab the correct window token from it.
            View view = activity.getCurrentFocus();
            //If no view currently has focus, create a new one, just so we can grab a window token from it
            if (view == null) {
                view = new View(activity);
            }
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }


    public static boolean checkIfAlreadyHaveStoragePermission(Activity context) {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED) {
            return true;
        } else {
            return false;
        }
    }


    public static void requestForStoragePermission(Activity context) {
        ActivityCompat.requestPermissions(context, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                context.getResources().getInteger(R.integer.STORAGE_REQUEST_CODE));
    }


    public static void openRequestPermissionSettingsPage(final Activity context) {
        if (context == null) {
            return;
        }
        final Intent i = new Intent();
        i.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        i.addCategory(Intent.CATEGORY_DEFAULT);
        i.setData(Uri.parse("package:" + context.getPackageName()));
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        i.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
        i.addFlags(Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
        context.startActivity(i);
    }


    public static void openUrlLink(Context context, String link) {

        try {

            if (AppUtils.isNetworkConnected(context)) {
                String url = link;
                Intent i = new Intent(Intent.ACTION_VIEW);
                i.setData(Uri.parse(url));
                context.startActivity(i);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }

    public static void openUrlLinkInsideApp(Context context, String screenTitle, String websiteLink) {

        Intent intent = new Intent(context, WebsiteActivity.class);
        intent.putExtra("URL", websiteLink);
        intent.putExtra("TITLE", screenTitle);
        context.startActivity(intent);

    }


    public static void showHashKey(Context context) {
        try {
            PackageInfo info = context.getPackageManager()
                    .getPackageInfo("com.mobotechnology.cvmaker",
                            PackageManager.GET_SIGNATURES);
            for (android.content.pm.Signature signature : info.signatures) {
                MessageDigest md = MessageDigest.getInstance("SHA");
                md.update(signature.toByteArray());

                String sign = Base64.encodeToString(md.digest(), Base64.DEFAULT);
                Log.e("KeyHash:", sign);
                //  Toast.makeText(getApplicationContext(),sign,     Toast.LENGTH_LONG).show();
            }
            Log.e("KeyHash:", "****------------***");
        } catch (PackageManager.NameNotFoundException | NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
    }


    /**
     * Full screen task before initialing content_view
     */
    public static void fullScreenLayoutRequest(Activity context) {

        context.requestWindowFeature(Window.FEATURE_NO_TITLE);
        context.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

    }

    public static void sendFeedbackToFirebaseDatabase(Context context, String message, boolean isBugReport) {

//        DatabaseReference mDatabase = AppSingleton.getInstance().getUnSignedUserDatabaseInstance().getReference();

        /** User and device info */
        String userName = AppUtils.getDataFromPreferences(context, AppConstants.USER_NAME);
        String userEmail = AppUtils.getDataFromPreferences(context, AppConstants.USER_EMAIL);
        String deviceName = Build.BRAND + " " + android.os.Build.MODEL;
        String androidVersion = Build.VERSION.RELEASE;
        String appVersion = BuildConfig.VERSION_NAME;
        String language = Locale.getDefault().getDisplayLanguage();
        String country = getLocale(context).getDisplayCountry();
        String templateUsed = AppUtils.getDataFromPreferences(context, AppConstants.SELECTED_SKU_NAME);
        @SuppressLint("HardwareIds") String deviceId = android.provider.Settings.Secure.getString(context.getContentResolver(), android.provider.Settings.Secure.ANDROID_ID);

        /** set data to model */
        UserReview user = new UserReview(userName, userEmail, message,
                templateUsed, appVersion, androidVersion, language, deviceName, country, DateUtils.getUnixEpochTimestamp());

        /** write to firebase database */
        try {
            if (isBugReport) {
                AppSingleton.getInstance().getFirebaseDatabaseAppReviewReference().child(FirebaseConstants.APP_REVIEW).child(FirebaseConstants.USER_BUG_REPORT).child(deviceId).setValue(user);
            } else {
                AppSingleton.getInstance().getFirebaseDatabaseAppReviewReference().child(FirebaseConstants.APP_REVIEW).child(FirebaseConstants.USER_FEEDBACK).child(deviceId).setValue(user);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            logFirebaseNoFatalException(ex);
        }

        AppUtils.showAlertDialog(context, "", context.getResources().getString(R.string.thanksForFeedbackMsz));
    }


    public static Locale getLocale(Context context) {

        TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        assert telephonyManager != null;
        String countryCode = telephonyManager.getNetworkCountryIso();
        return new Locale("", countryCode);
    }

    public static String getUniqueDeviceId(Context context) {

        @SuppressLint("HardwareIds") String deviceId = android.provider.Settings.Secure.getString(context.getContentResolver(), android.provider.Settings.Secure.ANDROID_ID);

        return deviceId;
    }

    /**
     * TODO inplace of email send data to firebase database
     */
    public static void sendEmailToDeveloperTask(Context context, String message, boolean isBugReport) {

        Intent emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.fromParts(
                "mailto", context.getResources().getString(R.string.email_name), null));
        if (isBugReport) {
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, context.getResources().getString(R.string.failedToCreateCv));
        } else {
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, context.getResources().getString(R.string.feedbackForApp));
        }
        emailIntent.putExtra(Intent.EXTRA_TEXT, getDeviceInfo(context) + "\n\n" + message);
        context.startActivity(Intent.createChooser(emailIntent, context.getResources().getString(R.string.sendingEmail)));


    }


    public static void sendEmailToDeveloperTask(final Context context, final boolean isBugReport) {

        try {
            LayoutInflater layoutInflater = LayoutInflater.from(context);
            final View view = layoutInflater.inflate(R.layout.email_dialog, null);
            final EditText emailId = view.findViewById(R.id.editTextEmailId);
            final EditText emailMessage = view.findViewById(R.id.editTextEmailMessage);

            showSavedEmailInEditText(context, emailId);
            taskForEditableEmail(emailId);

            AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context,
                    R.style.CustomAlertDialogTheme);
            alertDialogBuilder.setView(view);
            if (isBugReport) {
                alertDialogBuilder.setTitle(context.getResources().getString(R.string.failedToCreateCv));
                alertDialogBuilder.setMessage(context.getResources().getString(R.string.reportAppMessage));
                alertDialogBuilder.setCancelable(true);
            } else {
                alertDialogBuilder.setMessage(context.getResources().getString(R.string.yorSuggestionMessage));
                alertDialogBuilder.setCancelable(true);
            }
            alertDialogBuilder.setPositiveButton(context.getResources().getString(R.string.send), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {


                }
            });


            final AlertDialog dialog = alertDialogBuilder.create();
            dialog.setOnShowListener(new DialogInterface.OnShowListener() {

                @Override
                public void onShow(DialogInterface dialogInterface) {

                    Button button = (dialog).getButton(AlertDialog.BUTTON_POSITIVE);
                    button.setOnClickListener(new View.OnClickListener() {

                        @Override
                        public void onClick(View view) {
                            // TODO Do something

                            if (AppUtils.isEmailValid(context, emailId.getText().toString())) {
                                if (!emailId.getText().toString().trim().isEmpty()) {
                                    if (!emailMessage.getText().toString().trim().isEmpty()) {
//                                AppUtils.sendEmailToDeveloperTask(context, emailMessage.getText().toString(), isBugReport);
                                        AppUtils.saveDataInPreferences(context, AppConstants.USER_EMAIL, emailId.getText().toString());
                                        sendFeedbackToFirebaseDatabase(context, emailMessage.getText().toString(), isBugReport);
                                        dialog.dismiss();
                                    } else {
                                        showSnackBar(null, context.getResources().getString(R.string.firstWriteFeedback), context);
                                    }
                                } else {

                                    showToast(context, context.getResources().getString(R.string.include_email));

                                }
                            }

                        }
                    });
                }
            });
            dialog.show();

        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }

    public static void taskForEditableEmail(EditText emailId) {

        if (!emailId.getText().toString().isEmpty() && !emailId.getText().toString().equals(AppConstants.DEFAULT_EMAIL)) {
            emailId.setEnabled(false);
        }

    }

    public static void sendEmailReportToDeveloperTask(Context context, String message) {

        Intent emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.fromParts(
                "mailto", context.getResources().getString(R.string.email_name), null));
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, context.getResources().getString(R.string.reportApp));
        emailIntent.putExtra(Intent.EXTRA_TEXT, getDeviceInfo(context) + "\n\n" + message);
        context.startActivity(Intent.createChooser(emailIntent, context.getResources().getString(R.string.sendingEmail)));


    }

    public static void sendReportToDeveloperTask(final Context context) {

//        try {
//            LayoutInflater layoutInflater = LayoutInflater.from(context);
//            final View view = layoutInflater.inflate(R.layout.email_dialog, null);
//            final EditText emailId = view.findViewById(R.id.editTextEmailId);
//            final EditText emailMessage = view.findViewById(R.id.editTextEmailMessage);
//
//            showSavedEmailInEditText(context, emailId);
//            taskForEditableEmail(emailId);
//
//            AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context,
//                    R.style.CustomAlertDialogTheme);
//            alertDialogBuilder.setView(view);
//            alertDialogBuilder.setTitle(context.getResources().getString(R.string.reportApp));
//            alertDialogBuilder.setMessage(context.getResources().getString(R.string.reportAppMessage));
//            alertDialogBuilder.setCancelable(true);
//
//            alertDialogBuilder.setPositiveButton(context.getResources().getString(R.string.send), new DialogInterface.OnClickListener() {
//                @Override
//                public void onClick(DialogInterface dialog, int which) {
//                }
//            });
//
//
//            final AlertDialog dialog = alertDialogBuilder.create();
//            dialog.setOnShowListener(new DialogInterface.OnShowListener() {
//
//                @Override
//                public void onShow(DialogInterface dialogInterface) {
//
//                    Button button = (dialog).getButton(AlertDialog.BUTTON_POSITIVE);
//                    button.setOnClickListener(new View.OnClickListener() {
//
//                        @Override
//                        public void onClick(View view) {
//                            // TODO Do something
//
//                            if (AppUtils.isEmailValid(context, emailId.getText().toString())) {
//
//                                if (!emailId.getText().toString().trim().isEmpty()) {
//                                    if (!emailMessage.getText().toString().trim().isEmpty()) {
////                                AppUtils.sendEmailReportToDeveloperTask(context, emailMessage.getText().toString());
//                                        AppUtils.saveDataInPreferences(context, AppConstants.USER_EMAIL, emailId.getText().toString());
//                                        sendFeedbackToFirebaseDatabase(context, emailMessage.getText().toString(), true);
//                                        dialog.dismiss();
//                                    } else {
//                                        showSnackBar(null, context.getResources().getString(R.string.firstWriteFeedback), context);
//                                    }
//                                } else {
//
//                                    showToast(context, context.getResources().getString(R.string.include_email));
//
//                                }
//
//                            }
//
//                        }
//                    });
//                }
//            });
//            dialog.show();
//
//        } catch (Exception ex) {
//            ex.printStackTrace();
//        }

    }

    public static void showSavedEmailInEditText(Context context, EditText emailId) {
        String savedEmail = AppUtils.getDataFromPreferences(context, AppConstants.USER_EMAIL);
        if (!savedEmail.trim().isEmpty() && !savedEmail.trim().equals(AppConstants.DEFAULT_EMAIL)) {
            emailId.setText(savedEmail);
        } else {
            emailId.setHint(context.getResources().getString(R.string.youeEmailAddress));
        }
    }

    public static void showSavedEmailInEditText2(Context context, EditText emailId) {
        String savedEmail = AppUtils.getDataFromPreferences(context, AppConstants.USER_EMAIL);
        if (!savedEmail.trim().isEmpty() && !savedEmail.trim().equals(AppConstants.DEFAULT_EMAIL)) {
            emailId.setText(savedEmail);
        } else {
            emailId.setText(AppConstants.DEFAULT_EMAIL);
        }
    }

    public static void showSavedEmailInHeaderTextView(Context context, TextView emailId) {
        String savedEmail = AppUtils.getDataFromPreferences(context, AppConstants.USER_EMAIL);
        if (!savedEmail.trim().isEmpty() && !savedEmail.trim().equals(AppConstants.DEFAULT_EMAIL)) {
            emailId.setText(savedEmail);
        } else {
            emailId.setText(AppConstants.DEFAULT_EMAIL);
        }
    }

    public static String getDeviceInfo(Context context) {

        TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        assert telephonyManager != null;
        String countryCode = telephonyManager.getNetworkCountryIso();
        Locale loc = new Locale("", countryCode);


        String deviceInfo = "";
        deviceInfo += "\n Device Name: " + Build.BRAND + " " + android.os.Build.MODEL;
        deviceInfo += "\n Android Version: " + Build.VERSION.RELEASE;
        deviceInfo += "\n App Version: " + BuildConfig.VERSION_NAME;
        deviceInfo += "\n Language: " + Locale.getDefault().getDisplayLanguage();
        deviceInfo += "\n Country: " + loc.getDisplayCountry();
        deviceInfo += "\n Template: " + getTemplateNameFromSKU(context);
        deviceInfo += "\n --- Please don't edit anything above this lines, to help us serve you better ---";

        return deviceInfo;

    }


    public static String getTemplateNameFromSKU(Context context) {

        String templateName = getDataFromPreferences(context, AppConstants.SELECTED_SKU_NAME);
        return templateName.substring(templateName.lastIndexOf(".") + 1, templateName.length());

    }

    public static void emailResumeFileViaExternal(Context context, String stringUri) {

        Intent emailIntent;
        if (Build.VERSION.SDK_INT > 28) {
            emailIntent = new Intent(Intent.ACTION_SEND);
            emailIntent.setType("application/pdf");
        } else {
            emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.fromParts(
                    "mailto", "", null));
        }

        emailIntent.putExtra(Intent.EXTRA_SUBJECT, context.getResources().getString(R.string.myResume));
        emailIntent.putExtra(Intent.EXTRA_TEXT, context.getResources().getString(R.string.email_resume_message));

        Uri uri;
        if (Build.VERSION.SDK_INT > 28) {
            uri = Uri.parse(stringUri);
        } else {
            uri = Uri.parse("file://" + stringUri);
        }
        emailIntent.putExtra(Intent.EXTRA_STREAM, uri);
        context.startActivity(Intent.createChooser(emailIntent, context.getResources().getString(R.string.sendingResume)));


    }


    public static void shareResumeFileViaExternal(Context context, String stringUri) {

        Intent fileIntent = new Intent(Intent.ACTION_SEND);
        fileIntent.setType("*/*");
        fileIntent.putExtra(Intent.EXTRA_SUBJECT, context.getResources().getString(R.string.myResume));
        fileIntent.putExtra(Intent.EXTRA_TEXT, context.getResources().getString(R.string.email_resume_message));
        Uri fileUri = Uri.parse("file://" + stringUri);
        Uri pdfUri = null;
        if (Build.VERSION.SDK_INT > 28) {
            pdfUri = Uri.parse(stringUri);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            String path = Environment.getExternalStorageDirectory().getAbsolutePath() + "/"
                    + AppConstants.RESUME_BUILDER_FOLDER + "/" + getFileNameFromUri(stringUri);
            pdfUri = FileProvider.getUriForFile(context, BuildConfig.APPLICATION_ID + ".provider", new File(path));
            fileIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } else {
            pdfUri = fileUri;
        }
        showLog("shareResumeFileViaExternal", pdfUri.toString());
        fileIntent.putExtra(Intent.EXTRA_STREAM, pdfUri);
        context.startActivity(Intent.createChooser(fileIntent, context.getResources().getString(R.string.sendingResume)));


    }

    public static void shareAppLink(Context context) {

        String message = "Resume Builder app features professionally designed templates, and easy editing options to ensure you always have a resume ready to impress your future job. App download link::  \n\n";
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("*/*");
        shareIntent.putExtra(Intent.EXTRA_TEXT, message + AppConstants.APP_LINK);

        context.startActivity(Intent.createChooser(shareIntent, "Sharing app link.."));

    }

    public static String getFileNameFromUri(String uri) {
        File file = new File(uri);
        return file.getName();
    }

    public static void shareTempResumeFileViaExternal(Context context, String stringUri) {

        Intent fileIntent = new Intent(Intent.ACTION_SEND);
        fileIntent.setType("*/*");
        fileIntent.putExtra(Intent.EXTRA_SUBJECT, context.getResources().getString(R.string.myResume));
        fileIntent.putExtra(Intent.EXTRA_TEXT, context.getResources().getString(R.string.email_resume_message));
        showLog("shareTempResumeFileViaExternal", stringUri);
        Uri fileUri = Uri.parse("file://" + stringUri);
        Uri pdfUri = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {

            pdfUri = FileProvider.getUriForFile(context, BuildConfig.APPLICATION_ID + ".provider",
                    new File(context.getFilesDir() + "/" + AppConstants.CACHE_FILE_NAME + ".pdf"));
            fileIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            AppUtils.showLog("", "");

        } else {
            pdfUri = fileUri;
        }
        fileIntent.putExtra(Intent.EXTRA_STREAM, pdfUri);
        context.startActivity(Intent.createChooser(fileIntent, context.getResources().getString(R.string.sendingResume)));


    }


    public static void inviteAndShareWithFriends(Context context) {

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_SUBJECT, context.getResources().getString(R.string.resume_builder_pro) + "- PROFYL.ORG");
        String content = context.getResources().getString(R.string.invite_message) + "\n\nINSTALL via LINK:\n" + AppLinks.APP_URL;
        intent.putExtra(Intent.EXTRA_TEXT, content);
        context.startActivity(Intent.createChooser(intent, context.getResources().getString(R.string.sendingResume)));

    }


    public static String developerPayloadString() {

        Random randomNo = new Random();
        return String.valueOf(randomNo.nextInt(999999999));

    }


    public static void showToastFromBackgroundThread(final Exception ex, final Context context) {

        Handler handler = new Handler(context.getMainLooper());
        handler.post(new Runnable() {
            public void run() {

                AppUtils.showToast(context, "ERROR MESSAGE: " + ex.getMessage());

            }
        });

    }


    /**
     * Show dialog if no PDF Viewer app is available
     */
    public static void noPdfReaderAppDialog(final Context context) {
        AppUtils.showLog(TAG, "confirmationDialogForRating");

        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context,
                R.style.CustomAlertDialogTheme);

        alertDialogBuilder.setTitle(context.getResources().getString(R.string.createdSuccessfully));
        alertDialogBuilder.setMessage(context.getResources().getString(R.string.createdSuccessfullyMessage));

        alertDialogBuilder.setCancelable(true);
        alertDialogBuilder.setPositiveButton(context.getResources().getString(R.string.install), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                AppUtils.openUrlLink(context, "https://play.google.com/store/apps/details?id=com.adobe.reader");

            }
        });
        alertDialogBuilder.show();

    }

    public static String getLanguageCode() {

        /**
         Locale.getDefault().getLanguage()       ---> en
         Locale.getDefault().getISO3Language()   ---> eng
         Locale.getDefault().getCountry()        ---> US
         Locale.getDefault().getISO3Country()    ---> USA
         Locale.getDefault().getDisplayCountry() ---> United States
         Locale.getDefault().getDisplayName()    ---> English (United States)
         Locale.getDefault().toString()          ---> en_US
         Locale.getDefault().getDisplayLanguage()---> English
         */
        return Locale.getDefault().getLanguage();

    }

    public static String getCvModelNumber(String cvModelName) {

        AppUtils.showLog("CVCV getCvModelNumber:: ", cvModelName.substring(cvModelName.indexOf("_") + 1, cvModelName.length()));
        return cvModelName.substring(cvModelName.indexOf("_") + 1, cvModelName.length());

    }

    public static String getModelNameFromFullName(String fullName) {

        AppUtils.showLog("CVCV getModelNameFromFullName:: ", "model_" + fullName.substring(fullName.lastIndexOf("_") + 1, fullName.length()));
        return "model_" + fullName.substring(fullName.lastIndexOf("_") + 1, fullName.length());

    }

    public static void showRewardedAlertDialog(final Activity context, NativeAd mNativeAd, String title, String message) {

        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context,
                R.style.CustomAlertDialogTheme);
        alertDialogBuilder.setTitle(message);
//        alertDialogBuilder.setMessage(message);
        alertDialogBuilder.setCancelable(false);
        alertDialogBuilder.setPositiveButton(context.getResources().getString(R.string.ok), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                dialog.dismiss();

            }
        });
        View dialogView = context.getLayoutInflater().inflate(R.layout.native_exit_layout, null);
        TemplateView template = dialogView.findViewById(R.id.my_template);
        template.setVisibility(View.GONE);
        AppCompatButton yesBtm = dialogView.findViewById(R.id.id_exit_pos_btm);
        AppCompatImageButton imageButton = dialogView.findViewById(R.id.id_exit_title);
        yesBtm.setVisibility(View.GONE);
        imageButton.setVisibility(View.GONE);
        if (mNativeAd != null) {
            NativeTemplateStyle styles = new
                    NativeTemplateStyle.Builder().build();
            template.setStyles(styles);
            template.setVisibility(View.VISIBLE);
            template.setNativeAd(mNativeAd);
            alertDialogBuilder.setView(dialogView);
        }
        alertDialogBuilder.show();

    }

    public static void showAlertDialog(final Context context, String title, String message) {

        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context,
                R.style.CustomAlertDialogTheme);
        alertDialogBuilder.setTitle(title);
        alertDialogBuilder.setMessage(message);
        alertDialogBuilder.setCancelable(true);
        alertDialogBuilder.setPositiveButton(context.getResources().getString(R.string.ok), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                dialog.dismiss();

            }
        });
        alertDialogBuilder.show();

    }

    public static void showOpenWebsiteDialog(final Context context, String message, final String url, String buttonText) {

        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context,
                R.style.CustomAlertDialogTheme);
        alertDialogBuilder.setTitle("");
        alertDialogBuilder.setMessage(message);
        alertDialogBuilder.setCancelable(true);
        alertDialogBuilder.setPositiveButton(buttonText, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                openUrlLink(context, url);

            }
        });
        alertDialogBuilder.show();

    }

    public static boolean checkGooglePlayServices(Activity context) {
        try {

            GoogleApiAvailability apiAvailability = GoogleApiAvailability.getInstance();
            int resultCode = apiAvailability.isGooglePlayServicesAvailable(context);
            if (resultCode != ConnectionResult.SUCCESS) {
                if (apiAvailability.isUserResolvableError(resultCode)) {
//                apiAvailability.getErrorDialog(context, resultCode, 897634)
//                        .show();
                } else {
                    Log.i(TAG, "This device is not supported.");

                }
                return false;
            }
            return true;

        } catch (Exception ex) {
            return false;
        }

    }


    public static void showAlertDialogAndCloseApp(final Activity activity, String title, String message) {

        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(activity,
                R.style.MyHackerDialogTheme);
        alertDialogBuilder.setTitle(title);
        alertDialogBuilder.setMessage(message);
        alertDialogBuilder.setCancelable(false);
        alertDialogBuilder.setPositiveButton(activity.getResources().getString(R.string.ok), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                dialog.dismiss();
                activity.finish();

            }
        });
        alertDialogBuilder.show();

    }

    public static boolean isViewFabButtonClickedOnce(Context context) {
//        String data = getDataFromPreferences(context, SpotLightUtils.VIEW_RESUME_FAB_CLICKED_ONCE);
//        if (!data.isEmpty() && Boolean.parseBoolean(data)) {
//            return true;
//        }
        return false;
    }

//    public static boolean isSendFabButtonClickedOnce(Context context) {
//        String data = getDataFromPreferences(context, SpotLightUtils.SEND_RESUME_FAB_CLICKED_ONCE);
//        if (!data.isEmpty() && Boolean.parseBoolean(data)) {
//            return true;
//        }
//        return false;
//    }
//
//    public static boolean isThemeChooserClickedOnce(Context context) {
//        String data = getDataFromPreferences(context, SpotLightUtils.THEME_CHOOSER_VIEW_CLICKED_ONCE);
//        if (!data.isEmpty() && Boolean.parseBoolean(data)) {
//            return true;
//        }
//        return false;
//    }

//    public static boolean isEmailViewClickedOnce(Context context) {
//        String data = getDataFromPreferences(context, SpotLightUtils.SEND_EMAIL_VIEW_CLICKED_ONCE);
//        if (!data.isEmpty() && Boolean.parseBoolean(data)) {
//            return true;
//        }
//        return false;
//    }
//
//    public static boolean isTemplateChooserClickedOnce(Context context) {
//        String data = getDataFromPreferences(context, SpotLightUtils.TEMPLATE_CHOOSER_CLICKED_ONCE);
//        if (!data.isEmpty() && Boolean.parseBoolean(data)) {
//            return true;
//        }
//        return false;
//    }
//
//    public static boolean isCoverLetterClickedOnce(Context context) {
//        String data = getDataFromPreferences(context, SpotLightUtils.PERSONAL_INFO_CLICKED_ONCE);
//        if (!data.isEmpty() && Boolean.parseBoolean(data)) {
//            return true;
//        }
//        return false;
//    }

    public static boolean isEmailValid(Context context, String email) {
        boolean isValid = false;

        String expression = "^[\\w\\.-]+@([\\w\\-]+\\.)+[A-Z]{2,4}$";
        CharSequence inputStr = email;

        Pattern pattern = Pattern.compile(expression, Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(inputStr);
        if (matcher.matches()) {
            isValid = true;
        } else {
            AppUtils.showAlertDialog(context,
                    context.getResources().getString(R.string.alert),
                    context.getResources().getString(R.string.include_email));

        }
        return isValid;
    }

    public static boolean isMultiPageResumeEnabled(Context context) {

        String check = AppUtils.getDataFromPreferences(context, AppConstants.SINGLE_PAGE_RESUME_ENABLED);
        if (Boolean.parseBoolean(check)) {
            return false;
        }
        return true;

    }

    public static boolean isMultiPageLetterEnabled(Context context) {

        String check = AppUtils.getDataFromPreferences(context, AppConstants.SINGLE_PAGE_LETTER_ENABLED);
        if (Boolean.parseBoolean(check)) {
            return false;
        }
        return true;

    }

    public static void printAppSettings() {

        showLogBuildConfig("APP_FLAVOR", BuildConfig.FLAVOR + "");
        showLogBuildConfig("APP_APPLICATION_ID", BuildConfig.APPLICATION_ID + "");
        showLogBuildConfig("APP_BUILD_TYPE", BuildConfig.BUILD_TYPE + "");
        showLogBuildConfig("VERSION_CODE", BuildConfig.VERSION_CODE + "");
        showLogBuildConfig("APP_VERSION_CODE", BuildConfig.APP_VERSION_CODE + "");
        showLogBuildConfig("APP_VERSION_CODE", BuildConfig.VERSION_NAME + "");

    }


    /**
     * Get ISO 3166-1 alpha-2 country code for this device (or null if not available)
     *
     * @param context Context reference to get the TelephonyManager instance from
     * @return country code or null
     */
    public static String getUserCountry(Context context) {
        try {
            final TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
            final String simCountry;
            if (tm != null) {
                simCountry = tm.getSimCountryIso();
                if (simCountry != null && simCountry.length() == 2) { // SIM country code is available
                    return simCountry.toLowerCase(Locale.US);
                } else if (tm.getPhoneType() != TelephonyManager.PHONE_TYPE_CDMA) { // device is not 3G (would be unreliable)
                    String networkCountry = tm.getNetworkCountryIso();
                    if (networkCountry != null && networkCountry.length() == 2) { // network country code is available
                        return networkCountry.toLowerCase(Locale.US);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean isSendActivityOpenedTootTimes(Context context, int openTimes) {

        String savedTime = AppUtils.getDataFromPreferences(context, AppConstants.SEND_ACTIVITY_OPENED_TIME);
        if (savedTime.isEmpty()) {
            AppUtils.saveDataInPreferences(context, AppConstants.SEND_ACTIVITY_OPENED_TIME, "0");
        } else {
            if (Integer.parseInt(savedTime) >= openTimes) {
                return true;
            }
        }
        return false;
    }

    public static void setSendActivityIncrementor(Context context) {

        String savedTime = AppUtils.getDataFromPreferences(context, AppConstants.SEND_ACTIVITY_OPENED_TIME);
        if (savedTime.isEmpty()) {
            AppUtils.saveDataInPreferences(context, AppConstants.SEND_ACTIVITY_OPENED_TIME, "0");
        } else {
            int value = Integer.parseInt(savedTime) + 1;
            AppUtils.saveDataInPreferences(context, AppConstants.SEND_ACTIVITY_OPENED_TIME, String.valueOf(value));
        }


    }

    public static void getKeyHash(Context context) {
        try {
            @SuppressLint("PackageManagerGetSignatures") final PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), PackageManager.GET_SIGNATURES);
            for (android.content.pm.Signature signature : info.signatures) {
                final MessageDigest md = MessageDigest.getInstance("SHA");
                md.update(signature.toByteArray());
                final String hashKey = new String(Base64.encode(md.digest(), 0));
                Log.i("AppLog", "key:" + hashKey + "=");
            }
        } catch (Exception e) {
            Log.e("AppLog", "error:", e);
        }
    }

    public static int getRandomValueWithBound(int bound) {
        Random rand = new Random();
        return rand.nextInt(bound);
    }

    public static String getUserFullName(Context context) {

        String name = AppUtils.getDataFromPreferences(context, AppConstants.USER_NAME);
        if (name.equalsIgnoreCase(AppConstants.DEFAULT_NAME)) {
            return AppConstants.DEFAULT_NAME;
        } else {
            return name;
        }

    }

    public static String getUserEmail(Context context) {

        String name = AppUtils.getDataFromPreferences(context, AppConstants.USER_EMAIL);
        if (name.equalsIgnoreCase(AppConstants.DEFAULT_EMAIL)) {
            return AppConstants.DEFAULT_EMAIL;
        } else {
            return name;
        }

    }

    public static int autoScrollToPosition(Context context) {

        String position = AppUtils.getDataFromPreferences(context, AppConstants.SELECTED_TEMPLATE_POSITION);
        if (!position.isEmpty()) {
            return Integer.parseInt(position);
        } else {
            return 0;
        }

    }

    public static boolean checkIfDeviceIsTable(Context context) {

//        TelephonyManager manager = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
//
//        if (manager != null) {
//
//            if (manager.getPhoneType() == TelephonyManager.PHONE_TYPE_NONE) {
//
//                return true;
//
//            } else {
//
//                return false;
//
//            }
//        } else {
//
//            return false;
//
//        }

        Display display = ((Activity) context).getWindowManager().getDefaultDisplay();
        DisplayMetrics metrics = new DisplayMetrics();
        display.getMetrics(metrics);

        float widthInches = metrics.widthPixels / metrics.xdpi;
        float heightInches = metrics.heightPixels / metrics.ydpi;
        double diagonalInches = Math.sqrt(Math.pow(widthInches, 2) + Math.pow(heightInches, 2));
        return diagonalInches >= 7.0;

    }

    public static void resizeView(View view, int newWidth, int newHeight) {

        try {
            Constructor<? extends ViewGroup.LayoutParams> constructor = view.getLayoutParams().getClass().getDeclaredConstructor(int.class, int.class);
            view.setLayoutParams(constructor.newInstance(newWidth, newHeight));
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public static boolean isSpecialAppOfferEnabled(Context context) {

        String isBumperOffer = AppUtils.getDataFromPreferences(context, AppConstants.isFullVersionSpecialOffer);
        if (isBumperOffer.isEmpty()) {
            return false;
        } else {
            if (Boolean.parseBoolean(isBumperOffer)) {
                return true;
            } else {
                return false;
            }
        }
    }

    public static boolean isRewardDialogShown(Context context) {

        String value = AppUtils.getDataFromPreferences(context, AppConstants.IS_REWARD_SHOWN);
        if (value.isEmpty()) {
            return false;
        } else {
            if (Boolean.parseBoolean(value)) {
                return true;
            } else {
                return false;
            }
        }
    }

    public static void setProfileBitmap(Context context, ImageView userProfileImage) {

        String profileBitmapString = AppUtils.getDataFromPreferences(context, AppConstants.PROFILE_PIC_BITMAP);

        if (profileBitmapString.trim().isEmpty()) {
            userProfileImage.setImageResource(R.drawable.ic_default_profile);
            userProfileImage.setColorFilter(ContextCompat.getColor(context, R.color.light_grey));
        } else {
            Bitmap profileBitmap = FileUtils.stringToBitMap(profileBitmapString);

            userProfileImage.setImageBitmap(profileBitmap);
            userProfileImage.setColorFilter(null);
        }
    }

    public static void showLogoutAlertDialog(final Activity activity, String title, String message) {

        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(activity,
                R.style.MyHackerDialogTheme);
        alertDialogBuilder.setTitle(title);
        alertDialogBuilder.setMessage(message);
        alertDialogBuilder.setCancelable(false);
        alertDialogBuilder.setPositiveButton(activity.getResources().getString(R.string.ok), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                activity.finish();

            }
        });
        alertDialogBuilder.show();

    }


    public static void logFirebaseNoFatalException(Exception ex) {

        if (BuildConfig.PLAYSTORE_MODE) {

//            Crashlytics.logException(ex);
            FirebaseCrashlytics.getInstance().recordException(ex);

        }

    }

    public static void reportFirebaseCrash(Throwable throwable) {

        if (BuildConfig.PLAYSTORE_MODE) {
//            Crashlytics.logException(throwable);
            FirebaseCrashlytics.getInstance().recordException(throwable);

        }

    }

    public static boolean isWaterMarkEnabled(Context context) {

        boolean wMarkEnabled = true;
        String boolValue = AppUtils.getDataFromPreferences(context, AppConstants.isShowWaterMark);
        if (!boolValue.isEmpty()) {
            if (!Boolean.parseBoolean(boolValue)) {
                wMarkEnabled = false;
            }
        }
        return wMarkEnabled;
    }

    public static boolean isAppAlreadyUsedOnce(Context context) {

        return Boolean.parseBoolean(AppUtils.getDataFromPreferences(context, AppConstants.IS_APP_USED_ONCE));

    }


    public static boolean isCountryPoor(Context context) {

        String userCountryIso = AppUtils.getUserCountry(context);
        if (userCountryIso != null && !userCountryIso.isEmpty()) {
            String poorCountryArray = AppUtils.getDataFromPreferences(context, AppConstants.poor);
            if (poorCountryArray != null && !poorCountryArray.isEmpty()) {

                try {
                    poorCountryArray = poorCountryArray.substring(1, poorCountryArray.length() - 1);
                    JSONArray jsonArray = new JSONArray(poorCountryArray);
                    for (int i = 0; i < jsonArray.length(); i++) {
                        String countryCode = jsonArray.getString(i);
                        if (countryCode.toUpperCase().equalsIgnoreCase(userCountryIso)) {
                            return true;
                        }
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }

            }

        }

        return false;

    }


    public static boolean isAppRatedOnce(Context context) {

        String is_rated = AppUtils.getDataFromPreferences(context, AppConstants.IS_USER_RATED_APP_TO_PLAYSTORE);
        if (Boolean.parseBoolean(is_rated)) {
            return true;
        }
        return false;
    }


    public static boolean isShowcaseShowDone(Context context) {

        String isHomeShowcaseDone = AppUtils.getDataFromPreferences(context, ShowCaseConstants.HOME_SHOWCASE_DONE);
        String isPreviewShowcaseDone = AppUtils.getDataFromPreferences(context, ShowCaseConstants.PREVIEW_SHOWCASE_DONE);
//        String isSendShowcaseDone = AppUtils.getDataFromPreferences(context, ShowCaseConstants.SEND_SHOWCASE_DONE);

        if (Boolean.parseBoolean(isHomeShowcaseDone) &&
                Boolean.parseBoolean(isPreviewShowcaseDone)
//                && Boolean.parseBoolean(isSendShowcaseDone)
        ) {
            return true;
        }
        return false;

    }

    public static boolean isRewardedAdsEnabled(Context context) {
        String value = AppUtils.getDataFromPreferences(context, AppConstants.SHOW_REWARDED_SETTINGS);
        if (value == null || value.isEmpty()) {
            return true;
        } else {
            if (Boolean.parseBoolean(value)) {
                return true;
            } else {
                return false;
            }
        }
    }

    public static boolean isBeta(Context context) {
        String value = AppUtils.getDataFromPreferences(context, AppConstants.IS_BETA);
        if (value == null || value.isEmpty()) {
            return false;
        } else {
            if (Boolean.parseBoolean(value)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isApInstalin(Context context) {
        String value = AppUtils.getDataFromPreferences(context, AppConstants.isadinstaLn);
        if (value == null || value.isEmpty()) {
            return false;
        } else {
            if (Boolean.parseBoolean(value)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isRatingBannerForPoorCountries(Context context) {
        String value = AppUtils.getDataFromPreferences(context, AppConstants.RATING_BANNER);
        if (value == null || value.isEmpty()) {
            return false;
        } else {
            if (Boolean.parseBoolean(value)) {
                return true;
            }
        }
        return false;
    }


    public static String getRewardedAdsVideoTutorialUrl(Context context) {
        if (AppUtils.isApInstalin(context)) {
            return AppConstants.REWARDED_VIDEO_INSTALIN_LINK;
        }
        String value = AppUtils.getDataFromPreferences(context, AppConstants.SHOW_REWARDED_URL);
        if (value == null || value.isEmpty()) {
            return AppConstants.REWARDED_VIDEO_INSTALIN_LINK;
        } else {
            return value;
        }
    }

    public static int getFreeCounterFromRemote(Context context) {
        try {
            String value = AppUtils.getDataFromPreferences(context, AppConstants.GET_FREE_COUNTER_REMOTE);
            if (!value.isEmpty()) {
                return Integer.parseInt(value);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return 0;
    }

    public static int getFreeCounterFromLocal(Context context) {
        try {
            String value = AppUtils.getDataFromPreferences(context, AppConstants.GET_FREE_COUNTER_LOCAL);
            if (!value.isEmpty()) {
                return Integer.parseInt(value);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return 0;
    }

    public static int getViAdWatchCounterFromRemote(Context context) {
        // todo @read counter start from 0 so, 1 it means counter should run 2 times
        int defaultValue = 1;
        try {
            String value = AppUtils.getDataFromPreferences(context, AppConstants.GET_VAD_WATCH_COUNTER);
            if (!value.isEmpty()) {
                if (Integer.parseInt(value) > 0) {
                    return Integer.parseInt(value);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return defaultValue;
    }

    public static boolean checkIfDeviceIsTablet(Context context) {

        return context.getResources().getBoolean(R.bool.isTablet);

    }

    public static boolean checkIfDeviceIsTablets(Context context) {

//        TelephonyManager manager = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
//
//        if (manager != null) {
//
//            if (manager.getPhoneType() == TelephonyManager.PHONE_TYPE_NONE) {
//
//                return true;
//
//            } else {
//
//                return false;
//
//            }
//        } else {
//
//            return false;
//
//        }

        Display display = ((Activity) context).getWindowManager().getDefaultDisplay();
        DisplayMetrics metrics = new DisplayMetrics();
        display.getMetrics(metrics);

        float widthInches = metrics.widthPixels / metrics.xdpi;
        float heightInches = metrics.heightPixels / metrics.ydpi;
        double diagonalInches = Math.sqrt(Math.pow(widthInches, 2) + Math.pow(heightInches, 2));
        return diagonalInches >= 7.0;

    }

    public static void printFeature(Context context, String uri, String fileName) {
        if (Build.VERSION.SDK_INT > 18) {
            PrintManager printManager = (PrintManager) context.getSystemService(Context.PRINT_SERVICE);
            try {
                PrintDocumentAdapter printAdapter = new PdfDocumentAdapter(
                        context, uri, fileName);
                PrintAttributes.Builder builder = new PrintAttributes.Builder();
                builder.setMediaSize(PrintAttributes.MediaSize.ISO_A4);
//                            builder.setMediaSize(PrintAttributes.MediaSize.UNKNOWN_PORTRAIT);
                printManager.print("Print Document", printAdapter, builder.build());
            } catch (Exception e) {
                e.printStackTrace();
                AppUtils.showLog("", e.getLocalizedMessage() + "");
            }
        }
    }


    public static ArrayList<String> getTemplateList(Context context) {

        ArrayList<String> list = new ArrayList<>();
        String val = AppUtils.getDataFromPreferences(context, AppConstants.tList);
        if (val != null && !val.isEmpty()) {

            try {
                val = val.substring(1, val.length() - 1);
                JSONArray jsonArray = new JSONArray(val);
                for (int i = 0; i < jsonArray.length(); i++) {
                    String token = jsonArray.getString(i);
                    list.add(token);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

        }

        return list;
    }

}
