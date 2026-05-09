package com.mobotechnology.cvmaker.module.form.other_info;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.SocialLinkConverter;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.view_utils.AppProminantDialogs;
import com.mobotechnology.cvmaker.database.MySQLiteAdapter;
import com.mobotechnology.cvmaker.module.form.other_info.model.OtherModel;
import com.mobotechnology.cvmaker.singleton.AppSingleton;
import com.mobotechnology.cvmaker.singleton.UserJsonObject;
import com.mobotechnology.cvmaker.user_data.model.UserDetailsModel;

import butterknife.BindView;
import butterknife.ButterKnife;

//import androidx.coordinatorlayout.widget.CoordinatorLayout;
//import android.support.v7.app.AppCompatActivity;
//import androidx.appcompat.widget.Toolbar;

public class AdditionalInfoActivity extends AppCompatActivity {

    private static final String TAG = AdditionalInfoActivity.class.getSimpleName();
    public static OtherModel otherModel;

    @BindView(R.id.toolbar)
    Toolbar toolbar;

    @BindView(R.id.skills)
    EditText skills;

    @BindView(R.id.languages)
    EditText language;

    @BindView(R.id.references)
    EditText references;

    @BindView(R.id.interest)
    EditText interest;

    @BindView(R.id.others)
    EditText otherCourses;

    @BindView(R.id.linkedInProfile)
    EditText linkedInProfile;

    @BindView(R.id.facebookProfile)
    EditText facebookProfile;

    @BindView(R.id.twitterProfile)
    EditText twitterProfile;

    @BindView(R.id.personalWebsite)
    EditText personalWebsite;

    @BindView(R.id.awards)
    EditText awards;

    @BindView(R.id.coordinator_layout)
    CoordinatorLayout coordinatorLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        LanguageUtils.setLocaleLanguage(getBaseContext());
        setContentView(R.layout.activity_additional_info);
        ButterKnife.bind(this);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null){
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_activity_additional_info);
        }

        editUserDetailsTask();
        AppSingleton.getInstance().showBannedAd(this, coordinatorLayout);
        AppSingleton.getInstance().showInterestitialAdsAfterShowcaseEnds(this);

        AppProminantDialogs.showLeaveFieldsDialog(this);

    }


    /**
     * Use saved user details
     */
    private void editUserDetailsTask() {

        if (MySQLiteAdapter.checkIfUserDataExists()) {


            UserDetailsModel userDetailsModel = UserJsonObject.getUserDetailDetainModelJson(MySQLiteAdapter.getUserDataFromTable(), AppConstants.ADDITIONAL_INFO_MODEL);
            OtherModel otherModel = userDetailsModel.getOtherModel();

            if (otherModel != null) {
                skills.setText(otherModel.getSkills());
                language.setText(otherModel.getLanguage());
                references.setText(otherModel.getReferences());
                interest.setText(otherModel.getInterest());
                otherCourses.setText(otherModel.getOther());
                linkedInProfile.setText(otherModel.getLinkedInProfile());
                facebookProfile.setText(otherModel.getFacebookProfile());
                twitterProfile.setText(otherModel.getTwitterProfile());
                awards.setText(otherModel.getAwards());
                personalWebsite.setText(otherModel.getPersonalWebsite());
            }

        }

    }

    private void getEditTextDataAndSetToModel() {

        otherModel = new OtherModel(
                skills.getText().toString(),
                language.getText().toString(),
                references.getText().toString(),
                interest.getText().toString(),
                otherCourses.getText().toString(),
                SocialLinkConverter.linkedInUrlInCustomFormat(linkedInProfile.getText().toString()),
                SocialLinkConverter.facebookUrlInCustomFormat(facebookProfile.getText().toString()),
                SocialLinkConverter.twitterUrlInCustomFormat(twitterProfile.getText().toString()),
                awards.getText().toString(),
                personalWebsite.getText().toString()
        );

        checkIfAllFieldsAreValidForIndicator();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_form, menu);
        return true;
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == android.R.id.home || id == R.id.action_done) {

            finishTask();

        }

        return super.onOptionsItemSelected(item);
    }

    private void finishTask() {

        getEditTextDataAndSetToModel();
        Intent intent = new Intent();
        intent.putExtra(AppConstants.ADDITIONAL_INFO_MODEL, otherModel);
        setResult(RESULT_OK, intent);
        finish();
        overridePendingTransition(R.anim.trans_right_in, R.anim.trans_right_out);

    }

    public void checkIfAllFieldsAreValidForIndicator() {
        if (!otherModel.isAnyFieldsEmpty()) {
            AppUtils.saveDataInPreferences(this, AppConstants.ADDITIONAL_INFO_SECTION_VALID, true + "");
            return;
        }
        AppUtils.saveDataInPreferences(this, AppConstants.ADDITIONAL_INFO_SECTION_VALID, false + "");
    }

    @Override
    public void onBackPressed() {
        finishTask();
        super.onBackPressed();
    }
}
