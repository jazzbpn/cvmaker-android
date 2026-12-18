package com.mobotechnology.cvmaker.singleton;

import com.mobotechnology.cvmaker.app_utils.SystemBars;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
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
import com.mobotechnology.cvmaker.app_utils.AdRules;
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
                // one line per ad network (AdMob, Meta, Unity): READY / NOT_READY and why
                for (java.util.Map.Entry<String, com.google.android.gms.ads.initialization.AdapterStatus> e
                        : initializationStatus.getAdapterStatusMap().entrySet()) {
                    Log.i(TAG, "Ad network " + e.getKey() + ": " + e.getValue().getInitializationState()
                            + " " + e.getValue().getDescription());
                }
                loadInterstitialAd();
            }
        });
        ProcessLifecycleOwner.get().getLifecycle().addObserver(this);
        appOpenAdManager = new AppOpenAdManager(app_open_ads_id);

    }

    // TODO
    // TODO Implement adaptive banner
    // TODO Inline adaptive banners ads in possible classes

    /*
     * Full-screen ad pacing. Interstitials used to be gated by a random 1-in-2..1-in-4 roll at each
     * call site, so most loaded ads were never shown (AdMob show rate ~16%). Now every call site is a
     * candidate and the only gate is time: at most one full-screen ad (interstitial, rewarded or
     * app-open) per INTERSTITIAL_GAP_MS, and app-open ads at most once per APP_OPEN_GAP_MS.
     */
    private final AdRules.Pacer fullScreenPacer = new AdRules.Pacer();
    private boolean isLoadingInterstitial = false;
    private int interstitialRetries = 0;
    private final Handler adsHandler = new Handler(Looper.getMainLooper());

    /** Called right before any full-screen ad is shown, so no other full-screen ad opens on top of it. */
    public void markFullScreenAdStarted() {
        fullScreenPacer.started();
    }

    /** Called when any full-screen ad (interstitial, rewarded, app-open) closes. */
    public void markFullScreenAdShown() {
        fullScreenPacer.closed(SystemClock.elapsedRealtime());
    }

    /** Called when a full-screen ad fails to show: frees the slot without starting the gap. */
    public void markFullScreenAdFailed() {
        fullScreenPacer.failed();
    }

    private boolean isFullScreenAdDue(long gapMs) {
        return fullScreenPacer.isDue(gapMs, SystemClock.elapsedRealtime());
    }

    private boolean isAdFreeUser() {
        return AdRules.isAdFree(BuildConfig.PLAYSTORE_MODE, SkuUtils.checkIfAlreadySubscribed(this));
    }

    private void loadInterstitialAd() {
        if (mInterstitialAd != null || isLoadingInterstitial || isAdFreeUser()) return;
        isLoadingInterstitial = true;
        InterstitialAd.load(this, interstitialAdId, new AdRequest.Builder().build(),
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        isLoadingInterstitial = false;
                        interstitialRetries = 0;
                        mInterstitialAd = interstitialAd;
                        Log.i(TAG, "Interstitial loaded");
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        isLoadingInterstitial = false;
                        mInterstitialAd = null;
                        Log.i(TAG, "Interstitial failed: " + loadAdError);
                        // Retry with backoff (30 s, 60 s, 2 min, 4 min, 8 min) instead of giving up
                        // for the rest of the process.
                        long delay = AdRules.retryDelayMs(interstitialRetries);
                        if (delay > 0) {
                            interstitialRetries++;
                            adsHandler.postDelayed(AppSingleton.this::loadInterstitialAd, delay);
                        }
                    }
                });
    }

    private void interstitialAdsCallback(InterstitialAd ad) {
        ad.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdDismissedFullScreenContent() {
                Log.i(TAG, "Interstitial dismissed");
                markFullScreenAdShown();
                loadInterstitialAd();
            }

            @Override
            public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                Log.e(TAG, "Interstitial failed to show: " + adError.getMessage());
                markFullScreenAdFailed();
                loadInterstitialAd();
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
            app_open_ads_id = "ca-app-pub-3940256099942544/9257395921"; // @read testing only
        if (BuildConfig.DEBUG)
            interstitialAdId = "ca-app-pub-3940256099942544/1033173712";
    }

    /**
     * Show interestitial ads
     */
    public void showInterstitialAds(Activity activity) {
        AppUtils.showLog("ADMOB_CHECK", "showInterstitialAds");
        if (isAdFreeUser() || activity == null || activity.isFinishing()) return;

        try {
            // remote kill switch (Firebase SHOW_ADS); stays off until the settings have been read once
            boolean isShowAds = Boolean.parseBoolean(AppUtils.getDataFromPreferences(AppSingleton.this, AppConstants.IS_SHOW_ADS));
            if (!isShowAds || !isFullScreenAdDue(AdRules.INTERSTITIAL_GAP_MS)) return;

            InterstitialAd ad = mInterstitialAd;
            if (ad == null) {
                Log.i(TAG, "The interstitial ad wasn't ready yet.");
                loadInterstitialAd();
                return;
            }
            mInterstitialAd = null; // an interstitial can only be shown once
            interstitialAdsCallback(ad); // callback must be set before show()
            markFullScreenAdStarted();
            ad.show(activity);
        } catch (Exception ex) {
            markFullScreenAdFailed();
            ex.printStackTrace();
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

    /** Bottom native ad is refreshed this often while its screen is in front of the user. */
    private static final long NATIVE_REFRESH_MS = 60_000;

    /**
     * Bottom-of-screen native ad. The screen's content is padded by exactly the ad's measured height
     * (it used to be a fixed 310 px, which let the ad cover the screen's own buttons on some devices,
     * an "accidental clicks" layout). The ad is refreshed every 60 s while the screen has focus.
     */
    public void showBannedAd(final Context context, final CoordinatorLayout coordinatorLayout) {
        if (isAdFreeUser() || !(context instanceof Activity)) return;
        try {
            loadBottomNativeAd((Activity) context, coordinatorLayout, null);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void loadBottomNativeAd(final Activity activity, final CoordinatorLayout coordinatorLayout,
                                    @Nullable final TemplateView existing) {
        String nativeAdsId = BuildConfig.DEBUG
                ? "ca-app-pub-3940256099942544/2247696110"
                : "ca-app-pub-1830506164977974/3180650079";

        AdLoader adLoader = new AdLoader.Builder(activity, nativeAdsId)
                .forNativeAd(nativeAd -> {
                    if (activity.isFinishing() || activity.isDestroyed()
                            || (existing != null && !existing.isAttachedToWindow())) {
                        nativeAd.destroy();
                        return;
                    }
                    TemplateView template = existing != null ? existing : addBottomNativeView(activity, coordinatorLayout);
                    Object previous = template.getTag();
                    template.setNativeAd(nativeAd);
                    template.setTag(nativeAd);
                    if (previous instanceof NativeAd) ((NativeAd) previous).destroy();
                    scheduleNativeRefresh(activity, coordinatorLayout, template);
                })
                .withAdListener(new AdListener() {
                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError adError) {
                        AppUtils.showLog(TAG, "Ad: Native Ad Failed To Load");
                        // keep showing the current ad and try again later
                        if (existing != null) scheduleNativeRefresh(activity, coordinatorLayout, existing);
                    }
                })
                .withNativeAdOptions(new NativeAdOptions.Builder().build())
                .build();
        adLoader.loadAd(new AdRequest.Builder().build());
    }

    private TemplateView addBottomNativeView(Activity activity, final CoordinatorLayout coordinatorLayout) {
        FrameLayout rootLayout = activity.findViewById(android.R.id.content);

        FrameLayout frameLayout = new FrameLayout(activity);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.gravity = Gravity.BOTTOM;
        frameLayout.setLayoutParams(params);

        View adViewNative = activity.getLayoutInflater().inflate(R.layout.native_banner_layout, frameLayout, false);
        adViewNative.setId(AdsUtils.FRAME_LAYOUT_ADVIEW_ID);
        TemplateView template = adViewNative.findViewById(R.id.my_template);
        template.setStyles(new NativeTemplateStyle.Builder().build());
        template.setVisibility(View.VISIBLE);
        frameLayout.addView(adViewNative);
        rootLayout.addView(frameLayout);

        // Reserve the ad's height plus an empty gap (0 when hidden), so the ad never sits on top of
        // or right against the screen's own buttons.
        final int gapPx = Math.round(24 * activity.getResources().getDisplayMetrics().density);
        frameLayout.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            int height = v.getHeight() > 0 ? v.getHeight() + gapPx : 0;
            if (coordinatorLayout != null && coordinatorLayout.getPaddingBottom() != height) {
                coordinatorLayout.setPadding(0, 0, 0, height);
            }
        });
        template.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(@NonNull View v) {
            }

            @Override
            public void onViewDetachedFromWindow(@NonNull View v) {
                Object ad = v.getTag();
                if (ad instanceof NativeAd) ((NativeAd) ad).destroy();
                v.setTag(null);
            }
        });
        return template;
    }

    private void scheduleNativeRefresh(final Activity activity, final CoordinatorLayout coordinatorLayout,
                                       final TemplateView template) {
        template.postDelayed(() -> {
            if (activity.isFinishing() || activity.isDestroyed() || !template.isAttachedToWindow()) return;
            if (isAdFreeUser()) return;
            if (!activity.hasWindowFocus() || !template.isShown()) {
                // screen in background, or a dialog is open: check again later, don't request ads nobody sees
                scheduleNativeRefresh(activity, coordinatorLayout, template);
                return;
            }
            loadBottomNativeAd(activity, coordinatorLayout, template);
        }, NATIVE_REFRESH_MS);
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

            AppSingleton.getInstance().showInterstitialAds(activity); // paced by time inside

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
        if (currentActivity == null || isAdFreeUser()) return;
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
            if (isLoadingAd || isAdAvailable() || isAdFreeUser()) {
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
            // at most one app-open ad per APP_OPEN_GAP_MS, and never right after another full-screen ad
            if (isFullScreenAdDue(AdRules.APP_OPEN_GAP_MS))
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
                            markFullScreenAdShown();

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
                            markFullScreenAdFailed();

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
            markFullScreenAdStarted();
            appOpenAd.show(activity);
        }
    }
}

