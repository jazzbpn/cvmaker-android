package com.mobotechnology.cvmaker.module.main;

import android.app.ActivityManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatImageButton;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.ads.nativetemplates.NativeTemplateStyle;
import com.google.android.ads.nativetemplates.TemplateView;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.nativead.NativeAd;
import com.google.android.gms.ads.nativead.NativeAdOptions;
import com.google.android.material.navigation.NavigationView;
import com.google.android.ump.ConsentForm;
import com.google.android.ump.FormError;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.mobotechnology.cvmaker.BuildConfig;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_analytics.FirebaseUserAnalytics;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.ReviewPrompt;
import com.mobotechnology.cvmaker.app_utils.DefaultDataUtils;
import com.mobotechnology.cvmaker.app_utils.FileUtils;
import com.mobotechnology.cvmaker.app_utils.FileUtilsQ;
import com.mobotechnology.cvmaker.app_utils.Io;
import com.mobotechnology.cvmaker.app_utils.SkuUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.constants.AppLinks;
import com.mobotechnology.cvmaker.app_utils.constants.AppUrlConstants;
import com.mobotechnology.cvmaker.app_utils.show_case.constants.ShowCaseConstants;
import com.mobotechnology.cvmaker.app_utils.show_case.utils.ShowCaseUtils;
import com.mobotechnology.cvmaker.app_utils.view_utils.AdsUtils;
import com.mobotechnology.cvmaker.app_utils.view_utils.AppProminantDialogs;
import com.mobotechnology.cvmaker.app_utils.view_utils.BitmapUtils;
import com.mobotechnology.cvmaker.database.MySQLiteAdapter;
import com.mobotechnology.cvmaker.module.letters.constants.LetterConstants;
import com.mobotechnology.cvmaker.module.letters.cover_letter.CoverLetterActivity;
import com.mobotechnology.cvmaker.module.letters.other_letters.OtherLettersActivity;
import com.mobotechnology.cvmaker.module.main.adapter.MainGridAdapter;
import com.mobotechnology.cvmaker.module.main.constants.MainConstants;
import com.mobotechnology.cvmaker.module.main.constants.MainPrefsConstants;
import com.mobotechnology.cvmaker.module.main.event.RecyclerListItemClick;
import com.mobotechnology.cvmaker.module.main.model.MainGridModel;
import com.mobotechnology.cvmaker.module.other.app_feedback.FeedbackActivity;
import com.mobotechnology.cvmaker.module.other.exported_resume.ExportedResumeActivity;
import com.mobotechnology.cvmaker.module.other.interview_qn.InterviewQnActivity;
import com.mobotechnology.cvmaker.module.other.language.LanguageActivity;
import com.mobotechnology.cvmaker.module.other.tutorial.TutorialActivity;
import com.mobotechnology.cvmaker.module.premium.StoreActivity;
import com.mobotechnology.cvmaker.module.premium.SubscribeActivity;
import com.mobotechnology.cvmaker.module.resume_home.section.SectionActivity;
import com.mobotechnology.cvmaker.module.resume_home.section.model.FirebaseAppVersion;
import com.mobotechnology.cvmaker.module.resume_home.section.model.SectionHeaderModel;
import com.mobotechnology.cvmaker.module.settings.settings_user.AppSettings;
import com.mobotechnology.cvmaker.module.sign_in.account.AccountActivity;
import com.mobotechnology.cvmaker.module.sign_in.login.LoginActivity;
import com.mobotechnology.cvmaker.module.sign_in.utils.SignInConstants;
import com.mobotechnology.cvmaker.module.sign_in.utils.SigningUtils;
import com.mobotechnology.cvmaker.singleton.AdsServices;
import com.mobotechnology.cvmaker.singleton.AppSingleton;
import com.mobotechnology.cvmaker.singleton.ConsentManager;
import com.mobotechnology.cvmaker.user_data.SaveUserData;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.Target;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

//import android.support.annotation.NonNull;
//import androidx.coordinatorlayout.widget.CoordinatorLayout;
//import com.google.android.material.navigation.NavigationView;
//import android.support.v4.content.ContextCompat;
//import android.support.v4.view.GravityCompat;
//import android.support.v4.widget.DrawerLayout;
//import android.support.v7.app.ActionBarDrawerToggle;
//import android.support.v7.app.AlertDialog;
//import android.support.v7.app.AppCompatActivity;
//import android.support.v7.widget.GridLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//import androidx.appcompat.widget.Toolbar;


public class MainActivity extends BaseActivity implements NavigationView.OnNavigationItemSelectedListener, RecyclerListItemClick {

    private static final String TAG = MainActivity.class.getSimpleName();


    private static final int USER_FEEDBACK_REQUEST_CODE = 2020;
    private static final int RESUME_PROFILE_REQUEST_CODE = 20101;
    private static final int RESUME_CREATE_REQUEST_CODE = 20100;
    private static final int OTHER_LETTER_REQUEST_CODE = 20108;
    private static final int COVER_LETTER_REQUEST_CODE = 20109;

    @BindView(R.id.nav_view)
    NavigationView navigationView;

    @BindView(R.id.drawer_layout)
    DrawerLayout drawerLayout;

    @BindView(R.id.toolbar)
    Toolbar toolbar;

    /**
     * APP UPDATE VARS---------------
     */
    @BindView(R.id.updateInfo)
    TextView updateInfo;

    @BindView(R.id.update)
    TextView updateButton;

    @BindView(R.id.linear_layout)
    LinearLayout linearLayout;

    FirebaseAppVersion model;
    /**
     * APP UPDATE VARS---------------
     */

    /**
     * App Rating view only for poor countries
     */

    @BindView(R.id.linear_layout_rating)
    LinearLayout linear_layout_rating;

    @BindView(R.id.rate)
    TextView rate;

    /**
     * App Rating view only for poor countries
     */

    @BindView(R.id.coordinator_layout)
    CoordinatorLayout coordinatorLayout;

    @BindView(R.id.recycler_view)
    RecyclerView recyclerView;

    private ArrayList<Object> arrayList = new ArrayList<>();
    private MainGridAdapter adapter;

    boolean doubleBackToExitPressedOnce = false;

    private ImageView userProfileImage;
    private TextView userName, userEmail;

    /**
     * Ads service Intent
     */
    private Intent adsServiceIntent;
    private ConsentManager consentManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        LanguageUtils.setLocaleLanguage(getBaseContext());
        setContentView(R.layout.activity_main);
        ButterKnife.bind(this);

        setSupportActionBar(toolbar);
        navigationDrawerTask();
        recyclerViewJob();

        getAppVersionInfo();
        showRatingViewForPoorCountries();

        DefaultDataUtils.setUpDefaultData(this);
        showDialogIfDeviceMemoryIsLow();
        consentInfoTask();
    }

    private void consentInfoTask() {
        consentManager = new ConsentManager(this);
        consentManager.gatherConsent(
                consentError -> {
                    if (consentError != null) {
                        // Consent not obtained in current session.
                        Log.i(
                                TAG,
                                "Consent Error: "
                                        + String.format(
                                        "%s: %s", consentError.getErrorCode(), consentError.getMessage()));
                    }

                    if (consentManager.canRequestAds()) {
                        showBannerAds();
                        loadNativeAd();
                    } else {
                        Log.i(TAG, "Consent not available to request ads");
                        showAlertDialog();
                    }

                    // Check ConsentInformation.getPrivacyOptionsRequirementStatus() to see the BUTTON should
                    // be shown or hidden.
                    if (consentManager.areGDPRConsentMessagesRequired()) {
                        Log.i(TAG, "Consent not available to request ads");
                    }


                });
    }

    private void showAlertDialog() {
        // Create an AlertDialog.Builder
        AlertDialog.Builder builder = new AlertDialog.Builder(this);


        // Set the title and message for the dialog
        builder.setTitle("Alert!") // todo string
                .setMessage("Looks like you are not interested with the Ads Version. Please select with one of the option.");

        // Set the positive button and its click listener
        builder.setPositiveButton("Continue with Ads", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // Handle positive button click
                // You can perform an action or dismiss the dialog

                dialog.dismiss();
                consentManager.showPrivacyOptionsForm(MainActivity.this, new ConsentForm.OnConsentFormDismissedListener() {
                    @Override
                    public void onConsentFormDismissed(@Nullable FormError formError) {
                        Log.i(TAG, "Consent not available to request ads");

                    }
                });
            }
        });

        // Set the negative button and its click listener
        builder.setNegativeButton("Buy $2.78", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // Handle negative button click
                // You can perform an action or dismiss the dialog
                dialog.dismiss();
                startActivity(new Intent(MainActivity.this, SubscribeActivity.class));
            }
        });

        // Create and show the AlertDialog
        AlertDialog dialog = builder.create();
        dialog.setCancelable(false);
        dialog.show();
    }

    @OnClick(R.id.update)
    public void onUpdateAppViewClicked(View view) {

        try {
            if (model.getIsUpdateOrPromo() == 1) {
                AppUtils.openUrlLink(this, getResources().getString(R.string.appLink));
            } else if (model.getIsUpdateOrPromo() == 2) {
                AppUtils.openUrlLink(this, model.getPromo_link());
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }

    @OnClick(R.id.updateInfo)
    public void showDifferentUpdateFeaturesMessage(View view) {

        try {

            if (model.getIsUpdateOrPromo() == 1) {
                showUpdateDialogOnUpdateMessageClicked(this);
            } else if (model.getIsUpdateOrPromo() == 2) {
                showPromotionDialogOnPromotionMessageClicked(this);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }

    /**
     * Show dialog when update message clicked
     */
    private void showUpdateDialogOnUpdateMessageClicked(final Context context) {

        try {

            AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.MyDialogTheme)
                    .setMessage(model.getMessage())
                    .setCancelable(true)
                    .setTitle(R.string.new_features)
                    .setPositiveButton(context.getResources().getString(R.string.update), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                            AppUtils.openUrlLink(context, context.getResources().getString(R.string.appLink));

                        }
                    });

            AlertDialog dialog = builder.create();
            dialog.show();

            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(context.getResources().getColor(R.color.white));

        } catch (Exception ex) {

            ex.printStackTrace();

        }

    }


    /**
     * Show promotion dialog when update message clicked
     */
    private void showPromotionDialogOnPromotionMessageClicked(final Context context) {

        try {

            AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.MyDialogTheme)
                    .setMessage(model.getMessage())
                    .setCancelable(true)
                    .setPositiveButton(model.getPromo_button(), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                            AppUtils.openUrlLink(context, model.getPromo_link());

                        }
                    });

            AlertDialog dialog = builder.create();
            dialog.show();

            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(context.getResources().getColor(R.color.white));

        } catch (Exception ex) {

            ex.printStackTrace();

        }

    }


    @OnClick(R.id.linear_layout_rating)
    public void onRateViewClick() {

        if (AppUtils.isNetworkConnected(this)) {

            AppUtils.openUrlLink(this, getResources().getString(R.string.appLink));
            AppUtils.saveDataInPreferences(this, AppConstants.IS_USER_RATED_APP_TO_PLAYSTORE, true + "");
            linear_layout_rating.setVisibility(View.GONE);

        }

    }

    private void showRatingViewForPoorCountries() {

        // create settings from FB-DB and handle accordingly

        /*** NO NEED THIS cause iw only solves when the view is GONE case what is view is visible and need to hide? */
//        if (linearLayout.getVisibility() == View.GONE) {

        if (AppUtils.isRatingBannerForPoorCountries(this)) {

            if (AppUtils.isCountryPoor(this) || AppUtils.isSpecialAppOfferEnabled(this)) {

                if (AppUtils.isShowcaseShowDone(this)) {

                    if (!AppUtils.isRewardDialogShown(this)) {

                        if (!AppUtils.isAppRatedOnce(this)) {

                            if (AppUtils.isNetworkConnected(this)) {

                                linear_layout_rating.setVisibility(View.VISIBLE);

                            }
                        } else {
                            linear_layout_rating.setVisibility(View.GONE);
                        }

                    } else {
                        linear_layout_rating.setVisibility(View.GONE);
                    }

                }

            }

        } else {
            linear_layout_rating.setVisibility(View.GONE);
        }


//        }

    }

    private void showBannerAds() {
        if (ShowCaseUtils.isShowCaseAlreadyShown(this, ShowCaseConstants.HOME_SHOWCASE_DONE)) {

            AppSingleton.getInstance().showBannedAd(this, coordinatorLayout);

        }
    }

    private void showInterrestitialAds() {
        if (ShowCaseUtils.isShowCaseAlreadyShown(this, ShowCaseConstants.HOME_SHOWCASE_DONE)) {

            if (AppUtils.isCountryPoor(this)) {

                if (AppUtils.getRandomValueWithBound(4) == 1) {

                    AppSingleton.getInstance().showInterstitialAds(this);

                }

            } else {

                if (AppUtils.getRandomValueWithBound(4) == 1) {

                    AppSingleton.getInstance().showInterstitialAds(this);

                }

            }

        }
    }

    private void getAppVersionInfo() {

        /** TODO TODO SENSIBLE DATA MODEL
         * isAppUpdateOrPromotion -> 1: refers to update and 2: refers to promotion
         * compulsory_update_min_ver -> Compulsory update minimum version of the app
         * compulsory_update_required -> Check if compulsory update is required
         * message -> message to be displayed in dialog
         * promo_link -> Promotional app link
         * promo_button -> Button in the promotional message
         * short_message -> message to be displayed in textView
         * isHackable ->
         * IS_BETA -> Used to show normal flow when as is released to approved by PlayStore
         * RATING_BANNER -> Weather to show rating banner to poor countries
         * message_ads -> json-object message for dynamic dialog message for rew_ads
         * todo @read vidAdViewCount start from 0 so, 1 it means counter should run 2 times
         * vidAdViewCount -> int to show the video view count while unlock template
         * unlock_coins -> int to show the video view count to 3 coins while unlock template
         * **/

        /**
         * TODO if update need to be done then, these fields need to be changed
         * app_version_code, compulsory_update_min_ver, compulsory_update_required, isUpdateOrPromo, message, short_message
         *
         * TODO if promotion need to be done then, these fields need to be changed
         * isUpdateOrPromo, message, short_message, promo_button, promo_link
         *
         * */

        try {
            AppSingleton.getInstance().getFireBaseDatabaseSettingsReference().addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    try {
                        if (dataSnapshot.exists()) {
                            model = dataSnapshot.getValue(FirebaseAppVersion.class);
                            if (model != null) {

                                if (model.getIsUpdateOrPromo() == 1) {
                                    int version_code = BuildConfig.APP_VERSION_CODE;
                                    /** First checkout if compulsory update is needed */
                                    if (model.getCompulsory_update_required()) {
                                        if (version_code < model.getCompulsory_update_min_ver()) {
                                            showCompulsoryUpdateDialog(MainActivity.this, model.getMessage());
                                            return;
                                        }
                                    }

                                    /** If not compulsory update needed then normal update message */
                                    if (version_code < model.getApp_version_code()) {
                                        updateInfo.setText(model.getShort_message());
                                        linearLayout.setVisibility(View.VISIBLE);
                                        updateButton.setText(getResources().getString(R.string.update));
                                    } else {
                                        linearLayout.setVisibility(View.GONE);
                                    }
                                } else if (model.getIsUpdateOrPromo() == 2) {
                                    updateInfo.setText(model.getShort_message());
                                    linearLayout.setVisibility(View.VISIBLE);
                                    updateButton.setText(model.getPromo_button());
                                } else {
                                    linearLayout.setVisibility(View.GONE);
                                }

                                AppUtils.saveDataInPreferences(MainActivity.this, AppConstants.isHackable, String.valueOf(model.getHackable_enabled()));
                                AppUtils.saveDataInPreferences(MainActivity.this, AppConstants.isFullVersionSpecialOffer, String.valueOf(model.getFull_version_special_offer()));
                                AppUtils.saveDataInPreferences(MainActivity.this, AppConstants.isShowWaterMark, String.valueOf(model.getShow_water_mark()));
                                AppUtils.saveDataInPreferences(MainActivity.this, AppConstants.poor, String.valueOf(model.getPoor()));
                                AppUtils.saveDataInPreferences(MainActivity.this, AppConstants.HACKER_APPS, String.valueOf(model.getHacker_app()));
                                AppUtils.saveDataInPreferences(MainActivity.this, AppConstants.SHOW_REWARDED_SETTINGS, String.valueOf(model.getShow_rewarded()));
                                AppUtils.saveDataInPreferences(MainActivity.this, AppConstants.SHOW_REWARDED_URL, String.valueOf(model.getShow_rewarded_url()));
                                AppUtils.saveDataInPreferences(MainActivity.this, AppConstants.GET_FREE_COUNTER_REMOTE, String.valueOf(model.getIsFreeCounter()));
                                AppUtils.saveDataInPreferences(MainActivity.this, AppConstants.GET_VAD_WATCH_COUNTER, String.valueOf(model.getVidAdViewCount()));
//                                AppUtils.saveDataInPreferences(MainActivity.this, AppConstants.GET_UNLOCK_COINS, String.valueOf(model.getUnlock_coins()));
                                AppUtils.saveDataInPreferences(MainActivity.this, AppConstants.IS_BETA, String.valueOf(model.getBeta()));
                                AppUtils.saveDataInPreferences(MainActivity.this, AppConstants.RATING_BANNER, String.valueOf(model.getRating_banner()));
                                AppUtils.saveDataInPreferences(MainActivity.this, AppConstants.tList, String.valueOf(model.gettList()));
                                AppUtils.saveDataInPreferences(MainActivity.this, AppConstants.message_ad, String.valueOf(model.getMessage_ad()));
                                AppUtils.saveDataInPreferences(MainActivity.this, AppConstants.isadinstaLn, String.valueOf(model.getAdinstal()));

                                loadAndSaveTemplatesToDB(MainActivity.this);
//                                new TempDownloaderService(MainActivity.this).execute();
                                AppUtils.showLog("", "");

                            }

                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }

                }

                @Override
                public void onCancelled(DatabaseError databaseError) {
                    Log.i(TAG, databaseError.getMessage());
                }
            });
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /**
     * Compulsory Update App Dialog
     */
    private void showCompulsoryUpdateDialog(final Context context, String message) {

        linearLayout.setVisibility(View.GONE);
        AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.MyDialogTheme)
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton(context.getResources().getString(R.string.ok_sure), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        AppUtils.openUrlLink(context, context.getResources().getString(R.string.appLink));
                        finish();
                    }
                });

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(context.getResources().getColor(R.color.white));
    }

    private void navigationDrawerTask() {
        TextView toolbarTitle = toolbar.findViewById(R.id.toolbar_title);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
            if (BuildConfig.PLAYSTORE_MODE) {
                toolbarTitle.setText("ResumePDF.com");
            } else {
                toolbarTitle.setText("Debug");
            }
        }
        toolbarTitle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AppUtils.openUrlLink(MainActivity.this, AppUrlConstants.URL_WEBSITE);
            }
        });
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close) {
            @Override
            public void onDrawerOpened(View drawerView) {
                super.onDrawerOpened(drawerView);
                settingUpCounterToExportedResume();
                setUpDrawerPremiumIcon();
            }

            @Override
            public void onDrawerClosed(View drawerView) {
                super.onDrawerClosed(drawerView);
            }
        };
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        navigationView.setNavigationItemSelectedListener(this);

        setUpDrawerPremiumIcon();
        headerLayoutTask();
        // exported-PDF counter is loaded in onResume, off the main thread
    }

    /** Counts exported PDFs off the main thread (a MediaStore query here was the app's top ANR). */
    private void settingUpCounterToExportedResume() {
        final android.content.Context app = getApplicationContext();
        Io.run(this, () -> Build.VERSION.SDK_INT > 28
                ? FileUtilsQ.getExternalPDFFileList(app).size()
                : Integer.parseInt(FileUtils.getExportedFileListSize()), counter -> {
            int count = counter == null ? 0 : counter;
            TextView view = (TextView) navigationView.getMenu().findItem(R.id.nav_exported_resume).getActionView();
            if (view != null) view.setText(String.valueOf(count));
            if (adapter != null) adapter.setDownloadsCount(count);
        });
    }

    private void setUpDrawerPremiumIcon() {
        Menu nav_menu = navigationView.getMenu();

        /**
         * Hide subscribe drawer menu button if country is poor
         */
        if (AppUtils.isCountryPoor(this)) {
            nav_menu.findItem(R.id.nav_subscribe).setVisible(false);
//            nav_menu.findItem(R.id.nav_subscribe).setVisible(true);
            nav_menu.findItem(R.id.nav_store).setVisible(false);
        } else {

            /**
             * 1. Show subscribe drawer menu button if country is poor
             * 2. Replace subscribe drawer menu button with premium if already subscribed
             * */
            if (SkuUtils.checkIfAlreadySubscribed(this)) {
                nav_menu.findItem(R.id.nav_subscribe).setVisible(true);
                nav_menu.findItem(R.id.nav_store).setVisible(false);
                nav_menu.findItem(R.id.nav_subscribe).setIcon(R.drawable.ic_premium_badge);
                nav_menu.findItem(R.id.nav_subscribe).setTitle(getResources().getString(R.string.full_version));
            } else {
                /**
                 * check if already purchase one template
                 * if purchased show nav_store button else nav_subscribe
                 * */
                boolean value = SkuUtils.isUserHasBoughtAtLeastOneTemplate(this);
                if (value) {
                    nav_menu.findItem(R.id.nav_store).setVisible(true);
                    nav_menu.findItem(R.id.nav_subscribe).setVisible(false);
                } else {
                    nav_menu.findItem(R.id.nav_subscribe).setVisible(true);
                    nav_menu.findItem(R.id.nav_store).setVisible(false);
                }
            }
        }

        /**
         * Check if the items is purchased and show the list
         * Highlight SUBSCRIBE button with some subs-fancy message
         * If no purchased items highlight SUBS-OPTION
         * */
    }

    private void headerLayoutTask() {
        View headerLayout = navigationView.getHeaderView(0);
        headerLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                drawerLayout.closeDrawer(GravityCompat.START);
                flipLoginAndAccountActivity();

            }
        });
        userProfileImage = headerLayout.findViewById(R.id.imageView);
        userName = headerLayout.findViewById(R.id.user_name);
        userEmail = headerLayout.findViewById(R.id.user_email);

    }

    private void flipLoginAndAccountActivity() {

        if (SigningUtils.isUserSignedIn(this)) {
            openAccountActivity();
        } else {
            openLoginActivity();
        }

    }

    private void openLoginActivity() {

        Intent loginIntent = new Intent(MainActivity.this, LoginActivity.class);
        startActivity(loginIntent);
//        overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

    }

    private void openAccountActivity() {
        Intent accountIntent = new Intent(MainActivity.this, AccountActivity.class);
        startActivityForResult(accountIntent, RESUME_PROFILE_REQUEST_CODE); //
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out);
    }

    private void recyclerViewJob() {

        AppUtils.showLog(TAG, "recyclerViewJob");
        initDataArrayList();
        recyclerView.setHasFixedSize(true);
        GridLayoutManager mLayoutManager = new GridLayoutManager(this, 2);
        mLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                switch (adapter.getItemViewType(position)) {
                    case MainGridAdapter.TYPE_HEADER:
                        return 2;

                    case MainGridAdapter.TYPE_ITEM:
                        return 1;

                    default:
                        return 1;
                }
            }
        });
        recyclerView.setLayoutManager(mLayoutManager);
        adapter = new MainGridAdapter(this, arrayList);
        recyclerView.setAdapter(adapter);

    }

    private void initDataArrayList() {

        arrayList.add(new SectionHeaderModel(getString(R.string.create), ""));
        arrayList.add(new MainGridModel(
                MainConstants.ID_RESUME, getString(R.string.createCVOrResume), ContextCompat.getColor(this, R.color.layout_bg_transparent), R.drawable.ic_edit));
        arrayList.add(new MainGridModel(
                MainConstants.ID_COVER_LETTER, getString(R.string.create_cover_letter), ContextCompat.getColor(this, R.color.layout_bg_transparent), R.drawable.letter_cover));
        arrayList.add(new MainGridModel(
                MainConstants.ID_RESIGNATION_LETTER, getString(R.string.create_resignation_letter), ContextCompat.getColor(this, R.color.layout_bg_transparent), R.drawable.resignation_letter));
        arrayList.add(new MainGridModel(
                MainConstants.ID_PROMOTION_LETTER, getString(R.string.create_promotion_letter), ContextCompat.getColor(this, R.color.layout_bg_transparent), R.drawable.promotion_letter));

        arrayList.add(new SectionHeaderModel(getString(R.string.others), ""));
        arrayList.add(new MainGridModel(
                MainConstants.ID_DOWNLOADS, getString(R.string.downloads), ContextCompat.getColor(this, R.color.layout_bg_transparent), R.drawable.ic_download));
        arrayList.add(new MainGridModel(
                MainConstants.ID_JOB_INTERVIEW, getString(R.string.title_activity_interview_qn), ContextCompat.getColor(this, R.color.layout_bg_transparent), R.drawable.interview_qn));


        arrayList.add(new SectionHeaderModel(getString(R.string.customer_support), ""));
        arrayList.add(new MainGridModel(
                MainConstants.ID_VIDEO_TUTORIAL, getString(R.string.video_tutorial), ContextCompat.getColor(this, R.color.layout_bg_transparent), R.drawable.video_tutorial));
        arrayList.add(new MainGridModel(
                MainConstants.ID_CONTACT_US, getString(R.string.feedback_problem), ContextCompat.getColor(this, R.color.layout_bg_transparent), R.drawable.ic_message));


    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.action_profile) {

            flipLoginAndAccountActivity();

        } else if (id == R.id.action_language) {

            openLanguageDialog();

        }

        return super.onOptionsItemSelected(item);
    }

    private void openLanguageDialog() {
//        LanguageDialogFragment.newInstance().show(getSupportFragmentManager(), "");
//        LanguageUtils.showLanguageDialog(MainActivity.this);

        Intent mIntent = new Intent(this, LanguageActivity.class);
        startActivity(mIntent);
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out); // push


    }

    private void finishTask() {
        finish();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {

        drawerLayout.closeDrawer(GravityCompat.START);

        int id = menuItem.getItemId();

        if (id == R.id.nav_exported_resume) {

            navigateDownloadActivity();

        } else if (id == R.id.nav_feedback) {

            navigateFeedbackActivity();

        } else if (id == R.id.nav_subscribe) {

            navigateSubscribeActivity();

        } else if (id == R.id.nav_store) {

            navigateStoreActivity();

        } else if (id == R.id.nav_spotlight_tour) {

            reInitiateShowCaseView();

        } else if (id == R.id.nav_video_tutorial) {

            navigateVideoTutorial();

        } else if (id == R.id.nav_interview_qns) {

            navigateInterviewQuestions();

        } else if (id == R.id.nav_donate || id == R.id.nav_donate_coffee) {

            AppUtils.openUrlLink(this, AppLinks.APP_DONATE_PAYPAL);

        } else if (id == R.id.nav_invite) {

            AppUtils.inviteAndShareWithFriends(this);

        } else if (id == R.id.nav_app_settings) {

            navigateUserSettings();

        } else if (id == R.id.nav_app_pro) {

            AppUtils.openUrlLink(this, AppLinks.APP_URL_PRO);

        }

        return true;
    }

    private void navigateStoreActivity() {
        startActivity(new Intent(this, StoreActivity.class));
    }

    private void navigateInterviewQuestions() {
        startActivity(new Intent(this, InterviewQnActivity.class));
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out); // push
    }

    private void navigateVideoTutorial() {
        Intent intent = new Intent(this, TutorialActivity.class);
        startActivity(intent);
    }

    private void navigateUserSettings() {
        startActivity(new Intent(this, AppSettings.class));
    }

    private void navigateSubscribeActivity() {
        startActivity(new Intent(this, SubscribeActivity.class));
    }

    public void navigateDownloadActivity() {

        Intent myResumeIntent = new Intent(this, ExportedResumeActivity.class);
        startActivity(myResumeIntent);
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out); // push

    }

    private void reInitiateShowCaseView() {


        ShowCaseUtils.clearShowCaseFlags(this);
        FirebaseUserAnalytics.logFirebaseEvent(FirebaseAnalytics.Event.TUTORIAL_BEGIN, FirebaseUserAnalytics.TUTORIAL_START);
        adapter.notifyDataSetChanged();

    }

    private void navigateFeedbackActivity() {
        Intent intent = new Intent(this, FeedbackActivity.class);
        startActivityForResult(intent, USER_FEEDBACK_REQUEST_CODE);
    }

    private void navigateCoverLetter() {
        Intent coverLetterIntent = new Intent(this, CoverLetterActivity.class);
        coverLetterIntent.putExtra(LetterConstants.NAVIGATE_FROM_OTHER_ACTIVITY, "true");
        startActivityForResult(coverLetterIntent, COVER_LETTER_REQUEST_CODE);
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out); // push
    }

    private void navigateOtherLetter(String letter_type_value, String title, String letter_id) {

        Intent intent = new Intent(this, OtherLettersActivity.class);
        intent.putExtra(LetterConstants.TITLE, title);
        intent.putExtra(LetterConstants.LETTER_TYPE, letter_type_value);
        intent.putExtra(LetterConstants.LETTER_ID, letter_id);
        startActivityForResult(intent, OTHER_LETTER_REQUEST_CODE);
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out); // push

    }

    @SuppressWarnings("unchecked")
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        AdsUtils.removeBannerAds(this, coordinatorLayout);

        switch (requestCode) {
            case USER_FEEDBACK_REQUEST_CODE:

                String is_rated = AppUtils.getDataFromPreferences(this, AppConstants.IS_USER_RATED_APP_TO_PLAYSTORE);
                if (!Boolean.parseBoolean(is_rated)) {

                    String isRatedFive = AppUtils.getDataFromPreferences(this, AppConstants.IS_USER_RATED_FIVE_INTERNALLY);
                    if (Boolean.parseBoolean(isRatedFive)) {
                        AppProminantDialogs.showEnjoyingAppDialog(this);
                    }

                }
                break;
            case RESUME_PROFILE_REQUEST_CODE:

                if (resultCode == RESULT_FIRST_USER) {

                    // TODO showcase view from Account-Profile-Activity
//                    reInitiateShowCaseView();

                }

                break;
            case RESUME_CREATE_REQUEST_CODE:
//                if (resultCode == RESULT_OK) {
                showRatingViewForPoorCountries();
//                }
                /**
                 * inorder to remove the animated ripple view
                 *  */
                adapter.notifyDataSetChanged();
                showInterrestitialAds();
                break;
            case COVER_LETTER_REQUEST_CODE:
                showInterrestitialAds();
                break;
            case OTHER_LETTER_REQUEST_CODE:
                showInterrestitialAds();
                break;
            default:
                break;
        }

    }


    @Override
    public void onListItemClick(int position) {

        try {

            switch (((MainGridModel) arrayList.get(position)).getViewId()) {
                case MainConstants.ID_RESUME:
                    navigateResumeActivity();
                    break;
                case MainConstants.ID_COVER_LETTER:
                    navigateCoverLetter();
                    break;
                case MainConstants.ID_RESIGNATION_LETTER:
                    navigateOtherLetter(LetterConstants.RESIGNATION, getString(R.string.resignationLetter), MainConstants.ID_RESIGNATION_LETTER);
                    break;
                case MainConstants.ID_PROMOTION_LETTER:
                    navigateOtherLetter(LetterConstants.PROMOTION, getString(R.string.promotion_letter), MainConstants.ID_PROMOTION_LETTER);
                    break;
                case MainConstants.ID_JOB_INTERVIEW:
                    navigateInterviewQuestions();
                    break;
                case MainConstants.ID_VIDEO_TUTORIAL:
                    navigateVideoTutorial();
                    break;
                case MainConstants.ID_DOWNLOADS:
                    navigateDownloadActivity();
                    break;
                case MainConstants.ID_CONTACT_US:
                    navigateFeedbackActivity();
                    break;
                default:
                    break;
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }


    }

    private void navigateResumeActivity() {

        AppUtils.saveDataInPreferences(this, MainPrefsConstants.IS_RESUME_RIPPLE_SHOWN, "true");
        Intent intent = new Intent(this, SectionActivity.class);
        startActivityForResult(intent, RESUME_CREATE_REQUEST_CODE);
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out); // push
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {

            if (SkuUtils.checkIfAlreadySubscribed(this) || mNativeAd == null) {
                loadNativeAd();
                if (doubleBackToExitPressedOnce) {
                    super.onBackPressed();
                    moveTaskToBack(true);
                    return;
                }

                this.doubleBackToExitPressedOnce = true;
                AppUtils.showToast(this, getResources().getString(R.string.back_exit_message));

                new Handler().postDelayed(new Runnable() {

                    @Override
                    public void run() {
                        doubleBackToExitPressedOnce = false;
                    }
                }, 1500);
            } else {
                nativeAdsAlert();
            }

        }
    }


    @Override
    protected void onResume() {
        super.onResume();
        setDataToHeaderView();
        settingUpCounterToExportedResume(); // refreshes the drawer and grid counters in the background
        AdsUtils.removeBannerAds(this, coordinatorLayout);
        ReviewPrompt.maybeShow(this); // user just came back from exporting a resume or letter
    }

    private void setDataToHeaderView() {

        // TODO validation should be done for all and bitmap stuffs
        String name = AppUtils.getDataFromPreferences(this, SignInConstants.SIGNING_USER_FULL_NAME);
        String email = AppUtils.getDataFromPreferences(this, SignInConstants.SIGNING_USER_EMAIL);
        String profileUrl = AppUtils.getDataFromPreferences(this, SignInConstants.SIGNING_USER_PHOTO_URL);


        /** User FullName*/
        if (name.trim().isEmpty()) {
            userName.setText(getResources().getString(R.string.yourAccount));
        } else {
            userName.setText(name);
        }


        /** User Email */
        if (email.trim().isEmpty()) {
            userEmail.setText(getResources().getString(R.string.loginWithFbOrGl));
        } else {
            userEmail.setText(email);
        }

        /** User Profile Bitmap */
        if (!profileUrl.isEmpty()) {

            SigningUtils.loadSigningUserImage(this, userProfileImage);
            userProfileImage.setColorFilter(null);

        } else {

            try {
                userProfileImage.setImageBitmap(BitmapUtils.decodeSampledBitmapFromResource(getResources(),
                        R.drawable.ic_default_profile, 100, 100
                ));
                userProfileImage.setColorFilter(ContextCompat.getColor(this, R.color.light_grey));

            } catch (Exception ex) {
                ex.printStackTrace();
                AppUtils.showToast(this, ex.getLocalizedMessage());
            }

        }

    }

    @Override
    protected void onStart() {
        super.onStart();
        startAdsSettingService();
    }


    private void startAdsSettingService() {
        /** Fatal Exception: java.lang.IllegalStateException */
        try {
            adsServiceIntent = new Intent(this, AdsServices.class);
            startService(adsServiceIntent);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void stopAppService() {
        stopService(adsServiceIntent);
    }

    //    @Override
//    protected void onStop() {
//        super.onStop();
//        String val = AppUtils.getDataFromPreferences(this, AppConstants.REWARDED_APP_INSTALLED);
//        if (!val.isEmpty() && Boolean.parseBoolean(val)) {
//            AppUtils.saveDataInPreferences(MainActivity.this, AppConstants.TOTAL_APPS, "");
//            AppUtils.saveDataInPreferences(MainActivity.this, AppConstants.REWARDED_VIDEO_LEFT_APPLICATION, "");
//            AppUtils.saveDataInPreferences(MainActivity.this, AppConstants.REWARDED_SUCCESS, "");
//            AppUtils.saveDataInPreferences(MainActivity.this, AppConstants.REWARDED_APP_INSTALLED, "");
//            AppUtils.showLog("MAINNN", "onStop-- remove prefs");
//        } else {
//            AppUtils.showLog("MAINNN", "onStop");
//        }
//    }

    @Override
    protected void onDestroy() {
        SaveUserData.syncUserDataToServer(this);
        super.onDestroy();
        /** User in-order to show login dialog if user notLog.id in and only if user use this app once:Not to all users that are not likely to pay */
        AppUtils.saveDataInPreferences(MainActivity.this, AppConstants.IS_APP_USED_ONCE, true + "");
        stopAppService();
    }


    /**
     * @read For now this is only called in onCreate. Better if we call this method in onResume method. Need more testing and research.
     */
    public void showDialogIfDeviceMemoryIsLow() {

        /**
         * Before doing something that requires a lot of memory, check to see whether the device is in a low memory state.
         */
        try {
            ActivityManager.MemoryInfo memoInfo = getAvailableMemory();
            if (memoInfo != null) {
                if (memoInfo.lowMemory) {

                    AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.MyHackerDialogTheme)
                            .setTitle(getResources().getString(R.string.low_memory))
                            .setMessage(getResources().getString(R.string.low_memory_message))
                            .setCancelable(true)
                            .setNegativeButton(getResources().getString(R.string.ok_sure), new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {

                                            dialog.dismiss();

                                        }
                                    }
                            );

                    AlertDialog dialog = builder.create();
                    dialog.show();

                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(getResources().getColor(R.color.white));
                    dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(getResources().getColor(R.color.transparent_light_white));


                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }

    /**
     * Get a MemoryInfo object for the device's current memory status.
     */
    private ActivityManager.MemoryInfo getAvailableMemory() {
        try {
            ActivityManager activityManager = (ActivityManager) this.getSystemService(ACTIVITY_SERVICE);
            ActivityManager.MemoryInfo memoryInfo = new ActivityManager.MemoryInfo();
            activityManager.getMemoryInfo(memoryInfo);
            return memoryInfo;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }


    private void loadAndSaveTemplatesToDB(Context context) {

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

//    @Override
//    protected void attachBaseContext(Context newBase) {
//        super.attachBaseContext(newBase);
////        SplitCompat.installActivity(this);
//        SplitCompat.install(this);
//    }


    private void nativeAdsAlert() {

        final AlertDialog.Builder exitBuilderDialog = new AlertDialog.Builder(this);

        View dialogView = getLayoutInflater().inflate(R.layout.native_exit_layout, null);

        AppCompatButton yesBtm = dialogView.findViewById(R.id.id_exit_pos_btm);
        Button noBtm = dialogView.findViewById(R.id.id_exit_neg_btm);
        AppCompatImageButton imageButton = dialogView.findViewById(R.id.id_exit_title);
        TextView txtMessage = dialogView.findViewById(R.id.id_exit_message);
        TemplateView template = dialogView.findViewById(R.id.my_template);

        template.setVisibility(View.GONE);

        if (mNativeAd != null) {
            NativeTemplateStyle styles = new
                    NativeTemplateStyle.Builder().build();


            template.setStyles(styles);
            template.setVisibility(View.VISIBLE);
            template.setNativeAd(mNativeAd);
        }


        exitBuilderDialog.setView(dialogView);
        final AlertDialog alertDialog = exitBuilderDialog.create();
        alertDialog.setCanceledOnTouchOutside(false);
        alertDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                loadNativeAd();
            }
        });

        alertDialog.show();

        imageButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                alertDialog.dismiss();
            }
        });
        yesBtm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intentExit = new Intent(Intent.ACTION_MAIN);
                intentExit.addCategory(Intent.CATEGORY_HOME);
                intentExit.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intentExit);

                finish();
                System.exit(0);
            }
        });

        noBtm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mNativeAd != null) {
                    mNativeAd.destroy();
                }
                loadNativeAd();
                alertDialog.cancel();
            }
        });

    }

    NativeAd mNativeAd;

    String native_ads_id = "ca-app-pub-1830506164977974/3180650079";


    private void loadNativeAd() {
        if (BuildConfig.DEBUG)
            native_ads_id = "ca-app-pub-3940256099942544/2247696110";
        AdLoader adLoader = new AdLoader.Builder(MainActivity.this, native_ads_id)
                .forNativeAd(new NativeAd.OnNativeAdLoadedListener() {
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
                        AppUtils.showLog(TAG, "Ad: Native Ad Failed To Load");
                        mNativeAd = null;
                    }
                })
                .withNativeAdOptions(new NativeAdOptions.Builder()
                        .build())
                .build();

        adLoader.loadAd(new AdRequest.Builder().build());

    }


}
