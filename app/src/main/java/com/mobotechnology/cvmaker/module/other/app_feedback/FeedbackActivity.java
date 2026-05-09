package com.mobotechnology.cvmaker.module.other.app_feedback;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DatabaseReference;
import com.mobotechnology.cvmaker.BuildConfig;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.constants.FirebaseConstants;
import com.mobotechnology.cvmaker.app_utils.date_utils.DateUtils;
import com.mobotechnology.cvmaker.module.other.app_feedback.adapter.RecyclerViewAdapter;
import com.mobotechnology.cvmaker.module.other.app_feedback.event_bus.RecyclerListItemClick;
import com.mobotechnology.cvmaker.module.other.app_feedback.model.NPSModel;
import com.mobotechnology.cvmaker.module.other.app_feedback.model.UserNPS;
import com.mobotechnology.cvmaker.module.other.app_feedback.model.UserRating;
import com.mobotechnology.cvmaker.singleton.AppSingleton;

import java.util.ArrayList;
import java.util.Locale;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

//import androidx.coordinatorlayout.widget.CoordinatorLayout;
//import com.google.android.material.floatingactionbutton.FloatingActionButton;
//import android.support.v7.app.AlertDialog;
//import android.support.v7.app.AppCompatActivity;
//import android.support.v7.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//import androidx.appcompat.widget.Toolbar;

public class FeedbackActivity extends AppCompatActivity implements RatingBar.OnRatingBarChangeListener, RecyclerListItemClick {

    private String TAG = FeedbackActivity.class.getSimpleName();

    @BindView(R.id.toolbar)
    Toolbar toolbar;

    @BindView(R.id.fab)
    FloatingActionButton fab;

    @BindView(R.id.rating_bar)
    RatingBar ratingBar;

    @BindView(R.id.rating_status)
    TextView ratingStatus;

    @BindView(R.id.user_email)
    EditText user_email;

    @BindView(R.id.app_review)
    EditText app_review;

    @BindView(R.id.send)
    Button send;

    @BindView(R.id.report_app)
    Button report_app;

    @BindView(R.id.recycler_view)
    RecyclerView recyclerView;

    @BindView(R.id.nps_status)
    TextView nps_status;

    @BindView(R.id.coordinator_layout)
    CoordinatorLayout coordinatorLayout;

    private DatabaseReference databaseReference;

    private ArrayList<NPSModel> arrayList;
    private RecyclerViewAdapter adapter;

    private String deviceName, androidVersion, appVersion, language, country, templateUsed;

    boolean isActivityOpenFirstTime = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        LanguageUtils.setLocaleLanguage(getBaseContext());
        setContentView(R.layout.activity_feedback);
        ButterKnife.bind(this);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.send_your_feedback);
        }

        setUsersData(this);

        ratingBar.setOnRatingBarChangeListener(this);
        AppUtils.showSavedEmailInEditText(this, user_email);
        AppUtils.taskForEditableEmail(user_email);
        recyclerViewJob();

//        databaseReference = AppSingleton.getInstance().getUnSignedUserDatabaseInstance().getReference();
        databaseReference = AppSingleton.getInstance().getFirebaseDatabaseAppReviewReference();
        AppSingleton.getInstance().showBannedAd(this, coordinatorLayout);

        showPreviouslySavedRatings();


    }

    private void setUsersData(Context context) {

        deviceName = Build.BRAND + " " + android.os.Build.MODEL;
        androidVersion = Build.VERSION.RELEASE;
        appVersion = BuildConfig.VERSION_NAME;
        language = Locale.getDefault().getDisplayLanguage();
        country = AppUtils.getLocale(context).getDisplayCountry();
        templateUsed = AppUtils.getDataFromPreferences(context, AppConstants.SELECTED_SKU_NAME);

    }

    @SuppressLint("SetTextI18n")
    private void showPreviouslySavedRatings() {

        try {
            String app_rating = AppUtils.getDataFromPreferences(this, AppConstants.APP_RATING);
            if (!app_rating.isEmpty()) {
                ratingBar.setRating(Float.parseFloat(app_rating));
            }

            String app_message = AppUtils.getDataFromPreferences(this, AppConstants.APP_MESSAGE);
            if (!app_message.isEmpty()) {
                app_review.setText(app_message);
            }

            String app_nps = AppUtils.getDataFromPreferences(this, AppConstants.APP_NPS);
            if (!app_nps.isEmpty() && !app_nps.equals("-1")) {
                nps_status.setText(app_nps + "/10");
                nps_status.setVisibility(View.VISIBLE);
                arrayList.get(Integer.parseInt(app_nps)).setTextColor(getResources().getColor(R.color.white));
                arrayList.get(Integer.parseInt(app_nps)).setBackgroundColor(getResources().getColor(R.color.accent));
            }
            adapter.notifyDataSetChanged();
        } catch (Exception ex) {
            ex.printStackTrace();
        }


    }

    private void recyclerViewJob() {

        AppUtils.showLog(TAG, "recyclerViewJob");
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        adapter = new RecyclerViewAdapter(this, getAllSampleData());
        recyclerView.setAdapter(adapter);

    }

    public ArrayList<NPSModel> getAllSampleData() {

        arrayList = new ArrayList<>();
        for (int i = 0; i < 11; ++i) {
            arrayList.add(new NPSModel(i + "",
                    getResources().getColor(R.color.white),
                    getResources().getColor(R.color.dark_grey)));
        }
        return arrayList;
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

    @Override
    public void onRatingChanged(RatingBar ratingBar, float rating, boolean fromUser) {

        AppUtils.saveDataInPreferences(FeedbackActivity.this, AppConstants.APP_RATING, rating + "");
        if (!isActivityOpenFirstTime) {
//            AppUtils.showToast(this, getResources().getString(R.string.thankYouKindMessage));
            if ((int) rating < 4) {
                showDislikeFeedbackMessageDialog();
            }
            AppUtils.showAlertDialog(this, "", getResources().getString(R.string.thankYouKindMessage));
        }

        AppUtils.saveDataInPreferences(this, AppConstants.IS_USER_RATED_FIVE_INTERNALLY, false + ""); // handling default and rating changed to other case after rating 5 once.
        switch ((int) rating) {

            case 1:
                ratingStatus.setText(getResources().getString(R.string.worst_app));
                writeRatingToFirebaseDatabase();
                break;
            case 2:
                ratingStatus.setText(getResources().getString(R.string.poor_app));
                writeRatingToFirebaseDatabase();
                break;
            case 3:
                ratingStatus.setText(getResources().getString(R.string.satisfactory_app));
                writeRatingToFirebaseDatabase();
                break;
            case 4:
                ratingStatus.setText(getResources().getString(R.string.good_app));
                writeRatingToFirebaseDatabase();
                break;
            case 5:
                ratingStatus.setText(getResources().getString(R.string.excellent_app));
                writeRatingToFirebaseDatabase();
                AppUtils.saveDataInPreferences(this, AppConstants.IS_USER_RATED_FIVE_INTERNALLY, true + "");
                break;
            default:
                break;
        }
        isActivityOpenFirstTime = false;

    }

    private void showDislikeFeedbackMessageDialog() {

        if (AppUtils.getRandomValueWithBound(3) == 2) {

            AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(this,
                    R.style.CustomAlertDialogTheme);

            alertDialogBuilder.setTitle(getResources().getString(R.string.reportApp));
            alertDialogBuilder.setMessage(getResources().getString(R.string.your_kind_feedback_message));

            alertDialogBuilder.setCancelable(true);
            alertDialogBuilder.setPositiveButton(getResources().getString(R.string.ok_sure), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {

                    app_review.requestFocus();
                    try {
                        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                        if (imm != null) {
                            imm.toggleSoftInput(InputMethodManager.SHOW_FORCED, InputMethodManager.HIDE_IMPLICIT_ONLY);
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }


                }
            });
            alertDialogBuilder.show();

        }


    }

    @OnClick(R.id.send)
    public void onSendButtonClick(View view) {

        reportAndFeedbackTask(false);

    }

    @OnClick(R.id.report_app)
    public void onReportAppButtonClick(View view) {

        reportAndFeedbackTask(true);

    }

    private void reportAndFeedbackTask(boolean isBugReport) {

        if (user_email.getText().toString().isEmpty()) {

            AppUtils.showAlertDialog(this, "", getResources().getString(R.string.include_email));

        } else if (!AppUtils.isEmailValid(this, user_email.getText().toString())) {

        } else if (app_review.getText().toString().isEmpty()) {

            AppUtils.showAlertDialog(this, "", getResources().getString(R.string.writeSomeReview));

        } else {

            String app_message = AppUtils.getDataFromPreferences(this, AppConstants.APP_MESSAGE);
            if (!app_message.isEmpty() && !app_message.equals(app_review.getText().toString().trim())) {
                AppUtils.sendFeedbackToFirebaseDatabase(this, app_review.getText().toString(), isBugReport);
            } else {
                AppUtils.showAlertDialog(this, getResources().getString(R.string.alert), getResources().getString(R.string.alreadySendSameMessage));
            }

        }


        AppUtils.saveDataInPreferences(this, AppConstants.APP_MESSAGE, app_review.getText().toString());
        AppUtils.saveDataInPreferences(this, AppConstants.USER_EMAIL, user_email.getText().toString());


    }

    private void writeRatingToFirebaseDatabase() {

        if (!isActivityOpenFirstTime) {

            @SuppressLint("HardwareIds") String deviceId = android.provider.Settings.Secure.getString(getContentResolver(), android.provider.Settings.Secure.ANDROID_ID);

            /** set data to model */
            UserRating user = new UserRating(
                    ratingBar.getRating() + "", appVersion, androidVersion, language, deviceName, country, templateUsed, DateUtils.getUnixEpochTimestamp());

            /** write to firebase database */
            try {
                databaseReference.child(FirebaseConstants.APP_REVIEW).child(FirebaseConstants.USER_RATINGS).child(deviceId).setValue(user);
            } catch (Exception ex) {
                ex.printStackTrace();
                AppUtils.logFirebaseNoFatalException(ex);
            }
        }

    }


    @Override
    public void onRecyclerItemClicked(final int position) {

        if (position < 8) {
            showDislikeFeedbackMessageDialog();
        }

        nps_status.setVisibility(View.VISIBLE);
        String text = position + "/10";
        nps_status.setText(text);


        @SuppressLint("HardwareIds") final String deviceId = android.provider.Settings.Secure.getString(getContentResolver(), android.provider.Settings.Secure.ANDROID_ID);
        UserNPS userNPS = new UserNPS(position, appVersion, androidVersion, language, deviceName, country, templateUsed, DateUtils.getUnixEpochTimestamp());

        databaseReference.child(FirebaseConstants.APP_REVIEW).child(FirebaseConstants.USER_NPS).child(deviceId).setValue(userNPS);
//        AppUtils.showToast(FeedbackActivity.this, getResources().getString(R.string.thankYouKindMessage));
        AppUtils.showAlertDialog(this, "", getResources().getString(R.string.thankYouKindMessage));


    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();

        finishActivity();

    }

    private void finishActivity() {
        finish();
//        overridePendingTransition(R.anim.trans_right_in, R.anim.trans_right_out);
    }
}
