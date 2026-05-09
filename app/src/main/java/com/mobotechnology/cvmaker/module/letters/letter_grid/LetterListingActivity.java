package com.mobotechnology.cvmaker.module.letters.letter_grid;

import android.annotation.SuppressLint;
import android.app.SearchManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.TypedArray;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.view_utils.SpacesItemDecoration;
import com.mobotechnology.cvmaker.module.letters.constants.LetterConstants;
import com.mobotechnology.cvmaker.module.letters.letter_grid.adapter.LetterGridAdapter;
import com.mobotechnology.cvmaker.module.letters.letter_grid.data_source.CoverLetterData;
import com.mobotechnology.cvmaker.module.letters.letter_grid.data_source.JobPromotionLetterData;
import com.mobotechnology.cvmaker.module.letters.letter_grid.data_source.ResignationLetterData;
import com.mobotechnology.cvmaker.module.letters.letter_grid.fragment.PagerFragment;
import com.mobotechnology.cvmaker.module.letters.letter_grid.listener.PagerSelection;
import com.mobotechnology.cvmaker.module.letters.letter_grid.listener.RecyclerListItemClick;
import com.mobotechnology.cvmaker.module.letters.letter_grid.model.LetterListModel;
import com.mobotechnology.cvmaker.singleton.AppSingleton;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;

//import androidx.coordinatorlayout.widget.CoordinatorLayout;
//import android.support.v7.app.AppCompatActivity;
//import android.support.v7.widget.GridLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//import android.support.v7.widget.SearchView;
//import androidx.appcompat.widget.Toolbar;


public class LetterListingActivity extends AppCompatActivity implements RecyclerListItemClick, PagerSelection {

    private static final String TAG = LetterListingActivity.class.getSimpleName();
    private ArrayList<LetterListModel> arrayList;
    private ArrayList<LetterListModel> filterArrayList;

    private LetterGridAdapter adapter;

    @BindView(R.id.coordinator_layout)
    CoordinatorLayout coordinatorLayout;

    @BindView(R.id.toolbar)
    Toolbar toolbar;

    @BindView(R.id.recyclerView)
    RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setThemeAccordingly();
        setContentView(R.layout.activity_cover_letter_listing);
        ButterKnife.bind(this);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getActivityTitle());
        }
        initDataArrayListListAccToLetterType();
        recyclerViewJob();

        showInterstitialAds();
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

    private void showInterstitialAds() {
        if (AppUtils.getRandomValueWithBound(2) == 1) {
            AppSingleton.getInstance().showInterstitialAds(this);
        }
    }

    private String getLetterType() {

        return getIntent().getStringExtra(LetterConstants.LETTER_TYPE);

    }

    private String getActivityTitle() {

        return getIntent().getStringExtra(LetterConstants.TITLE);

    }

    private void initDataArrayListListAccToLetterType() {

        arrayList = new ArrayList<>();
        ArrayList<String> letterIdArray = new CoverLetterData().getLetterTitleList();

        ArrayList<String> letterTitleArray = new ArrayList<>();
        ArrayList<String> letterContentArray = new ArrayList<>();

        switch (getLetterType()) {
            case LetterConstants.COVER_LETTER:
                letterTitleArray = new CoverLetterData().getLetterTitleList();
                letterContentArray = new CoverLetterData().getLetterBodyList();
                break;
            case LetterConstants.RESIGNATION:
                letterTitleArray = new ResignationLetterData().getLetterTitleList();
                letterContentArray = new ResignationLetterData().getLetterBodyList();
                break;
            case LetterConstants.PROMOTION:
                letterTitleArray = new JobPromotionLetterData().getTitleArrayList();
                letterContentArray = new JobPromotionLetterData().getContentArrayList();
                break;
            default:
                break;
        }


//        StringBuilder string = new StringBuilder();
//        for (int i = 0; i < letterContentArray.length; i++) {
//            string = string.append("arrayList.add(\"").append(letterContentArray[i]).append("\");\n\n");
//        }

        @SuppressLint("Recycle") TypedArray letterColorArray = getResources().obtainTypedArray(R.array.letter_color);
        for (int i = 0; i < letterTitleArray.size(); i++) {
            arrayList.add(
                    new LetterListModel(
                            letterIdArray.get(i),
                            letterTitleArray.get(i),
                            letterContentArray.get(i),
                            letterColorArray.getColor(i, 000000)));

        }
        filterArrayList = arrayList;

    }


    private void recyclerViewJob() {

        AppUtils.showLog(TAG, "recyclerViewJob");
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 1));
        recyclerView.addItemDecoration(new SpacesItemDecoration(1, 35, false));
        adapter = new LetterGridAdapter(this, arrayList);
        recyclerView.setAdapter(adapter);

    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.cover_letter_list_menu, menu);
        SearchManager manager = (SearchManager) getSystemService(Context.SEARCH_SERVICE);

        SearchView search = (SearchView) menu.findItem(R.id.action_search).getActionView();
        search.setSearchableInfo(manager.getSearchableInfo(getComponentName()));
        search.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String s) {
                AppUtils.showLog(TAG, "");
                return false;
            }

            @Override
            public boolean onQueryTextChange(String s) {
                AppUtils.showLog(TAG, "");

                try {

                    final String queryString = s.toLowerCase().trim();
                    filterArrayList = new ArrayList<>();
                    for (int i = 0; i < arrayList.size(); i++) {
                        final String title = arrayList.get(i).getTitle().toLowerCase();
                        if (title.contains(queryString)) {
                            filterArrayList.add(arrayList.get(i));
                        }
                    }
                    adapter = new LetterGridAdapter(LetterListingActivity.this, filterArrayList);
                    recyclerView.setAdapter(adapter);
                    adapter.notifyDataSetChanged();

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                return false;
            }
        });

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

    private void finishActivity(){
        finish();
        overridePendingTransition(R.anim.trans_right_in, R.anim.trans_right_out); // exit
    }


    @Override
    public void onListItemClick(int position) {

        showInterstitialAds();
        PagerFragment pagerFragment = PagerFragment.newInstance(filterArrayList, position);
        pagerFragment.show(getSupportFragmentManager(), "");

    }

    @Override
    public void onTemplateSelected(int listPosition, LetterListModel letterListModel) {

        finishActivityTask(letterListModel);

    }

    private void finishActivityTask(LetterListModel letterListModel) {

        Intent intent = new Intent();
        intent.putExtra(AppConstants.COVER_LETTER_BODY, letterListModel.getContent());
        setResult(RESULT_OK, intent);
        finish();
        overridePendingTransition(R.anim.trans_right_in, R.anim.trans_right_out);

    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
}
