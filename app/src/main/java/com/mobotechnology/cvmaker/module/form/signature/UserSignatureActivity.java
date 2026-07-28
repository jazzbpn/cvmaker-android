package com.mobotechnology.cvmaker.module.form.signature;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_analytics.FirebaseUserAnalytics;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.FileUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.module.letters.constants.LetterConstants;
import com.mobotechnology.cvmaker.singleton.AppSingleton;
import com.mobotechnology.cvmaker.templates.model_utils.CaptureSignaturePadView;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

//import androidx.coordinatorlayout.widget.CoordinatorLayout;
//import android.support.v7.app.AppCompatActivity;
//import androidx.appcompat.widget.Toolbar;

public class UserSignatureActivity extends AppCompatActivity {

    @BindView(R.id.toolbar)
    Toolbar toolbar;

    @BindView(R.id.coverLetterSwitch)
    SwitchMaterial toggleSwitch;

    @BindView(R.id.signatureLinearLayout)
    LinearLayout signatureLinearLayout;

    @BindView(R.id.savedSignatureImageView)
    ImageView savedSignatureImageView;

    @BindView(R.id.linear_layout)
    LinearLayout linearLayout;

    @BindView(R.id.coordinator_layout)
    CoordinatorLayout coordinatorLayout;

    CaptureSignaturePadView captureSignatureView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        LanguageUtils.setLocaleLanguage(getBaseContext());
        setContentView(R.layout.activity_user_signature);
        ButterKnife.bind(this);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_activity_user_signature);
        }

        initSignaturePad();
        userSignatureSwitchTask();
        AppSingleton.getInstance().showBannedAd(this, coordinatorLayout);
        if (Boolean.parseBoolean(AppUtils.getDataFromPreferences(this, AppConstants.SIGNATURE_RESUME_ENABLED)) ||
                Boolean.parseBoolean(AppUtils.getDataFromPreferences(this, AppConstants.SIGNATURE_LETTER_ENABLED))) {
            AppSingleton.getInstance().showInterestitialAdsAfterShowcaseEnds(this);
        }

        taskIfActivityNavigateFromOtherActivity();

    }

    private void taskIfActivityNavigateFromOtherActivity() {

        try {
            if (getIntent() != null) {
                Boolean bool = Boolean.parseBoolean(getIntent().getStringExtra(LetterConstants.NAVIGATE_FROM_OTHER_ACTIVITY));
                if (bool)
                    toggleSwitch.setChecked(true);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }


    }

    private void initSignaturePad() {
        captureSignatureView = new CaptureSignaturePadView(this, null);
        signatureLinearLayout.addView(captureSignatureView, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);

        String savedSignatureString = AppUtils.getDataFromPreferences(this, AppConstants.SIGNATURE_BITMAP_STRING);
        if (!savedSignatureString.isEmpty()) {
            Bitmap savedBitmap = FileUtils.stringToBitMap(savedSignatureString);
            if (savedBitmap != null) {
                savedSignatureImageView.setImageBitmap(savedBitmap);
                savedSignatureImageView.setVisibility(View.VISIBLE);
            } else {
                savedSignatureImageView.setVisibility(View.GONE);
            }
        } else {
            savedSignatureImageView.setVisibility(View.GONE);
        }
    }

    private void userSignatureSwitchTask() {

        toggleSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                FirebaseUserAnalytics.logFirebaseEvent(FirebaseUserAnalytics.USER_SIGNATURE, isChecked + "");
                if (isChecked) {
                    linearLayout.setVisibility(View.VISIBLE);
                    AppUtils.saveDataInPreferences(UserSignatureActivity.this, AppConstants.SIGNATURE_RESUME_ENABLED, toggleSwitch.isChecked() + "");
                    AppUtils.saveDataInPreferences(UserSignatureActivity.this, AppConstants.SIGNATURE_LETTER_ENABLED, toggleSwitch.isChecked() + "");
                    AppSingleton.getInstance().showInterstitialAds(UserSignatureActivity.this);
                } else {
                    linearLayout.setVisibility(View.GONE);
                    AppUtils.saveDataInPreferences(UserSignatureActivity.this, AppConstants.SIGNATURE_RESUME_ENABLED, toggleSwitch.isChecked() + "");
                    AppUtils.saveDataInPreferences(UserSignatureActivity.this, AppConstants.SIGNATURE_LETTER_ENABLED, toggleSwitch.isChecked() + "");
                }

            }
        });
        if (Boolean.parseBoolean(AppUtils.getDataFromPreferences(this, AppConstants.SIGNATURE_RESUME_ENABLED)) ||
                Boolean.parseBoolean(AppUtils.getDataFromPreferences(this, AppConstants.SIGNATURE_LETTER_ENABLED))) {
            toggleSwitch.setChecked(true);
        } else {
            toggleSwitch.setChecked(false);
        }

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_empty, menu);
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

        }

        return super.onOptionsItemSelected(item);
    }

    private void finishTask() {

        Intent intent = new Intent();
        setResult(RESULT_OK, intent);
        finish();
        overridePendingTransition(R.anim.trans_right_in, R.anim.trans_right_out);

    }


    @Override
    public void onBackPressed() {
        finishTask();
        super.onBackPressed();
    }

    @OnClick(R.id.clear)
    public void onClearViewClicked() {

        if (captureSignatureView != null) {
            captureSignatureView.clearCanvas();
        }
        AppUtils.removeSingleSharedPreference(this, AppConstants.SIGNATURE_BITMAP_STRING);
        if (savedSignatureImageView != null) {
            savedSignatureImageView.setImageBitmap(null);
            savedSignatureImageView.setVisibility(View.GONE);
        }

    }

    @OnClick(R.id.save)
    public void onSaveButtonClicked() {

        if (captureSignatureView != null && captureSignatureView.isSigned()) {
            Bitmap signatureBitmap = captureSignatureView.getBitmap();
            if (signatureBitmap != null) {
                String signatureString = FileUtils.bitMapToString(signatureBitmap);
                AppUtils.saveDataInPreferences(this, AppConstants.SIGNATURE_BITMAP_STRING, signatureString);

                Bitmap displayBitmap = FileUtils.stringToBitMap(signatureString);
                if (displayBitmap != null) {
                    savedSignatureImageView.setImageBitmap(displayBitmap);
                    savedSignatureImageView.setVisibility(View.VISIBLE);
                }

                if (!signatureBitmap.isRecycled()) {
                    signatureBitmap.recycle();
                }
                AppUtils.showToast(this, getResources().getString(R.string.signatureSaved));
            } else {
                AppUtils.showToast(this, getResources().getString(R.string.signatureOnCanvas));
            }
        } else {
            AppUtils.showToast(this, getResources().getString(R.string.signatureOnCanvas));
        }

    }

    @Override
    protected void onDestroy() {
        if (savedSignatureImageView != null) {
            savedSignatureImageView.setImageBitmap(null);
        }
        if (captureSignatureView != null) {
            captureSignatureView.recycleBitmap();
        }
        super.onDestroy();
    }

    public Bitmap getResizedBitmap(Bitmap bm, int newWidth, int newHeight) {
        int width = bm.getWidth();
        int height = bm.getHeight();
        float scaleWidth = ((float) newWidth) / width;
        float scaleHeight = ((float) newHeight) / height;
        // CREATE A MATRIX FOR THE MANIPULATION
        Matrix matrix = new Matrix();
        // RESIZE THE BIT MAP
        matrix.postScale(scaleWidth, scaleHeight);

        // "RECREATE" THE NEW BITMAP
        Bitmap resizedBitmap = Bitmap.createBitmap(bm, 0, 0, width, height, matrix, false);
        bm.recycle();
        return resizedBitmap;
    }

}
