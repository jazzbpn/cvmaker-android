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
        if (activity == null) {
            return "";
        }
        return HackableUtilities.detectHackerAppInfo(activity);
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