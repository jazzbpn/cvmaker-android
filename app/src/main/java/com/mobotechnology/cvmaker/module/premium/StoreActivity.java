package com.mobotechnology.cvmaker.module.premium;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.SkuUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.module.premium.adapter.StoreAdapter;
import com.mobotechnology.cvmaker.module.premium.model.StoreModel;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

//import androidx.coordinatorlayout.widget.CoordinatorLayout;
//import android.support.v7.app.AppCompatActivity;
//import android.support.v7.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//import androidx.appcompat.widget.Toolbar;

public class StoreActivity extends AppCompatActivity {

    @BindView(R.id.toolbar)
    Toolbar toolbar;

    @BindView(R.id.coordinator_layout)
    CoordinatorLayout coordinatorLayout;

    @BindView(R.id.recycler_view)
    RecyclerView recyclerView;

    @BindView(R.id.viewFullFeatureView)
    LinearLayout cardView;

    ArrayList<String> tList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_store);
        ButterKnife.bind(this);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }

        tList = AppUtils.getTemplateList(this);
        recyclerViewTask();

    }

    @OnClick(R.id.viewFullFeatureView)
    public void onViewFeatureOptionCLicked() {

        navigateSubscribeActivity();

    }

    private void navigateSubscribeActivity() {
        startActivity(new Intent(this, SubscribeActivity.class));
    }

    private void recyclerViewTask() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setHasFixedSize(true);
        StoreAdapter sectionAdapter = new StoreAdapter(this, getDataFromSource());
        recyclerView.setAdapter(sectionAdapter);
    }

    private String getImgUrl(int position) {
        if (!tList.isEmpty()) {
            int imageName = position + 1;
            String url = AppConstants.fStorageBaseUrl() + imageName + AppConstants.alt + tList.get(position);
            return url;
        }
        return "";
    }

    private List<StoreModel> getDataFromSource() {

        ArrayList<StoreModel> list = new ArrayList<>();

        // TODO this json array can be empty as well. So, we need to handle this too.


        try {
            JSONArray jsonArray = SkuUtils.getBoughtTemplateIdAsJSONArray(this);
            if (jsonArray.length() > 0) {
                for (int i = 0; i < jsonArray.length(); i++) {
                    String skuName = jsonArray.get(i) + "";
                    String numericId = skuName.replace("com.mobotechnology.cvmaker.mod", "");
//                    String templateSectionName = getSectionNameRefsToID(numericId);
                    String templateId = "model_" + numericId;
//                    String resID = getResources().getIdentifier(templateId, "mipmap", getPackageName());
                    int id = Integer.parseInt(numericId) + 7;
                    String templateSectionName = getString(R.string.template) + " - " + (id + 1);
                    String resID = getImgUrl(id);
                    list.add(new StoreModel(templateSectionName, skuName, resID, id + ""));


                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;

    }

    private String getSectionNameRefsToID(String numericId) {

        String returnValue = "";
        try {
            int intValue = Integer.parseInt(numericId);
            if (intValue == 3 || intValue == 4 || intValue == 5 || intValue == 6) {
                returnValue = getString(R.string.intermediate).toUpperCase() + " - " + String.valueOf(intValue - 2);
            } else if (intValue == 7 || intValue == 8 || intValue == 9 || intValue == 10) {
                returnValue = getString(R.string.modern).toUpperCase() + " - " + String.valueOf(intValue - 6);
            } else if (intValue == 11 || intValue == 12 || intValue == 13 || intValue == 14 || intValue == 15) {
                returnValue = getString(R.string.creative).toUpperCase() + " - " + String.valueOf(intValue - 10);
            } else if (intValue == 16 || intValue == 17 || intValue == 18 || intValue == 19 || intValue == 20) {
                returnValue = getString(R.string.professional).toUpperCase() + " - " + String.valueOf(intValue - 15);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return returnValue;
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

            finish();

        }

        return super.onOptionsItemSelected(item);
    }

}
