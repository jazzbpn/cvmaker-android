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
import java.util.ArrayList;
import java.util.List;

/**
 * Created by bpn on 2/5/18.
 */

public class HackableUtilities {

    // TODO @read IF OFFLINE No need to handle offline because is user uninstall app that folder_name of that app deleted"
    public static boolean isHackerAppInstalledOfflineCheck(Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return false;
        }
        try {
            final PackageManager pm = activity.getApplicationContext().getPackageManager();
            List<ApplicationInfo> packages = pm.getInstalledApplications(PackageManager.GET_META_DATA);
            if (packages == null) {
                return false;
            }
            for (ApplicationInfo packageInfo : packages) {
                if (packageInfo == null || packageInfo.packageName == null) {
                    continue;
                }
                String packageName = packageInfo.packageName;
                String appName = (String) pm.getApplicationLabel(packageInfo);
                if (appName == null) {
                    appName = packageName;
                }

                // TODO always search for hacker app and add to this list
                if (packageName.contains("cc.madkite.freedom")
                        || packageName.contains("madkite.freedom")
                        || packageName.contains("com.android.vending.billing.InAppBillingService.COIN")
                        || packageName.contains("com.android.vending.billing.InAppBillingService.CLON")
                        || packageName.contains("com.android.vending.billing.InAppBillingService.CRAC")
                        || packageName.contains("com.android.vending.billing.InAppBillingService.LOCK")
                        || packageName.contains("com.android.vending.billing.InAppBillingService.LACK")
                        || packageName.contains("com.android.vending.billing.InAppBillingService.LUCK")
                        || packageName.contains("com.dimonvideo.luckypatcher")
                        || packageName.contains("luckypatcher")
                        || packageName.contains("apps.zhasik007.hack")
                        || packageName.contains("com.leo.playcard")
                        || packageName.contains("com.appsara.app")
                        || packageName.contains("com.android.vending.billing.InAppBillingService")
                ) {
                    if (!activity.isFinishing()) {
                        AppUtils.showAlertDialogAndCloseApp(activity,
                                activity.getResources().getString(R.string.uninstall) + ": " + appName + " !!",
                                activity.getResources().getString(R.string.hackerAppDected) +
                                        " " + appName.toUpperCase() + "(" + packageName + ")" + "."
                                        + " " + activity.getResources().getString(R.string.unstallAndTry));
                    }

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
        if (activity == null || activity.isFinishing()) {
            return false;
        }
        try {
            if (AppUtils.isNetworkConnected(activity)) {

                /** @read Rare Case: Network connected but hacker app array is empty case
                 * If network is connected but saved backableAppsStrings is empty then check offline hacker apps
                 * */
                String hackableAppsString = AppUtils.getDataFromPreferences(activity, AppConstants.HACKER_APPS);
                if (hackableAppsString == null || hackableAppsString.trim().isEmpty()) {
                    return isHackerAppInstalledOfflineCheck(activity);
                }

                if (appName != null && !appName.trim().isEmpty()) {
                    if (!activity.isFinishing()) {
                        AppUtils.showAlertDialogAndCloseApp(activity,
                                activity.getResources().getString(R.string.uninstall) + ": " + appName + " !!",
                                activity.getResources().getString(R.string.hackerAppDected) + " " + appName.toUpperCase() + "(" + hackerAppPackageName + ")" + "."
                                        + " " + activity.getResources().getString(R.string.unstallAndTry));
                    }
                    return true;
                } else {
                    return isHackerAppInstalledOfflineCheck(activity);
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
        String info = detectHackerAppInfo(activity);
        if (info != null && !info.isEmpty()) {
            String[] parts = info.split(HackConstants.SPLITTER);
            if (parts.length > 0) {
                return parts[0];
            }
        }
        return "";
    }

    public static String detectHackerAppInfo(Activity activity) {
        if (activity == null) {
            return "";
        }
        String hackableAppsString = AppUtils.getDataFromPreferences(activity, AppConstants.HACKER_APPS);
        if (hackableAppsString != null && !hackableAppsString.trim().isEmpty()) {
            List<String> targetPackageList = parseHackerAppsList(hackableAppsString);
            if (targetPackageList.isEmpty()) {
                return "";
            }

            try {
                final PackageManager pm = activity.getApplicationContext().getPackageManager();
                List<ApplicationInfo> packages = pm.getInstalledApplications(PackageManager.GET_META_DATA);
                if (packages == null) {
                    return "";
                }
                for (ApplicationInfo packageInfo : packages) {
                    if (packageInfo == null || packageInfo.packageName == null) {
                        continue;
                    }
                    String packageName = packageInfo.packageName;
                    for (String targetPkg : targetPackageList) {
                        if (!targetPkg.isEmpty() && packageName.contains(targetPkg)) {
                            String appName = (String) pm.getApplicationLabel(packageInfo);
                            if (appName == null) {
                                appName = packageName;
                            }
                            return appName + HackConstants.SPLITTER + targetPkg;
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return "";
    }

    private static List<String> parseHackerAppsList(String hackableAppsString) {
        List<String> result = new ArrayList<>();
        if (hackableAppsString == null || hackableAppsString.trim().isEmpty()) {
            return result;
        }
        String raw = hackableAppsString.trim();
        try {
            String jsonStr = raw;
            if (!jsonStr.startsWith("[")) {
                jsonStr = "[" + jsonStr + "]";
            }
            JSONArray jsonArray = new JSONArray(jsonStr);
            for (int i = 0; i < jsonArray.length(); i++) {
                String pkg = jsonArray.optString(i, "").trim();
                if (!pkg.isEmpty()) {
                    result.add(pkg);
                }
            }
        } catch (Exception e) {
            String sanitized = raw.replaceAll("[\\[\\]\"]", "");
            String[] parts = sanitized.split(",");
            for (String part : parts) {
                String pkg = part.trim();
                if (!pkg.isEmpty()) {
                    result.add(pkg);
                }
            }
        }
        return result;
    }

    public static int detectTotalAppInstalled(Activity activity) {
        if (activity == null) {
            return 0;
        }
        try {
            final PackageManager pm = activity.getApplicationContext().getPackageManager();
            List<ApplicationInfo> packages = pm.getInstalledApplications(PackageManager.GET_META_DATA);
            return packages != null ? packages.size() : 0;
        } catch (Exception ex) {
            ex.printStackTrace();
            return 0;
        }
    }

    public static boolean isDeviceRooted(Activity activity) {
        boolean isRooted = checkRootMethod1() || checkRootMethod2() || checkRootMethod3();
        if (isRooted && activity != null && !activity.isFinishing()) {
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
            try {
                if (new File(path).exists()) return true;
            } catch (Exception ignored) {
            }
        }
        return false;
    }

    private static boolean checkRootMethod3() {
        Process process = null;
        try {
            process = Runtime.getRuntime().exec(new String[]{"/system/xbin/which", "su"});
            BufferedReader in = new BufferedReader(new InputStreamReader(process.getInputStream()));
            if (in.readLine() != null) return true;
        } catch (Throwable t) {
            // ignore
        } finally {
            if (process != null) process.destroy();
        }
        try {
            process = Runtime.getRuntime().exec(new String[]{"/system/bin/which", "su"});
            BufferedReader in = new BufferedReader(new InputStreamReader(process.getInputStream()));
            if (in.readLine() != null) return true;
        } catch (Throwable t) {
            // ignore
        } finally {
            if (process != null) process.destroy();
        }
        return false;
    }

    public static boolean isHackableFlagIsTrue(Context context) {
        if (context == null) {
            return false;
        }
        try {
            String isHackable = AppUtils.getDataFromPreferences(context, AppConstants.isHackable);
            if (isHackable == null || isHackable.trim().isEmpty() || isHackable.equalsIgnoreCase("null")) {
                AppUtils.saveDataInPreferences(context, AppConstants.isHackable, "false");
                return false;
            } else {
                return Boolean.parseBoolean(isHackable);
            }
        } catch (Exception ex) {
            return false;
        }
    }
}

