package com.mobotechnology.cvmaker.module.resume_home.unlock_template;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.utils.SkuConstants;
import com.mobotechnology.cvmaker.module.resume_home.unlock_template.adapter.UTRecyclerViewDataAdapter;
import com.mobotechnology.cvmaker.module.resume_home.unlock_template.bus.RecyclerListItemClick;
import com.mobotechnology.cvmaker.module.resume_home.unlock_template.bus.UTOnTemplatesListClicked;
import com.mobotechnology.cvmaker.module.resume_home.unlock_template.model.UTSectionDataModel;
import com.mobotechnology.cvmaker.module.resume_home.unlock_template.model.UTSingleTemplateModel;
import com.mobotechnology.cvmaker.singleton.AppSingleton;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;

//import androidx.coordinatorlayout.widget.CoordinatorLayout;
//import android.support.v7.app.AppCompatActivity;
//import android.support.v7.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//import androidx.appcompat.widget.Toolbar;


public class UnlockTemplateActivity extends AppCompatActivity implements UTOnTemplatesListClicked, RecyclerListItemClick {

    private static final String TAG = UnlockTemplateActivity.class.getSimpleName();
    @BindView(R.id.toolbar)
    Toolbar toolbar;

    @BindView(R.id.recycler_view)
    RecyclerView recyclerView;

    @BindView(R.id.coordinator_layout)
    CoordinatorLayout coordinatorLayout;

    ArrayList<UTSectionDataModel> allSampleData = new ArrayList<>();
    ArrayList<String> tList;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_unlock_template);
        ButterKnife.bind(this);
        setSupportActionBar(toolbar);

        toolbarAndViewInitialization();
        tList = AppUtils.getTemplateList(this);
        createDummyData();
        recyclerViewJob();

        AppSingleton.getInstance().showBannedAd(this, coordinatorLayout);
        AppSingleton.getInstance().showInterestitialAdsAfterShowcaseEnds(this);

    }

    private String getImgUrl(int position) {
        if (!tList.isEmpty()) {
            int imageName = position + 1;
            String url = AppConstants.fStorageBaseUrl() + imageName + AppConstants.alt + tList.get(position);
            return url;
        }
        return "";
    }

    public void createDummyData() {
        for (int i = 0; i < getSectionList().size(); i++) {

            UTSectionDataModel dataModel = new UTSectionDataModel();
            dataModel.setHeaderTitle(getSectionList().get(i));
            ArrayList<UTSingleTemplateModel> templateModelArrayList = new ArrayList<>();

            switch (i) {
                case 0:
                    templateModelArrayList.add(new UTSingleTemplateModel("Free Template 1", SkuConstants.sku_free_1, getImgUrl(0), true));
                    templateModelArrayList.add(new UTSingleTemplateModel("Free Template 2", SkuConstants.sku_free_2, getImgUrl(1), true));
                    templateModelArrayList.add(new UTSingleTemplateModel("Free Template 3", SkuConstants.sku_free_3, getImgUrl(2), false));
                    templateModelArrayList.add(new UTSingleTemplateModel("Free Template 4", SkuConstants.sku_free_4, getImgUrl(3), false));
                    templateModelArrayList.add(new UTSingleTemplateModel("Free Template 5", SkuConstants.sku_free_5, getImgUrl(4), false));
                    templateModelArrayList.add(new UTSingleTemplateModel("Free Template 6", SkuConstants.sku_free_6, getImgUrl(5), false));
                    templateModelArrayList.add(new UTSingleTemplateModel("Free Template 7", SkuConstants.sku_free_7, getImgUrl(6), false));
                    templateModelArrayList.add(new UTSingleTemplateModel("Free Template 8", SkuConstants.sku_free_8, getImgUrl(7), false));
                    templateModelArrayList.add(new UTSingleTemplateModel("Free Template 9", SkuConstants.sku_free_9, getImgUrl(8), false));
                    templateModelArrayList.add(new UTSingleTemplateModel("Free Template 10", SkuConstants.sku_free_10, getImgUrl(9), false));
                    break;
                case 1:
                    templateModelArrayList.add(new UTSingleTemplateModel("Template 3", SkuConstants.sku3, getImgUrl(10), false));
                    templateModelArrayList.add(new UTSingleTemplateModel("Template 4", SkuConstants.sku4, getImgUrl(11), false));
                    templateModelArrayList.add(new UTSingleTemplateModel("Template 5", SkuConstants.sku5, getImgUrl(12), false));
                    templateModelArrayList.add(new UTSingleTemplateModel("Template 6", SkuConstants.sku6, getImgUrl(13), false));
                    break;
                case 2:
                    templateModelArrayList.add(new UTSingleTemplateModel("Template 7", SkuConstants.sku7, getImgUrl(14), false));
                    templateModelArrayList.add(new UTSingleTemplateModel("Template 8", SkuConstants.sku8, getImgUrl(15), false));
                    templateModelArrayList.add(new UTSingleTemplateModel("Template 9", SkuConstants.sku9, getImgUrl(16), false));
                    templateModelArrayList.add(new UTSingleTemplateModel("Template 10", SkuConstants.sku10, getImgUrl(17), false));
                    break;
                case 3:
                    templateModelArrayList.add(new UTSingleTemplateModel("Template 11", SkuConstants.sku11, getImgUrl(18), false));
                    templateModelArrayList.add(new UTSingleTemplateModel("Template 12", SkuConstants.sku12, getImgUrl(19), false));
                    templateModelArrayList.add(new UTSingleTemplateModel("Template 13", SkuConstants.sku13, getImgUrl(20), false));
                    templateModelArrayList.add(new UTSingleTemplateModel("Template 14", SkuConstants.sku14, getImgUrl(21), false));
                    templateModelArrayList.add(new UTSingleTemplateModel("Template 15", SkuConstants.sku15, getImgUrl(22), false));
                    break;
                case 4:
                    templateModelArrayList.add(new UTSingleTemplateModel("Template 16", SkuConstants.sku16, getImgUrl(23), false));
                    templateModelArrayList.add(new UTSingleTemplateModel("Template 17", SkuConstants.sku17, getImgUrl(24), false));
                    templateModelArrayList.add(new UTSingleTemplateModel("Template 18", SkuConstants.sku18, getImgUrl(25), false));
                    templateModelArrayList.add(new UTSingleTemplateModel("Template 19", SkuConstants.sku19, getImgUrl(26), false));
                    templateModelArrayList.add(new UTSingleTemplateModel("Template 20", SkuConstants.sku20, getImgUrl(27), false));
                    break;
                default:
                    break;
            }

            dataModel.setTemplateModelArrayList(templateModelArrayList);
            allSampleData.add(dataModel);

        }
    }

    private ArrayList<String> getSectionList() {

        ArrayList<String> sectionNameList = new ArrayList<>();
        sectionNameList.add(getResources().getString(R.string.basic));
        sectionNameList.add(getResources().getString(R.string.intermediate));
        sectionNameList.add(getResources().getString(R.string.modern));
        sectionNameList.add(getResources().getString(R.string.creative));
        sectionNameList.add(getResources().getString(R.string.professional));
        return sectionNameList;

    }

    /**
     * Initialize toolbar
     */
    private void toolbarAndViewInitialization() {

        AppUtils.showLog(TAG, "toolbarAndViewInitialization");
        ButterKnife.bind(this);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Unlock Template");
        }

    }


    private void recyclerViewJob() {

        AppUtils.showLog(TAG, "recyclerViewJob");
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        UTRecyclerViewDataAdapter adapter = new UTRecyclerViewDataAdapter(this, allSampleData);
        recyclerView.setAdapter(adapter);
        recyclerViewScrollToPosition(adapter);


    }

    /**
     * Scroll recycler Item To Position
     */
    private void recyclerViewScrollToPosition(final UTRecyclerViewDataAdapter adapter) {

        /** FUTURE TODO need to shift to the selected position item of the recyclerView */
        recyclerView.post(new Runnable() {
            @Override
            public void run() {
                // Call smooth scroll
                recyclerView.smoothScrollToPosition(AppUtils.autoScrollToPosition(UnlockTemplateActivity.this));
            }
        });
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

    @Override
    public void onTemplateClick(UTSingleTemplateModel singleTemplateModel) {

        AppUtils.showAlertDialog(this, "Ads Dialog", "Show ads alert dialog.");

    }

    @Override
    public void onRecyclerItemClicked(String sectionName) {

        AppUtils.showToast(this, "onRecyclerItemClicked");

    }

}
