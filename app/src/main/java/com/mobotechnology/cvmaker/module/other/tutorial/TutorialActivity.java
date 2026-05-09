package com.mobotechnology.cvmaker.module.other.tutorial;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppUrlConstants;
import com.mobotechnology.cvmaker.app_utils.constants.FirebaseConstants;
import com.mobotechnology.cvmaker.module.other.tutorial.adapter.DataAdapter;
import com.mobotechnology.cvmaker.module.other.tutorial.model.VideoModel;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.listener.OnListItemClicked;
import com.mobotechnology.cvmaker.singleton.AppSingleton;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

//import androidx.coordinatorlayout.widget.CoordinatorLayout;
//import com.google.android.material.floatingactionbutton.FloatingActionButton;
//import android.support.v7.app.AppCompatActivity;
//import android.support.v7.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//import androidx.appcompat.widget.Toolbar;

public class TutorialActivity extends AppCompatActivity implements OnListItemClicked {

    private static final String TAG = TutorialActivity.class.getSimpleName();

    @BindView(R.id.fab)
    FloatingActionButton fab;

    @BindView(R.id.coordinator_layout)
    CoordinatorLayout coordinatorLayout;

    @BindView(R.id.toolbar)
    Toolbar toolbar;

    @BindView(R.id.recyclerView)
    RecyclerView recyclerView;

    List<VideoModel> modelArrayList = new ArrayList<>();
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tutorial);
        ButterKnife.bind(this);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(R.string.features_video_tutorial));
        }
        progressDialogTask();
        AppSingleton.getInstance().showBannedAd(this, coordinatorLayout);

        getVideoTutorialList();


    }

    private void progressDialogTask() {

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage(getResources().getString(R.string.loadingPlzWait));
        progressDialog.setCancelable(true);

    }

    private void recyclerViewTask() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setHasFixedSize(true);
        DataAdapter sectionAdapter = new DataAdapter(this, modelArrayList);
        recyclerView.setAdapter(sectionAdapter);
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

        finish();
//        overridePendingTransition(R.anim.trans_right_in, R.anim.trans_right_out);

    }

    @OnClick(R.id.fab)
    public void onFabClick() {

        AppUtils.openUrlLink(this, AppUrlConstants.URL_YOUTUBE_VIDEO_TUTORIAL);

    }

    @Override
    public void onBackPressed() {
        finishTask();
        super.onBackPressed();
    }

    private void getVideoTutorialList() {

        try {
            progressDialog.show();
            AppSingleton.getInstance().getFirebaseDatabaseVideoTutorialReference().child(FirebaseConstants.TUTO_VIDEO).addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    try {
                        if (dataSnapshot.exists()) {

                            AppUtils.showLog(TAG, String.valueOf(dataSnapshot.getChildren()));
                            for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                                VideoModel model = snapshot.getValue(VideoModel.class);
                                modelArrayList.add(model);
                            }

                            recyclerViewTask();
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    } finally {
                        progressDialog.dismiss();
                    }

                }

                @Override
                public void onCancelled(DatabaseError databaseError) {
                    AppUtils.showLog(TAG, databaseError.getDetails());
                    progressDialog.dismiss();
                }
            });
        } catch (Exception ex) {
            ex.printStackTrace();
            progressDialog.dismiss();
        }
    }


    @Override
    public void onSectionListItemClick(int position) {

        AppUtils.openUrlLink(this, modelArrayList.get(position - 1).getLink());

    }

    @Override
    public void onPointerCaptureChanged(boolean hasCapture) {

    }
}
