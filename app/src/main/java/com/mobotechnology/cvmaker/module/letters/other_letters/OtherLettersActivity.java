package com.mobotechnology.cvmaker.module.letters.other_letters;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.view.ViewCompat;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_services.LetterGeneratorService;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.date_utils.DateUtils;
import com.mobotechnology.cvmaker.app_utils.view_utils.RippleBackground;
import com.mobotechnology.cvmaker.app_utils.view_utils.UserUtils;
import com.mobotechnology.cvmaker.module.letters.constants.LetterConstants;
import com.mobotechnology.cvmaker.module.letters.letter_grid.LetterListingActivity;
import com.mobotechnology.cvmaker.module.letters.preview.PreviewLetter;
import com.mobotechnology.cvmaker.module.resume_home.section.event_bus.PDFGeneratorEvents;
import com.mobotechnology.cvmaker.singleton.AppSingleton;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

//import android.support.annotation.Nullable;
//import androidx.coordinatorlayout.widget.CoordinatorLayout;
//import com.google.android.material.floatingactionbutton.FloatingActionButton;
//import android.support.v4.view.ViewCompat;
//import android.support.v7.app.AlertDialog;
//import android.support.v7.app.AppCompatActivity;
//import androidx.appcompat.widget.Toolbar;

public class OtherLettersActivity extends AppCompatActivity implements PDFGeneratorEvents {


    @BindView(R.id.coordinator_layout)
    CoordinatorLayout coordinatorLayout;

    @BindView(R.id.toolbar)
    Toolbar toolbar;

    @BindView(R.id.fab)
    FloatingActionButton fab;

    @BindView(R.id.header)
    EditText header;

    @BindView(R.id.body)
    EditText body;

    @BindView(R.id.footer)
    EditText footer;

    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setThemeAccordingly();
        setContentView(R.layout.activity_other_letters);
        ButterKnife.bind(this);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getActivityTitle()); // TODO depends upon cover_letter type
        }

        progressDialogTask();
        animateFab();
        showAdsOrPopUpAccordingly(getLetterType());

        setSavedDataToEditText();
        AppSingleton.getInstance().showBannedAd(this, coordinatorLayout);


    }

    private void setThemeAccordingly() {
        setTheme(R.style.LetterGradientTheme);
//        if (getLetterType().equals(LetterConstants.PROMOTION)) {
//            setTheme(R.style.FeedbackTheme);
//        } else if (getLetterType().equals(LetterConstants.RESIGNATION)) {
//            setTheme(R.style.VideoTutorialTheme);
//        } else if (getLetterType().equals(LetterConstants.COVER_LETTER)) {
//            setTheme(R.style.InterviewQuestionTheme);
//        }
    }

    private void showAdsOrPopUpAccordingly(String title) {

        switch (title) {
            case LetterConstants.RESIGNATION:
                String value = "100+ " + getString(R.string.resignationLetter) + " " + getString(R.string.available);
                showPopUpDialog(value, AppConstants.IS_RESIGNATION_LETTER_DIALOG_SHOWN, R.style.MyDialogThemeDark);
                break;
            case LetterConstants.PROMOTION:
                String value1 = "50+ " + getString(R.string.promotion_letter) + " " + getString(R.string.available);
                showPopUpDialog(value1, AppConstants.IS_PROMOTION_LETTER_DIALOG_SHOWN, R.style.MyDialogThemeDark);
                break;
        }

    }

    private void showPopUpDialog(String dialogTitle, final String dialogPrefsId, int theme) {
        // TODO set title according to different letter types
        String isDialogShown = AppUtils.getDataFromPreferences(this, dialogPrefsId);
        if (!Boolean.parseBoolean(isDialogShown)) {

            AlertDialog.Builder builder = new AlertDialog.Builder(this, theme)
                    .setTitle(dialogTitle)
                    .setMessage(getString(R.string.see_letter_message))
                    .setCancelable(false)
                    .setPositiveButton(getString(R.string.lets_see), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            AppUtils.saveDataInPreferences(OtherLettersActivity.this,
                                    dialogPrefsId, "true");
                            openListingActivity();
                        }
                    });

            AlertDialog dialog = builder.create();
            dialog.show();

            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(getResources().getColor(R.color.white));

        } else {

            showInterrestitialAds();

        }
    }

    private void showInterrestitialAds() {
        if (AppUtils.isCountryPoor(this)) {

            if (AppUtils.getRandomValueWithBound(2) == 1) {

                AppSingleton.getInstance().showInterstitialAds(this);

            }

        } else {

            if (AppUtils.getRandomValueWithBound(3) == 1) {

                AppSingleton.getInstance().showInterstitialAds(this);

            }

        }

    }

    private String getLetterType() {

        return getIntent().getStringExtra(LetterConstants.LETTER_TYPE);

    }

    private String getLetterId() {

        return getIntent().getStringExtra(LetterConstants.LETTER_ID);

    }

    private String getActivityTitle() {

        return getIntent().getStringExtra(LetterConstants.TITLE);

    }

    private void getEditTextDataAndSetToPreference() {

        switch (getLetterType()) {
            case LetterConstants.RESIGNATION:
                AppUtils.saveDataInPreferences(this, LetterConstants.RESIGNATION_HEADER, header.getText().toString());
                AppUtils.saveDataInPreferences(this, LetterConstants.RESIGNATION_BODY, body.getText().toString());
                AppUtils.saveDataInPreferences(this, LetterConstants.RESIGNATION_FOOTER, footer.getText().toString());
                break;
            case LetterConstants.PROMOTION:
                AppUtils.saveDataInPreferences(this, LetterConstants.PROMOTION_HEADER, header.getText().toString());
                AppUtils.saveDataInPreferences(this, LetterConstants.PROMOTION_BODY, body.getText().toString());
                AppUtils.saveDataInPreferences(this, LetterConstants.PROMOTION_FOOTER, footer.getText().toString());
                break;
            default:
                break;
        }


    }

    private void setSavedDataToEditText() {

        String userInfo = UserUtils.getAboutModelStringFromDatabase();
        String date = DateUtils.getCurrentDateWithMonthName(); // TODO need to grab header accordingly

        String mHeader = "";
        String mBody = "";
        String mFooter = "";

        switch (getLetterType()) {
            case LetterConstants.RESIGNATION:
                mHeader = AppUtils.getDataFromPreferences(this, LetterConstants.RESIGNATION_HEADER);
                mBody = AppUtils.getDataFromPreferences(this, LetterConstants.RESIGNATION_BODY);
                mFooter = AppUtils.getDataFromPreferences(this, LetterConstants.RESIGNATION_FOOTER);

                if (mHeader.trim().isEmpty()) {

                    mHeader = userInfo + "\n\n" + date + "\n\n" + getString(R.string.addressed_to_message) + "\n\n";

                }

                if (mBody.trim().isEmpty()) {

                    mBody = getString(R.string.resignation_body_messages);

                }

                if (mFooter.trim().isEmpty()) {

                    mFooter = UserUtils.getUserFullName();

                }

                break;
            case LetterConstants.PROMOTION:
                mHeader = AppUtils.getDataFromPreferences(this, LetterConstants.PROMOTION_HEADER);
                mBody = AppUtils.getDataFromPreferences(this, LetterConstants.PROMOTION_BODY);
                mFooter = AppUtils.getDataFromPreferences(this, LetterConstants.PROMOTION_FOOTER);

                if (mHeader.trim().isEmpty()) {

                    mHeader = userInfo + "\n\n" + date + "\n\n" + getString(R.string.addressed_to_message) + "\n\n";

                }

                if (mBody.trim().isEmpty()) {

                    mBody = getString(R.string.promotion_body_messages);

                }

                if (mFooter.trim().isEmpty()) {

                    mFooter = UserUtils.getUserFullName();

                }

                break;
            default:
                break;
        }
        setSavedDataToEditTextAccordingly(mHeader, mBody, mFooter);

    }

    private void setSavedDataToEditTextAccordingly(String mHeader, String mBody, String mFooter) {

        if (!mHeader.isEmpty())
            header.setText(mHeader);
        if (!mBody.isEmpty())
            body.setText(mBody);
        if (!mFooter.isEmpty() && !mFooter.trim().equals(getString(R.string.footer_message).trim())) {
            footer.setText(mFooter);
        } else {
            footer.setText(UserUtils.getUserFullName());
        }

    }

    private void progressDialogTask() {
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage(getResources().getString(R.string.generating_pdf));
        progressDialog.setCancelable(false);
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

    @Override
    public boolean onPrepareOptionsMenu(final Menu menu) {

        MenuItem item = menu.findItem(R.id.action_show_more);
        LinearLayout actionView = (LinearLayout) item.getActionView();
        final RippleBackground rippleBackground = actionView.findViewById(R.id.rippleBackground);

        String value = AppUtils.getDataFromPreferences(this, getLetterId());
        if (!Boolean.parseBoolean(value))
            rippleBackground.startRippleAnimation();

        rippleBackground.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                rippleBackground.clearRippleAnimation();
                AppUtils.saveDataInPreferences(OtherLettersActivity.this,
                        getLetterId(), "true");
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

            openListingActivity();

        }

        return super.onOptionsItemSelected(item);
    }

    private void openListingActivity() {

        openLetterListActivity();

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finishTask();
    }

    private void finishTask() {

        getEditTextDataAndSetToPreference();
        finish();
        overridePendingTransition(R.anim.trans_right_in, R.anim.trans_right_out);


    }

    @OnClick(R.id.fab)
    public void onFabButtonClicked(View view) {

        getEditTextDataAndSetToPreference();
        new LetterGeneratorService(this, header.getText().toString(), body.getText().toString(), footer.getText().toString(), "").execute();
        progressDialog.show();

    }

    public void openLetterListActivity() {

        String titleName = getString(R.string.select_2) + " " + getActivityTitle();

        Intent intent = new Intent(this, LetterListingActivity.class);
        intent.putExtra(LetterConstants.LETTER_TYPE, getLetterType());
        intent.putExtra(LetterConstants.TITLE, titleName);
        startActivityForResult(intent, LetterConstants.LETTER_LIST_REQUEST_CODE); //
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

    }

    @Override
    public void onPDFGenerated(boolean result) {

        try {
            progressDialog.dismiss();
            if (result) {

                Intent intent = new Intent(this, PreviewLetter.class);
                intent.putExtra(LetterConstants.TITLE, getActivityTitle());
                intent.putExtra(LetterConstants.LETTER_TYPE, getLetterType());
                intent.putExtra(LetterConstants.HEADER, header.getText().toString());
                intent.putExtra(LetterConstants.BODY, body.getText().toString());
                intent.putExtra(LetterConstants.FOOTER, footer.getText().toString());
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

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode) {
            case LetterConstants.LETTER_LIST_REQUEST_CODE:
                if (resultCode == RESULT_OK) {
                    try {
                        if (data != null) {
                            body.setText(data.getStringExtra(AppConstants.COVER_LETTER_BODY));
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

}





    