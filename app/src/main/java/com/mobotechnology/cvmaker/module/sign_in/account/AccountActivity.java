package com.mobotechnology.cvmaker.module.sign_in.account;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

//import com.facebook.login.LoginManager;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.FileUtils;
import com.mobotechnology.cvmaker.app_utils.SkuUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.constants.AppUrlConstants;
import com.mobotechnology.cvmaker.app_utils.constants.FirebaseConstants;
import com.mobotechnology.cvmaker.app_utils.show_case.constants.ShowCaseConstants;
import com.mobotechnology.cvmaker.app_utils.view_utils.AppProminantDialogs;
import com.mobotechnology.cvmaker.app_utils.view_utils.UserUtils;
import com.mobotechnology.cvmaker.database.MySQLiteAdapter;
import com.mobotechnology.cvmaker.module.other.app_feedback.FeedbackActivity;
import com.mobotechnology.cvmaker.module.other.exported_resume.ExportedResumeActivity;
import com.mobotechnology.cvmaker.module.premium.SubscribeActivity;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.listener.OnListItemClicked;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.model.SendSectionHeaderModel;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.utils.SkuConstants;
import com.mobotechnology.cvmaker.module.settings.ResumeSettingsPreferences;
import com.mobotechnology.cvmaker.module.settings.settings_user.AppSettings;
import com.mobotechnology.cvmaker.module.sign_in.about_app.AboutAppActivity;
import com.mobotechnology.cvmaker.module.sign_in.account.adapter.AccountAdapter;
import com.mobotechnology.cvmaker.module.sign_in.account.model.AccountItemModel;
import com.mobotechnology.cvmaker.module.sign_in.login.LoginActivity;
import com.mobotechnology.cvmaker.module.sign_in.utils.SignInConstants;
import com.mobotechnology.cvmaker.module.sign_in.utils.SigningUtils;
import com.mobotechnology.cvmaker.singleton.AppSingleton;
import com.mobotechnology.cvmaker.singleton.UserJsonObject;
import com.mobotechnology.cvmaker.user_data.SaveUserData;
import com.mobotechnology.cvmaker.user_data.model.UserDetailsModel;
import com.mobotechnology.cvmaker.user_data.model.UserInfo;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

//import android.support.annotation.NonNull;
//import androidx.coordinatorlayout.widget.CoordinatorLayout;
//import android.support.v7.app.AlertDialog;
//import android.support.v7.app.AppCompatActivity;
//import android.support.v7.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//import androidx.appcompat.widget.Toolbar;

public class AccountActivity extends AppCompatActivity implements OnListItemClicked {

    private static String TAG = AccountActivity.class.getSimpleName();

    @BindView(R.id.toolbar)
    Toolbar toolbar;

    @BindView(R.id.user_image)
    ImageView user_image;

    @BindView(R.id.user_email)
    TextView user_email;

    @BindView(R.id.recycler_view)
    RecyclerView recyclerView;

    @BindView(R.id.coordinator_layout)
    CoordinatorLayout coordinatorLayout;

    AccountAdapter sectionAdapter;
    List<Object> objectArrayList = new ArrayList<>();

    Animation rotation;
    int SUBSCRIBE_ACT_RESULT_CODE = 11001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        LanguageUtils.setLocaleLanguage(getBaseContext());
        setContentView(R.layout.activity_account);
        ButterKnife.bind(this);
        initToolbar();

        rotation = AnimationUtils.loadAnimation(this, R.anim.rotation);
//        rotation.setRepeatCount(Animation.INFINITE);
//        rotation.setRepeatMode(Animation.RESTART);

        // todo if data snapshot exists with reference to that uid then sync else just login
        // todo save every user data
        // todo logout user

        syncUserDataAfterLogin();
        AppSingleton.getInstance().showBannedAd(this, coordinatorLayout);


    }


    private void initToolbar() {
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        getSupportActionBar().setTitle("");
        recyclerViewTask();

        user_email.setText(SigningUtils.getSignedUserEmail(this));
        SigningUtils.loadSigningUserImage(this, user_image);

    }


    private void recyclerViewTask() {

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(AccountActivity.this);
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setHasFixedSize(true);
        sectionAdapter = new AccountAdapter(this, getObjectItemDataSource(), this);
        recyclerView.setAdapter(sectionAdapter);
        recyclerView.setNestedScrollingEnabled(false);
        recyclerView.smoothScrollToPosition(0);

    }

    private List<Object> getObjectItemDataSource() {

        String fileListSize = FileUtils.getExportedFileListSize();

        String user_name = SigningUtils.getSignedUserName(this);
        String account_type = "";
        if (!SkuUtils.checkIfAlreadySubscribed(this)) {
            account_type = getResources().getString(R.string.freeAccount);
        }

        objectArrayList.add(new SendSectionHeaderModel("", ""));
        objectArrayList.add(new AccountItemModel(user_name, account_type, R.drawable.ic_profile));
        if (SkuUtils.checkIfAlreadySubscribed(this)) {
            objectArrayList.add(new AccountItemModel(getResources().getString(R.string.premiumVersion), "", R.drawable.ic_premium_badge));
        } else {
            objectArrayList.add(new AccountItemModel(getResources().getString(R.string.ungradeOption), "", R.drawable.ic_premium_badge));
        }
        objectArrayList.add(new AccountItemModel(getString(R.string.savedResume), fileListSize, R.drawable.ic_pdf));
        objectArrayList.add(new SendSectionHeaderModel("", ""));
        objectArrayList.add(new AccountItemModel(getString(R.string.appTour), "", R.drawable.ic_touch));
        objectArrayList.add(new AccountItemModel(getString(R.string.appVedeoTutorial), "", R.drawable.ic_youtube_white));
        objectArrayList.add(new SendSectionHeaderModel("", ""));
        objectArrayList.add(new AccountItemModel(getString(R.string.helpAndSupport), "", R.drawable.ic_help));
        objectArrayList.add(new AccountItemModel(getString(R.string.settings), "", R.drawable.ic_settings));
        objectArrayList.add(new AccountItemModel(getString(R.string.website), "", R.drawable.ic_website));
        objectArrayList.add(new AccountItemModel(getString(R.string.about), "", R.drawable.ic_info));
        objectArrayList.add(new SendSectionHeaderModel("", ""));
        objectArrayList.add(new AccountItemModel(getString(R.string.logout), "", R.drawable.ic_logout));
        objectArrayList.add(new AccountItemModel("Delete account", "", R.drawable.ic_delete));
        objectArrayList.add(new SendSectionHeaderModel("", ""));
        objectArrayList.add(new SendSectionHeaderModel("", ""));


        return objectArrayList;

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_account, menu);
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


    private void logoutTask() {

        try {

            FirebaseAuth.getInstance().signOut();
            SigningUtils.signOutUser(this);
            openLoginActivity();
//            LoginManager.getInstance().logOut();
            finish();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }


    private void openLoginActivity() {

        Intent loginIntent = new Intent(AccountActivity.this, LoginActivity.class);
        startActivity(loginIntent);
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

    }

    @Override
    public void onBackPressed() {
        finishTask();
        super.onBackPressed();
    }

    private void finishTask() {

        Intent intent = new Intent();
        setResult(RESULT_OK, intent);
        finish();
        overridePendingTransition(R.anim.trans_right_in, R.anim.trans_right_out);

    }

    @OnClick(R.id.user_image)
    public void onUserProfileCLicked() {

        if (AppUtils.isNetworkConnected(this)) {

            user_image.startAnimation(rotation);
            SaveUserData.syncUserDataToServer(AccountActivity.this); // sync saved data to server
            AppUtils.showToast(AccountActivity.this, getResources().getString(R.string.synced));

        }
    }

    private void syncUserDataAfterLogin() {

        try {
            user_image.startAnimation(rotation);
            DatabaseReference databaseReference = AppSingleton.getInstance().getFirebaseDatabaseSignedUserReference().
                    child(FirebaseConstants.USER_INFO).
                    child(SigningUtils.getSignedUserId(this));
            databaseReference.addListenerForSingleValueEvent(new ValueEventListener() { // todo I think we can make it single value event listener
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    try {
                        if (dataSnapshot.exists()) {
                            UserInfo userInfo = dataSnapshot.getValue(UserInfo.class);
                            if (userInfo != null) {

                                syncUserInfo(userInfo);
                                syncUserCoverLetter(userInfo.getUser_cover_letter());
                                syncUserProfileImage(userInfo.getUser_profile());
                                syncUserSettings(userInfo.getUser_settings());

                                AppUtils.showLog(TAG, "");

                            } else {

                                syncUserDetailsForTheFirstTime();

                            }

                        } else {

                            syncUserDetailsForTheFirstTime();

                        }
                        rotation.cancel();
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }

                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    Log.e("current_booking", databaseError.getMessage());
                    rotation.cancel();
                }

            });
        } catch (Exception ex) {
            rotation.cancel();
            ex.printStackTrace();
        }

    }

    private void syncUserInfo(UserInfo userInfo) {
        UserDetailsModel userDetailsModel = UserJsonObject.getUserDetailDetainModelJson(userInfo.getUser_info());
        UserJsonObject.getInstance().saveUserDetailModelToDatabaseMakingJsonObject(AccountActivity.this,
                userDetailsModel,
                SkuConstants.model_1,
                false);
    }

    private void syncUserCoverLetter(String user_cover_letter) {

        try {

            if (!user_cover_letter.isEmpty()) {

                JSONObject jsonObject = new JSONObject(user_cover_letter);
                String header = jsonObject.getString(AppConstants.COVER_LETTER_HEADER);
                String body = jsonObject.getString(AppConstants.COVER_LETTER_BODY);

                AppUtils.saveDataInPreferences(this, AppConstants.COVER_LETTER_HEADER, header);
                AppUtils.saveDataInPreferences(this, AppConstants.COVER_LETTER_BODY, body);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void syncUserProfileImage(String user_profile) {

        try {

            if (!user_profile.isEmpty()) {

                AppUtils.saveDataInPreferences(this, AppConstants.PROFILE_PIC_BITMAP, user_profile);
                AppUtils.saveDataInPreferences(this, AppConstants.PROFILE_PIC_FILE_NAME, "downloaded_image"); // todo not used

            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }

    private void syncUserSettings(String user_settings) {

        try {

            if (!user_settings.isEmpty()) {

                JSONObject jsonObject = new JSONObject(user_settings);
                JSONObject setting_tour = jsonObject.getJSONObject(SaveUserData.SETTINGS_TOUR);
                saveDataToPrefs(setting_tour, ShowCaseConstants.HOME_SHOWCASE_DONE);
                saveDataToPrefs(setting_tour, ShowCaseConstants.PREVIEW_SHOWCASE_DONE);
//                saveDataToPrefs(setting_tour, ShowCaseConstants.SEND_SHOWCASE_DONE);


                JSONObject setting_resume = jsonObject.getJSONObject(SaveUserData.SETTINGS_RESUME);
                saveDataToPrefs(setting_resume, AppConstants.SIGNATURE_RESUME_ENABLED);
                saveDataToPrefs(setting_resume, AppConstants.SINGLE_PAGE_RESUME_ENABLED);
                saveDataToPrefs(setting_resume, AppConstants.COVER_LETTER_SECTION_ENABLED);

//                saveDataToPrefs(setting_resume, AppConstants.SELECTED_SKU_NAME);
//                saveDataToPrefs(setting_resume, AppConstants.SELECTED_TEMPLATE_NAME);
//                saveDataToPrefs(setting_resume, AppConstants.SELECTED_THEME_COLOR);


//                JSONObject setting_styles_margin = jsonObject.getJSONObject(SaveUserData.SETTINGS_STYLES_MARGIN);
//                saveDataToPrefs(setting_styles_margin, SettingConstants.SEEK_BAR_PAGE_MARGIN);
//                saveDataToPrefs(setting_styles_margin, SettingConstants.SEEK_BAR_FONT_SIZE);
//                saveDataToPrefs(setting_styles_margin, SettingConstants.SEEK_BAR_FONT_SIZE_PROGRESS);
//                saveDataToPrefs(setting_styles_margin, SettingConstants.SEEK_BAR_FONT_SIZE_NAME);
//                saveDataToPrefs(setting_styles_margin, SettingConstants.SEEK_BAR_FONT_SIZE_NAME_PROGRESS);


                JSONObject setting_default_values = jsonObject.getJSONObject(SaveUserData.SETTINGS_DEFAULT_VALUES);
                saveDataToPrefs(setting_default_values, ResumeSettingsPreferences.SETTING_ABOUT_ME);
                saveDataToPrefs(setting_default_values, ResumeSettingsPreferences.SETTING_CONTACT_ME);
                saveDataToPrefs(setting_default_values, ResumeSettingsPreferences.SETTING_EDUCATION);
                saveDataToPrefs(setting_default_values, ResumeSettingsPreferences.SETTING_EXPERIENCE);
                saveDataToPrefs(setting_default_values, ResumeSettingsPreferences.SETTING_PROJECTS);
                saveDataToPrefs(setting_default_values, ResumeSettingsPreferences.SETTING_SKILLS);
                saveDataToPrefs(setting_default_values, ResumeSettingsPreferences.SETTING_INTEREST);
                saveDataToPrefs(setting_default_values, ResumeSettingsPreferences.SETTING_LANGUAGES);
                saveDataToPrefs(setting_default_values, ResumeSettingsPreferences.SETTING_AWARDS);
                saveDataToPrefs(setting_default_values, ResumeSettingsPreferences.SETTING_OTHERS);
                saveDataToPrefs(setting_default_values, ResumeSettingsPreferences.SETTING_REFERENCES);
                saveDataToPrefs(setting_default_values, ResumeSettingsPreferences.SETTING_SOCIAL_PROFILE);
                saveDataToPrefs(setting_default_values, ResumeSettingsPreferences.SETTING_ADDRESS);
                saveDataToPrefs(setting_default_values, ResumeSettingsPreferences.SETTING_DETAIL_INFO);
                saveDataToPrefs(setting_default_values, ResumeSettingsPreferences.SETTING_BIRTH_DATE);
                saveDataToPrefs(setting_default_values, ResumeSettingsPreferences.SETTING_SUMMARY);
                saveDataToPrefs(setting_default_values, ResumeSettingsPreferences.SETTING_OTHER_INFO);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void saveDataToPrefs(JSONObject jsonObject, String key) throws JSONException {
        if (!jsonObject.getString(key).isEmpty()) {
            AppUtils.saveDataInPreferences(this, key, jsonObject.getString(key));
        }
    }

    /**
     * Sync user details to firebase if first sign-up or login
     */
    private void syncUserDetailsForTheFirstTime() {

        AppUtils.showToast(this, getResources().getString(R.string.synced));
        UserDetailsModel userDetailsModel = UserJsonObject.getUserDetailDetainModelJson(MySQLiteAdapter.getUserDataFromTable());
        if (SigningUtils.isUserSignedIn(this)) {
            userDetailsModel.getAboutModel().setEmail(SigningUtils.getSignedUserEmail(this));
            userDetailsModel.getAboutModel().setName(SigningUtils.getSignedUserFirstName(this));
            userDetailsModel.getAboutModel().setLastName(SigningUtils.getSignedUserLastName(this));
        }
        UserJsonObject.getInstance().saveUserDetailModelToDatabaseMakingJsonObject(this, userDetailsModel, SkuConstants.model_1, false);
        SaveUserData.syncUserDataToServer(AccountActivity.this); // sync saved data to server

    }

    @SuppressLint("RestrictedApi")
    @Override
    public void onSectionListItemClick(int position) {

        switch (position) {

            case 1:

                if (!SkuUtils.checkIfAlreadySubscribed(this)) {
                    AppProminantDialogs.showGetPremiumAppDialog(this);
                }

                break;

            case 2:
                openSubscribeActivity();
                break;

            case 3:
                openExportedResumeActivity();
                break;

            case 5:

                Intent intent = new Intent();
                setResult(RESULT_FIRST_USER, intent);
                finish();

                break;

            case 6:

                AppUtils.openUrlLink(this, AppUrlConstants.URL_YOUTUBE_VIDEO_TUTORIAL);
                overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

                break;

            case 8:
                openFeedbackActivity();
                break;

            case 9:
                openUserSettingsActivity();
                break;

            case 10:

                AppUtils.openUrlLink(this, AppUrlConstants.URL_WEBSITE);
                overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

                break;

            case 11:
                openAboutAppActivity();
                break;

            case 13:

                showLogoutDialog();

                break;

            case 14:

                AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.MyHackerDialogTheme)
                        .setTitle(getResources().getString(R.string.alert))
                        .setMessage("Are you sure you want to delete your account? After deleting the account, you will not be able to save data in cloud which might results the data lost for future use.")
                        .setCancelable(true)
                        .setNegativeButton(getResources().getString(R.string.ok), new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {

                                        // delete from firebase
                                        // and logout
                                        String userId = AppUtils.getDataFromPreferences(AccountActivity.this,SignInConstants.SIGNING_USER_FIREBASE_UID);
                                        DatabaseReference userReference = AppSingleton.getInstance().getFirebaseDatabaseSignedUserReference().child("user_info/"+userId);
                                        // Delete the user's data
                                        Log.d("mCheck", userReference.getPath().toString());

                                        userReference.removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
                                            @Override
                                            public void onComplete(@NonNull Task<Void> task) {
                                                if (task.isSuccessful()) {
                                                    AppUtils.showToast(AccountActivity.this, "Your account has been successfully deleted.");
                                                    AppUtils.removeAllSavedPreference(AccountActivity.this);
                                                    AppUtils.removeSingleSharedPreference(AccountActivity.this , AppConstants.USER_JSON_OBJECT );
                                                    MySQLiteAdapter.deleteUserDataFromUsersTable();
                                                    logoutTask();
                                                } else {
                                                    Log.e("mCheck", "Failed to delete user data.", task.getException());
                                                    AppUtils.showToast(AccountActivity.this, "Unable to delete the account. Please try after sometime.");
                                                }
                                            }
                                        });

                                    }
                                }
                        ).setPositiveButton(getResources().getString(R.string.cancel), new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.dismiss();
                            }
                        });

                AlertDialog dialog = builder.create();
                dialog.show();

                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(getResources().getColor(R.color.white));
                dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(getResources().getColor(R.color.transparent_light_white));



                break;

            default:
                break;
        }

    }

    private void showLogoutDialog() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.MyHackerDialogTheme)
                .setTitle(getResources().getString(R.string.logout_message_title))
                .setMessage(getResources().getString(R.string.logout_message))
                .setCancelable(true)
                .setNegativeButton(getResources().getString(R.string.ok), new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {

                                logoutTask();

                            }
                        }
                ).setPositiveButton(getResources().getString(R.string.cancel), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                });

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(getResources().getColor(R.color.white));
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(getResources().getColor(R.color.transparent_light_white));

    }

    private void openFeedbackActivity() {

        Intent intent = new Intent(this, FeedbackActivity.class);
        startActivity(intent);
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

    }

    private void openSubscribeActivity() {

        Intent intent = new Intent(this, SubscribeActivity.class);
        startActivityForResult(intent, SUBSCRIBE_ACT_RESULT_CODE);
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SUBSCRIBE_ACT_RESULT_CODE) { // Just to update the premium option if user purchase the template
            objectArrayList.clear();
            objectArrayList = getObjectItemDataSource();
            sectionAdapter.notifyDataSetChanged();
        }
    }

    public void openExportedResumeActivity() {

        Intent myResumeIntent = new Intent(this, ExportedResumeActivity.class);
        startActivity(myResumeIntent);
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

    }

    public void openUserSettingsActivity() {

        Intent myResumeIntent = new Intent(this, AppSettings.class);
        startActivity(myResumeIntent);
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

    }

    public void openAboutAppActivity() {

        Intent myResumeIntent = new Intent(this, AboutAppActivity.class);
        startActivity(myResumeIntent);
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

    }
}
