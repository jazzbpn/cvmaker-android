package com.mobotechnology.cvmaker.module.settings.settings_user;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.ump.ConsentForm;
import com.google.android.ump.FormError;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.LanguageUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppUrlConstants;
import com.mobotechnology.cvmaker.module.other.app_feedback.FeedbackActivity;
import com.mobotechnology.cvmaker.module.premium.SubscribeActivity;
import com.mobotechnology.cvmaker.singleton.ConsentManager;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;


public class AppSettings extends AppCompatActivity {

    @BindView(R.id.toolbar)
    Toolbar toolbar;

    @BindView(R.id.send_feedback)
    LinearLayout send_feedback;

    @BindView(R.id.privacy_terms)
    LinearLayout privacy_terms;

    @BindView(R.id.ads_settings)
    LinearLayout adsSettings;

    @BindView(R.id.unlock_premium)
    TextView unlock_premium;

    @BindView(R.id.resume_language_settings)
    LinearLayout resume_language_settings;

    ConsentManager manager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_settings);
        ButterKnife.bind(this);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.app_settings);
        }

        manager = new ConsentManager(this);
        if (manager.canRequestAds()) {
            adsSettings.setVisibility(View.GONE
            );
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

            finishActivity();


        }

        return super.onOptionsItemSelected(item);
    }

    private void finishActivity() {
        finish();
        overridePendingTransition(R.anim.trans_right_in, R.anim.trans_right_out);
    }

    @OnClick(R.id.unlock_premium)
    public void onPremiumViewClicked() {

        startActivity(new Intent(this, SubscribeActivity.class));
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

    }


    @OnClick(R.id.send_feedback)
    public void onSendFeedbackClicked() {

        startActivity(new Intent(this, FeedbackActivity.class));
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

    }

    @OnClick(R.id.privacy_terms)
    public void onPrivacyTermsViewClicked() {

        AppUtils.openUrlLink(this, AppUrlConstants.URL_PRIVACY_TERMS);
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

    }

    @OnClick(R.id.ads_settings)
    public void onAdsSettingsViewClicked() {

        manager.showPrivacyOptionsForm(this, new ConsentForm.OnConsentFormDismissedListener() {
            @Override
            public void onConsentFormDismissed(@Nullable FormError formError) {

            }
        });

    }

    @OnClick(R.id.resume_language_settings)
    public void onChangeLanguageClicked() {

        LanguageUtils.showLanguageDialog(this);

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finishActivity();
    }
}
