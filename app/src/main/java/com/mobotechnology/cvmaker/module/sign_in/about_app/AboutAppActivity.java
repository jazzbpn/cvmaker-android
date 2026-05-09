package com.mobotechnology.cvmaker.module.sign_in.about_app;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mobotechnology.cvmaker.BuildConfig;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppUrlConstants;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.listener.OnListItemClicked;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.model.SendSectionHeaderModel;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.model.SendSectionItemModel;
import com.mobotechnology.cvmaker.module.sign_in.about_app.adapter.AboutAppAdapter;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

//import androidx.coordinatorlayout.widget.CoordinatorLayout;
//import android.support.v7.app.AppCompatActivity;
//import android.support.v7.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//import androidx.appcompat.widget.Toolbar;

public class AboutAppActivity extends AppCompatActivity implements OnListItemClicked {

    private static String TAG = AboutAppActivity.class.getSimpleName();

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

    AboutAppAdapter sectionAdapter;
    List<Object> objectArrayList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        LanguageUtils.setLocaleLanguage(getBaseContext());
        setContentView(R.layout.activity_about_app);
        ButterKnife.bind(this);
        initToolbar();

    }

    private void initToolbar() {
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        getSupportActionBar().setTitle("");
        recyclerViewTask();

        String app_version = getResources().getString(R.string.app_version)+ ": " + BuildConfig.VERSION_NAME;
        user_email.setText(app_version);

    }

    private void recyclerViewTask() {

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(AboutAppActivity.this);
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setHasFixedSize(true);
        sectionAdapter = new AboutAppAdapter(this, getObjectItemDataSource(), this);
        recyclerView.setAdapter(sectionAdapter);
        recyclerView.setNestedScrollingEnabled(false);
        recyclerView.smoothScrollToPosition(0);

    }

    private List<Object> getObjectItemDataSource() {

        objectArrayList.add(new SendSectionHeaderModel("", ""));
        objectArrayList.add(new SendSectionItemModel(getResources().getString(R.string.likeFbPage), R.drawable.facebook_color));
        objectArrayList.add(new SendSectionItemModel(getResources().getString(R.string.share), R.drawable.facebook_color));
        objectArrayList.add(new SendSectionItemModel(getResources().getString(R.string.followOnTwitter), R.drawable.twitter_color));
        objectArrayList.add(new SendSectionItemModel(getResources().getString(R.string.followOnInsta), R.drawable.instagram_color));
        objectArrayList.add(new SendSectionItemModel(getResources().getString(R.string.followAtLinkedIn), R.drawable.linkedin_color));
        objectArrayList.add(new SendSectionItemModel(getResources().getString(R.string.youtubeTutorial), R.drawable.youtube_color));
        objectArrayList.add(new SendSectionItemModel(getResources().getString(R.string.subscribeYoutubeChannel), R.drawable.youtube_color));
        objectArrayList.add(new SendSectionItemModel(getResources().getString(R.string.followAtGooglePlus), R.drawable.google_plus_color));
        objectArrayList.add(new SendSectionHeaderModel("", ""));
        objectArrayList.add(new SendSectionHeaderModel("", ""));


        return objectArrayList;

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

        overridePendingTransition(R.anim.trans_right_in, R.anim.trans_right_out);
        finish();

    }

    @Override
    public void onSectionListItemClick(int position) {

        switch (position) {

            case 1:

            case 2:

                AppUtils.openUrlLink(this, AppUrlConstants.URL_FACEBOOK_PAGE);
                overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

                break;

            case 3:

                AppUtils.openUrlLink(this, AppUrlConstants.URL_TWITTER);
                overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

                break;

            case 4:

                AppUtils.openUrlLink(this, AppUrlConstants.URL_INSTAGRAM);
                overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

                break;

            case 5:

                AppUtils.openUrlLink(this, AppUrlConstants.URL_LINKED_IN);
                overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

                break;
            case 6:

                AppUtils.openUrlLink(this, AppUrlConstants.URL_YOUTUBE_VIDEO_TUTORIAL);
                overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

                break;
            case 7:

                AppUtils.openUrlLink(this, AppUrlConstants.URL_YOUTUBE_CHANNEL);
                overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

                break;
            case 8:

                AppUtils.openUrlLink(this, AppUrlConstants.URL_GOOGLE_PLUS_COMMUNITY);
                overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

                break;
            default:
                break;
        }

    }
}
