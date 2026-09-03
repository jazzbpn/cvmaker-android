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
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatImageButton;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.FileProvider;

import com.android.billingclient.api.SkuDetails;
import com.google.android.ads.nativetemplates.NativeTemplateStyle;
import com.google.android.ads.nativetemplates.TemplateView;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.OnUserEarnedRewardListener;
import com.google.android.gms.ads.nativead.NativeAd;
import com.google.android.gms.ads.nativead.NativeAdOptions;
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
import com.mobotechnology.cvmaker.module.main.model.MessageAdModel;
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
    private boolean isRewardedAdsClicked = false;

    private boolean isJustRewarded = false;
    private int rewardedCounter = 0;
    private int rewardedLeftApplicationCounter = 0;
    private int rewardedErrorCounter = 0;
    private boolean isShowInterstitialAdsForReward = false;
    private AlertDialog incompleteAlertDialog;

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
        loadRewardedVideoAd();

        /**@Updating Google play billing v3.0.0  **/
        initializeBillingV3();

        progressDialogTask();
        detectForHackerApps();

        if (!AppUtils.checkGooglePlayServices(this)) {
            AppUtils.showOpenWebsiteDialog(this, getResources().getString(R.string.inappBillingNotSupported), "https://play.google.com/store/apps/details?id=com.google.android.gms", getResources().getString(R.string.update));
        } else {
            if (AppUtils.getRandomValueWithBound(3) == 1) {
                AppSingleton.getInstance().showInterstitialAds(this);
            }
        }

        settingUpPDFPreview();
        storeFabIconTask();
//        rewardedAdsCallback();

        /** Print feature will not work before SDK_INT 19*/
        if (Build.VERSION.SDK_INT <= 18) {
            fab_print.setVisibility(View.GONE);
        }
        loadNativeAd();

    }

    private void showRewardedVideo() {
        AppUtils.showLog(TAG, "showRewardedVideo");

        if (mRewardedAd != null) {
            AppUtils.showLog(TAG, "showRewardedVideo mRewardedAd != null");
            Activity activityContext = this;
            rewardedAdsCallback();

            if (mRewardedAd != null) {
                mRewardedAd.show(activityContext, rewardItem -> {
                    // TODO ADS_2 onRewarded
                    AppUtils.showLog("REWARDED", "onRewarded");
                    rewardedCounter++;
                    isJustRewarded = true;
                    AppUtils.saveDataInPreferences(SendActivity.this, AppConstants.REWARDED_SUCCESS, "true");
                    AppUtils.saveDataInPreferences(SendActivity.this, AppConstants.REWARDED_VIDEO_LEFT_APPLICATION, "true");
                    AppUtils.showLog("REWARDED", rewardedCounter + "");

                    loadRewardedVideoAd();


                });
            }
        } else {
            loadRewardedVideoAd();
            AppUtils.showLog(TAG, "showRewardedVideo: The rewarded ad wasn't ready yet.");
        }
    }

    private RewardedAd mRewardedAd;
    //    private RewardedInterstitialAd mRewardedAd;
    private int retryCounter = 0;

    String rewarded_interstitial_id = "";

    private void loadRewardedVideoAd() {
        AppUtils.showLog(TAG, "loadRewardedVideoAd");

        String rewarded_id = "";
        if (BuildConfig.DEBUG) {
            rewarded_id = "ca-app-pub-3940256099942544/5224354917"; // TODO Only for debug purpose
            rewarded_interstitial_id = "ca-app-pub-3940256099942544/5354046379";
        } else {
            rewarded_id = "ca-app-pub-1830506164977974/7761309639";
            rewarded_interstitial_id = "ca-app-pub-1830506164977974/4024271533";

            if (retryCounter >= 3) {
                rewarded_id = "ca-app-pub-1830506164977974/4822947227";
                rewarded_interstitial_id = "ca-app-pub-1830506164977974/6267547959";
            }
        }
//        mRewardedVideoAd.loadAd(rewarded_id, new AdRequest.Builder().build());
//        RewardedInterstitialAd.load(this, rewarded_interstitial_id,
        RewardedAd.load(this, rewarded_id,
//                new AdRequest.Builder().build(), new RewardedInterstitialAdLoadCallback() {
                new AdRequest.Builder().build(), new RewardedAdLoadCallback() {
                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        // Handle the error.
                        AppUtils.showLog(TAG, "Ad: " + loadAdError.toString());
                        retryRewardedVideoAd();
                        AppUtils.reportFirebaseCrash(new Throwable(loadAdError.toString()));
                    }


                    @Override
//                    public void onAdLoaded(@NonNull RewardedInterstitialAd rewardedAd) {
                    public void onAdLoaded(@NonNull RewardedAd rewardedAd) {
                        mRewardedAd = rewardedAd;
                        AppUtils.showLog(TAG, "Ad: was loaded.");
                    }
                });


    }

    private void retryRewardedVideoAd() {
        retryCounter = retryCounter + 1;
        mRewardedAd = null;
        if (retryCounter < 3) {
            loadRewardedVideoAd();
        } else {
            if (retryCounter <= 5) {
                loadRewardedVideoAd();
            }
        }
    }


    private void rewardedAdsCallback() {
        if (mRewardedAd == null) return;

        mRewardedAd.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdClicked() {
                AppUtils.showLog("REWARDED", "Ad clicked");
                rewardedLeftApplicationCounter++;
                isRewardedAdsClicked = true;
                saveValueToTotalAppsPrefs();
                AppUtils.saveDataInPreferences(SendActivity.this, AppConstants.REWARDED_VIDEO_LEFT_APPLICATION, "true");
            }

            @Override
            public void onAdDismissedFullScreenContent() {
                AppUtils.showLog("REWARDED", "Ad: onRewardedVideoAdClosed");

                if (!isRewardedAdsClicked) {
                    showRewardVideoIncompleteAlertDialog(SendActivity.this, true, 0); // TODO error
                }

                if (rewardedCounter > 1) {
                    if (incompleteAlertDialog.isShowing()) incompleteAlertDialog.dismiss();
                }
            }

            @Override
            public void onAdFailedToShowFullScreenContent(AdError adError) {
                AppUtils.showLog(TAG, "Ad failed to show: " + adError.getMessage());
//                mRewardedAd = null;
                retryRewardedVideoAd(); // Ensure this has a retry limit
            }

            @Override
            public void onAdShowedFullScreenContent() {
                AppUtils.showLog(TAG, "Ad shown");
                // Reset flags when ad starts

            }
        });
    }


    private void saveValueToTotalAppsPrefs() {
        int totalApps = HackableUtilities.detectTotalAppInstalled(SendActivity.this);
        AppUtils.showLog(TAG, "TotalApps--" + totalApps);
        AppUtils.saveDataInPreferences(SendActivity.this, AppConstants.TOTAL_APPS, totalApps + "");
    }

    private void checkIfRewardedAppInstalled() {
        // todo check if rewarded user stuffs then

        try {
            if (!isRewardedAppInstalled) {

                int installedAppCount = HackableUtilities.detectTotalAppInstalled(this);

                String totalApps = AppUtils.getDataFromPreferences(this, AppConstants.TOTAL_APPS);
                String rewardVideoLeftApplication = AppUtils.getDataFromPreferences(this, AppConstants.REWARDED_VIDEO_LEFT_APPLICATION);
                String rewardedSuccess = AppUtils.getDataFromPreferences(this, AppConstants.REWARDED_SUCCESS);
                int viAdWatchCounterFromRemote = AppUtils.getViAdWatchCounterFromRemote(this);

                if (!totalApps.isEmpty() && !rewardVideoLeftApplication.isEmpty() && !rewardedSuccess.isEmpty()) {

                    /**
                     *
                     * If current install counter is greater than saved totalAppsCounter
                     * If is rewarded success
                     * If is throughRewardedVideoSuccess
                     *
                     * **/
                    if (installedAppCount > Integer.parseInt(totalApps) && Boolean.parseBoolean(rewardVideoLeftApplication) && Boolean.parseBoolean(rewardedSuccess)) {

                        rewardUser();

                    } else if (installedAppCount == Integer.parseInt(totalApps) && Boolean.parseBoolean(rewardVideoLeftApplication)
//                            && Boolean.parseBoolean(rewardedSuccess)
                    ) {

                        /**
                         * This means user follows the exact rules two times
                         * Enable download :: Only until app instance is remaining live
                         * */
//                        if (rewardedCounter > 1 || rewardedLeftApplicationCounter >= 1) {
//                        if (rewardedCounter > viAdWatchCounterFromRemote || rewardedLeftApplicationCounter >= 1) {
                            if (rewardedCounter > viAdWatchCounterFromRemote || rewardedLeftApplicationCounter > 1) {
//                        if (rewardedCounter > viAdWatchCounterFromRemote || rewardedLeftApplicationCounter > 0 || isRewardedAdsClicked) {

                            rewardUser();

                        } else {
                            /**
                             * Handling when the dialog always shown for the first time checking isAppLoadedOnce
                             * rewarded counter 0 means firstTime
                             * */
//                            if (rewardedCounter == 1) { // TODO this always appears need to handle this one too
//                            if (rewardedCounter <= viAdWatchCounterFromRemote) {
                            if (incompleteAlertDialog != null && !incompleteAlertDialog.isShowing()) // todo handling multi-dialog issue
                                showRewardVideoIncompleteAlertDialog(this, true, 0); // rewarded error
//                            }
                            alreadyRewardedTask();

                        }


                    } else {
                        alreadyRewardedTask();

                    }
                } else {
                    alreadyRewardedTask();
                }

            } else {
                rewardUser();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
//            Crashlytics.logException(ex);
        }

    }

    private void alreadyRewardedTask() {
        // TODO check for previous saved values and rewardUser
        String value = AppUtils.getDataFromPreferences(this, AppConstants.REWARDED_APP_INSTALLED);
        if (Boolean.parseBoolean(value)) {
            isRewardedAppInstalled = true;
        } else {

            /** Handling interstitial rewarded cases*/
            int installedAppCount = HackableUtilities.detectTotalAppInstalled(this);
            String totalApps = AppUtils.getDataFromPreferences(this, AppConstants.TOTAL_APPS);
            if (!totalApps.isEmpty()) {

                if (installedAppCount > Integer.parseInt(totalApps) && isShowInterstitialAdsForReward) {

//                     TODO call rewardUser() method
                    rewardUser();

                } else {
                    AppUtils.showLog(TAG, "installedAppCount = " + Integer.parseInt(totalApps));
                    AppUtils.showLog(TAG, "Interstitial NOT Rewarded");
                }
            }


        }
    }


    /**
     * Reward user by accessing him to share the template
     */
    private void rewardUser() {
        isRewardedAppInstalled = true;
        String value = AppUtils.getDataFromPreferences(this, AppConstants.REWARDED_APP_INSTALLED);
        if (value.isEmpty() || !Boolean.parseBoolean(value)) {
            AppUtils.showRewardedAlertDialog(this, mNativeAd, "", getResources().getString(R.string.app_rewarded_congrates));
            AppUtils.saveDataInPreferences(this, AppConstants.REWARDED_APP_INSTALLED, true + "");
        }

        if (isShowInterstitialAdsForReward) {
            isShowInterstitialAdsForReward = false;
        }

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

        AppSingleton.getInstance().showBannedAd(this, coordinatorLayout);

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


    private void taskWhenDialogCancel(final Context context, String message) {

        if (AppUtils.isApInstalin(context)) {
            message = getResources().getString(R.string.twoSimpleStepsForPremium);
        }

        String valueNeutral = getResources().getString(R.string.no_thanks);
        AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.MyDialogTheme)
//                .setMessage("\n" + getResources().getString(R.string.twoSimpleStepsForPremium) + "\n")

                .setMessage("\n" + message + "\n").setTitle(getResources().getString(R.string.finalStepToDownload)).setCancelable(true).setNeutralButton(valueNeutral, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                }).setPositiveButton(context.getResources().getString(R.string.ok_sure), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        showRewardedAds(context);
                        dialog.dismiss();
                    }
                });

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setTextColor(context.getResources().getColor(R.color.light_white4));
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(context.getResources().getColor(R.color.white));

    }

    public void showRewardVideoIncompleteAlertDialog(final Context context, Boolean isStepsIncomplete, int selectedViewId) {
        /** Used for dynamic message of rewarded ads */
        MessageAdModel.MessageAdsObj messageAdMode = new MessageAdModel(this).getMessageAds();

        if (!AppUtils.isRewardedAdsEnabled(context) && selectedViewId != 0) {

            AppUtils.showLog("ads_test_rewarded", "Sharing enabled inside ");
            shareFileWithReNameAlert(selectedViewId);

        } else {

            AppUtils.saveDataInPreferences(this, AppConstants.IS_REWARD_SHOWN, true + "");
            AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context, R.style.MyDialogTheme);
            String valueNeutral = getResources().getString(R.string.premium_features);
            String learnHow = getResources().getString(R.string.learn) + " " + getResources().getString(R.string.how);

            // TODO MESSAGE_ADS  make this Let's_watch_install and Note string dynamic
            String title = "";
            String message = getResources().getString(R.string.twoSimpleStepsForPremium);
            String note = getResources().getString(R.string.visit_link_msz);
            String letsWatchInstall = getResources().getString(R.string.letsWatchAndInstall);

            // TODO MESSAGE_ADS make this title and message  dynamic
            if (isStepsIncomplete) { // todo rewarded or not rewarded case
                title = getResources().getString(R.string.stepsIncomplete).toUpperCase() + " !!";
                if (messageAdMode != null) {
                    MessageAdModel.MessageBox box;
                    // todo use-case issue when user back press after earning 5 coins
                    if (isJustRewarded) {
                        box = messageAdMode.incomplete_rewarded;
                    } else {
                        box = messageAdMode.incomplete;
                    }
                    title = box.title;
                    message = box.message;
                    note = box.note;
                    letsWatchInstall = messageAdMode.install_button_title;
                }
            } else {
                title = getResources().getString(R.string.premiumForFree);
                if (messageAdMode != null) {
                    title = messageAdMode.complete.title;
                    message = messageAdMode.complete.message;
                    note = messageAdMode.complete.note;
                    letsWatchInstall = messageAdMode.install_button_title;
                }
            }

            // TODO 1. Learn How navigate to new video link only. Need to check if all past functionalities works
            if (AppUtils.isApInstalin(this)) {
                if (messageAdMode != null) {
                    if (isStepsIncomplete) {
                        note = messageAdMode.incomplete.note;
                    } else {
                        note = messageAdMode.complete.note;
                    }
                }

                message = getResources().getString(R.string.twoSimpleStepsForPremium);
                if (messageAdMode != null) {
                    if (isStepsIncomplete) {
                        message = messageAdMode.incomplete.message;
                    } else {
                        message = messageAdMode.complete.message;
                    }
                }
            } else {
                String val = AppUtils.getDataFromPreferences(context, AppConstants.GET_VAD_WATCH_COUNTER);
                try {
                    if (!val.isEmpty() && Integer.parseInt(val) > 0) {
                        int coinsVal = Integer.parseInt(val) + 1 - rewardedCounter;
                        String coinStr = "";
                        if (coinsVal > 1) {
                            coinStr = context.getResources().getString(R.string.coins);
                        } else {
                            coinStr = context.getResources().getString(R.string.coin);
                        }
                        title = context.getResources().getString(R.string.earn) + " " + coinsVal + " " + coinStr;
                        message = context.getResources().getString(R.string.to_unlock_the) + " " + coinsVal + " " + coinStr + ".";
                        note = context.getResources().getString(R.string.notes_by_watching);
                        letsWatchInstall = context.getResources().getString(R.string.lets_watch_and);
                    }
                } catch (Exception ex) {
                    AppUtils.showLog(TAG, ex.toString());
                }
            }


            alertDialogBuilder.setTitle(title);
            alertDialogBuilder.setMessage("\n" + message);
            alertDialogBuilder.setCancelable(true);

            incompleteAlertDialog = alertDialogBuilder.create();
            incompleteAlertDialog.setOnCancelListener(new DialogInterface.OnCancelListener() {
                @Override
                public void onCancel(DialogInterface dialog) {

                    // TODO MESSAGE_ADS make this dialog_cancel_message  dynamic
                    String dialog_cancel_message = getResources().getString(R.string.stepsIncompleteMessage2); // TODO ADS-change message
                    if (messageAdMode != null) {
                        dialog_cancel_message = messageAdMode.dialog_cancel_message;
                    }
                    taskWhenDialogCancel(context, dialog_cancel_message);

                }
            });

            View promptView = LayoutInflater.from(this).inflate(R.layout.prompt, null);
            CardView btn = promptView.findViewById(R.id.myButtonId);
            btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    isJustRewarded = false;
                    showRewardedAds(context);
                    incompleteAlertDialog.dismiss();

                }
            });

            TextView noteTextView = promptView.findViewById(R.id.textView); // TODO TODO ADS-change message description
            TextView letsWatchInstallTextView = promptView.findViewById(R.id.letsWatchInstall); // TODO ADS-change message lets watch and earn
            TextView learnHowTextView = promptView.findViewById(R.id.ic_help);
            TextView unlock_premium = promptView.findViewById(R.id.unlock_premium);
            learnHowTextView.setText(learnHow);
            unlock_premium.setText(valueNeutral);
            letsWatchInstallTextView.setText(letsWatchInstall);
            noteTextView.setText(note);

            learnHowTextView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // @todo read default link from AppUtils.getRewardedAdsVideoTutorialUrl(..)
                    // TODO MESSAGE_ADS make this video tutorial link dynamic
                    String link = AppUtils.getRewardedAdsVideoTutorialUrl(context);
                    if (messageAdMode != null) {
                        link = messageAdMode.tuto_link;
                    }
                    AppUtils.openUrlLink(context, link);
                }
            });
            unlock_premium.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(SendActivity.this, SubscribeActivity.class));
                }
            });


            incompleteAlertDialog.setView(promptView);
            incompleteAlertDialog.show();

        }

    }

    NativeAd mNativeAd;

    String native_ads_id = "ca-app-pub-1830506164977974/3180650079";


    private void loadNativeAd() {
        if (BuildConfig.DEBUG) native_ads_id = "ca-app-pub-3940256099942544/2247696110";
        AdLoader adLoader = new AdLoader.Builder(SendActivity.this, native_ads_id).forNativeAd(new NativeAd.OnNativeAdLoadedListener() {
                    @Override
                    public void onNativeAdLoaded(NativeAd nativeAd) {
                        AppUtils.showLog(TAG, "Ad: Native Ad Loaded");


                        if (isDestroyed()) {
                            nativeAd.destroy();
                            mNativeAd = null;
                            AppUtils.showLog(TAG, "Ad: Native Ad Destroyed");
                            return;
                        }

                        mNativeAd = nativeAd;

                    }
                })

                .withAdListener(new AdListener() {
                    @Override
                    public void onAdFailedToLoad(LoadAdError adError) {
                        // Handle the failure by logging, altering the UI, and so on.
//                        AppUtils.reportFirebaseCrash(new Throwable(adError.toString()));
                        AppUtils.showLog(TAG, "Ad: Native Ad Failed To Load");
                        mNativeAd = null;
                    }
                }).withNativeAdOptions(new NativeAdOptions.Builder().build()).build();

        adLoader.loadAd(new AdRequest.Builder().build());

    }

    private void sharingOptionEnablingOptionAlert(final Context context, final Boolean falgForErrorCase, final int selectedViewId) {

        // TODO need to recheck this method in REWARDED-OFF cases
        if (!AppUtils.isRewardedAdsEnabled(context) && selectedViewId != 0) {

            AppUtils.showLog("ads_test_rewarded", "Sharing enabled inside ");
            shareFileWithReNameAlert(selectedViewId);

        } else {
            String value = new SubsUtil().getSavedCurrencyMonthly(context);
            value = "Buy " + value; // TODO String

            AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(this, R.style.CustomAlertDialogTheme);
            alertDialogBuilder.setMessage("");
            alertDialogBuilder.setTitle(getResources().getString(R.string.unlockTemplateOption) + ":\n");
            alertDialogBuilder.setCancelable(true);
            alertDialogBuilder.setNeutralButton(getResources().getString(R.string.free_unlock), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {

                    showRewardVideoIncompleteAlertDialog(context, falgForErrorCase, selectedViewId);
//                    startActivity(new Intent(SendActivity.this, UnlockTemplateActivity.class));
                    loadNativeAd(); // this will reload the new native ads

                }
            });
            alertDialogBuilder.setPositiveButton(value, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {

                    startActivity(new Intent(SendActivity.this, SubscribeActivity.class));

                }
            });

            View dialogView = getLayoutInflater().inflate(R.layout.native_exit_layout, null);
            TemplateView template = dialogView.findViewById(R.id.my_template);
            template.setVisibility(View.GONE);
            AppCompatButton yesBtm = dialogView.findViewById(R.id.id_exit_pos_btm);
            AppCompatImageButton imageButton = dialogView.findViewById(R.id.id_exit_title);
            yesBtm.setVisibility(View.GONE);
            imageButton.setVisibility(View.GONE);
            if (mNativeAd != null) {
                NativeTemplateStyle styles = new NativeTemplateStyle.Builder().build();
                template.setStyles(styles);
                template.setVisibility(View.VISIBLE);
                template.setNativeAd(mNativeAd);
                alertDialogBuilder.setView(dialogView);
            }


            alertDialogBuilder.show();

        }

    }

    private void showRewardedAds(Context context) {
        try {
            AppUtils.showLog(TAG, "showRewardedAds");
//        if (mRewardedVideoAd.isLoaded()) {
//            mRewardedVideoAd.show();
            if (mRewardedAd != null) {
                showRewardedVideo();
            } else {
                AppUtils.showLog(TAG, "mRewardedAd == null");

                /**
                 * ELSE-CASE
                 *
                 * check if not load for one time
                 * (Counter is already increasing before checking)
                 * randomly if 1 show interstitial if 0 show alert dialog
                 * */
                rewardedErrorCounter = rewardedErrorCounter + 1;
                if (rewardedErrorCounter > 1) {
                    int randValue = AppUtils.getRandomValueWithBound(3);
                    AppUtils.showLog(TAG, "show_ " + randValue);
                    if (rewardedErrorCounter >= 2) {
                        rewardUser();
                        return;
                    }
                    if (randValue == 1) {
                        if (incompleteAlertDialog != null && incompleteAlertDialog.isShowing()) {
                            incompleteAlertDialog.dismiss();
                        }
                        // todo better if we use rewarded interstitial-video ad
                        //  and check if not loaded show dialog
                        AppSingleton.getInstance().showInterstitialAds(this);
//                    AppUtils.showToast(context, getResources().getString(R.string.poor_internet));
                        AppUtils.showToast(context, "Please watch one more time."); // TODO STRING
                        AppUtils.showLog(TAG, "show_alert");
                        loadRewardedVideoAd();
                    } else {
                        AppUtils.showLog(TAG, "show_ads");
                        isShowInterstitialAdsForReward = true;
                        if (incompleteAlertDialog != null && incompleteAlertDialog.isShowing()) {
                            incompleteAlertDialog.dismiss();
                        }
                        AppSingleton.getInstance().showInterstitialAds(this);// todo better if we use rewarded interstitial ad
                        loadRewardedVideoAd();
                    }

                } else {
                    AppUtils.showLog(TAG, "show_alert");
                    AppUtils.showAlertDialog(context, getResources().getString(R.string.poor_internet), getResources().getString(R.string.unableToLoadVideo));
                    loadRewardedVideoAd();
                }
            }
        } catch (Exception ex) {
            AppUtils.reportFirebaseCrash(ex);
        }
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
        saveValueToTotalAppsPrefs();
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


