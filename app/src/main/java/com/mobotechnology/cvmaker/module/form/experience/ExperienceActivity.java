package com.mobotechnology.cvmaker.module.form.experience;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.view_utils.AppProminantDialogs;
import com.mobotechnology.cvmaker.database.MySQLiteAdapter;
import com.mobotechnology.cvmaker.module.form.commons.DragButtonIntertface;
import com.mobotechnology.cvmaker.module.form.commons.FormConstants;
import com.mobotechnology.cvmaker.module.form.commons.OnListItemDismissCallback;
import com.mobotechnology.cvmaker.module.form.commons.OnStartDragListener;
import com.mobotechnology.cvmaker.module.form.commons.SimpleItemTouchHelperCallback;
import com.mobotechnology.cvmaker.module.form.experience.adapter.WorkExperienceAdapter;
import com.mobotechnology.cvmaker.module.form.experience.model.WorkExperienceModel;
import com.mobotechnology.cvmaker.singleton.AppSingleton;
import com.mobotechnology.cvmaker.singleton.UserJsonObject;
import com.mobotechnology.cvmaker.user_data.model.UserDetailsModel;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

//import com.google.android.material.appbar.AppBarLayout;
//import com.google.android.material.appbar.CollapsingToolbarLayout;
//import androidx.coordinatorlayout.widget.CoordinatorLayout;
//import com.google.android.material.floatingactionbutton.FloatingActionButton;
//import android.support.v7.app.AppCompatActivity;
//import android.support.v7.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//import androidx.appcompat.widget.Toolbar;
//import android.support.v7.widget.helper.ItemTouchHelper;

public class ExperienceActivity extends AppCompatActivity implements OnStartDragListener, OnListItemDismissCallback, DragButtonIntertface {

    private static final String TAG = ExperienceActivity.class.getSimpleName();

    private WorkExperienceAdapter adapter;
    public static ArrayList<WorkExperienceModel> workExperienceModelArrayList;

    @BindView(R.id.toolbar)
    Toolbar toolbar;

    @BindView(R.id.recyclerView)
    RecyclerView recyclerView;

    @BindView(R.id.text_view)
    TextView empty_info;

    @BindView(R.id.fab_add)
    FloatingActionButton fab_add;

    @BindView(R.id.fab_del)
    FloatingActionButton fab_del;

    @BindView(R.id.coordinator_layout)
    CoordinatorLayout coordinatorLayout;

    @BindView(R.id.collapsingToolbarLayout)
    CollapsingToolbarLayout collapsingToolbarLayout;

    @BindView(R.id.appBarLayout)
    AppBarLayout appBarLayout;

    private ItemTouchHelper mItemTouchHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        LanguageUtils.setLocaleLanguage(getBaseContext());
        setContentView(R.layout.activity_experience);
        ButterKnife.bind(this);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_activity_experience);
            collapsingToolbarLayoutTask();
        }

        recyclerViewTask();
        AppSingleton.getInstance().showBannedAd(this, coordinatorLayout);
        AppProminantDialogs.showDragAndSwipeFeaturesDialog(this);

    }

    private void collapsingToolbarLayoutTask() {

        appBarLayout.addOnOffsetChangedListener(new AppBarLayout.OnOffsetChangedListener() {

            @Override
            public void onOffsetChanged(AppBarLayout appBarLayout, int verticalOffset) {

                if (verticalOffset > FormConstants.APPBAR_SCROLL_OFFSET) {
                    collapsingToolbarLayout.setTitle(" ");
                } else {
                    collapsingToolbarLayout.setTitle(getString(R.string.work_experience));
                }

            }
        });

    }

    private void recyclerViewTask() {

        AppUtils.showLog(TAG, "recyclerViewTask");
        recyclerView.setHasFixedSize(true);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        linearLayoutManager.canScrollVertically();
        recyclerView.setLayoutManager(linearLayoutManager);
        workExperienceModelArrayList = new ArrayList<>();
        editUserDetailsTask();
        adapter = new WorkExperienceAdapter(this, workExperienceModelArrayList, recyclerView, this);
        recyclerView.setAdapter(adapter);

        ItemTouchHelper.Callback callback = new SimpleItemTouchHelperCallback(adapter);
        mItemTouchHelper = new ItemTouchHelper(callback);
        mItemTouchHelper.attachToRecyclerView(recyclerView);

        setEmptyListWithDefaultText();

    }

    private void setEmptyListWithDefaultText() {
        if (workExperienceModelArrayList.size() == 0)
            empty_info.setVisibility(View.VISIBLE);
    }

    /**
     * Use saved user details
     */
    private void editUserDetailsTask() {

        UserDetailsModel userDetailsModel = UserJsonObject.getUserDetailDetainModelJson(MySQLiteAdapter.getUserDataFromTable(), AppConstants.EXPERIENCE_MODEL);
        if (MySQLiteAdapter.checkIfUserDataExists() && userDetailsModel.getWorkExperienceModelArrayList() != null) {

            workExperienceModelArrayList = userDetailsModel.getWorkExperienceModelArrayList();

        } else {

            WorkExperienceModel workExperienceModel = new WorkExperienceModel("", "", "", "", "");
            workExperienceModelArrayList.add(workExperienceModel);

        }

    }

    @OnClick(R.id.fab_add)
    public void onAddButtonClicked(View view) {

        empty_info.setVisibility(View.GONE);
        adapter.insert(workExperienceModelArrayList.size() + 1);

    }

    @OnClick(R.id.fab_del)
    public void onRemoveButtonClicked(View view) {

        if (workExperienceModelArrayList.size() > 0) {
            adapter.remove(workExperienceModelArrayList.size() - 1);
            setEmptyListWithDefaultText();
        }

    }

    /**
     * Get data from recycler view adapter and add it to arrayList
     */
    private void addDataToArrayListModelFromView() {

//        try {
//            for (int position = 0; position < workExperienceModelArrayList.size(); position++) {
//                if (recyclerView.findViewHolderForAdapterPosition(position) != null) {
//                    EditText companyName = recyclerView.findViewHolderForAdapterPosition(position).
//                            itemView.findViewById(R.id.companyName);
//                    EditText jobTitle = recyclerView.findViewHolderForAdapterPosition(position).
//                            itemView.findViewById(R.id.jobTitle);
//                    EditText startDate = recyclerView.findViewHolderForAdapterPosition(position).
//                            itemView.findViewById(R.id.startDate);
//                    EditText endDate = recyclerView.findViewHolderForAdapterPosition(position).
//                            itemView.findViewById(R.id.endDate);
//                    EditText summary = recyclerView.findViewHolderForAdapterPosition(position).
//                            itemView.findViewById(R.id.summary);
//
//                    workExperienceModelArrayList.remove(position);
//                    workExperienceModelArrayList.add(position, new WorkExperienceModel(
//                            companyName.getText().toString(),
//                            jobTitle.getText().toString(),
//                            startDate.getText().toString(),
//                            endDate.getText().toString(),
//                            summary.getText().toString()));
//
//                }
//            }
//
//            AppUtils.showLog(TAG, "");
//
//        } catch (Exception ex) {
//            ex.printStackTrace();
//        }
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

        AppUtils.hideKeyboard(this);
        addDataToArrayListModelFromView();
        Intent intent = new Intent();
        intent.putExtra(AppConstants.EXPERIENCE_MODEL, workExperienceModelArrayList);
        setResult(RESULT_OK, intent);
        finish();
        overridePendingTransition(R.anim.trans_right_in, R.anim.trans_right_out);

    }

    public void checkIfAllFieldsAreValidForIndicator() {
        if (workExperienceModelArrayList.size() > 0) {
            if (!workExperienceModelArrayList.get(0).isAnyFieldsEmpty()) {
                AppUtils.saveDataInPreferences(this, AppConstants.EXPERIENCE_SECTION_VALID, true + "");
                return;
            }
        }
        AppUtils.saveDataInPreferences(this, AppConstants.EXPERIENCE_SECTION_VALID, false + "");
    }


    @Override
    public void onBackPressed() {
        finishTask();
        super.onBackPressed();
    }

    @Override
    public void onStartDrag(RecyclerView.ViewHolder viewHolder) {
        mItemTouchHelper.startDrag(viewHolder);
    }

    @Override
    public void notifyItemUpdated(int adapterDataListSize) {

        if (adapterDataListSize == 0) {
            empty_info.setVisibility(View.VISIBLE);
        } else {
            empty_info.setVisibility(View.INVISIBLE);
        }

    }

    @Override
    public void onDragButtonClicked() {

        AppUtils.removeSingleSharedPreference(this, AppConstants.DRAG_FEATURES_DIALOG);
        AppProminantDialogs.showDragAndSwipeFeaturesDialog(this);

    }

}
