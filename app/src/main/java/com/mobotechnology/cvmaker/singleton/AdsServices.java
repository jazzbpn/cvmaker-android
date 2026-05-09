package com.mobotechnology.cvmaker.singleton;

import android.annotation.SuppressLint;
import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
//import android.support.annotation.Nullable;
import android.util.Log;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.constants.FirebaseConstants;

/**
 * Created by bpn on 1/28/18.
 */

@SuppressLint("Registered")
public class AdsServices extends Service {

    private static final String TAG = AdsServices.class.getSimpleName();
    private ValueEventListener showAdsValueListener;
    private ValueEventListener showAdsValueListenerBanner;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return super.onStartCommand(intent, flags, startId);
    }

    @Override
    public void onCreate() {
        super.onCreate();

        /** By Default the show ads should be false  */

        String isShowingAds = AppUtils.getDataFromPreferences(this, AppConstants.IS_SHOW_ADS);
        if (isShowingAds.isEmpty() || isShowingAds.equalsIgnoreCase("null")) {
            AppUtils.saveDataInPreferences(AdsServices.this, AppConstants.IS_SHOW_ADS, true + "");
        }

        String isShowingAdsBanner = AppUtils.getDataFromPreferences(this, AppConstants.IS_SHOW_ADS_BANNER);
        if (isShowingAdsBanner.isEmpty() || isShowingAdsBanner.equalsIgnoreCase("null")) {
            AppUtils.saveDataInPreferences(AdsServices.this, AppConstants.IS_SHOW_ADS_BANNER, true + "");
        }

        listenForFirebaseToShowAds();
        listenForFirebaseToShowAdsBanner();
    }


    private void listenForFirebaseToShowAds() {

        try {
            showAdsValueListener = new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    Boolean isShowAds = dataSnapshot.getValue(Boolean.class);

                    if (isShowAds != null) {
                        AppUtils.saveDataInPreferences(AdsServices.this, AppConstants.IS_SHOW_ADS, isShowAds + "");
                    }

                }

                @Override
                public void onCancelled(DatabaseError databaseError) {
                    Log.w(TAG, "loadPost:onCancelled", databaseError.toException());
                }
            };
            AppSingleton.getInstance().getFireBaseDatabaseSettingsReference()
                    .child(FirebaseConstants.SHOW_ADS)
                    .addValueEventListener(showAdsValueListener);
        } catch (Exception ex) {
            ex.printStackTrace();
        }


    }

    private void listenForFirebaseToShowAdsBanner() {

        try {
            showAdsValueListenerBanner = new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    Boolean isShowAds = dataSnapshot.getValue(Boolean.class);

                    if (isShowAds != null) {
                        AppUtils.saveDataInPreferences(AdsServices.this, AppConstants.IS_SHOW_ADS_BANNER, isShowAds + "");
                    }

                }

                @Override
                public void onCancelled(DatabaseError databaseError) {
                    Log.w(TAG, "loadPost:onCancelled", databaseError.toException());
                }
            };
            AppSingleton.getInstance().getFireBaseDatabaseSettingsReference()
                    .child(FirebaseConstants.SHOW_ADS_BANNER)
                    .addValueEventListener(showAdsValueListenerBanner);
        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }


    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        AppSingleton.getInstance().getFireBaseDatabaseSettingsReference().removeEventListener(showAdsValueListener);
        AppSingleton.getInstance().getFireBaseDatabaseSettingsReference().removeEventListener(showAdsValueListenerBanner);

    }
}
