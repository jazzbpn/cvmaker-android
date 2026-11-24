package com.mobotechnology.cvmaker.singleton;

import com.mobotechnology.cvmaker.app_utils.SystemBars;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleObserver;
import androidx.lifecycle.OnLifecycleEvent;
import androidx.lifecycle.ProcessLifecycleOwner;
import androidx.multidex.MultiDex;

//import com.facebook.ads.AudienceNetworkAds;
//import com.facebook.appevents.AppEventsLogger;
import com.google.android.ads.nativetemplates.NativeTemplateStyle;
import com.google.android.ads.nativetemplates.TemplateView;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.appopen.AppOpenAd;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.nativead.NativeAd;
import com.google.android.gms.ads.nativead.NativeAdOptions;
import com.google.android.ump.ConsentDebugSettings;
import com.google.android.ump.ConsentForm;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.UserMessagingPlatform;
import com.google.firebase.FirebaseApp;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.mobotechnology.cvmaker.BuildConfig;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.SkuUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.constants.FirebaseConstants;
import com.mobotechnology.cvmaker.app_utils.show_case.constants.ShowCaseConstants;
import com.mobotechnology.cvmaker.app_utils.show_case.utils.ShowCaseUtils;
import com.mobotechnology.cvmaker.app_utils.view_utils.AdsUtils;
import com.mobotechnology.cvmaker.database.MySQLiteAdapter;
import com.mobotechnology.cvmaker.singleton.utils.FireBaseDbConstants;

import java.util.Date;

//import io.fabric.sdk.android.Fabric;

//import androidx.coordinatorlayout.widget.CoordinatorLayout;
//import android.support.multidex.MultiDex;
//import com.crashlytics.android.Crashlytics;


public class AppSingleton extends Application implements
        Application.ActivityLifecycleCallbacks, LifecycleObserver {

    private static final String TAG = AppSingleton.class.getSimpleName();
    private static AppSingleton mInstance;

    private DatabaseReference signedUserDatabaseReference;
    private DatabaseReference settingsDatabaseReference;
    private DatabaseReference appReviewsDatabaseReference;
    private DatabaseReference videoTutorailDatabaseReference;

    private FirebaseAnalytics firebaseAnalytics;
    private static InterstitialAd mInterstitialAd;
    private static AdView adView;
    /**
     * static ads object always keep the references
     */

//    public static String APP_ADMOB_ID;
    public static String interstitialAdId;
    public static String bannerAdId;
    public static String rewarded_video;

    /**
     * Open Ads vars
     */
    private static String app_open_ads_id;
    private AppOpenAdManager appOpenAdManager;
    private Activity currentActivity;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        MultiDex.install(this);
    }


    @Override
    public void onCreate() {
        super.onCreate();
        mInstance = this;
        SystemBars.install(this); // Android 15+/SDK 36: keep screens clear of system bars and keyboard

        // TODO LEAK-CANARY Impl
//        if (BuildConfig.DEBUG) {
//
//            if (LeakCanary.isInAnalyzerProcess(this)) {
//                // This process is dedicated to LeakCanary for heap analysis.
//                // You should not init your app in this process.
//                return;
//            }
//            LeakCanary.install(this);
//
//        }

        initFirebaseAppAndFabric();

        initDatabase();
        initFireBaseDatabase();
        initFirebaseAnalytics();
        initializeMobileAds();


    }


    private void initFirebaseAppAndFabric() {
        FirebaseApp.initializeApp(this);
        if (BuildConfig.PLAYSTORE_MODE) {
            FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(true);
        }
    }


    /**
     * Init Firebase Analytics
     */
    private void initFirebaseAnalytics() {
        firebaseAnalytics = FirebaseAnalytics.getInstance(this);
    }

    /**
     * Init Firebase Database
     */
    private void initFireBaseDatabase() {

        FirebaseDatabase fireBaseSignedUserDbInstance = FirebaseDatabase.getInstance(FireBaseDbConstants.getSignedUserDataBaseUrl());
        fireBaseSignedUserDbInstance.setPersistenceEnabled(true);
        signedUserDatabaseReference = fireBaseSignedUserDbInstance.getReference();

        FirebaseDatabase fireBaseSettingsDbInstance = FirebaseDatabase.getInstance(FireBaseDbConstants.getAppSettingsDataBaseUrl());
        settingsDatabaseReference = fireBaseSettingsDbInstance.getReference(FirebaseConstants.FIREBASE_APP_VERSION);

        FirebaseDatabase fireBaseAppReviewDbInstance = FirebaseDatabase.getInstance(FireBaseDbConstants.getAppReviewDataBaseUrl());
        appReviewsDatabaseReference = fireBaseAppReviewDbInstance.getReference();

        FirebaseDatabase fireBaseVideoTutorialDbInstance = FirebaseDatabase.getInstance(FireBaseDbConstants.getTutorialDataBaseUrl());
        fireBaseVideoTutorialDbInstance.setPersistenceEnabled(true);
        videoTutorailDatabaseReference = fireBaseVideoTutorialDbInstance.getReference();

        AppUtils.showLog(TAG, "");

    }

    public DatabaseReference getFirebaseDatabaseSignedUserReference() {
        return signedUserDatabaseReference;
    }

    public DatabaseReference getFireBaseDatabaseSettingsReference() {
        return settingsDatabaseReference;
    }

    public DatabaseReference getFirebaseDatabaseAppReviewReference() {
        return appReviewsDatabaseReference;
    }

    public DatabaseReference getFirebaseDatabaseVideoTutorialReference() {
        return videoTutorailDatabaseReference;
    }


    /**
     * Get Firebase Analytics Instance
     */
    public FirebaseAnalytics getFirebaseAnalyticsInstance() {
        return firebaseAnalytics;
    }

    /**
     * Initialize MYSQLITE database
     */
    private void initDatabase() {

        MySQLiteAdapter helper = new MySQLiteAdapter(this);

    }




    /**
     * Getting app instance
     */
    public static synchronized AppSingleton getInstance() {
        return mInstance;
    }


    /**
     * Initializing mobile ads
     */
    private void initializeMobileAds() {
        this.registerActivityLifecycleCallbacks(this);
        setAdsIdsAccToFlavor();

        MobileAds.initialize(this, new OnInitializationCompleteListener() {
            @Override
            public void onInitializationComplete(InitializationStatus initializationStatus) {
                Log.i(TAG, "onInitializationComplete: " + initializationStatus);
                loadInterstitialAd();
            }
        });
        ProcessLifecycleOwner.get().getLifecycle().addObserver(this);
        appOpenAdManager = new AppOpenAdManager(app_open_ads_id);

    }

    // TODO
    // TODO Implement adaptive banner
    // TODO Inline adaptive banners ads in possible classes

    private void loadInterstitialAd() {
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(this, interstitialAdId, adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        // The mInterstitialAd reference will be null until
                        // an ad is loaded.
                        mInterstitialAd = interstitialAd;
                        Log.i(TAG, "onAdLoaded");
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        // Handle the error
                        Log.i(TAG, loadAdError.toString());
                        mInterstitialAd = null;
                    }
                });
    }

    private void interstitialAdsCallback() {
        mInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdClicked() {
                // Called when a click is recorded for an ad.
                Log.i(TAG, "Ad was clicked.");
            }

            @Override
            public void onAdDismissedFullScreenContent() {
                // Called when ad is dismissed.
                // Set the ad reference to null so you don't show the ad a second time.
                Log.i(TAG, "Ad dismissed fullscreen content.");
                mInterstitialAd = null;
                loadInterstitialAd();

            }

            @Override
            public void onAdFailedToShowFullScreenContent(AdError adError) {
                // Called when ad fails to show.
                Log.e(TAG, "Ad failed to show fullscreen content.");
                mInterstitialAd = null;
                loadInterstitialAd();

            }

            @Override
            public void onAdImpression() {
                // Called when an impression is recorded for an ad.
                Log.i(TAG, "Ad recorded an impression.");
            }

            @Override
            public void onAdShowedFullScreenContent() {
                // Called when ad is shown.
                Log.i(TAG, "Ad showed fullscreen content.");
            }
        });
    }

    /**
     * AdMob ADS_IDs According to the BUILD FLAVOR
     */
    private void setAdsIdsAccToFlavor() {

//        if (BuildConfig.DEBUG) {
//            APP_ADMOB_ID = "ca-app-pub-3940256099942544~3347511713"; /**  ONLY DEBUG MODE -- GOOGLE EX. ONE */
//        } else {
//            APP_ADMOB_ID = "ca-app-pub-9162944906946983~1561140091"; /**  Paid App ADMOB Id */
//        }
        interstitialAdId = "ca-app-pub-1830506164977974/1014863187";
        bannerAdId = "ca-app-pub-1830506164977974/3426555480";
        rewarded_video = "ca-app-pub-1830506164977974/4021435949";
        app_open_ads_id = "ca-app-pub-1830506164977974/2165444705";
        if (BuildConfig.DEBUG)
            app_open_ads_id = "ca-app-pub-3940256099942544/3419835294"; // @read testing only
        if (BuildConfig.DEBUG)
            interstitialAdId = "ca-app-pub-3940256099942544/1033173712";
    }

    /**
     * Show interestitial ads
     */
    public void showInterstitialAds(Activity activity) {
        AppUtils.showLog("ADMOB_CHECK", "showInterstitialAds");

        if (BuildConfig.PLAYSTORE_MODE) {

            if (SkuUtils.checkIfAlreadySubscribed(this))
                return;

            try {

                boolean isShowAds = Boolean.parseBoolean(AppUtils.getDataFromPreferences(AppSingleton.this, AppConstants.IS_SHOW_ADS));

                if (isShowAds) {

                    if (mInterstitialAd != null) {
                        mInterstitialAd.show(activity); // TODO issue: load only once
                        interstitialAdsCallback();
                    } else {
                        Log.i("TAG", "The interstitial ad wasn't ready yet.");
                    }

//                    mInterstitialAd.loadAd(new AdRequest.Builder().build());
//                    mInterstitialAd.setAdListener(new AdListener() {
//                        @Override
//                        public void onAdLoaded() {
//                            AppUtils.showLog("ADMOB_CHECK", "onAdLoaded");
//                            mInterstitialAd.show();
//                        }
//
//                        @Override
//                        public void onAdFailedToLoad(LoadAdError loadAdError) {
//                            super.onAdFailedToLoad(loadAdError);
//                            AppUtils.showLog("ADMOB_CHECK", loadAdError.toString() + "");
//
//                        }
//
////                        @Override
////                        public void onAdFailedToLoad(int i) {
////                            super.onAdFailedToLoad(i);
////                            AppUtils.showLog("ADMOB_CHECK", i + "");
////                        }
//                    });


                }

            } catch (Exception ex) {
                ex.printStackTrace();
            }

        }

    }

    /**
     * @use: check if interstitial ads is loaded before showing the dialog
     */
    public boolean isInterestitialAdsLoaded() {
        if (mInterstitialAd != null) {
//            return mInterstitialAd.isLoaded();
            return true;
        } else {
            return false;
        }
    }

    NativeAd mNativeAd;

    public void showBannedAd(final Context context, final CoordinatorLayout coordinatorLayout) {

        try {
            if (BuildConfig.PLAYSTORE_MODE) {

                if (SkuUtils.checkIfAlreadySubscribed(this))
                    return;

                String native_ads_id = "ca-app-pub-1830506164977974/3180650079";
                if (BuildConfig.DEBUG)
                    native_ads_id = "ca-app-pub-3940256099942544/2247696110";


                /** Get root view content */
                View rootView = ((Activity) context).getWindow().getDecorView().findViewById(android.R.id.content);

                /** Create frame layout using that root view  */
                FrameLayout rootLayout = (FrameLayout) rootView;

                /** AdView Framelayout */
                FrameLayout frameLayout = new FrameLayout(context);
                FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                params.gravity = Gravity.BOTTOM;
                frameLayout.setLayoutParams(params);


                AdLoader adLoader = new AdLoader.Builder(context, native_ads_id)
                        .forNativeAd(new NativeAd.OnNativeAdLoadedListener() {
                            @Override
                            public void onNativeAdLoaded(NativeAd nativeAd) {
                                AppUtils.showLog(TAG, "Ad: Native Ad Loaded");


//                        if (isDestroyed()) {
//                            nativeAd.destroy();
//                            AppUtils.showLog(TAG, "Ad: Native Ad Destroyed");
//                            return;
//                        }

                                mNativeAd = nativeAd;

                                View adViewNative = ((Activity) context).getLayoutInflater().inflate(R.layout.native_banner_layout, null);
                                adViewNative.setId(AdsUtils.FRAME_LAYOUT_ADVIEW_ID);
                                TemplateView template = adViewNative.findViewById(R.id.my_template);
                                template.setVisibility(View.GONE);
                                if (mNativeAd != null) {
                                    NativeTemplateStyle styles = new
                                            NativeTemplateStyle.Builder().build();


                                    template.setStyles(styles);
                                    template.setVisibility(View.VISIBLE);
                                    template.setNativeAd(mNativeAd);
                                    frameLayout.addView(adViewNative);
                                    rootLayout.addView(frameLayout);

                                    coordinatorLayout.setPadding(0, 0, 0, 310);

                                }

                            }
                        })

                        .withAdListener(new AdListener() {
                            @Override
                            public void onAdFailedToLoad(LoadAdError adError) {
                                // Handle the failure by logging, altering the UI, and so on.
                                AppUtils.showLog(TAG, "Ad: Native Ad Failed To Load");
                                mNativeAd = null;
                            }
                        })
                        .withNativeAdOptions(new NativeAdOptions.Builder()
                                .build())
                        .build();

                adLoader.loadAd(new AdRequest.Builder().build());


            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }

    /**
     * Show Banner ads
     */
    public void showBannedAdOld(final Context context, final CoordinatorLayout coordinatorLayout) {
        AppUtils.showLog("ADMOB_CHECK", "showBannedAd");

        if (BuildConfig.PLAYSTORE_MODE) {

            if (SkuUtils.checkIfAlreadySubscribed(this))
                return;

            try {

                boolean isShowAds = Boolean.parseBoolean(AppUtils.getDataFromPreferences(context, AppConstants.IS_SHOW_ADS_BANNER));

                if (isShowAds) {

                    /** Get root view content */
                    View rootView = ((Activity) context).getWindow().getDecorView().findViewById(android.R.id.content);

                    /** Create frame layout using that root view  */
                    FrameLayout rootLayout = (FrameLayout) rootView;

                    /** Create AdVIew */
                    adView = new AdView(context);
                    adView.setId(AdsUtils.FRAME_LAYOUT_ADVIEW_ID);
//                    adView.setAdSize(AdSize.SMART_BANNER);
                    if (BuildConfig.DEBUG)
                        bannerAdId = "ca-app-pub-3940256099942544/6300978111";
                    adView.setAdUnitId(bannerAdId);

                    /** AdView Framelayout */
                    FrameLayout frameLayout = new FrameLayout(context);
                    FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT);
                    params.gravity = Gravity.BOTTOM;
                    frameLayout.setLayoutParams(params);

                    /** Adding sub views to root views */
                    frameLayout.addView(adView);
                    rootLayout.addView(frameLayout);

                    AdSize adSize = getAdSize(frameLayout, context);
                    adView.setAdSize(adSize);

                    /** Load Ad Request and Ads Listener*/
                    adView.loadAd(new AdRequest.Builder().build());
                    adView.setAdListener(new AdListener() {
                        @Override
                        public void onAdLoaded() {
                            AppUtils.showLog("ADMOB_CHECK", "onAdLoaded");
//                            coordinatorLayout.setPadding(0, 0, 0, 140);
                            coordinatorLayout.setPadding(0, 0, 0, AdSize.FULL_BANNER.getHeightInPixels(context));
                        }

//                        @Override
//                        public void onAdFailedToLoad(int i) {
//                            super.onAdFailedToLoad(i);
//                            AppUtils.showLog("ADMOB_CHECK", i + "");
//                        }

                        @Override
                        public void onAdFailedToLoad(LoadAdError loadAdError) {
                            super.onAdFailedToLoad(loadAdError);
                            AppUtils.showLog("ADMOB_CHECK", loadAdError.toString() + "");

                        }
                    });


                } else {

                    AppUtils.showLog(TAG, "");

                }

            } catch (Exception ex) {
                ex.printStackTrace();
            }

        }

    }

    private AdSize getAdSize(FrameLayout adContainerView, Context context) {
        // Determine the screen width (less decorations) to use for the ad width.
        Display display = ((Activity) context).getWindow().getWindowManager().getDefaultDisplay();
        DisplayMetrics outMetrics = new DisplayMetrics();
        display.getMetrics(outMetrics);

        float density = outMetrics.density;

        float adWidthPixels = adContainerView.getWidth();

        // If the ad hasn't been laid out, default to the full screen width.
        if (adWidthPixels == 0) {
            adWidthPixels = outMetrics.widthPixels;
        }

        int adWidth = (int) (adWidthPixels / density);
        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(this, adWidth);
    }


    public void showInterestitialAdsAfterShowcaseEnds(Activity activity) {

        if (ShowCaseUtils.isShowCaseAlreadyShown(this, ShowCaseConstants.HOME_SHOWCASE_DONE) &&
                ShowCaseUtils.isShowCaseAlreadyShown(this, ShowCaseConstants.PREVIEW_SHOWCASE_DONE)
//                && ShowCaseUtils.isShowCaseAlreadyShown(this, ShowCaseConstants.SEND_SHOWCASE_DONE)
        ) {

            if (AppUtils.getRandomValueWithBound(3) == 1) {

                AppSingleton.getInstance().showInterstitialAds(activity);

            }

        }

    }

    public AdView getBannerAdsReference() {
        return adView;
    }

    /**
     * OpenApp Ads Task
     *
     * */

    /**
     * LifecycleObserver method that shows the app open ad when the app moves to foreground.
     */
    @OnLifecycleEvent(Lifecycle.Event.ON_START)
    protected void onMoveToForeground() {
        // Show the ad (if available) when the app moves to foreground.
        Log.i("", "");
        appOpenAdManager.showAdIfAvailable(currentActivity);
    }

    @Override
    public void onActivityCreated(@NonNull Activity activity, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
    }

    @Override
    public void onActivityStarted(@NonNull Activity activity) {
        // Updating the currentActivity only when an ad is not showing.
        if (!appOpenAdManager.isShowingAd) {
            currentActivity = activity;
        }
    }

    @Override
    public void onActivityResumed(@NonNull Activity activity) {
    }

    @Override
    public void onActivityPaused(@NonNull Activity activity) {
    }

    @Override
    public void onActivityStopped(@NonNull Activity activity) {
    }

    @Override
    public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {
    }

    @Override
    public void onActivityDestroyed(@NonNull Activity activity) {
    }

    /**
     * Shows an app open ad.
     *
     * @param activity                 the activity that shows the app open ad
     * @param onShowAdCompleteListener the listener to be notified when an app open ad is complete
     */
    public void showAdIfAvailable(
            @NonNull Activity activity,
            @NonNull OnShowAdCompleteListener onShowAdCompleteListener) {
        // We wrap the showAdIfAvailable to enforce that other classes only interact with MyApplication
        // class.
        appOpenAdManager.showAdIfAvailable(activity, onShowAdCompleteListener);
    }

    /**
     * Interface definition for a callback to be invoked when an app open ad is complete.
     */
    public interface OnShowAdCompleteListener {
        void onShowAdComplete();
    }

    /**
     * Inner class that loads and shows app open ads.
     */
    private class AppOpenAdManager {
        private static final String LOG_TAG = "AppOpenAdManager";
        // todo change this ads id
        private final String AD_UNIT_ID;


        private AppOpenAd appOpenAd = null;
        private boolean isLoadingAd = false;
        private boolean isShowingAd = false;
        private boolean isShowingAdOnce = false;

        /**
         * Keep track of the time an app open ad is loaded to ensure you don't show an expired ad.
         */
        private long loadTime = 0;

        /**
         * Constructor.
         */
        public AppOpenAdManager(String ad_id) {
            AD_UNIT_ID = ad_id;
        }

        /**
         * Load an ad.
         *
         * @param context the context of the activity that loads the ad
         */
        public void loadAppOpenAd(Context context) {
            // Do not load ad if there is an unused ad or one is already loading.
            if (isLoadingAd || isAdAvailable()) {
                return;
            }

            isLoadingAd = true;
            AdRequest request = new AdRequest.Builder().build();
            AppOpenAd.load(
                    context, AD_UNIT_ID, request,
//                    AppOpenAd.APP_OPEN_AD_ORIENTATION_PORTRAIT,
                    new AppOpenAd.AppOpenAdLoadCallback() {
                        /**
                         * Called when an app open ad has loaded.
                         *
                         * @param ad the loaded app open ad.
                         */
                        @Override
                        public void onAdLoaded(AppOpenAd ad) {
                            // Called when an app open ad has loaded.
                            Log.i(LOG_TAG, "Ad was loaded.");
                            appOpenAd = ad;
                            isLoadingAd = false;
                            loadTime = (new Date()).getTime();
                            Log.i(LOG_TAG, "onAdLoaded.");
                        }

                        /**
                         * Called when an app open ad has failed to load.
                         *
                         * @param loadAdError the error.
                         */
                        @Override
                        public void onAdFailedToLoad(LoadAdError loadAdError) {
                            // Called when an app open ad has failed to load.
                            Log.i(LOG_TAG, loadAdError.getMessage());
                            isLoadingAd = false;

                        }
                    });
        }

        /**
         * Utility method to check if ad was loaded more than n hours ago.
         */
        private boolean wasLoadTimeLessThanNHoursAgo(long numHours) {
            long dateDifference = (new Date()).getTime() - this.loadTime;
            long numMilliSecondsPerHour = 3600000;
            return (dateDifference < (numMilliSecondsPerHour * numHours));
        }

        /**
         * Check if ad exists and can be shown.
         */
        public boolean isAdAvailable() {
            // Ad references in the app open beta will time out after four hours, but this time limit
            // may change in future beta versions. For details, see:
            // https://support.google.com/admob/answer/9341964?hl=en
            return appOpenAd != null && wasLoadTimeLessThanNHoursAgo(4);
        }

        /**
         * Show the ad if one isn't already showing.
         *
         * @param activity the activity that shows the app open ad
         */
        private void showAdIfAvailable(@NonNull final Activity activity) {
            Log.i(TAG, "showAdIfAvailable");
            if (!isShowingAdOnce)
                showAdIfAvailable(
                        activity,
                        new OnShowAdCompleteListener() {
                            @Override
                            public void onShowAdComplete() {
                                Log.i(TAG, "onShowAdComplete");
                                // Empty because the user will go back to the activity that shows the ad.
                            }
                        });
        }

        /**
         * Show the ad if one isn't already showing.
         *
         * @param activity                 the activity that shows the app open ad
         * @param onShowAdCompleteListener the listener to be notified when an app open ad is complete
         */
        public void showAdIfAvailable(
                @NonNull final Activity activity,
                @NonNull OnShowAdCompleteListener onShowAdCompleteListener) {
            // If the app open ad is already showing, do not show the ad again.
            if (isShowingAd) {
                Log.i(LOG_TAG, "The app open ad is already showing.");
                return;
            }

            // If the app open ad is not available yet, invoke the callback then load the ad.
            if (!isAdAvailable()) {
                Log.i(LOG_TAG, "The app open ad is not ready yet.");
                onShowAdCompleteListener.onShowAdComplete();
                loadAppOpenAd(activity);
                return;
            }
            Log.i(LOG_TAG, "Will show ad.");

            appOpenAd.setFullScreenContentCallback(
                    new FullScreenContentCallback() {

                        @Override
                        public void onAdDismissedFullScreenContent() {
                            // Called when fullscreen content is dismissed.
                            // Set the reference to null so isAdAvailable() returns false.
                            Log.i(LOG_TAG, "appOpenAd Ad dismissed fullscreen content.");
                            appOpenAd = null;
                            isShowingAd = false;

                            onShowAdCompleteListener.onShowAdComplete();
                            loadAppOpenAd(activity);
                        }

                        @Override
                        public void onAdFailedToShowFullScreenContent(AdError adError) {
                            // Called when fullscreen content failed to show.
                            // Set the reference to null so isAdAvailable() returns false.
                            Log.i(LOG_TAG, appOpenAd +" appOpenAd "+ adError.getMessage());
                            appOpenAd = null;
                            isShowingAd = false;

                            onShowAdCompleteListener.onShowAdComplete();
                            loadAppOpenAd(activity);
                        }

                        @Override
                        public void onAdShowedFullScreenContent() {
                            // Called when fullscreen content is shown.
                            Log.i(LOG_TAG, "appOpenAd Ad showed fullscreen content.");

                        }
                    });
            isShowingAd = true;
            isShowingAdOnce = true;
            appOpenAd.show(activity);
        }
    }
}

