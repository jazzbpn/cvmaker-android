package com.mobotechnology.cvmaker.module.letters.cover_letter;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.view.ViewCompat;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_analytics.FirebaseUserAnalytics;
import com.mobotechnology.cvmaker.app_services.LetterGeneratorService;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.date_utils.DateUtils;
import com.mobotechnology.cvmaker.app_utils.view_utils.AppProminantDialogs;
import com.mobotechnology.cvmaker.app_utils.view_utils.RippleBackground;
import com.mobotechnology.cvmaker.app_utils.view_utils.UserUtils;
import com.mobotechnology.cvmaker.module.form.about.model.AboutModel;
import com.mobotechnology.cvmaker.module.letters.constants.LetterConstants;
import com.mobotechnology.cvmaker.module.letters.cover_letter.model.CoverLetterModel;
import com.mobotechnology.cvmaker.module.letters.letter_grid.LetterListingActivity;
import com.mobotechnology.cvmaker.module.letters.preview.PreviewLetter;
import com.mobotechnology.cvmaker.module.main.constants.MainConstants;
import com.mobotechnology.cvmaker.module.resume_home.section.event_bus.PDFGeneratorEvents;
import com.mobotechnology.cvmaker.singleton.AppSingleton;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

//import android.support.annotation.Nullable;
//import androidx.coordinatorlayout.widget.CoordinatorLayout;
//import com.google.android.material.floatingactionbutton.FloatingActionButton;
//import android.support.v4.view.ViewCompat;
//import android.support.v7.app.AppCompatActivity;
//import androidx.appcompat.widget.Toolbar;

public class CoverLetterActivity extends AppCompatActivity implements PDFGeneratorEvents {

    private static final String TAG = CoverLetterActivity.class.getSimpleName();

    @BindView(R.id.toolbar)
    Toolbar toolbar;

    @BindView(R.id.fab)
    FloatingActionButton fab;

    @BindView(R.id.coverLetterSwitch)
    SwitchMaterial coverLetterSwitch;

    @BindView(R.id.header)
    EditText header;

    @BindView(R.id.body)
    EditText body;

    @BindView(R.id.footer)
    EditText footer;

    @BindView(R.id.coverLetterView)
    LinearLayout linearLayout;

    @BindView(R.id.coordinator_layout)
    CoordinatorLayout coordinatorLayout;

    private CoverLetterModel coverLetterModel;
    private ProgressDialog progressDialog;

    private String headerString = "";

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        LanguageUtils.setLocaleLanguage(getBaseContext());
        setTheme(R.style.LetterGradientTheme);
        setContentView(R.layout.activity_cover_letter);
        ButterKnife.bind(this);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_activity_cover_letter);
        }

        coverLetterSwitchTask();
        AppSingleton.getInstance().showBannedAd(this, coordinatorLayout);
        showInterstitialAds();

        setSavedDataToEditText();
        showCoverLetterListingPopUp();

        progressDialogTask();
        animateFab();
        taskIfActivityNavigateFromOtherActivity();

    }

    private void taskIfActivityNavigateFromOtherActivity() {

        try {
            if (getIntent() != null) {
                Boolean bool = Boolean.parseBoolean(getIntent().getStringExtra(LetterConstants.NAVIGATE_FROM_OTHER_ACTIVITY));
                if (bool)
                    coverLetterSwitch.setChecked(true);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }

    private void showInterstitialAds() {
        if (Boolean.parseBoolean(AppUtils.getDataFromPreferences(this, AppConstants.COVER_LETTER_SECTION_ENABLED))) {
            AppSingleton.getInstance().showInterestitialAdsAfterShowcaseEnds(this);
        }
    }

    private void showCoverLetterListingPopUp() {

        String isDialogShown = AppUtils.getDataFromPreferences(this, AppConstants.IS_COVERLETTER_DIALOG_SHOWN);
        if (!Boolean.parseBoolean(isDialogShown)) {
            AppProminantDialogs.showCoverLetterListDialog(this);
        }


    }


    private void progressDialogTask() {
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage(getResources().getString(R.string.generating_pdf));
        progressDialog.setCancelable(false);
    }


    private void setSavedDataToEditText() {

        String userInfo = UserUtils.getAboutModelStringFromDatabase();
        String str_date = DateUtils.getCurrentDateWithMonthName();
        String str_header_get = userInfo + "\n\n" + str_date + "\n\n" + header.getText().toString().trim() + "\n";

        String str_header = AppUtils.getDataFromPreferences(this, AppConstants.COVER_LETTER_HEADER);
        String str_body = AppUtils.getDataFromPreferences(this, AppConstants.COVER_LETTER_BODY);
        String str_footer = AppUtils.getDataFromPreferences(this, AppConstants.COVER_LETTER_FOOTER);

        if (str_header.equalsIgnoreCase(getResources().getString(R.string.addressed_to_message))) { // TODO this will never be empty already set from another place
            header.setText(str_header_get); /** @read no need to set id the user leave this field empty */
        } else {
            header.setText(str_header);
        }
        AppUtils.showLog("setSavedDataToEditText______ ", header.getText().toString() + "\n");

        if (!str_body.isEmpty())
            body.setText(str_body);
        if (!str_footer.isEmpty() && !str_footer.trim().equals(getString(R.string.footer_message).trim())) {
            footer.setText(str_footer);
        } else {
            AboutModel aboutModel = UserUtils.getAboutModelFromDatabase();
            String fullName = aboutModel.getName() + " " + aboutModel.getLastName();
            footer.setText(fullName);
        }

    }


    private void coverLetterSwitchTask() {

        coverLetterSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                FirebaseUserAnalytics.logFirebaseEvent(FirebaseUserAnalytics.COVER_LETTER, isChecked + "");
//                setToPreferenceFromEditTextData();
                if (isChecked) {
                    linearLayout.setVisibility(View.VISIBLE);
                    AppUtils.saveDataInPreferences(CoverLetterActivity.this, AppConstants.COVER_LETTER_SECTION_ENABLED, coverLetterSwitch.isChecked() + "");
                } else {
                    linearLayout.setVisibility(View.GONE);
                    AppUtils.saveDataInPreferences(CoverLetterActivity.this, AppConstants.COVER_LETTER_SECTION_ENABLED, coverLetterSwitch.isChecked() + "");
                }

            }
        });
        String valueStr = AppUtils.getDataFromPreferences(this, AppConstants.COVER_LETTER_SECTION_ENABLED);
        if (valueStr.isEmpty()) {

            coverLetterSwitch.setChecked(true);
            AppUtils.saveDataInPreferences(CoverLetterActivity.this, AppConstants.COVER_LETTER_SECTION_ENABLED, coverLetterSwitch.isChecked() + "");

        } else {

            if (Boolean.parseBoolean(valueStr)) {
                coverLetterSwitch.setChecked(true);
            } else {
                coverLetterSwitch.setChecked(false);
            }

        }
    }


    private void setToPreferenceFromEditTextData() {

        AppUtils.saveDataInPreferences(this, AppConstants.COVER_LETTER_SECTION_ENABLED, coverLetterSwitch.isChecked() + "");
        AppUtils.saveDataInPreferences(this, AppConstants.COVER_LETTER_HEADER, header.getText().toString());
        AppUtils.showLog("setToPreferenceFromEditTextData______ ", header.getText().toString() + "\n");
        AppUtils.saveDataInPreferences(this, AppConstants.COVER_LETTER_BODY, body.getText().toString());
        AppUtils.saveDataInPreferences(this, AppConstants.COVER_LETTER_FOOTER, footer.getText().toString());

        getPreferenceDataAndSetToModel();

    }


    private void getPreferenceDataAndSetToModel() {

        coverLetterModel = new CoverLetterModel(
                "",
                AppUtils.getDataFromPreferences(this, AppConstants.COVER_LETTER_HEADER),
                AppUtils.getDataFromPreferences(this, AppConstants.COVER_LETTER_BODY),
                AppUtils.getDataFromPreferences(this, AppConstants.COVER_LETTER_FOOTER),
                Boolean.parseBoolean(AppUtils.getDataFromPreferences(this, AppConstants.COVER_LETTER_SECTION_ENABLED))
        );
        AppUtils.showLog("getPreferenceDataAndSetToModel______ ", coverLetterModel.getAddressTo() + "\n");
    }

    @Override
    public boolean onPrepareOptionsMenu(final Menu menu) {

        MenuItem item = menu.findItem(R.id.action_show_more);
        LinearLayout actionView = (LinearLayout) item.getActionView();
        final RippleBackground rippleBackground = actionView.findViewById(R.id.rippleBackground);

        String value = AppUtils.getDataFromPreferences(this, MainConstants.ID_COVER_LETTER);
        if (!Boolean.parseBoolean(value))
            rippleBackground.startRippleAnimation();

        rippleBackground.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                rippleBackground.clearRippleAnimation();
                AppUtils.saveDataInPreferences(CoverLetterActivity.this,
                        MainConstants.ID_COVER_LETTER, "true");
                openLetterListActivity();

            }
        });

        return super.onPrepareOptionsMenu(menu);
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_letter, menu);
        return true;
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == android.R.id.home) {

            finishTask();

        } else if (id == R.id.action_show_more) {

            openLetterListActivity();

        }

        return super.onOptionsItemSelected(item);
    }


    public void openLetterListActivity() {

        String titleName = getString(R.string.select_2) + " " + getString(R.string.cover_letter);

        Intent intent = new Intent(this, LetterListingActivity.class);
        intent.putExtra(LetterConstants.LETTER_TYPE, LetterConstants.COVER_LETTER);
        intent.putExtra(LetterConstants.TITLE, titleName);
        startActivityForResult(intent, LetterConstants.LETTER_LIST_REQUEST_CODE); //
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

    }


    private void finishTask() {

        setToPreferenceFromEditTextData();
        AppUtils.showLog("finishTask______ ", header.getText().toString() + "\n");
        Intent intent = new Intent();
        intent.putExtra(AppConstants.COVER_LETTER_MODEL, coverLetterModel);
        setResult(RESULT_OK, intent);
        finish();
        overridePendingTransition(R.anim.trans_right_in, R.anim.trans_right_out);

    }


    @Override
    public void onBackPressed() {
        finishTask();
        super.onBackPressed();
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode,  Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode) {
            case LetterConstants.LETTER_LIST_REQUEST_CODE:
                if (resultCode == RESULT_OK) {
                    try {
                        if (data != null) {
                            body.setText(data.getStringExtra(AppConstants.COVER_LETTER_BODY));
                            coverLetterSwitch.setChecked(true);
                            showInterstitialAds();
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
                break;
            case LetterConstants.LETTER_PREVIEW_REQUEST_CODE:
                if (resultCode == RESULT_OK) {

                    try {
                        if (data != null) {
                            body.setText(data.getStringExtra(AppConstants.LETTER_CONTENT));
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }

                }
                break;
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


    @OnClick(R.id.fab)
    public void onFabButtonClicked(View view) {

        headerString = header.getText().toString().trim() + "\n";
        setToPreferenceFromEditTextData(); // TODO not needed to save to prefs
        coverLetterSwitch.setChecked(true);
        new LetterGeneratorService(this, headerString, body.getText().toString(), footer.getText().toString(), "").execute();
        progressDialog.show();

    }


    @Override
    public void onPDFGenerated(boolean result) {

        try {
            progressDialog.dismiss();
            if (result) {

                Intent intent = new Intent(this, PreviewLetter.class);
                intent.putExtra(LetterConstants.TITLE, getResources().getString(R.string.cover_letter));
                intent.putExtra(LetterConstants.HEADER, headerString);
                intent.putExtra(LetterConstants.BODY, body.getText().toString());
                intent.putExtra(LetterConstants.FOOTER, footer.getText().toString());
                intent.putExtra(LetterConstants.LETTER_TYPE, LetterConstants.COVER_LETTER);
                startActivityForResult(intent, LetterConstants.LETTER_PREVIEW_REQUEST_CODE); //
                overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

            } else {

                AppUtils.sendEmailToDeveloperTask(this, true);
                AppUtils.showToast(this, getResources().getString(R.string.resumeCreateErrorMessageFeedback));

            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }
}
