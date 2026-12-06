package com.mobotechnology.cvmaker.module.resume_home.send_resume;

import static com.android.billingclient.api.BillingClient.ProductType.INAPP;
import static com.android.billingclient.api.BillingClient.ProductType.SUBS;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.FileProvider;

import com.android.billingclient.api.SkuDetails;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.OnUserEarnedRewardListener;
import com.google.android.gms.ads.rewarded.RewardItem;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd;
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.mobotechnology.cvmaker.BuildConfig;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_analytics.FirebaseUserAnalytics;
import com.mobotechnology.cvmaker.app_utils.AdRules;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.FileUtils;
import com.mobotechnology.cvmaker.app_utils.ReviewPrompt;
import com.mobotechnology.cvmaker.app_utils.SkuUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.hack_utils.DetectHackerAppNameAsyncTask;
import com.mobotechnology.cvmaker.app_utils.hack_utils.HackConstants;
import com.mobotechnology.cvmaker.app_utils.hack_utils.HackableUtilities;
import com.mobotechnology.cvmaker.app_utils.view_utils.AdsUtils;
import com.mobotechnology.cvmaker.database.MySQLiteAdapter;
import com.mobotechnology.cvmaker.module.main.MainActivity;
import com.mobotechnology.cvmaker.module.other.exported_resume.ExportedResumeActivity;
import com.mobotechnology.cvmaker.module.premium.StoreActivity;
import com.mobotechnology.cvmaker.module.premium.SubscribeActivity;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.listener.OnListItemClicked;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.listener.OnResumeSaved;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.utils.SkuConstants;
import com.mobotechnology.cvmaker.singleton.AppSingleton;
//import com.mobotechnology.cvmaker.sku_utils.billing_client.SubsUtil;
import com.mobotechnology.cvmaker.sku_utils.billing_client.SubsUtil;
import com.mobotechnology.cvmaker.sku_utils.billing_client._IAPHelper;
import com.mobotechnology.cvmaker.templates.model_utils.PDFImageModel;
import com.mobotechnology.cvmaker.user_data.SaveUserData;
import com.ortiz.touchview.TouchImageView;

import org.json.JSONArray;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

//import com.github.barteksc.pdfviewer.PDFView;


public class SendActivity extends AppCompatActivity implements OnListItemClicked, OnResumeSaved, _IAPHelper.IABHelperListener {

    private static final String TAG = com.mobotechnology.cvmaker.module.resume_home.send_resume.SendActivity.class.getSimpleName();

    @BindView(R.id.toolbar)
    Toolbar toolbar;

    @BindView(R.id.fab)
    FloatingActionButton fab;

    @BindView(R.id.fab_edit)
    FloatingActionButton fab_edit;

    @BindView(R.id.fab_share)
    FloatingActionButton fab_share;

    @BindView(R.id.fab_print)
    FloatingActionButton fab_print;

    @BindView(R.id.fab_email)
    FloatingActionButton fab_email;

    @BindView(R.id.fab_download)
    FloatingActionButton fab_download;

    @BindView(R.id.coordinator_layout)
    CoordinatorLayout coordinatorLayout;

//    @BindView(R.id.pdfView)
//    PDFView pdfView;

    @BindView(R.id.pdfView)
    TouchImageView pdfView;

    /**
     * InApp Purchase Task
     */

    private String selectedSku;
    private JSONArray purchasedSkuArrayList = new JSONArray();

    /**
     * Purchased SKU Subscription
     **/
    private boolean isSubscribeOrInAppPurchase = true; // check if user click subscribe or in-app purchase


    /***
     * Detect Hacker app name in the beginning of activity lifecycle
     */
    private String hackerApp = "";
    private String hackerPackageName = "";
    private ProgressDialog progressDialog;

    /**
     * @read handle file name case when permission enable case using instance variable
     */
    private String enteredFileName = "Resume-Name";
    private int selectedViewId = 0;

    /**
     * Google rewarded video ads init
     */
//    private RewardedVideoAd mRewardedVideoAd;
    private boolean isRewardedAppInstalled = false;

    private int rewardedCounter = 0;
    private int rewardedErrorCounter = 0;

    private boolean reloadPurchaseItem = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_send);
        ButterKnife.bind(this);

        initViews();
        AppUtils.setSendActivityIncrementor(this);

        showBannerAds();
        checkIfRewardedAppInstalled();
        loadRewardedVideoAd();

        /**@Updating Google play billing v3.0.0  **/
        initializeBillingV3();

        progressDialogTask();
        detectForHackerApps();

        if (!AppUtils.checkGooglePlayServices(this)) {
            AppUtils.showOpenWebsiteDialog(this, getResources().getString(R.string.inappBillingNotSupported), "https://play.google.com/store/apps/details?id=com.google.android.gms", getResources().getString(R.string.update));
        } else {
            AppSingleton.getInstance().showInterstitialAds(this);
        }

        settingUpPDFPreview();
        storeFabIconTask();
//        rewardedAdsCallback();

        /** Print feature will not work before SDK_INT 19*/
        if (Build.VERSION.SDK_INT <= 18) {
            fab_print.setVisibility(View.GONE);
        }
    }

    /*
     * Free unlock = watch-only rewarded video (AdMob rewarded-ads policy).
     * The user is rewarded only through onUserEarnedReward: never for clicking an ad,
     * installing an app or for an interstitial. The unlock lives in REWARDED_APP_INSTALLED
     * and is cleared again when the user goes back to editing (SectionActivity.onStop).
     */
    private RewardedAd mRewardedAd;
    private boolean isLoadingRewardedAd = false;
    private int rewardedLoadFailures = 0;
    private boolean earnedRewardInThisShow = false;
    private int rewardShareViewId = 0;
    private ProgressDialog rewardedLoadingDialog;
    private final Handler rewardedHandler = new Handler(Looper.getMainLooper());
    private static final long REWARDED_LOAD_WAIT_MS = 20_000;

    /** Remote counter starts at 0, so the default value 1 means two videos (unchanged from before). */
    private int requiredRewardedVideos() {
        return AdRules.requiredVideos(AppUtils.getViAdWatchCounterFromRemote(this));
    }

    private boolean isActivityGone() {
        return isFinishing() || isDestroyed();
    }

    private void loadRewardedVideoAd() {
        if (mRewardedAd != null || isLoadingRewardedAd || isRewardedAppInstalled) return;
        if (!AppUtils.isRewardedAdsEnabled(this) || SkuUtils.checkIfAlreadySubscribed(this)) return;

        String rewardedId;
        if (BuildConfig.DEBUG) {
            rewardedId = "ca-app-pub-3940256099942544/5224354917";
        } else if (rewardedLoadFailures >= 3) {
            rewardedId = "ca-app-pub-1830506164977974/4822947227"; // backup unit
        } else {
            rewardedId = "ca-app-pub-1830506164977974/7761309639";
        }

        isLoadingRewardedAd = true;
        RewardedAd.load(this, rewardedId, new AdRequest.Builder().build(), new RewardedAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull RewardedAd rewardedAd) {
                isLoadingRewardedAd = false;
                rewardedLoadFailures = 0;
                mRewardedAd = rewardedAd;
                AppUtils.showLog(TAG, "Rewarded: loaded");
                if (isWaitingForRewardedAd()) {
                    stopWaitingForRewardedAd();
                    showRewardedVideo();
                }
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                isLoadingRewardedAd = false;
                rewardedLoadFailures++;
                AppUtils.showLog(TAG, "Rewarded: failed " + loadAdError);
                if (isWaitingForRewardedAd()) {
                    stopWaitingForRewardedAd();
                    onRewardedVideoUnavailable();
                }
            }
        });
    }

    /** User tapped "watch": show the video now, or wait (up to 20 s) for it to load. */
    private void showRewardedAds(Context context) {
        if (mRewardedAd != null) {
            showRewardedVideo();
            return;
        }
        rewardedLoadingDialog = new ProgressDialog(this);
        rewardedLoadingDialog.setMessage(getResources().getString(R.string.loadingPlzWait));
        rewardedLoadingDialog.setCancelable(true);
        rewardedLoadingDialog.setOnCancelListener(d -> rewardedHandler.removeCallbacks(rewardedLoadTimeout));
        rewardedLoadingDialog.show();
        rewardedHandler.postDelayed(rewardedLoadTimeout, REWARDED_LOAD_WAIT_MS);
        loadRewardedVideoAd();
    }

    private final Runnable rewardedLoadTimeout = () -> {
        if (isWaitingForRewardedAd()) {
            stopWaitingForRewardedAd();
            onRewardedVideoUnavailable();
        }
    };

    private boolean isWaitingForRewardedAd() {
        return !isActivityGone() && rewardedLoadingDialog != null && rewardedLoadingDialog.isShowing();
    }

    private void stopWaitingForRewardedAd() {
        rewardedHandler.removeCallbacks(rewardedLoadTimeout);
        if (rewardedLoadingDialog != null && rewardedLoadingDialog.isShowing()) rewardedLoadingDialog.dismiss();
    }

    /**
     * No video to show. First time: ask the user to try again. Second time in a row: unlock anyway,
     * so a user is never stuck because no ad was available (no-fill is not the user's fault).
     */
    private void onRewardedVideoUnavailable() {
        if (isActivityGone()) return;
        rewardedErrorCounter++;
        if (AdRules.unlockWhenNoVideo(rewardedErrorCounter)) {
            rewardUser();
        } else {
            AppUtils.showAlertDialog(this, getResources().getString(R.string.poor_internet), getResources().getString(R.string.unableToLoadVideo));
            loadRewardedVideoAd();
        }
    }

    private void showRewardedVideo() {
        RewardedAd ad = mRewardedAd;
        if (ad == null || isActivityGone()) return;
        mRewardedAd = null; // a rewarded ad can only be shown once
        earnedRewardInThisShow = false;

        ad.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdDismissedFullScreenContent() {
                AppSingleton.getInstance().markFullScreenAdShown();
                onRewardedVideoClosed();
            }

            @Override
            public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                AppUtils.showLog(TAG, "Rewarded: failed to show " + adError.getMessage());
                AppSingleton.getInstance().markFullScreenAdFailed();
                onRewardedVideoUnavailable();
            }
        });
        AppSingleton.getInstance().markFullScreenAdStarted();
        ad.show(this, rewardItem -> {
            earnedRewardInThisShow = true;
            rewardedCounter++;
            AppUtils.showLog(TAG, "Rewarded: earned " + rewardedCounter + "/" + requiredRewardedVideos());
        });
    }

    private void onRewardedVideoClosed() {
        if (isActivityGone()) return;
        rewardedErrorCounter = 0;
        AdRules.AfterVideo next = AdRules.afterVideoClosed(earnedRewardInThisShow, rewardedCounter, requiredRewardedVideos());
        if (next == AdRules.AfterVideo.UNLOCK) {
            rewardUser();
        } else {
            loadRewardedVideoAd();
            showRewardVideoIncompleteAlertDialog(this, next == AdRules.AfterVideo.WATCH_AGAIN_NOT_FINISHED, rewardShareViewId);
        }
    }

    /** Restores an unlock that was earned earlier in this export session. */
    private void checkIfRewardedAppInstalled() {
        String value = AppUtils.getDataFromPreferences(this, AppConstants.REWARDED_APP_INSTALLED);
        isRewardedAppInstalled = Boolean.parseBoolean(value);
    }

    /**
     * Reward user by accessing him to share the template
     */
    private void rewardUser() {
        isRewardedAppInstalled = true;
        AppUtils.saveDataInPreferences(this, AppConstants.REWARDED_APP_INSTALLED, true + "");
        if (isActivityGone()) return;

        final int viewId = rewardShareViewId;
        new AlertDialog.Builder(this, R.style.CustomAlertDialogTheme)
                .setTitle(getResources().getString(R.string.app_rewarded_congrates))
                .setCancelable(false)
                .setPositiveButton(getResources().getString(R.string.ok), (dialog, which) -> {
                    dialog.dismiss();
                    if (viewId != 0) shareFileWithReNameAlert(viewId); // continue the download the user asked for
                })
                .show();
    }
    private void settingUpPDFPreview() {
        selectedViewId = R.id.fab_download; // setting default to download
//        pdfView.fromUri(ModuleUtils.getFilePathUri(this)).spacing(ResumeConstants.SPACING).load();
        PDFImageModel model = MySQLiteAdapter.checkAndGetBitmapExists2();
        if (model != null) {
            pdfView.setImageBitmap(model.getBitmap());
            switch (model.getPages()) {
                case 2:
                    pdfView.setZoom(1.4f);
                    break;
                case 3:
                    pdfView.setZoom(1.9f);
                    break;
                case 4:
                    pdfView.setZoom(2.4f);
                    break;
                case 5:
                    pdfView.setZoom(2.9f);
                    break;
                case 6:
                    pdfView.setZoom(3.4f);
                    break;
                case 7:
                    pdfView.setZoom(3.9f);
                    break;
                case 8:
                    pdfView.setZoom(4.4f);
                    break;
                case 9:
                    pdfView.setZoom(4.9f);
                    break;
                case 10:
                    pdfView.setZoom(5.4f);
                    break;
                default:
                    pdfView.setZoom(1f);
                    break;
            }
        }


    }

    private void detectForHackerApps() {

        if (SkuUtils.checkIfTemplateIsAlreadyFree(this)) return;
        if (SkuUtils.checkIfTemplateIsAlreadyBought(this)) return;
        if (AppUtils.isCountryPoor(this)) return;
        if (SkuUtils.checkIfAlreadySubscribed(this)) return;

        progressDialog.show();
        new DetectHackerAppNameAsyncTask(this, new DetectHackerAppNameAsyncTask.OnFetchFinishedListener() {
            @Override
            public void onFetchFinished(String result) {
                try {
                    String[] appNameAndPackageName = result.split(HackConstants.SPLITTER);
                    hackerApp = appNameAndPackageName[0];
                    hackerPackageName = appNameAndPackageName[1];
                } catch (Exception ex) {
                    ex.printStackTrace();
                } finally {
                    progressDialog.dismiss();
                }

            }
        }).execute();


    }

    private void progressDialogTask() {

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage(getResources().getString(R.string.loadingPlzWait));
        progressDialog.setCancelable(false);

    }

    private void showBannerAds() {
        // No bottom ad on this screen: the edit/print/share/download buttons sit at the bottom edge,
        // and an ad right under them is an AdMob "accidental clicks" layout.
    }

    private void initViews() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_activity_send);
        }

    }

    @SuppressLint("RestrictedApi")
    private void storeFabIconTask() {


    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_send, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {

            finishActivity();

        } else if (id == R.id.action_subscribe) {

            gotoSubscribeActivity();

        }

        return super.onOptionsItemSelected(item);
    }

    private void finishActivity() {
        finish();
        overridePendingTransition(R.anim.trans_right_in, R.anim.trans_right_out);
    }

    private void finishActivityWithIntent() {
        Intent intent = getIntent();
        intent.putExtra("key", "value");
        setResult(RESULT_OK, intent);
        finish();
        overridePendingTransition(R.anim.trans_right_in, R.anim.trans_right_out);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finishActivity();
    }

    @Override
    protected void onStop() {
        super.onStop();
        AppUtils.showLog("", "");
        FileUtils.deleteTempFilesFromCache(this);
    }

    @OnClick(R.id.fab)
    public void onFabButtonClicked(View view) {

        if (SkuUtils.checkIfAlreadySubscribed(this)) {
            gotoSubscribeActivity();
        } else if (SkuUtils.isUserHasBoughtAtLeastOneTemplate(this)) {
            gotoStoreActivity();
        } else {
            // todo NEW Navigate purchase task
            onPurchaseButtonClick(false);

        }

    }

    @OnClick(R.id.fab_edit)
    public void onFabEditButtonClicked(View view) {

        finishActivity();

    }

    @OnClick(R.id.fab_print)
    public void onFabPrintButtonClicked(View view) {

        shareFileTask(R.id.fab_print);

    }

    @OnClick(R.id.fab_share)
    public void onFabShareButtonClicked(View view) {

        shareFileTask(R.id.fab_share);

    }

    @OnClick(R.id.fab_email)
    public void onFabEmailButtonClicked(View view) {

        shareFileTask(R.id.fab_email);

    }

    @OnClick(R.id.fab_download)
    public void onFabDownloadButtonClicked(View view) {

        shareFileTask(R.id.fab_download);

    }

    private void gotoSubscribeActivity() {
        startActivity(new Intent(this, SubscribeActivity.class));
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out);
    }

    private void gotoStoreActivity() {
        startActivity(new Intent(this, StoreActivity.class));
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out);
    }

    @Override
    public void onSectionListItemClick(int position) {


    }


    /** "Watch N videos to unlock" (or "video not finished") dialog. Watch-only, no install or click steps. */
    public void showRewardVideoIncompleteAlertDialog(final Context context, Boolean isStepsIncomplete, int selectedViewId) {

        if (!AppUtils.isRewardedAdsEnabled(context) && selectedViewId != 0) {
            shareFileWithReNameAlert(selectedViewId);
            return;
        }
        if (selectedViewId != 0) rewardShareViewId = selectedViewId;

        int left = AdRules.videosLeft(requiredRewardedVideos(), rewardedCounter);
        String coinStr = getResources().getString(left > 1 ? R.string.coins : R.string.coin);
        String title = getResources().getString(R.string.earn) + " " + left + " " + coinStr;
        String message = getResources().getString(R.string.to_unlock_the) + " " + left + " " + coinStr + ".";
        if (isStepsIncomplete) {
            title = getResources().getString(R.string.stepsIncomplete);
            message = getResources().getString(R.string.stepsIncompleteMessage2);
        }

        new AlertDialog.Builder(context, R.style.MyDialogTheme)
                .setTitle(title)
                .setMessage("\n" + message)
                .setCancelable(true)
                .setPositiveButton(getResources().getString(R.string.lets_watch_and), (dialog, which) -> {
                    dialog.dismiss();
                    showRewardedAds(context);
                })
                .setNeutralButton(getResources().getString(R.string.premium_features), (dialog, which) ->
                        startActivity(new Intent(SendActivity.this, SubscribeActivity.class)))
                .show();
    }

    private void sharingOptionEnablingOptionAlert(final Context context, final Boolean falgForErrorCase, final int selectedViewId) {

        if (!AppUtils.isRewardedAdsEnabled(context) && selectedViewId != 0) {

            AppUtils.showLog("ads_test_rewarded", "Sharing enabled inside ");
            shareFileWithReNameAlert(selectedViewId);
            return;
        }

        rewardShareViewId = selectedViewId;
        loadRewardedVideoAd(); // start loading while the user reads the options
        String value = "Buy " + new SubsUtil().getSavedCurrencyMonthly(context); // TODO String

        // No ad inside this dialog: an ad next to the buttons is an "accidental clicks" layout.
        new AlertDialog.Builder(this, R.style.CustomAlertDialogTheme)
                .setTitle(getResources().getString(R.string.unlockTemplateOption) + ":\n")
                .setCancelable(true)
                .setNeutralButton(getResources().getString(R.string.free_unlock), (dialog, which) ->
                        showRewardVideoIncompleteAlertDialog(context, falgForErrorCase, selectedViewId))
                .setPositiveButton(value, (dialog, which) ->
                        startActivity(new Intent(SendActivity.this, SubscribeActivity.class)))
                .show();
    }
    private void shareFileTask(int viewId) {

        int remoteCounter = AppUtils.getFreeCounterFromRemote(this);
        int localCounter = AppUtils.getFreeCounterFromLocal(this);

        SaveUserData.syncUserDataToServer(this);

        /*** Handling beta app: Case handling future play_store_beta_rev review policies changes*/
        if (AppUtils.isBeta(this)) { // beta version enable
            // else if already free -> shareFileWithRename alert
            // if template already purchased -> shareFileWithRename alert
            // else start Purchase task
            if (SkuUtils.checkIfTemplateIsAlreadyFree(this) || SkuUtils.checkIfTemplateIsAlreadyBought(this)) {

                shareFileWithReNameAlert(viewId);

            } else {
                startPurchaseTask();
            }
            return;
        }


        if (AppUtils.isSpecialAppOfferEnabled(this)) { /** SPECIAL OFFER*/

            if (!AppUtils.isCountryPoor(this)) { /**  OFFER and RICH */

                if (
//                        SkuUtils.checkIfAlreadySubscribed(this) ||
                        SkuUtils.checkIfTemplateIsAlreadyBought(this)) {

                    shareFileWithReNameAlert(viewId);

                } else if (SkuUtils.isUserHasBoughtAtLeastOneTemplate(this) && SkuUtils.checkIfTemplateIsAlreadyFree(this)) { // TODO is onTimeFree algorithm success this : NEED TO HANDLE too :: Free case show rewarded ads

                    shareFileWithReNameAlert(viewId);

                } else {

                    sharingOptionEnablingOptionAlert(this, false, viewId);

                }

            } else { /** OFFER and POOR */
                if (isRewardedAppInstalled) {
                    shareFileWithReNameAlert(viewId);
                } else {
                    sharingOptionEnablingOptionAlert(this, false, viewId);
                }
            }

        } else if (AppUtils.isCountryPoor(this)) { /** POOR COUNTRY */

            /**
             * HANDLING PAID-USERS TRAVELLING ISSUE Kuda Hove <kudamuda16@gmail.com>
             *
             * I find this highly frustrating,  how do I know what version the App is?
             * When you ask about my country,  I am currently traveling and in Nauru.
             *
             * TODO no need to handle HACKING cases
             *
             * */
            if (
//                    SkuUtils.checkIfAlreadySubscribed(this) ||
                    SkuUtils.checkIfTemplateIsAlreadyBought(this)) {

                shareFileWithReNameAlert(viewId);
                return;

            }


            if (isRewardedAppInstalled) {
                shareFileWithReNameAlert(viewId);
            } else {
                sharingOptionEnablingOptionAlert(this, false, viewId);
            }

        } else { /** RICH COUNTRY  */

            if (
//                    SkuUtils.checkIfAlreadySubscribed(this) ||
                    SkuUtils.checkIfTemplateIsAlreadyBought(this)) {

                shareFileWithReNameAlert(viewId);

            } else if (SkuUtils.checkIfTemplateIsAlreadyFree(this)) {

                if (SkuUtils.isUserHasBoughtAtLeastOneTemplate(this) || isRewardedAppInstalled) { // TODO is onTimeFree algorithm success this : NEED TO HANDLE too :: Free case show rewarded ads
                    shareFileWithReNameAlert(viewId);
                } else {
                    sharingOptionEnablingOptionAlert(this, false, viewId);
                }

            } else if (remoteCounter > 0 && localCounter < remoteCounter) {

                // TODO git access to user to download resume if RewardedAppInstalled
                if (isRewardedAppInstalled) {
                    AppUtils.saveDataInPreferences(this, AppConstants.GET_FREE_COUNTER_LOCAL, String.valueOf(localCounter + 1));
                    shareFileWithReNameAlert(viewId);
                } else {
                    sharingOptionEnablingOptionAlert(this, false, viewId);
                }

            } else {

                /**
                 * checking for hacker app installed is commented for now. Once the rating is good we will uncomment this
                 * */
                if (HackableUtilities.isHackableFlagIsTrue(SendActivity.this)) {

                    startPurchaseTask();

                } else {

                    if (!HackableUtilities.isHackerAppInstalled(this, hackerApp, hackerPackageName)
//                                && !HackableUtilities.isDeviceRooted(this)
                    ) {

                        startPurchaseTask();

                    }

                }

            }

        }


    }


    private void shareFileWithReNameAlert(final int view_id) {

        AppUtils.saveDataInPreferences(this, AppConstants.IS_REWARD_SHOWN, "");
        /** Rename file alert dialog */
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        LayoutInflater layoutInflater = LayoutInflater.from(this);
        View view = layoutInflater.inflate(R.layout.rename_exported_resume, null);

        final EditText input = view.findViewById(R.id.rename_resume);
        input.setText(FileUtils.getSelectedFileNameOnly(this));
        builder.setView(view);

        builder.setPositiveButton(getResources().getString(R.string.ok), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String inputName = input.getText().toString();
                if (Build.VERSION.SDK_INT <= 28 || view_id == R.id.fab_email || view_id == R.id.fab_share) {
                    enteredFileName = inputName;
                } else {
                    enteredFileName = inputName + " - " + System.currentTimeMillis() / 1000;
                }


                selectedViewId = view_id;
                if (inputName.isEmpty()) {
                    AppUtils.showToast(SendActivity.this, getResources().getString(R.string.empty));
                } else {
//                    sharingOptionEnabled(view_id, inputName);
                    sharingOptionEnabled(view_id, enteredFileName);
                }
            }
        });
        builder.setNegativeButton(getResources().getString(R.string.cancel), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });

        builder.show();

    }

    private void startPurchaseTask() {

        if (checkIfTemplateIsPaid()) {

            onPurchaseButtonClick(false); // todo default is subscription so true

        }
    }


    private void sharingOptionEnabled(int viewId, String enteredFileName) {

        /** FIREBASE ANALYTICS user_properties */
        FirebaseUserAnalytics.setUserPropertiesToFirebaseAnalytics(this);


        if (AppUtils.checkIfAlreadyHaveStoragePermission(this) || Build.VERSION.SDK_INT > 28) {

            // TODO this line is unnecessary cause this will save file to external-storage every time
            if (Build.VERSION.SDK_INT > 28 && viewId == R.id.fab_download) {

            } else {
                FileUtils.saveFilesToExternalStorageTemporary(this, enteredFileName, AppConstants.CACHE_FILE_NAME);
            }

            switch (viewId) {
                case R.id.fab_email:
                case R.id.fab_share:
                    int random = new Random().nextInt(2);
                    if (random == 1) {
                        AppUtils.emailResumeFileViaExternal(this, getFilePathUri(this, enteredFileName));
                    } else {
                        //                    AppUtils.shareTempResumeFileViaExternal(this, getFilePathUri(this, enteredFileName));
                        AppUtils.shareResumeFileViaExternal(this, getFilePathUri(this, enteredFileName));
                    }
                    break;
                case R.id.fab_download:
                    FileUtils.saveFilesToExternalStorage(this, enteredFileName, AppConstants.CACHE_FILE_NAME);
                    break;
                case R.id.fab_print:

                    String filePath = "";
                    if (Build.VERSION.SDK_INT > 28) {
                        File cacheFileSrc = new File(getFilesDir() + "/" + enteredFileName + ".pdf");
                        filePath = cacheFileSrc.getPath();
                    } else {
                        filePath = getFilePathUri(this, enteredFileName);
                    }
                    AppUtils.printFeature(this, filePath, enteredFileName);
                    break;
                default:
                    break;
            }
            ReviewPrompt.markExported(this); // the moment of value: ask for a review when the user comes back

        } else {

            AppUtils.requestForStoragePermission(this);

        }

    }


    private boolean checkIfTemplateIsPaid() {
        if (AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_SKU_NAME).equals(SkuConstants.sku3) || AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_SKU_NAME).equals(SkuConstants.sku4) || AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_SKU_NAME).equals(SkuConstants.sku5) || AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_SKU_NAME).equals(SkuConstants.sku6) || AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_SKU_NAME).equals(SkuConstants.sku7) || AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_SKU_NAME).equals(SkuConstants.sku8) || AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_SKU_NAME).equals(SkuConstants.sku9) || AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_SKU_NAME).equals(SkuConstants.sku10) || AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_SKU_NAME).equals(SkuConstants.sku11) || AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_SKU_NAME).equals(SkuConstants.sku12) || AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_SKU_NAME).equals(SkuConstants.sku13) || AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_SKU_NAME).equals(SkuConstants.sku14) || AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_SKU_NAME).equals(SkuConstants.sku15) || AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_SKU_NAME).equals(SkuConstants.sku16) || AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_SKU_NAME).equals(SkuConstants.sku17) || AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_SKU_NAME).equals(SkuConstants.sku18) || AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_SKU_NAME).equals(SkuConstants.sku19) || AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_SKU_NAME).equals(SkuConstants.sku20)) {
            return true;
        } else {
            return false;
        }
    }

    private String getFilePathUri(Context context, String enteredFileName) {

        if (Build.VERSION.SDK_INT > 28) {
//            Uri urii = FileUtilsQ.getUriFromDisplayName(context, enteredFileName + ".pdf");
            Uri uri = FileProvider.getUriForFile(context, BuildConfig.APPLICATION_ID + ".provider", new File(context.getFilesDir() + "/" + enteredFileName + ".pdf"));

            if (uri != null) {
                return uri.toString();
            } else {
                // TODO show some error message
                return "";
            }
        } else {
            String file_uri_string = Environment.getExternalStorageDirectory() + "/" + AppConstants.RESUME_BUILDER_FOLDER + "/" + enteredFileName + ".pdf";

            AppUtils.showLog(TAG, file_uri_string + "");
            return file_uri_string;
        }


    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {

        switch (requestCode) {
            case 1001:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                    AppUtils.showToast(this, getResources().getString(R.string.permissionGranted));
                    sharingOptionEnabled(selectedViewId, enteredFileName);

                } else {

                    requestForStoragePermission();

                }
                break;
            default:
                super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        }
    }

    private void requestForStoragePermission() {
        Snackbar.make(findViewById(android.R.id.content), R.string.enable_storage_permission, Snackbar.LENGTH_LONG).setAction(getResources().getString(R.string.settings), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AppUtils.openRequestPermissionSettingsPage(com.mobotechnology.cvmaker.module.resume_home.send_resume.SendActivity.this);
            }
        }).show();
    }


    @Override
    public void onFileSavedToExternalStorageSuccess(Boolean status) {

        openResumeListActivity();

    }

    @Override
    public void onFileSavedToExternalStorageFailed(Exception exception) {

        AppUtils.showToast(this, getResources().getString(R.string.stringfailedToSaveResume) + exception.getLocalizedMessage());
        AppUtils.sendEmailToDeveloperTask(com.mobotechnology.cvmaker.module.resume_home.send_resume.SendActivity.this, true);

    }


    private void openResumeListActivity() {

        if (AppUtils.checkIfAlreadyHaveStoragePermission(SendActivity.this) || Build.VERSION.SDK_INT > 28) {

            startActivity(new Intent(SendActivity.this, ExportedResumeActivity.class));

        } else {

            requestForStoragePermission();

        }

    }


    @Override
    public void onResume() {

        /** To handle some critical situations, be sure that your app calls BillingClient.queryPurchases()
         * in your onResume() and onCreate() methods to ensure that all purchases are successfully processed
         * as described in processing purchases.
         * */
        if (reloadPurchaseItem) {
//            iapHelper.getPurchasedItems(); // todo getPurchasedItems callback
        } else {
            reloadPurchaseItem = true;
        }

//        mRewardedVideoAd.resume(this);
        checkIfRewardedAppInstalled();
        AdsUtils.removeBannerAds(this, coordinatorLayout);
        super.onResume();
        ReviewPrompt.maybeShow(this); // user came back from share/print/email after exporting
    }

    @Override
    public void onPause() {
        AppUtils.showLog(TAG, "onPause");
//        mRewardedVideoAd.pause(this);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
//        mRewardedVideoAd.destroy(this);
        super.onDestroy();
        AppUtils.showLog(TAG, "onDestroy");

        if (iapHelper != null) iapHelper.endConnection();
    }

    /**
     * TODO PAYMENT STUFFS STARTED -----------------------------------------------------------
     * Google Play Library V3.0.0   Updating...!!
     **/


    private HashMap<String, SkuDetails> mSkuDetailsHashMap = new HashMap<>();
    private _IAPHelper iapHelper;

    private void initializeBillingV3() {
        selectedSku = AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_SKU_NAME);
        iapHelper = new _IAPHelper(this, this);
    }

    /**
     * OnBuyButtonClicked
     * Here all @isSubscribes gives false as params
     */
    public void onPurchaseButtonClick(boolean isSubscribed) {

        FirebaseUserAnalytics.logFirebaseEvent(FirebaseUserAnalytics.CLICK_PURCHASE, selectedSku);
        AppUtils.showLog(TAG, "Launching purchase flow for PRODUCT.");

        if (!iapHelper.isBillingAvailable) {
            AppUtils.showOpenWebsiteDialog(this, getResources().getString(R.string.inappBillingNotSupported), "https://play.google.com/store/apps/details?id=com.google.android.gms", getResources().getString(R.string.update));
            return;
        }

        try {
            this.isSubscribeOrInAppPurchase = isSubscribed;
            if (isSubscribed) {
                launch(SkuConstants.SKU_MONTHLY_NEW, SUBS);
            } else {
                launch(selectedSku, INAPP);
            }
        } catch (Exception e) {
            e.printStackTrace();
            AppUtils.showLog(TAG, "Error launching purchase flow. Another async operation in progress.");
        }
    }


    private void launch(String sku, String type) {
        /** Query the Product details and listen to onIABProductDetailsResponse to launch the billing */
        iapHelper.queryProductDetailsAsync(this, sku, type);


    }


    @Override
    public void onSubsPurchasedHistoryResponse(List<com.android.billingclient.api.Purchase> purchasedSubsItems) {
        if (purchasedSubsItems != null && purchasedSubsItems.size() > 0) {
            for (com.android.billingclient.api.Purchase purchase : purchasedSubsItems) {

//                String sku = purchase.getSku();
                String sku = purchase.getProducts().get(0);
                AppUtils.saveDataInPreferences(SendActivity.this, SkuConstants.PURCHASED_SUBSCRIPTION, sku);

            }
        } else {
            /** If nothing is subscribed than set prefs is empty*/
            AppUtils.saveDataInPreferences(SendActivity.this, SkuConstants.PURCHASED_SUBSCRIPTION, "");
        }
    }

    @Override
    public void onInAppPurchasedHistoryResponse(List<com.android.billingclient.api.Purchase> purchasedInAppItems) {
        if (purchasedInAppItems != null && purchasedInAppItems.size() > 0) {
            for (com.android.billingclient.api.Purchase purchase : purchasedInAppItems) {
                String sku = purchase.getProducts().get(0);
                putSkuToPurchasedSkuArrayList(sku);
            }
            AppUtils.saveDataInPreferences(SendActivity.this, AppConstants.PURCHASED_TEMPLATE_JSON_STRING_ARRAY, purchasedSkuArrayList.toString());

        }
    }

    /**
     * This method is used to handle the purchased sku duplication
     * onInAppPurchasedHistoryResponse will call on onCreate and onResume so the same SKU name will be duplicated
     */
    void putSkuToPurchasedSkuArrayList(String sku) {
        if (!purchasedSkuArrayList.toString().contains(sku)) {
            purchasedSkuArrayList.put(sku);
        }
    }

    @Override
    public void onPurchaseCompleted(com.android.billingclient.api.Purchase purchase) {
        SendActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                AppUtils.showToast(SendActivity.this, "Purchase Successful");
                if (purchase != null) {
                    if (isSubscribeOrInAppPurchase) {
//                FirebaseUserAnalytics.logFirebaseEvent(FirebaseUserAnalytics.PURCHASED_SUBSCRIPTION, purchase.getSku());
                        FirebaseUserAnalytics.logFirebaseEvent(FirebaseUserAnalytics.PURCHASED_SUBSCRIPTION, purchase.getProducts().get(0));
                        String successMessage = getResources().getString(R.string.subscription_successful_message) + " " + getResources().getString(R.string.purchasedSuccessfulMessage_2);
                        AppUtils.showAlertDialog(SendActivity.this, getResources().getString(R.string.subscription_successful), successMessage);
//                AppUtils.saveDataInPreferences(SendActivity.this, SkuConstants.PURCHASED_SUBSCRIPTION, purchase.getSku());
                        AppUtils.saveDataInPreferences(SendActivity.this, SkuConstants.PURCHASED_SUBSCRIPTION, purchase.getProducts().get(0));
                    } else {
                        FirebaseUserAnalytics.logFirebaseEvent(FirebaseUserAnalytics.PURCHASED_TEMPLATE, selectedSku);
                        AppUtils.showAlertDialog(com.mobotechnology.cvmaker.module.resume_home.send_resume.SendActivity.this, getResources().getString(R.string.purchased) + ": " + SkuUtils.getSelectedTemplateName(SendActivity.this), getResources().getString(R.string.purchasedSuccessfulMessage2) + " " + SkuUtils.getSelectedTemplateName(SendActivity.this) + ". " + getResources().getString(R.string.pleaseSubscribeMessage));
//                putSkuToPurchasedSkuArrayList(purchase.getSku());
                        putSkuToPurchasedSkuArrayList(purchase.getProducts().get(0));
                        AppUtils.saveDataInPreferences(SendActivity.this, AppConstants.PURCHASED_TEMPLATE_JSON_STRING_ARRAY, purchasedSkuArrayList.toString());

                    }
                }
            }
        });
    }

    @Override
    public void OnUserCancelPurchase() {
        FirebaseUserAnalytics.logFirebaseEvent(FirebaseUserAnalytics.CANCLE_PURCHASE, selectedSku);

        SendActivity.this.runOnUiThread(new Runnable() {
            public void run() {

                String greetingMessage = getResources().getString(R.string.dontMissSpecialOffer);
                AlertDialog.Builder builder = new AlertDialog.Builder(SendActivity.this, R.style.MyDialogTheme).setTitle(getResources().getString(R.string.limitedTimeOffer) + "!!").setMessage("\n" + greetingMessage + getResources().getString(R.string.getAll50Templates) + "\n").setCancelable(false).setNeutralButton(getResources().getString(R.string.use_free), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(SendActivity.this, R.style.CustomAlertDialogTheme);
                        alertDialogBuilder.setTitle(getResources().getString(R.string.free) + "!!");
                        alertDialogBuilder.setMessage("\n" + getResources().getString(R.string.pleasePurchaseMessage) + "\n");
                        alertDialogBuilder.setCancelable(true);

                        alertDialogBuilder.setPositiveButton(getResources().getString(R.string.selectFreeTemplate), new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {

                                /** Tutorial for selecting templates and settings */
                                finishActivityWithIntent();

                            }
                        });
                        alertDialogBuilder.show();

                    }
                }).setNegativeButton(getResources().getString(R.string.offers) + "?", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        startActivity(new Intent(SendActivity.this, SubscribeActivity.class));
                    }
                }).setPositiveButton(getResources().getString(R.string.getNow), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        onPurchaseButtonClick(false);
                    }
                });

                AlertDialog dialog = builder.create();
                dialog.show();

                dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setTextColor(getResources().getColor(R.color.light_white2));
                dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(getResources().getColor(R.color.white));
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(getResources().getColor(R.color.white));

            }
        });


    }

    @Override
    public void OnBillingErrorResponse(String message) {
        SendActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                AppUtils.showToast(SendActivity.this, message);
            }
        });
    }

    @Override
    public void OnSubscriptionPriceSaved() {
        AppUtils.showLog(TAG, "OnSubscriptionPriceSaved");
        // TODO NOW Update UI
    }
}


