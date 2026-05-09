package com.mobotechnology.cvmaker.app_utils.hack_utils;

import android.app.Activity;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;

import org.json.JSONArray;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.List;

/**
 * Created by bpn on 2/5/18.
 */

public class HackableUtilities {

    // TODO @read IF OFFLINE No need to handle offline because is user uninstall app that folder_name of that app deleted"
    public static boolean isHackerAppInstalledOfflineCheck(Activity activity) {
        try {
            final PackageManager pm = activity.getApplicationContext().getPackageManager();
            List<ApplicationInfo> packages = pm
                    .getInstalledApplications(PackageManager.GET_META_DATA);
            for (ApplicationInfo packageInfo : packages) {
                String packageName = packageInfo.packageName;
                String appName = (String) pm.getApplicationLabel(packageInfo);

                // TODO always search for hacker app and add to this list
                if (packageName.contains("cc.madkite.freedom")
                        || packageName.contains("madkite.freedom")
                        || packageName.contains("com.android.vending.billing.InAppBillingService.COIN")
                        || packageName.contains("com.android.vending.billing.InAppBillingService.CLON")
                        || packageName.contains("com.android.vending.billing.InAppBillingService.CRAC")
                        || packageName.contains("com.android.vending.billing.InAppBillingService.LOCK")
                        || packageName.contains("com.android.vending.billing. InAppBillingService.LACK")
                        || packageName.contains("com.android.vending.billing.InAppBillingService.LUCK")
                        || packageName.contains("com.dimonvideo.luckypatcher")
                        || packageName.contains("luckypatcher")
                        || packageName.contains("apps.zhasik007.hack")
                        || packageName.contains("com.leo.playcard")
                        || packageName.contains("com.appsara.app")
                        || packageName.contains("vending.billing.InAppBillingService")
                ) {
                    AppUtils.showAlertDialogAndCloseApp(activity,
                            activity.getResources().getString(R.string.uninstall) + ": " + appName + " !!",
                            activity.getResources().getString(R.string.hackerAppDected) +
                                    " " + appName.toUpperCase() + "(" + packageName + ")" + "."
                                    + " " + activity.getResources().getString(R.string.unstallAndTry));

                    return true;
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }

    // TODO message dialog for hacker app installed
    // TODO message for rooted device unable to purchase app

    public static boolean isHackerAppInstalled(Activity activity, String appName, String hackerAppPackageName) {

        try {
            if (AppUtils.isNetworkConnected(activity)) {

                /** @read Rare Case: Network connected but hacker app array is empty case
                 * If network is connected but saved backableAppsStrings is empty then check offline hacker apps
                 * */
                String hackableAppsString = AppUtils.getDataFromPreferences(activity, AppConstants.HACKER_APPS);
                if (hackableAppsString == null || hackableAppsString.isEmpty()) {
                    return isHackerAppInstalledOfflineCheck(activity);
                }

                if (!appName.equalsIgnoreCase("")) {

                    AppUtils.showAlertDialogAndCloseApp(activity,
                            activity.getResources().getString(R.string.uninstall) + ": " + appName + " !!",
                            activity.getResources().getString(R.string.hackerAppDected) + " " + appName.toUpperCase() + "(" + hackerAppPackageName + ")" + "."
                                    + " " + activity.getResources().getString(R.string.unstallAndTry));
                    return true;
                } else {
                    return false;
                }


            } else {
                return isHackerAppInstalledOfflineCheck(activity);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }

    public static String detectHackerAppName(Activity activity) {


        String hackableAppsString = AppUtils.getDataFromPreferences(activity, AppConstants.HACKER_APPS);
        if (hackableAppsString != null && !hackableAppsString.isEmpty()) {
            hackableAppsString = hackableAppsString.substring(1, hackableAppsString.length() - 1);

            final PackageManager pm = activity.getApplicationContext().getPackageManager();
            List<ApplicationInfo> packages = pm
                    .getInstalledApplications(PackageManager.GET_META_DATA);
            for (ApplicationInfo packageInfo : packages) {
                String packageName = packageInfo.packageName;
                String appName = (String) pm.getApplicationLabel(packageInfo);

                try {
                    JSONArray jsonArray = new JSONArray(hackableAppsString);
                    for (int i = 0; i < jsonArray.length(); i++) {
                        String packageNameString = jsonArray.getString(i);
                        if (packageName.contains(packageNameString)) {

                            return appName;

                        }

                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

        }


        return "";

    }

    public static int detectTotalAppInstalled(Activity activity) {
        final PackageManager pm = activity.getApplicationContext().getPackageManager();
        List<ApplicationInfo> packages = pm
                .getInstalledApplications(PackageManager.GET_META_DATA);
        return packages.size();
    }

    public static boolean isDeviceRooted(Activity activity) {
        boolean isRooted = checkRootMethod1() || checkRootMethod2() || checkRootMethod3();
        if (isRooted) {
            AppUtils.showAlertDialogAndCloseApp(activity, "SYSTEM WARNING!!",
                    "ROOTED device detected!! Please try on NON-ROOTED device.");
        }
        return isRooted;
    }

    private static boolean checkRootMethod1() {
        String buildTags = android.os.Build.TAGS;
        return buildTags != null && buildTags.contains("test-keys");
    }

    private static boolean checkRootMethod2() {
        String[] paths = {"/system/app/Superuser.apk", "/sbin/su", "/system/bin/su", "/system/xbin/su",
                "/data/local/xbin/su", "/data/local/bin/su", "/system/sd/xbin/su",
                "/system/bin/failsafe/su", "/data/local/su", "/su/bin/su"};
        for (String path : paths) {
            if (new File(path).exists()) return true;
        }
        return false;
    }

    private static boolean checkRootMethod3() {
        Process process = null;
        try {
            process = Runtime.getRuntime().exec(new String[]{"/system/xbin/which", "su"});
            BufferedReader in = new BufferedReader(new InputStreamReader(process.getInputStream()));
            if (in.readLine() != null) return true;
            return false;
        } catch (Throwable t) {
            return false;
        } finally {
            if (process != null) process.destroy();
        }
    }

    public static boolean isHackableFlagIsTrue(Context context) {

        try {
            String isHackable = AppUtils.getDataFromPreferences(context, AppConstants.isHackable);
            if (isHackable.isEmpty() || isHackable.equals("null")) {
//                AppUtils.saveDataInPreferences(context, AppConstants.isHackable, "true");
                AppUtils.saveDataInPreferences(context, AppConstants.isHackable, "false");
                return false;
            } else {
                return Boolean.parseBoolean(isHackable);
            }
        } catch (Exception ex) {
            return true;
        }

    }


}

