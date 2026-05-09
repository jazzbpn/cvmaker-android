package com.mobotechnology.cvmaker.app_services;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.AsyncTask;

import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.database.MySQLiteAdapter;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.Target;

import java.util.ArrayList;

/**
 * Created by bpn on 6/3/16.
 */
public class TempDownloaderService extends AsyncTask<String, Integer, Boolean> {

    private String TAG = TempDownloaderService.class.getSimpleName();
    private Context context;

    public TempDownloaderService(Context context) {
        this.context = context;
    }


    @Override
    protected void onPreExecute() {
    }

    @Override
    protected Boolean doInBackground(String... params) {
        loadAndSaveTemplatesToDB(context);
        return true;
    }


    @Override
    protected void onPostExecute(Boolean result) {
        super.onPostExecute(result);
    }


    private void loadAndSaveTemplatesToDB(Context context) {
        context = context.getApplicationContext();

        ArrayList<String> arrayList = AppUtils.getTemplateList(context);
        if (MySQLiteAdapter.getSavedBitmapsCount() != arrayList.size()) {

            if (!arrayList.isEmpty()) {
                Target target;
                for (int i = 0; i < arrayList.size(); i++) {
                    Bitmap savedBitmap = MySQLiteAdapter.checkAndGetBitmapExists(i + "");
                    if (savedBitmap == null) {

                        int position = i;
                        int urlImageName = position + 1;
                        String url = AppConstants.fStorageBaseUrl() + urlImageName + AppConstants.alt + arrayList.get(position);
                        target = new Target() {
                            @Override
                            public void onBitmapLoaded(Bitmap bitmap, Picasso.LoadedFrom from) {
                                AppUtils.showLog("LOOK-->  ", "onBitmapLoaded and inserted at: " + position);
                                MySQLiteAdapter.insertImageToTable(position + "", bitmap);
                            }

                            @Override
                            public void onBitmapFailed(Drawable errorDrawable) {
                                AppUtils.showLog("LOOK-->  ", "onBitmapFailed");
                            }

                            @Override
                            public void onPrepareLoad(Drawable placeHolderDrawable) {
                                AppUtils.showLog("LOOK-->  ", "onPrepareLoad");
                            }
                        };

                        Picasso.with(context) // TODO OUT OF MEMORY ERROR
                                .load(url)
                                .resize(260, 340)
                                .into(target);

                    }
                }
            }

        }
    }


}
