package com.mobotechnology.cvmaker.app_utils.hack_utils;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.AsyncTask;

import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.AppUtils;

import org.json.JSONArray;

import java.util.List;

public class DetectHackerAppNameAsyncTask extends AsyncTask<Void, Void, String> {

    private OnFetchFinishedListener listener;

    public interface OnFetchFinishedListener {
        void onFetchFinished(String result);
    }

    @SuppressLint("StaticFieldLeak")
    private Activity activity;

    public DetectHackerAppNameAsyncTask(Activity activity, OnFetchFinishedListener listener) {
        this.activity = activity;
        this.listener = listener;
    }

    @Override
    protected String doInBackground(Void... voids) {

        String appName = "";
        try {

            String hackableAppsString = AppUtils.getDataFromPreferences(activity, AppConstants.HACKER_APPS);
            if (hackableAppsString != null && !hackableAppsString.isEmpty()) {
                hackableAppsString = hackableAppsString.substring(1, hackableAppsString.length() - 1);

                final PackageManager pm = activity.getApplicationContext().getPackageManager();
                List<ApplicationInfo> packages = pm
                        .getInstalledApplications(PackageManager.GET_META_DATA);
                for (ApplicationInfo packageInfo : packages) {
                    String packageName = packageInfo.packageName;
//                    appName = (String) pm.getApplicationLabel(packageInfo);
//                      TODO @read WORST RELEASE MISTAKE WHICH DECREASE THE REVENUE BY 50%

                    try {
                        JSONArray jsonArray = new JSONArray(hackableAppsString);
                        for (int i = 0; i < jsonArray.length(); i++) {
                            String packageNameString = jsonArray.getString(i);
                            if (packageName.contains(packageNameString)) {

                                appName = (String) pm.getApplicationLabel(packageInfo);
                                return appName + HackConstants.SPLITTER + packageNameString;

                            }

                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }


        return appName;
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
    }

    @Override
    protected void onPostExecute(String s) {
        super.onPostExecute(s);
        listener.onFetchFinished(s);
    }

}