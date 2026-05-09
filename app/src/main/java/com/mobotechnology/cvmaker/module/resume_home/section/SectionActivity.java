package com.mobotechnology.cvmaker.module.resume_home.section;

import android.app.ActivityManager;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.mobotechnology.cvmaker.BuildConfig;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_analytics.FirebaseUserAnalytics;
import com.mobotechnology.cvmaker.app_services.ResumeGeneratorService;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.DefaultDataUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.show_case.constants.ShowCaseConstants;
import com.mobotechnology.cvmaker.app_utils.show_case.screens_view.HomeShowCaseUtils;
import com.mobotechnology.cvmaker.app_utils.show_case.utils.ShowCaseUtils;
import com.mobotechnology.cvmaker.app_utils.view_utils.AdsUtils;
import com.mobotechnology.cvmaker.app_utils.view_utils.AppProminantDialogs;
import com.mobotechnology.cvmaker.database.MySQLiteAdapter;
import com.mobotechnology.cvmaker.module.form.about.AboutActivity;
import com.mobotechnology.cvmaker.module.form.about.model.AboutModel;
import com.mobotechnology.cvmaker.module.form.education.EducationActivity;
import com.mobotechnology.cvmaker.module.form.education.model.EducationModel;
import com.mobotechnology.cvmaker.module.form.experience.ExperienceActivity;
import com.mobotechnology.cvmaker.module.form.experience.model.WorkExperienceModel;
import com.mobotechnology.cvmaker.module.form.other_info.AdditionalInfoActivity;
import com.mobotechnology.cvmaker.module.form.other_info.model.OtherModel;
import com.mobotechnology.cvmaker.module.form.projects.ProjectActivity;
import com.mobotechnology.cvmaker.module.form.projects.model.ProjectModel;
import com.mobotechnology.cvmaker.module.form.signature.UserSignatureActivity;
import com.mobotechnology.cvmaker.module.letters.cover_letter.CoverLetterActivity;
import com.mobotechnology.cvmaker.module.letters.cover_letter.model.CoverLetterModel;
import com.mobotechnology.cvmaker.module.main.BaseActivity;
import com.mobotechnology.cvmaker.module.other.exported_resume.ExportedResumeActivity;
import com.mobotechnology.cvmaker.module.other.language.LanguageActivity;
import com.mobotechnology.cvmaker.module.other.list_template.TemplateChooserActivity;
import com.mobotechnology.cvmaker.module.resume_home.resume_preview.PDFPreviewActivity;
import com.mobotechnology.cvmaker.module.resume_home.section.adapter.SectionAdapter;
import com.mobotechnology.cvmaker.module.resume_home.section.event_bus.OnListItemClicked;
import com.mobotechnology.cvmaker.module.resume_home.section.event_bus.PDFGeneratorEvents;
import com.mobotechnology.cvmaker.module.resume_home.section.event_bus.ViewCreatedEvent;
import com.mobotechnology.cvmaker.module.resume_home.section.model.FirebaseAppVersion;
import com.mobotechnology.cvmaker.module.resume_home.section.model.SectionHeaderModel;
import com.mobotechnology.cvmaker.module.resume_home.section.model.SectionItemModel;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.utils.SkuConstants;
import com.mobotechnology.cvmaker.module.sign_in.account.AccountActivity;
import com.mobotechnology.cvmaker.module.sign_in.login.LoginActivity;
import com.mobotechnology.cvmaker.module.sign_in.utils.SigningUtils;
import com.mobotechnology.cvmaker.singleton.AppSingleton;
import com.mobotechnology.cvmaker.singleton.UserJsonObject;
import com.mobotechnology.cvmaker.user_data.SaveUserData;
import com.mobotechnology.cvmaker.user_data.model.UserDetailsModel;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.Target;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

//import androidx.coordinatorlayout.widget.CoordinatorLayout;
//import com.google.android.material.floatingactionbutton.FloatingActionButton;
//import android.support.v4.view.ViewCompat;
//import android.support.v7.app.AlertDialog;
//import android.support.v7.app.AppCompatActivity;
//import android.support.v7.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//import androidx.appcompat.widget.Toolbar;

public class SectionActivity extends BaseActivity implements
        OnListItemClicked, PDFGeneratorEvents, ViewCreatedEvent {

    private String TAG = SectionActivity.class.getSimpleName();

    private static final int TEMPLATE_REQUEST_CODE = 2001;
    private static final int ABOUT_MODEL_REQUEST_CODE = 2002;
    private static final int EDUCATION_MODEL_REQUEST_CODE = 2003;
    private static final int EXPERIENCE_MODEL_REQUEST_CODE = 2004;
    private static final int PROJECT_MODEL_REQUEST_CODE = 2005;
    private static final int ADDITIONAL_INFO_MODEL_REQUEST_CODE = 2008;
    private static final int USER_SIGNATURE_REQUEST_CODE = 2009;
    private static final int COVER_LETTER_MODEL_REQUEST_CODE = 2010;
    private static final int USER_FEEDBACK_REQUEST_CODE = 2020;
    private static final int RESUME_PREVIEW_REQUEST_CODE = 20100;
    private static final int RESUME_PROFILE_REQUEST_CODE = 20101;

    @BindView(R.id.toolbar)
    Toolbar toolbar;

    @BindView(R.id.fab)
    FloatingActionButton fab;

    @BindView(R.id.recycler_view)
    RecyclerView recyclerView;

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

    SectionAdapter sectionAdapter;
    List<Object> objectArrayList = new ArrayList<>();

    private String templateName = "";
    /**
     * Used to display template name in section row
     **/
    private String selectedSkuName = SkuConstants.sku_free_1;
    private UserDetailsModel userDetailsModel = new UserDetailsModel();

    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_section);
        ButterKnife.bind(this);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.createResume);
        }

        FirebaseUserAnalytics.logFirebaseEvent(FirebaseAnalytics.Event.APP_OPEN, FirebaseUserAnalytics.APP_OPENED);

        recyclerViewTask();
        DefaultDataUtils.setUpDefaultData(this); // TODO remove it: already initiate in MainActivity.java

        progressDialogTask();
        getAppVersionInfo();

        animateFab();

        showBannerAds();
        AppUtils.printAppSettings();

        showRatingViewForPoorCountries();
        showDialogIfDeviceMemoryIsLow();

    }

    private void showRatingViewForPoorCountries() {

        if (AppUtils.isRatingBannerForPoorCountries(this)) {

            if (linearLayout.getVisibility() == View.GONE) {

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
            }
        } else {
            linear_layout_rating.setVisibility(View.GONE);
        }


    }

    private void animateFab() {
        final OvershootInterpolator interpolator = new OvershootInterpolator();
        ViewCompat.animate(fab).
                rotation(1800f).
                withLayer().
                setDuration(5000).
                setInterpolator(interpolator).
                start();
    }

    private void showBannerAds() {
        if (ShowCaseUtils.isShowCaseAlreadyShown(this, ShowCaseConstants.HOME_SHOWCASE_DONE)) {

            AppSingleton.getInstance().showBannedAd(this, coordinatorLayout);

        }
    }


    private void progressDialogTask() {
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage(getResources().getString(R.string.generating_resume));
        progressDialog.setCancelable(false);
    }

    private void openAboutActivity() {
        Intent aboutIntent = new Intent(SectionActivity.this, AboutActivity.class);
        startActivityForResult(aboutIntent, ABOUT_MODEL_REQUEST_CODE);
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out);
    }

    private void openAccountActivity() {
        Intent accountIntent = new Intent(SectionActivity.this, AccountActivity.class);
        startActivityForResult(accountIntent, RESUME_PROFILE_REQUEST_CODE); //
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out);
    }


    private void openLoginActivity() {

        Intent loginIntent = new Intent(SectionActivity.this, LoginActivity.class);
        startActivity(loginIntent);
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

    }

    private void flipLoginAndAccountActivity() {

        if (SigningUtils.isUserSignedIn(this)) {
            openAccountActivity();
        } else {
            openLoginActivity();
        }

    }

    private void recyclerViewTask() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(SectionActivity.this);
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setHasFixedSize(true);
        sectionAdapter = new SectionAdapter(this, getObjectItemDataSource(), this);
        recyclerView.setAdapter(sectionAdapter);
        taskForPreviouslySavedPrefs();

    }

    @OnClick(R.id.fab)
    public void onFabButtonClicked(View view) {

        UserDetailsModel userDetailsModel = UserJsonObject.getUserDetailDetainModelJson(MySQLiteAdapter.getUserDataFromTable());
        new ResumeGeneratorService(userDetailsModel, selectedSkuName, this, "").execute();
        progressDialog.show();

    }

    @Override
    protected void onResume() {
        super.onResume();
        updateTemplateChooserRow();

    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_section, menu);

        new Handler().post(new Runnable() {
            @Override
            public void run() {

                final View profileMenuItem = findViewById(R.id.action_profile);
                showcaseTapProfileMenu = profileMenuItem;
                HomeShowCaseUtils.showProfileShowcaseView(SectionActivity.this, profileMenuItem);

            }
        });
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

        } else if (id == android.R.id.home) {
            finishActivity();
        }

        return super.onOptionsItemSelected(item);
    }


    private void finishActivity() {

        Intent intent = new Intent();
        setResult(RESULT_OK, intent);
        finish();
        overridePendingTransition(R.anim.trans_right_in, R.anim.trans_right_out); // exit
    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finishActivity();
    }

    private void openLanguageDialog() {
//        LanguageDialogFragment.newInstance().show(getSupportFragmentManager(), "");
//        LanguageUtils.showLanguageDialog(SectionActivity.this);

        Intent mIntent = new Intent(this, LanguageActivity.class);
        startActivity(mIntent);
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out); // push

    }

    private void reinitiateShowCaseView() {

        recyclerView.smoothScrollToPosition(0);
        ShowCaseUtils.clearShowCaseFlags(this);
        showProfileShowcaseView();
        FirebaseUserAnalytics.logFirebaseEvent(FirebaseAnalytics.Event.TUTORIAL_BEGIN, FirebaseUserAnalytics.TUTORIAL_START);

    }


    private List<Object> getObjectItemDataSource() {

        objectArrayList.add(new SectionHeaderModel(getResources().getString(R.string.selectTemplate), ""));
        objectArrayList.add(new SectionItemModel(getResources().getString(R.string.template_1), 1));
        objectArrayList.add(new SectionHeaderModel(getResources().getString(R.string.sections), ""));
        objectArrayList.add(new SectionItemModel(getResources().getString(R.string.personal_information), 0));
        objectArrayList.add(new SectionItemModel(getResources().getString(R.string.education), 0));
        objectArrayList.add(new SectionItemModel(getResources().getString(R.string.work_experience), 0));
        objectArrayList.add(new SectionItemModel(getResources().getString(R.string.project), 0));
        objectArrayList.add(new SectionItemModel(getResources().getString(R.string.additionalInformation), 0));

        objectArrayList.add(new SectionHeaderModel(getResources().getString(R.string.letter_n_sign), ""));
        objectArrayList.add(new SectionItemModel(getResources().getString(R.string.cover_letter), 0));
        objectArrayList.add(new SectionItemModel(getResources().getString(R.string.add_signature), 0));
//        objectArrayList.add(new SectionHeaderModel(getResources().getString(R.string.resume_settings), ""));
//        objectArrayList.add(new SectionItemModel(getResources().getString(R.string.template_settings), 0));
//        objectArrayList.add(new SectionItemModel(getResources().getString(R.string.edit_template_default_values), 0));
//        objectArrayList.add(new SectionItemModel(getResources().getString(R.string.font_size_style_settings), 0));
//        objectArrayList.add(new SectionHeaderModel(getResources().getString(R.string.documents), ""));
//        objectArrayList.add(new SectionItemModel(getResources().getString(R.string.send_resume), 0));
//        objectArrayList.add(new SectionItemModel(getResources().getString(R.string.downloads), 0));
//        objectArrayList.add(new SectionHeaderModel(getResources().getString(R.string.settings), ""));
//        objectArrayList.add(new SectionItemModel(getResources().getString(R.string.resume_settings), 0));
        objectArrayList.add(new SectionHeaderModel("", ""));


        return objectArrayList;

    }


    @Override
    public void onSectionListItemClick(int position) {

        switch (position) {
            case 1:
                openTemplateChooserActivity();
                break;
            case 3:
                openAboutActivity();
                break;
            case 4:
                Intent educationIntent = new Intent(this, EducationActivity.class);
                startActivityForResult(educationIntent, EDUCATION_MODEL_REQUEST_CODE);
                overridePendingTransition(R.anim.activity_in, R.anim.activity_out);
                break;
            case 5:
                Intent experienceIntent = new Intent(this, ExperienceActivity.class);
                startActivityForResult(experienceIntent, EXPERIENCE_MODEL_REQUEST_CODE);
                overridePendingTransition(R.anim.activity_in, R.anim.activity_out);
                break;
            case 6:
                Intent projectIntent = new Intent(this, ProjectActivity.class);
                startActivityForResult(projectIntent, PROJECT_MODEL_REQUEST_CODE);
                overridePendingTransition(R.anim.activity_in, R.anim.activity_out);
                break;
            case 7:
                Intent additionalInfoIntent = new Intent(this, AdditionalInfoActivity.class);
                startActivityForResult(additionalInfoIntent, ADDITIONAL_INFO_MODEL_REQUEST_CODE);
                overridePendingTransition(R.anim.activity_in, R.anim.activity_out);
                break;
            case 9:
                navigateCoverLetter();
                break;
            case 10:
                Intent userSignIntent = new Intent(this, UserSignatureActivity.class);
                startActivityForResult(userSignIntent, USER_SIGNATURE_REQUEST_CODE);
                overridePendingTransition(R.anim.activity_in, R.anim.activity_out);
                break;
            default:
                break;
        }

    }

    private void navigateCoverLetter() {
        Intent coverLetterIntent = new Intent(this, CoverLetterActivity.class);
        startActivityForResult(coverLetterIntent, COVER_LETTER_MODEL_REQUEST_CODE);
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out);
    }

    private void openTemplateChooserActivity() {
        Intent templateChooserIntent = new Intent(this, TemplateChooserActivity.class);
        startActivityForResult(templateChooserIntent, TEMPLATE_REQUEST_CODE);
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out);
    }

    public void openExportedResumeActivity() {

        Intent myResumeIntent = new Intent(this, ExportedResumeActivity.class);
        startActivity(myResumeIntent);

    }

    @SuppressWarnings("unchecked")
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        AdsUtils.removeBannerAds(this, coordinatorLayout);

        selectedSkuName = AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_SKU_NAME);
        switch (requestCode) {
            case TEMPLATE_REQUEST_CODE:
                if (resultCode == RESULT_OK) {

                    updateTemplateChooserRow();

                    UserJsonObject.getInstance().saveUserDetailModelToDatabaseMakingJsonObject(this, userDetailsModel, selectedSkuName, false);
                    AppUtils.showToast(SectionActivity.this, templateName + " " + getResources().getString(R.string.selected));


                }
//                showInterestitialAds(); done switch to activity cause ads overlap
                break;
            case COVER_LETTER_MODEL_REQUEST_CODE:
                if (resultCode == RESULT_OK) {

                    /** TODO something--> Things are done using preferences */
                    AppUtils.showLog(TAG, "");
                    CoverLetterModel coverLetterModel = (CoverLetterModel) data.getSerializableExtra(AppConstants.COVER_LETTER_MODEL);
                    AppUtils.showLog(TAG, coverLetterModel + "");

                    highlightIfSectionIsValid(9, AppConstants.COVER_LETTER_SECTION_ENABLED);

                    if (Boolean.parseBoolean(AppUtils.getDataFromPreferences(this, AppConstants.COVER_LETTER_SECTION_ENABLED))) {
//                        showInterestitialAds(); done switch to activity cause ads overlap

                    }
                }

                break;
            case ABOUT_MODEL_REQUEST_CODE:


                AppProminantDialogs.showLoginAlertDialog(this);
                if (resultCode == RESULT_OK) {

                    AboutModel aboutModel = (AboutModel) data.getSerializableExtra(AppConstants.ABOUT_MODEL);
                    userDetailsModel.setAboutModel(aboutModel);
                    UserJsonObject.getInstance().saveUserDetailModelToDatabaseMakingJsonObject(this, userDetailsModel, selectedSkuName, false);
                    AppUtils.saveDataInPreferences(SectionActivity.this, AppConstants.USER_NAME, (aboutModel.getName() + " " + aboutModel.getLastName()));
                    AppUtils.saveDataInPreferences(SectionActivity.this, AppConstants.USER_EMAIL, aboutModel.getEmail());

                    highlightIfSectionIsValid(3, AppConstants.ABOUT_SECTION_VALID);
//                    setDataToHeaderView();

//                    // TODO need to check if ads is already displayed
//                    if (!Boolean.parseBoolean(AppUtils.getDataFromPreferences(this, AppConstants.IS_APP_USED_ONCE))) {
//                        showBannerAds();
//                    }
                    showBannerAds();

                }
//                showInterestitialAds(); done switch to activity cause ads overlap

                break;

            case EDUCATION_MODEL_REQUEST_CODE:

                AppProminantDialogs.showLoginAlertDialog(this);
                if (resultCode == RESULT_OK) {

                    ArrayList<EducationModel> educationModelArrayList = (ArrayList<EducationModel>) data.getSerializableExtra(AppConstants.EDUCATION_MODEL);
                    userDetailsModel.setEducationModelArrayList(educationModelArrayList);
                    UserJsonObject.getInstance().saveUserDetailModelToDatabaseMakingJsonObject(this, userDetailsModel, selectedSkuName, false);

                    highlightIfSectionIsValid(4, AppConstants.EDUCATION_SECTION_VALID);

                }

                break;
            case EXPERIENCE_MODEL_REQUEST_CODE:

                AppProminantDialogs.showLoginAlertDialog(this);
                if (resultCode == RESULT_OK) {

                    ArrayList<WorkExperienceModel> experienceModelArrayList = (ArrayList<WorkExperienceModel>) data.getSerializableExtra(AppConstants.EXPERIENCE_MODEL);
                    userDetailsModel.setWorkExperienceModelArrayList(experienceModelArrayList);
                    UserJsonObject.getInstance().saveUserDetailModelToDatabaseMakingJsonObject(this, userDetailsModel, selectedSkuName, false);

                    highlightIfSectionIsValid(5, AppConstants.EXPERIENCE_SECTION_VALID);

                }

                break;
            case PROJECT_MODEL_REQUEST_CODE:

                if (resultCode == RESULT_OK) {

                    ArrayList<ProjectModel> projectModelArrayList = (ArrayList<ProjectModel>) data.getSerializableExtra(AppConstants.PROJECT_MODEL);
                    userDetailsModel.setProjectModelArrayList(projectModelArrayList);
                    UserJsonObject.getInstance().saveUserDetailModelToDatabaseMakingJsonObject(this, userDetailsModel, selectedSkuName, false);

                    highlightIfSectionIsValid(6, AppConstants.PROJECT_SECTION_VALID);

                }


                break;
            case ADDITIONAL_INFO_MODEL_REQUEST_CODE:

                AppProminantDialogs.showLoginAlertDialog(this);
                if (resultCode == RESULT_OK) {

                    OtherModel otherModel = (OtherModel) data.getSerializableExtra(AppConstants.ADDITIONAL_INFO_MODEL);
                    userDetailsModel.setOtherModel(otherModel);
                    UserJsonObject.getInstance().saveUserDetailModelToDatabaseMakingJsonObject(this, userDetailsModel, selectedSkuName, false);

                    highlightIfSectionIsValid(7, AppConstants.ADDITIONAL_INFO_SECTION_VALID);

                }
//                showInterestitialAds();

                break;
            case USER_SIGNATURE_REQUEST_CODE:


                if (resultCode == RESULT_OK) {

                    updateSignatureRow();

                }


                break;

            case USER_FEEDBACK_REQUEST_CODE:

                String is_rated = AppUtils.getDataFromPreferences(this, AppConstants.IS_USER_RATED_APP_TO_PLAYSTORE);
                if (!Boolean.parseBoolean(is_rated)) {

                    String isRatedFive = AppUtils.getDataFromPreferences(this, AppConstants.IS_USER_RATED_FIVE_INTERNALLY);
                    if (Boolean.parseBoolean(isRatedFive)) {
                        AppProminantDialogs.showEnjoyingAppDialog(this);
                    }

                }
                break;
            case RESUME_PREVIEW_REQUEST_CODE:
                if (resultCode == RESULT_OK) {
                    updateTemplateChooserRow();
                    updateSignatureRow();
                    showRatingViewForPoorCountries();
                }
                break;
            case RESUME_PROFILE_REQUEST_CODE:

                if (resultCode == RESULT_OK) {

                    updateTemplateChooserRow();

                } else if (resultCode == RESULT_FIRST_USER) {

                    reinitiateShowCaseView();

                }

                break;
            default:
                break;
        }

    }

    private void showInterestitialAds() {

        if (ShowCaseUtils.isShowCaseAlreadyShown(this, ShowCaseConstants.HOME_SHOWCASE_DONE)) {

            if (AppUtils.getRandomValueWithBound(2) == 1) {

                AppSingleton.getInstance().showInterstitialAds(this);

            }

        }

    }

    private void updateTemplateChooserRow() {
        templateName = AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_TEMPLATE_NAME);
        if (!templateName.isEmpty()) {
            ((SectionItemModel) objectArrayList.get(1)).setTitle(templateName);
        }
        ((SectionItemModel) objectArrayList.get(1)).setShowDoneIndicator(1);
        sectionAdapter.notifyDataSetChanged();
    }


    private void taskForPreviouslySavedPrefs() {
        selectedSkuName = AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_SKU_NAME);
        templateName = AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_TEMPLATE_NAME);


        /** Task to get saved previous template name and indicator **/
        if (!templateName.isEmpty() && !templateName.equals("-1") && !selectedSkuName.isEmpty() && !selectedSkuName.equals("-1")) {
            ((SectionItemModel) objectArrayList.get(1)).setTitle(templateName);
            ((SectionItemModel) objectArrayList.get(1)).setShowDoneIndicator(1);
        }


        highlightIfSectionIsValid(9, AppConstants.COVER_LETTER_SECTION_ENABLED);
        highlightIfSectionIsValid(3, AppConstants.ABOUT_SECTION_VALID);
        highlightIfSectionIsValid(4, AppConstants.EDUCATION_SECTION_VALID);
        highlightIfSectionIsValid(5, AppConstants.EXPERIENCE_SECTION_VALID);
        highlightIfSectionIsValid(6, AppConstants.PROJECT_SECTION_VALID);
        highlightIfSectionIsValid(7, AppConstants.ADDITIONAL_INFO_SECTION_VALID);


        highlightSignatureSectionDependingOnTwoCases();

    }

    private void highlightSignatureSectionDependingOnTwoCases() {

        if (Boolean.parseBoolean(AppUtils.getDataFromPreferences(this, AppConstants.SIGNATURE_RESUME_ENABLED))) {
            highlightIfSectionIsValid(10, AppConstants.SIGNATURE_RESUME_ENABLED);
        } else if (Boolean.parseBoolean(AppUtils.getDataFromPreferences(this, AppConstants.SIGNATURE_LETTER_ENABLED))) {
            highlightIfSectionIsValid(10, AppConstants.SIGNATURE_LETTER_ENABLED);
        } else {
            highlightIfSectionIsValid(10, AppConstants.SIGNATURE_RESUME_ENABLED); // default to false
        }

    }

    private void updateSignatureRow() {

        highlightSignatureSectionDependingOnTwoCases();

    }


    private void highlightIfSectionIsValid(int itemPosition, String sectionName) {
        try {
            if (Boolean.parseBoolean(AppUtils.getDataFromPreferences(this, sectionName))) {
                ((SectionItemModel) objectArrayList.get(itemPosition)).setShowDoneIndicator(1);
            } else {
                ((SectionItemModel) objectArrayList.get(itemPosition)).setShowDoneIndicator(0);
            }
            sectionAdapter.notifyDataSetChanged();
        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }

    @Override
    public void onPDFGenerated(boolean result) {

        try {
            progressDialog.dismiss();
            if (result) {

                Intent intent = new Intent(this, PDFPreviewActivity.class);
                startActivityForResult(intent, RESUME_PREVIEW_REQUEST_CODE);
                overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

            } else {

                AppUtils.sendEmailToDeveloperTask(SectionActivity.this, true);
                if (!BuildConfig.DEBUG)
                    AppUtils.showToast(this, getResources().getString(R.string.resumeCreateErrorMessageFeedback));

            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }


    }

    @Override
    protected void onPause() {
        super.onPause();
        dismissProgressDialog();

    }

    private void dismissProgressDialog() {
        // TODO Cannot start this animator on a detached view! reveal effect BUG
        // TODO using this answer https://stackoverflow.com/questions/26819429/cannot-start-this-animator-on-a-detached-view-reveal-effect
        // TODO Why I am Getting Error 'Channel is unrecoverably broken and will be disposed!
        // TODO https://stackoverflow.com/questions/12459719/why-i-am-getting-error-channel-is-unrecoverably-broken-and-will-be-disposed
        if (progressDialog != null && progressDialog.isShowing())
            progressDialog.dismiss();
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

    @OnClick(R.id.linear_layout_rating)
    public void onRateViewClick() {

        if (AppUtils.isNetworkConnected(this)) {

            AppUtils.openUrlLink(this, getResources().getString(R.string.appLink));
            AppUtils.saveDataInPreferences(this, AppConstants.IS_USER_RATED_APP_TO_PLAYSTORE, true + "");
            linear_layout_rating.setVisibility(View.GONE);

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
                        finishActivity();
                    }
                });

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(context.getResources().getColor(R.color.white));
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
                                            showCompulsoryUpdateDialog(SectionActivity.this, model.getMessage());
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

                                AppUtils.saveDataInPreferences(SectionActivity.this, AppConstants.isHackable, String.valueOf(model.getHackable_enabled()));
                                AppUtils.saveDataInPreferences(SectionActivity.this, AppConstants.isFullVersionSpecialOffer, String.valueOf(model.getFull_version_special_offer()));
                                AppUtils.saveDataInPreferences(SectionActivity.this, AppConstants.isShowWaterMark, String.valueOf(model.getShow_water_mark()));
                                AppUtils.saveDataInPreferences(SectionActivity.this, AppConstants.poor, String.valueOf(model.getPoor()));
                                AppUtils.saveDataInPreferences(SectionActivity.this, AppConstants.HACKER_APPS, String.valueOf(model.getHacker_app()));
                                AppUtils.saveDataInPreferences(SectionActivity.this, AppConstants.SHOW_REWARDED_SETTINGS, String.valueOf(model.getShow_rewarded()));
                                AppUtils.saveDataInPreferences(SectionActivity.this, AppConstants.SHOW_REWARDED_URL, String.valueOf(model.getShow_rewarded_url()));
                                AppUtils.saveDataInPreferences(SectionActivity.this, AppConstants.GET_FREE_COUNTER_REMOTE, String.valueOf(model.getIsFreeCounter()));
                                AppUtils.saveDataInPreferences(SectionActivity.this, AppConstants.GET_VAD_WATCH_COUNTER, String.valueOf(model.getVidAdViewCount()));
                                AppUtils.saveDataInPreferences(SectionActivity.this, AppConstants.IS_BETA, String.valueOf(model.getBeta()));
                                AppUtils.saveDataInPreferences(SectionActivity.this, AppConstants.RATING_BANNER, String.valueOf(model.getRating_banner()));
                                AppUtils.saveDataInPreferences(SectionActivity.this, AppConstants.tList, String.valueOf(model.gettList()));
                                AppUtils.saveDataInPreferences(SectionActivity.this, AppConstants.message_ad, String.valueOf(model.getMessage_ad()));
                                AppUtils.saveDataInPreferences(SectionActivity.this, AppConstants.isadinstaLn, String.valueOf(model.getAdinstal()));

                                loadAndSaveTemplatesToDB(SectionActivity.this);
                            }

                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }

                }

                @Override
                public void onCancelled(DatabaseError databaseError) {
                    Log.e("current_booking", databaseError.getMessage());
                }
            });
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }


    @Override
    protected void onDestroy() {
        SaveUserData.syncUserDataToServer(this);
        super.onDestroy();
    }


    private View showcaseTapTemplate;
    private View showcaseTapCoverLetter;
    private View showcaseTapPersonalInfo;
    private View showcaseTapSignature;
    private View showcaseTapProfileMenu;

    @Override
    public void onTemplateSelectionViewCreated(View view) {
        showcaseTapTemplate = view;
    }

    @Override
    public void onCoverLetterViewCreated(View view) {
        showcaseTapCoverLetter = view;
    }

    @Override
    public void onPersonalInfoViewCreated(View view) {
        showcaseTapPersonalInfo = view;
    }

    @Override
    public void onAddSignatureViewCreated(View view) {
        showcaseTapSignature = view;
    }

    public void showProfileShowcaseView() {
        HomeShowCaseUtils.showProfileShowcaseView(this, showcaseTapProfileMenu);
    }

    public void showTemplateShowcaseView() {
        HomeShowCaseUtils.showTemplatesShowcaseView(this, showcaseTapTemplate);
    }

    public void showCoverLetterShowcaseView() {
        HomeShowCaseUtils.showCoverLetterShowcaseView(this, showcaseTapCoverLetter);
    }

    public void showPersonalInfoShowcaseView() {
        HomeShowCaseUtils.showPersonalInfoShowcaseView(this, showcaseTapPersonalInfo);
    }

    public void showSignatureShowcaseView() {

        // TODO - In some of the cases due to smaller devices, this stylesAndMargin view is null
        if (showcaseTapSignature != null) {

            HomeShowCaseUtils.showSignatureShowcaseView(this, showcaseTapSignature);

        } else {

            HomeShowCaseUtils.showFabShowcaseView(this, fab);

        }

    }

    public void showFabShowcaseView() {
        HomeShowCaseUtils.showFabShowcaseView(this, fab);
    }

    /**
     * @read For now this is only called in onCreate. Better if we call this method in onResume method. Need more testing and research.
     */
    public void showDialogIfDeviceMemoryIsLow() {

        /**
         * Before doing something that requires a lot of memory, check to see whether the device is in a low memory state.
         */
        if (ShowCaseUtils.isShowCaseAlreadyShown(this, ShowCaseConstants.HOME_SHOWCASE_DONE)) {

            try {
                ActivityManager.MemoryInfo memoryInfo = getAvailableMemory();
                if (memoryInfo != null) {
                    if (memoryInfo.lowMemory) {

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


    @Override
    protected void onStop() {
        super.onStop();
        String val = AppUtils.getDataFromPreferences(this, AppConstants.REWARDED_APP_INSTALLED);
        if (!val.isEmpty() && Boolean.parseBoolean(val)) { /** Making fields empty */
            AppUtils.saveDataInPreferences(this, AppConstants.TOTAL_APPS, "");
            AppUtils.saveDataInPreferences(this, AppConstants.REWARDED_VIDEO_LEFT_APPLICATION, "");
            AppUtils.saveDataInPreferences(this, AppConstants.REWARDED_SUCCESS, "");
            AppUtils.saveDataInPreferences(this, AppConstants.REWARDED_APP_INSTALLED, "");
        }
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
//        SplitCompat.install(this);
//    }

}
