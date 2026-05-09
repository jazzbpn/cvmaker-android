package com.mobotechnology.cvmaker.module.other.interview_qn;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.FileUtils;
import com.mobotechnology.cvmaker.module.other.interview_qn.adapter.InterviewQnAdapter;
import com.mobotechnology.cvmaker.module.other.interview_qn.model.InterviewModel;
import com.mobotechnology.cvmaker.singleton.AppSingleton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

//import androidx.coordinatorlayout.widget.CoordinatorLayout;
//import android.support.v7.app.AppCompatActivity;
//import android.support.v7.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//import androidx.appcompat.widget.Toolbar;

public class InterviewQnActivity extends AppCompatActivity {

    @BindView(R.id.toolbar)
    Toolbar toolbar;

    @BindView(R.id.recyclerView)
    RecyclerView recyclerView;

    List<InterviewModel> interviewModelList = new ArrayList<>();

    @BindView(R.id.coordinator_layout)
    CoordinatorLayout coordinatorLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        LanguageUtils.setLocaleLanguage(getBaseContext());
        setContentView(R.layout.activity_interview_qn);
        ButterKnife.bind(this);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null){
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_activity_interview_qn);
        }

        recyclerViewTask();
//        AppSingleton.getInstance().showBannedAd(this, coordinatorLayout);
        AppSingleton.getInstance().showInterstitialAds(this);

    }


    private void recyclerViewTask() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setHasFixedSize(true);
        InterviewQnAdapter sectionAdapter = new InterviewQnAdapter(getInterviewItemDataSource());
        recyclerView.setAdapter(sectionAdapter);
    }

    private List<InterviewModel> getInterviewItemDataSource() {

        try {
            JSONArray jsonArray = new JSONArray(FileUtils.loadJSONStringFromAssetFile(this, "interview_questions.json"));
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = new JSONObject(String.valueOf(jsonArray.get(i)));
                String title = jsonObject.getString("title");
                String message = jsonObject.getString("message");
                interviewModelList.add(new InterviewModel(title, message));
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }

        return interviewModelList;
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

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finishTask();
    }

    private void finishTask() {

        finish();
        overridePendingTransition(R.anim.trans_right_in, R.anim.trans_right_out);

    }
}
