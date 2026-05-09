package com.mobotechnology.cvmaker.module.other.list_template;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.view_utils.SpacesItemDecoration;
import com.mobotechnology.cvmaker.module.other.list_template.adapter.TemplateChooserAdapter;
import com.mobotechnology.cvmaker.module.other.list_template.event_bus.OnTemplatesListClicked;
import com.mobotechnology.cvmaker.module.other.list_template.event_bus.RecyclerListItemClick;
import com.mobotechnology.cvmaker.module.other.list_template.event_bus.TemplateSelection;
import com.mobotechnology.cvmaker.module.other.list_template.model.SectionDataModel;
import com.mobotechnology.cvmaker.module.other.list_template.model.SingleTemplateModel;
import com.mobotechnology.cvmaker.module.premium.SubscribeActivity;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.utils.SkuConstants;
import com.mobotechnology.cvmaker.singleton.AppSingleton;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;



public class TemplateChooserActivity extends AppCompatActivity implements OnTemplatesListClicked, TemplateSelection, RecyclerListItemClick {

    private static final String TAG = TemplateChooserActivity.class.getSimpleName();
    @BindView(R.id.toolbar)
    Toolbar toolbar;

    @BindView(R.id.recycler_view)
    RecyclerView recyclerView;

    @BindView(R.id.coordinator_layout)
    CoordinatorLayout coordinatorLayout;

    ArrayList<SectionDataModel> allSampleData = new ArrayList<>();
    ArrayList<String> tList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_template_chooser);
        ButterKnife.bind(this);
        setSupportActionBar(toolbar);

        toolbarAndViewInitialization();
        tList = AppUtils.getTemplateList(this);
        createDummyData();
        recyclerViewJob();

        AppSingleton.getInstance().showBannedAd(this, coordinatorLayout);
        AppSingleton.getInstance().showInterestitialAdsAfterShowcaseEnds(this);
        AppUtils.showLog("", "");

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

            SectionDataModel dataModel = new SectionDataModel();
            dataModel.setHeaderTitle(getSectionList().get(i));
            ArrayList<SingleTemplateModel> templateModelArrayList = new ArrayList<>();

            switch (i) {
                case 0:
                    templateModelArrayList.add(new SingleTemplateModel( getString(R.string.template) + " - 1", SkuConstants.sku_free_1, getImgUrl(0), false));
                    templateModelArrayList.add(new SingleTemplateModel( getString(R.string.template) + " - 2", SkuConstants.sku_free_2, getImgUrl(1), false));
                    templateModelArrayList.add(new SingleTemplateModel( getString(R.string.template) + " - 3", SkuConstants.sku_free_3, getImgUrl(2), false));
                    templateModelArrayList.add(new SingleTemplateModel( getString(R.string.template) + " - 4", SkuConstants.sku_free_4, getImgUrl(3), false));
                    templateModelArrayList.add(new SingleTemplateModel( getString(R.string.template) + " - 5", SkuConstants.sku_free_5, getImgUrl(4), false));
                    templateModelArrayList.add(new SingleTemplateModel( getString(R.string.template) + " - 6", SkuConstants.sku_free_6, getImgUrl(5), false));
                    templateModelArrayList.add(new SingleTemplateModel( getString(R.string.template) + " - 7", SkuConstants.sku_free_7, getImgUrl(6), false));
                    templateModelArrayList.add(new SingleTemplateModel( getString(R.string.template) + " - 8", SkuConstants.sku_free_8, getImgUrl(7), false));
                    templateModelArrayList.add(new SingleTemplateModel( getString(R.string.template) + " - 9", SkuConstants.sku_free_9, getImgUrl(8), false));
                    templateModelArrayList.add(new SingleTemplateModel( getString(R.string.template) + " - 10", SkuConstants.sku_free_10, getImgUrl(9), false));

                    templateModelArrayList.add(new SingleTemplateModel(getString(R.string.template) + " - 11", SkuConstants.sku3, getImgUrl(10), false));
                    templateModelArrayList.add(new SingleTemplateModel(getString(R.string.template) + " - 12", SkuConstants.sku4, getImgUrl(11), false));
                    templateModelArrayList.add(new SingleTemplateModel(getString(R.string.template) + " - 13", SkuConstants.sku5, getImgUrl(12), false));
                    templateModelArrayList.add(new SingleTemplateModel(getString(R.string.template) + " - 14", SkuConstants.sku6, getImgUrl(13), false));

                    templateModelArrayList.add(new SingleTemplateModel(getString(R.string.template) + " - 15", SkuConstants.sku7, getImgUrl(14), false));
                    templateModelArrayList.add(new SingleTemplateModel(getString(R.string.template) + " - 16", SkuConstants.sku8, getImgUrl(15), false));
                    templateModelArrayList.add(new SingleTemplateModel(getString(R.string.template) + " - 17", SkuConstants.sku9, getImgUrl(16), false));
                    templateModelArrayList.add(new SingleTemplateModel(getString(R.string.template) + " - 18", SkuConstants.sku10, getImgUrl(17), false));

                    templateModelArrayList.add(new SingleTemplateModel(getString(R.string.template) + " - 19", SkuConstants.sku11, getImgUrl(18), false));
                    templateModelArrayList.add(new SingleTemplateModel(getString(R.string.template) + " - 20", SkuConstants.sku12, getImgUrl(19), false));
                    templateModelArrayList.add(new SingleTemplateModel(getString(R.string.template) + " - 21", SkuConstants.sku13, getImgUrl(20), false));
                    templateModelArrayList.add(new SingleTemplateModel(getString(R.string.template) + " - 22", SkuConstants.sku14, getImgUrl(21), false));
                    templateModelArrayList.add(new SingleTemplateModel(getString(R.string.template) + " - 23", SkuConstants.sku15, getImgUrl(22), false));

                    templateModelArrayList.add(new SingleTemplateModel(getString(R.string.template) + " - 24", SkuConstants.sku16, getImgUrl(23), false));
                    templateModelArrayList.add(new SingleTemplateModel(getString(R.string.template) + " - 25", SkuConstants.sku17, getImgUrl(24), false));
                    templateModelArrayList.add(new SingleTemplateModel(getString(R.string.template) + " - 26", SkuConstants.sku18, getImgUrl(25), false));
                    templateModelArrayList.add(new SingleTemplateModel(getString(R.string.template) + " - 27", SkuConstants.sku19, getImgUrl(26), false));
                    templateModelArrayList.add(new SingleTemplateModel(getString(R.string.template) + " - 28", SkuConstants.sku20, getImgUrl(27), false));

                    break;
                case 1:
//                    templateModelArrayList.add(new SingleTemplateModel("Template 3", SkuConstants.sku3, getImgUrl(10), false));
//                    templateModelArrayList.add(new SingleTemplateModel("Template 4", SkuConstants.sku4, getImgUrl(11), false));
//                    templateModelArrayList.add(new SingleTemplateModel("Template 5", SkuConstants.sku5, getImgUrl(12), false));
//                    templateModelArrayList.add(new SingleTemplateModel("Template 6", SkuConstants.sku6, getImgUrl(13), false));
                    break;
                case 2:
//                    templateModelArrayList.add(new SingleTemplateModel("Template 7", SkuConstants.sku7, getImgUrl(14), false));
//                    templateModelArrayList.add(new SingleTemplateModel("Template 8", SkuConstants.sku8, getImgUrl(15), false));
//                    templateModelArrayList.add(new SingleTemplateModel("Template 9", SkuConstants.sku9, getImgUrl(16), false));
//                    templateModelArrayList.add(new SingleTemplateModel("Template 10", SkuConstants.sku10, getImgUrl(17), false));
                    break;
                case 3:
//                    templateModelArrayList.add(new SingleTemplateModel("Template 11", SkuConstants.sku11, getImgUrl(18), false));
//                    templateModelArrayList.add(new SingleTemplateModel("Template 12", SkuConstants.sku12, getImgUrl(19), false));
//                    templateModelArrayList.add(new SingleTemplateModel("Template 13", SkuConstants.sku13, getImgUrl(20), false));
//                    templateModelArrayList.add(new SingleTemplateModel("Template 14", SkuConstants.sku14, getImgUrl(21), false));
//                    templateModelArrayList.add(new SingleTemplateModel("Template 15", SkuConstants.sku15, getImgUrl(22), false));
                    break;
                case 4:
//                    templateModelArrayList.add(new SingleTemplateModel("Template 16", SkuConstants.sku16, getImgUrl(23), false));
//                    templateModelArrayList.add(new SingleTemplateModel("Template 17", SkuConstants.sku17, getImgUrl(24), false));
//                    templateModelArrayList.add(new SingleTemplateModel("Template 18", SkuConstants.sku18, getImgUrl(25), false));
//                    templateModelArrayList.add(new SingleTemplateModel("Template 19", SkuConstants.sku19, getImgUrl(26), false));
//                    templateModelArrayList.add(new SingleTemplateModel("Template 20", SkuConstants.sku20, getImgUrl(27), false));
                    break;
                default:
                    break;
            }

            dataModel.setTemplateModelArrayList(templateModelArrayList);
            allSampleData.add(dataModel);
//            taskForAlreadySelectedTemplate(templateModelArrayList);
        }
    }

    private ArrayList<String> getSectionList() {

        ArrayList<String> sectionNameList = new ArrayList<>();
        sectionNameList.add(getResources().getString(R.string.basic));
//        sectionNameList.add(getResources().getString(R.string.intermediate));
//        sectionNameList.add(getResources().getString(R.string.modern));
//        sectionNameList.add(getResources().getString(R.string.creative));
//        sectionNameList.add(getResources().getString(R.string.professional));
        return sectionNameList;

    }

    /**
     * Initialize toolbar
     */
    private void toolbarAndViewInitialization() {

        AppUtils.showLog(TAG, "toolbarAndViewInitialization");
        ButterKnife.bind(this);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null){
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.selectTemplate);
        }

    }


    private void recyclerViewJob() {

        AppUtils.showLog(TAG, "recyclerViewJob");
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        recyclerView.addItemDecoration(new SpacesItemDecoration(2, 25, false));
        recyclerView.setDrawingCacheEnabled(true);
        recyclerView.setDrawingCacheQuality(View.DRAWING_CACHE_QUALITY_HIGH);
//        recyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
//        RecyclerViewDataAdapter adapter = new RecyclerViewDataAdapter(this, allSampleData);
        TemplateChooserAdapter adapter = new TemplateChooserAdapter(this, allSampleData.get(0).getTemplateModelArrayList(), "");
        recyclerView.setAdapter(adapter);
        recyclerViewScrollToPosition();


    }

    /**
     * Scroll recycler Item To Position
     */
    private void recyclerViewScrollToPosition() {

        /** FUTURE TODO need to shift to the selected position item of the recyclerView */
        recyclerView.post(new Runnable() {
            @Override
            public void run() {
                // Call smooth scroll
                recyclerView.smoothScrollToPosition(AppUtils.autoScrollToPosition(TemplateChooserActivity.this));
            }
        });
    }

    /**
     * To display the indicator for already selected template
     **/
    private void taskForAlreadySelectedTemplate(ArrayList<SingleTemplateModel> templateModelArrayList) {
        String alreadySelectedTemplate = AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_TEMPLATE_POSITION);
        if (!alreadySelectedTemplate.equals("") && !alreadySelectedTemplate.equals("-1")) {
            templateModelArrayList.get(Integer.parseInt(alreadySelectedTemplate)).setShowIndicator(true);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_template_chooser, menu);

//        if (AppUtils.isProApp(this) &&
//                AppUtils.isSendActivityOpenedTootTimes(this , 4)) {
//
//            MenuItem item = menu.findItem(R.id.action_subscribe);
//            item.setVisible(true);
//
//        }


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

        } else if (id == R.id.action_subscribe) {

            gotoSubscribeActivity();

        }

        return super.onOptionsItemSelected(item);
    }

    private void gotoSubscribeActivity() {
        startActivity(new Intent(this, SubscribeActivity.class));
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out);
    }

    private void finishTask() {

        Intent intent = new Intent();
        setResult(RESULT_OK, intent);
        finish();
        overridePendingTransition(R.anim.trans_right_in, R.anim.trans_right_out);

    }

    @Override
    public void onTemplateClick(SingleTemplateModel singleTemplateModel) {

        finishTask();

        /** THe Pop-up feature is not so important */
//        selectedTemplateImageId = singleTemplateModel.getImage();
//        TemplateDialogFragment.newInstance(singleTemplateModel.getImage(), singleTemplateModel.getSkuName()).show(getSupportFragmentManager(), "");

    }


    @Override
    public void onBackPressed() {
        finishTask();
        super.onBackPressed();
    }

    @Override
    public void onTemplateSelected() {
        finishTask();
    }

    @Override
    public void onRecyclerItemClicked(String sectionName) {

        AppUtils.showToast(this, sectionName);

    }
}
