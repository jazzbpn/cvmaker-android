package com.mobotechnology.cvmaker.module.resume_home.resume_preview;

import android.app.ActivityManager;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_services.ImageGeneratorService;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.SkuUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.show_case.constants.ShowCaseConstants;
import com.mobotechnology.cvmaker.app_utils.show_case.screens_view.PreviewShowCaseUtils;
import com.mobotechnology.cvmaker.app_utils.show_case.utils.ShowCaseUtils;
import com.mobotechnology.cvmaker.app_utils.view_utils.AdsUtils;
import com.mobotechnology.cvmaker.app_utils.view_utils.AppProminantDialogs;
import com.mobotechnology.cvmaker.app_utils.view_utils.RippleBackground;
import com.mobotechnology.cvmaker.database.MySQLiteAdapter;
import com.mobotechnology.cvmaker.module.main.BaseActivity;
import com.mobotechnology.cvmaker.module.resume_home.resume_preview.adapter.MyRecyclerViewAdapter;
import com.mobotechnology.cvmaker.module.resume_home.resume_preview.constants.ResumePreviewConstants;
import com.mobotechnology.cvmaker.module.resume_home.resume_preview.event.ChooseFontViewClickEvent;
import com.mobotechnology.cvmaker.module.resume_home.resume_preview.model.ResumeChooserModel;
import com.mobotechnology.cvmaker.module.resume_home.resume_preview.utils.ColorPickerDialog;
import com.mobotechnology.cvmaker.module.resume_home.resume_preview.utils.NavDrawerTaskResume;
import com.mobotechnology.cvmaker.module.resume_home.section.event_bus.PDFGeneratorEvents;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.SendActivity;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.utils.SkuConstants;
import com.mobotechnology.cvmaker.module.settings.settings_fonts.event.FontListClickEvent;
import com.mobotechnology.cvmaker.module.settings.settings_fonts.fragment.FontStyleDialogFragment;
import com.mobotechnology.cvmaker.module.settings.settings_fonts.model.FontModel;
import com.mobotechnology.cvmaker.module.sign_in.utils.SigningUtils;
import com.mobotechnology.cvmaker.singleton.AppSingleton;
import com.mobotechnology.cvmaker.templates.model_utils.ImageGeneratorCallback;
import com.mobotechnology.cvmaker.templates.model_utils.PDFImageModel;
import com.mobotechnology.cvmaker.templates.model_utils.ResumeUtils;
import com.mobotechnology.cvmaker.user_data.SaveUserData;
import com.ortiz.touchview.TouchImageView;

import java.io.File;
import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;


public class PDFPreviewActivity extends BaseActivity
        implements
//        OnErrorListener, OnPageErrorListener, OnLoadCompleteListener,
        PDFGeneratorEvents, MyRecyclerViewAdapter.ItemClickListener,
        ChooseFontViewClickEvent, FontListClickEvent {

    private static final String TAG = PDFPreviewActivity.class.getSimpleName();
    private static final int SETTING_REQUEST_CODE = 100;
    private static final int REQUEST_CODE_FREE_TEMPLATE_CLICKED = 12111;

    @BindView(R.id.nav_view)
    NavigationView navigationView;

    @BindView(R.id.drawer_layout)
    DrawerLayout drawerLayout;

    private NavDrawerTaskResume navDrawerTaskResume;

//    @BindView(R.id.pdfView)
//    PDFView pdfView;

    @BindView(R.id.pdfView)
    TouchImageView pdfView;

    @BindView(R.id.fab)
    FloatingActionButton fab;

    @BindView(R.id.fab_edit)
    FloatingActionButton fab_edit;

    @BindView(R.id.fab_color_selector)
    ImageView fab_color_selector;

    @BindView(R.id.fab_color_selector_1)
    FloatingActionButton fab_color_selector_1;

    @BindView(R.id.fab_color_selector_2)
    FloatingActionButton fab_color_selector_2;

    @BindView(R.id.fab_color_selector_3)
    FloatingActionButton fab_color_selector_3;

    @BindView(R.id.fab_color_selector_4)
    FloatingActionButton fab_color_selector_4;

    @BindView(R.id.fab_color_selector_5)
    FloatingActionButton fab_color_selector_5;

    @BindView(R.id.fab_color_selector_6)
    FloatingActionButton fab_color_selector_6;

    @BindView(R.id.fab_color_selector_7)
    FloatingActionButton fab_color_selector_7;

    @BindView(R.id.fab_color_selector_8)
    FloatingActionButton fab_color_selector_8;

    @BindView(R.id.coordinator_layout)
    CoordinatorLayout coordinatorLayout;

    @BindView(R.id.horizontal_recycler_view)
    RecyclerView horizontal_recycler_view;

    @BindView(R.id.rippleBackground)
    RippleBackground rippleBackground;

    @BindView(R.id.resumeSettings)
    FloatingActionButton resumeSettings;

    private MyRecyclerViewAdapter adapter;
    private ArrayList<ResumeChooserModel> modelArrayList = new ArrayList<>();

    private ProgressDialog progressDialog;
    private String selectedSkuName = SkuConstants.sku_free_1;

    private static final int PDF_SPACING = 2;
    private int theme_color = 0;
    ArrayList<String> tList;
//    SplitInstallManager splitInstallManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
//        LanguageUtils.setLocaleLanguage(getBaseContext());
        setContentView(R.layout.activity_preview_resume); // TODO OUT OF MEMORY ERROR
        ButterKnife.bind(this);
        progressDialogTask();

        setPdfInPDFView();
        selectedSkuName = AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_SKU_NAME);

        performRatingAndAdsTask();
        initRecyclerView();

        showCaseUsingHandler();
        navigationDrawerTask();
        rippleSettingsViewTask();

//        splitInstallManager = SplitInstallManagerFactory.create(this);
        navDrawerTaskResume = new NavDrawerTaskResume(this, drawerLayout, navigationView);

        showDialogIfDeviceMemoryIsLow();
    }

    private void rippleSettingsViewTask() {

        String value = AppUtils.getDataFromPreferences(this, ResumePreviewConstants.IS_RESUME_SETTINGS_RIPPLE_SHOWN);
        if (!Boolean.parseBoolean(value)) {
            rippleBackground.startRippleAnimation();
        }

    }


    private void navigationDrawerTask() {

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, R.string.navigation_drawer_open, R.string.navigation_drawer_close) {
            @Override
            public void onDrawerOpened(View drawerView) {
                super.onDrawerOpened(drawerView);
            }

            @Override
            public void onDrawerClosed(View drawerView) {
                super.onDrawerClosed(drawerView);
                AppUtils.hideKeyboard(PDFPreviewActivity.this);

                if (Boolean.parseBoolean(
                        AppUtils.getDataFromPreferences(PDFPreviewActivity.this, AppConstants.IS_RESUME_SETTINGS_CHANGED))) {

                    showProgressDialog(getResources().getString(R.string.changingTemplateTheme));
                    ResumeUtils.createResumeTask(theme_color, selectedSkuName, PDFPreviewActivity.this);
                    AppUtils.saveDataInPreferences(PDFPreviewActivity.this, AppConstants.IS_RESUME_SETTINGS_CHANGED, false + "");

                }
            }
        };
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();


    }


    /**
     * @notes Runnable used status bar is hidden or full screen activity that lags view to scroll upside so start showcase after 1 sec
     */
    private void showCaseUsingHandler() {
        final Handler handler = new Handler();
        final Runnable runnable = new Runnable() {
            public void run() {
                showResumeSettingsShowcaseView();
            }
        };
        handler.postDelayed(runnable, 1000);
    }

    private String getImgUrl(int position) {
        if (!tList.isEmpty()) {
            int imageName = position + 1;
            String url = AppConstants.fStorageBaseUrl() + imageName + AppConstants.alt + tList.get(position);
            return url;
        }
        return "";
    }

    private void initRecyclerView() {
        tList = AppUtils.getTemplateList(this);

        String basicFree = getResources().getString(R.string.basic);
        String intermediate = getResources().getString(R.string.intermediate);
        String modern = getResources().getString(R.string.modern);
        String creative = getResources().getString(R.string.creative);
        String professional = getResources().getString(R.string.professional);
        String template = getResources().getString(R.string.template);


        modelArrayList.add(new ResumeChooserModel(getImgUrl(0), SkuConstants.sku_free_1, "B1", template + " - 1"));
        modelArrayList.add(new ResumeChooserModel(getImgUrl(1), SkuConstants.sku_free_2, "B2", template + " - 2"));
        modelArrayList.add(new ResumeChooserModel(getImgUrl(2), SkuConstants.sku_free_3, "B3", template + " - 3"));
        modelArrayList.add(new ResumeChooserModel(getImgUrl(3), SkuConstants.sku_free_4, "B4", template + " - 4"));
        modelArrayList.add(new ResumeChooserModel(getImgUrl(4), SkuConstants.sku_free_5, "B5", template + " - 5"));
        modelArrayList.add(new ResumeChooserModel(getImgUrl(5), SkuConstants.sku_free_6, "B6", template + " - 6"));
        modelArrayList.add(new ResumeChooserModel(getImgUrl(6), SkuConstants.sku_free_7, "B7", template + " - 7"));
        modelArrayList.add(new ResumeChooserModel(getImgUrl(7), SkuConstants.sku_free_8, "B8", template + " - 8"));
        modelArrayList.add(new ResumeChooserModel(getImgUrl(8), SkuConstants.sku_free_9, "B9", template + " - 9"));
        modelArrayList.add(new ResumeChooserModel(getImgUrl(9), SkuConstants.sku_free_10, "B10", template + " - 10"));

        modelArrayList.add(new ResumeChooserModel(getImgUrl(10), SkuConstants.sku3, "I1", template + " - 11"));
        modelArrayList.add(new ResumeChooserModel(getImgUrl(11), SkuConstants.sku4, "I2", template + " - 12"));
        modelArrayList.add(new ResumeChooserModel(getImgUrl(12), SkuConstants.sku5, "I3", template + " - 13"));
        modelArrayList.add(new ResumeChooserModel(getImgUrl(13), SkuConstants.sku6, "I4", template + " - 14"));

        modelArrayList.add(new ResumeChooserModel(getImgUrl(14), SkuConstants.sku7, "M1", template + " - 15"));
        modelArrayList.add(new ResumeChooserModel(getImgUrl(15), SkuConstants.sku8, "M2", template + " - 16"));
        modelArrayList.add(new ResumeChooserModel(getImgUrl(16), SkuConstants.sku9, "M3", template + " - 17"));
        modelArrayList.add(new ResumeChooserModel(getImgUrl(17), SkuConstants.sku10, "M4", template + " - 18"));

        modelArrayList.add(new ResumeChooserModel(getImgUrl(18), SkuConstants.sku11, "C1", template + " - 19"));
        modelArrayList.add(new ResumeChooserModel(getImgUrl(19), SkuConstants.sku12, "C2", template + " - 20"));
        modelArrayList.add(new ResumeChooserModel(getImgUrl(20), SkuConstants.sku13, "C3", template + " - 21"));
        modelArrayList.add(new ResumeChooserModel(getImgUrl(21), SkuConstants.sku14, "C4", template + " - 22"));
        modelArrayList.add(new ResumeChooserModel(getImgUrl(22), SkuConstants.sku15, "C5", template + " - 23"));

        modelArrayList.add(new ResumeChooserModel(getImgUrl(23), SkuConstants.sku16, "P1", template + " - 24"));
        modelArrayList.add(new ResumeChooserModel(getImgUrl(24), SkuConstants.sku17, "P2", template + " - 25"));
        modelArrayList.add(new ResumeChooserModel(getImgUrl(25), SkuConstants.sku18, "P3", template + " - 26"));
        modelArrayList.add(new ResumeChooserModel(getImgUrl(26), SkuConstants.sku19, "P4", template + " - 27"));
        modelArrayList.add(new ResumeChooserModel(getImgUrl(27), SkuConstants.sku20, "P5", template + " - 28"));


        LinearLayoutManager layoutManager
                = new LinearLayoutManager(PDFPreviewActivity.this, LinearLayoutManager.HORIZONTAL, false);
        horizontal_recycler_view.setLayoutManager(layoutManager);
        adapter = new MyRecyclerViewAdapter(this, modelArrayList);
        adapter.setClickListener(this);
        horizontal_recycler_view.setAdapter(adapter);
        horizontal_recycler_view.smoothScrollToPosition(AppUtils.autoScrollToPosition(this));

    }




    private void setPdfInPDFView() {
        /** PDF will always be generated  and saved in  */
        File cacheFileSrc = new File(getFilesDir() + "/" + AppConstants.CACHE_FILE_NAME + ".pdf");

        if (!progressDialog.isShowing()) progressDialog.show();
        new ImageGeneratorService(this, cacheFileSrc, new ImageGeneratorCallback() {
            @Override
            public void onImageGenerated(PDFImageModel model) {

                try {
                    pdfView.setImageBitmap(model.getBitmap());
                    MySQLiteAdapter.insertImageToTable2(model.getBitmap(), model.getPages() + "");
                    switch (model.getPages()) {
                        case 2:
                            pdfView.setZoom(1.5f);
                            break;
                        case 3:
                            pdfView.setZoom(2f);
                            break;
                        case 4:
                            pdfView.setZoom(2.5f);
                            break;
                        case 5:
                            pdfView.setZoom(3f);
                            break;
                        case 6:
                            pdfView.setZoom(3.5f);
                            break;
                        case 7:
                            pdfView.setZoom(4f);
                            break;
                        case 8:
                            pdfView.setZoom(4.5f);
                            break;
                        case 9:
                            pdfView.setZoom(5f);
                            break;
                        case 10:
                            pdfView.setZoom(5.5f);
                            break;
                        default:
                            pdfView.setZoom(1f);
                            break;
                    }
                    progressDialog.dismiss();
                    workoutToGetRating();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }

            @Override
            public void onFailed() {
                try {
                    AppUtils.showLog("", "");
                    progressDialog.dismiss();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }

            }
        }).execute("");


//        pdfView.fromUri(getFilePathUri()).onLoad(this).onError(this).onPageError(this).spacing(PDF_SPACING).load();
    }

//    @Override
//    public void loadComplete(int nbPages) {
//        PdfDocument.Meta meta = pdfView.getDocumentMeta();
//        Log.e(TAG, "producer = " + meta.getProducer());
//        Log.e(TAG, "modDate = " + meta.getModDate());
//        Log.e(TAG, "creationDate = " + meta.getCreationDate());
//    }
//
//    @Override
//    public void onError(Throwable t) {
//        AppUtils.showLog(TAG, "");
//    }
//
//    @Override
//    public void onPageError(int page, Throwable t) {
//        AppUtils.showLog(TAG, "");
//    }

    private void performRatingAndAdsTask() {
//        workoutToGetRating();
        if (ShowCaseUtils.isShowCaseAlreadyShown(this, ShowCaseConstants.PREVIEW_SHOWCASE_DONE)) {

            AppSingleton.getInstance().showBannedAd(this, coordinatorLayout);

        }
    }

    private void workoutToGetRating() {

        if (ShowCaseUtils.isShowCaseAlreadyShown(this, ShowCaseConstants.PREVIEW_SHOWCASE_DONE)
                && ShowCaseUtils.isShowCaseAlreadyShown(this, ShowCaseConstants.HOME_SHOWCASE_DONE)) {


            int value = AppUtils.getRandomValueWithBound(4);
            String is_rated = AppUtils.getDataFromPreferences(this, AppConstants.IS_USER_RATED_APP_TO_PLAYSTORE);
            if (!Boolean.parseBoolean(is_rated)) {

                if (value == 1 || value == 3) {
                    if (!AppSingleton.getInstance().isInterestitialAdsLoaded()) {
                        AppProminantDialogs.showEnjoyingAppDialog(this);
                    }
                } else if (value == 2) {
                    showInterestitialAds();
                }

            } else {
                if (value == 2) {
                    showInterestitialAds();
                } else if (value == 1 || value == 3) {

                    if (!AppUtils.isCountryPoor(this)) {

                        if (!SigningUtils.isUserSignedIn(this)) {

                            AppProminantDialogs.loginAlertDialogTask(this);

                        } else {

                            if (!AppConstants.isGetPremiumDialogShowedOnce) {

                                if (!SkuUtils.checkIfAlreadySubscribed(this)) {
                                    if (!SkuUtils.checkIfTemplateIsAlreadyFree(this)) {
                                        AppProminantDialogs.showGetPremiumAppDialog(this);
                                    }
                                }

                            }
                        }


                    } else {
                        if (value == 1) {
                            if (AppUtils.isAppRatedOnce(this)) {
                                showInterestitialAds();
                            }
                        }

                    }
                }
            }


        }

    }

    private void showInterestitialAds() {

        if (ShowCaseUtils.isShowCaseAlreadyShown(this, ShowCaseConstants.PREVIEW_SHOWCASE_DONE)) {
                 if (AppUtils.getRandomValueWithBound(2) == 1) {
                     AppSingleton.getInstance().showInterstitialAds(this);
                }
        }

    }

    private void progressDialogTask() {

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage(getResources().getString(R.string.generating_resume));
        progressDialog.setCancelable(false);

    }

    private void showProgressDialog(String message) {
        progressDialog.setMessage(message);
        progressDialog.show();
    }



    @OnClick(R.id.fab)
    public void onFabButtonClicked(View view) {

        SaveUserData.syncUserDataToServer(this);
        Intent sendIntent = new Intent(this, SendActivity.class);
        startActivityForResult(sendIntent, REQUEST_CODE_FREE_TEMPLATE_CLICKED);
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

    }

    @OnClick(R.id.fab_edit)
    public void onFabEditButtonClicked(View view) {

        finishActivity();

    }

    private Uri getFilePathUri() {

        String file_uri_string = getFilesDir() + "/" + AppConstants.CACHE_FILE_NAME + ".pdf";
        Uri fileUri = Uri.fromFile(new File(file_uri_string));
        AppUtils.showLog(TAG, fileUri + "");
        return fileUri;

    }


    @Override
    public void onBackPressed() {

        if (drawerLayout.isDrawerOpen(GravityCompat.END)) {
            drawerLayout.closeDrawer(GravityCompat.END);
        } else {
            finishActivity();
            super.onBackPressed();
        }

    }

    private void finishActivity() {

        Intent intent = new Intent();
        setResult(RESULT_OK, intent);
        finish();
        overridePendingTransition(R.anim.trans_right_in, R.anim.trans_right_out);

    }




    @OnClick(R.id.fab_color_selector)
    public void onColorSelectorClicked() {

        String selectedColor = AppUtils.getDataFromPreferences(this, AppConstants.SELECTED_THEME_COLOR);
        if (selectedColor == null || selectedColor.isEmpty()) {
            selectedColor = "#16a032";
        }
        ColorPickerDialog colorPickerDialog = new ColorPickerDialog(this, Color.parseColor(selectedColor), new ColorPickerDialog.OnColorSelectedListener() {

            @Override
            public void onColorSelected(int color) {

                showProgressDialog(getResources().getString(R.string.changingTemplateColor));
                String hexColor = String.format("#%06X", (0xFFFFFF & color));
                AppUtils.saveDataInPreferences(PDFPreviewActivity.this, AppConstants.SELECTED_THEME_COLOR, hexColor);
                theme_color = color;
                ResumeUtils.createResumeTask(theme_color, selectedSkuName, PDFPreviewActivity.this);

            }

        });
        colorPickerDialog.show();

    }

    @OnClick(R.id.fab_color_selector_1)
    public void onFabSelector1Clicked(View view) {

        showProgressDialog(getResources().getString(R.string.changingTemplateColor));
        theme_color = fab_color_selector_1.getBackgroundTintList().getDefaultColor();
        ResumeUtils.createResumeTask(theme_color, selectedSkuName, PDFPreviewActivity.this);

    }

    @OnClick(R.id.fab_color_selector_2)
    public void onFabSelector2Clicked(View view) {

        showProgressDialog(getResources().getString(R.string.changingTemplateColor));
        theme_color = fab_color_selector_2.getBackgroundTintList().getDefaultColor();
        ResumeUtils.createResumeTask(theme_color, selectedSkuName, PDFPreviewActivity.this);

    }

    @OnClick(R.id.fab_color_selector_3)
    public void onFabSelector3Clicked(View view) {

        showProgressDialog(getResources().getString(R.string.changingTemplateColor));
        theme_color = fab_color_selector_3.getBackgroundTintList().getDefaultColor();
        ResumeUtils.createResumeTask(theme_color, selectedSkuName, PDFPreviewActivity.this);

    }

    @OnClick(R.id.fab_color_selector_4)
    public void onFabSelector4Clicked(View view) {

        showProgressDialog(getResources().getString(R.string.changingTemplateColor));
        theme_color = fab_color_selector_4.getBackgroundTintList().getDefaultColor();
        ResumeUtils.createResumeTask(theme_color, selectedSkuName, PDFPreviewActivity.this);

    }

    @OnClick(R.id.fab_color_selector_5)
    public void onFabSelector5Clicked(View view) {

        showProgressDialog(getResources().getString(R.string.changingTemplateColor));
        theme_color = fab_color_selector_5.getBackgroundTintList().getDefaultColor();
        ResumeUtils.createResumeTask(theme_color, selectedSkuName, PDFPreviewActivity.this);

    }

    @OnClick(R.id.fab_color_selector_6)
    public void onFabSelector6Clicked(View view) {

        showProgressDialog(getResources().getString(R.string.changingTemplateColor));
        theme_color = fab_color_selector_6.getBackgroundTintList().getDefaultColor();
        ResumeUtils.createResumeTask(theme_color, selectedSkuName, PDFPreviewActivity.this);

    }

    @OnClick(R.id.fab_color_selector_7)
    public void onFabSelector7Clicked(View view) {

        showProgressDialog(getResources().getString(R.string.changingTemplateColor));
        theme_color = fab_color_selector_7.getBackgroundTintList().getDefaultColor();
        ResumeUtils.createResumeTask(theme_color, selectedSkuName, PDFPreviewActivity.this);

    }

    @OnClick(R.id.fab_color_selector_8)
    public void onFabSelector8Clicked(View view) {

        showProgressDialog(getResources().getString(R.string.changingTemplateColor));
        theme_color = fab_color_selector_8.getBackgroundTintList().getDefaultColor();
        ResumeUtils.createResumeTask(theme_color, selectedSkuName, PDFPreviewActivity.this);

    }

    @OnClick(R.id.resumeSettings)
    public void onSettingButtonClicked(View view) {

        rippleBackground.clearRippleAnimation();
        drawerLayout.openDrawer(GravityCompat.END);
        AppUtils.saveDataInPreferences(this, ResumePreviewConstants.IS_RESUME_SETTINGS_RIPPLE_SHOWN, "true");

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        AdsUtils.removeBannerAds(this, coordinatorLayout);

        switch (requestCode) {

            case SETTING_REQUEST_CODE:
                if (resultCode == RESULT_OK) {
                    showProgressDialog(getResources().getString(R.string.generating_resume));
                    ResumeUtils.createResumeTask(theme_color, selectedSkuName, PDFPreviewActivity.this);
                }
                break;
            case REQUEST_CODE_FREE_TEMPLATE_CLICKED:
                if (resultCode == RESULT_OK) {
                    showTemplateChooserShowcaseView2();
                }
            default:
                break;

        }

    }

    @Override
    public void onPDFGenerated(boolean result) {

        try {
            if (result) {

                setPdfInPDFView();
//                workoutToGetRating();

            } else {
                progressDialog.dismiss();
                AppUtils.sendEmailToDeveloperTask(PDFPreviewActivity.this, true);
                AppUtils.showToast(this, "Something went wrong, unable to create resume. Please send message to developer.");

            }
        } catch (Exception ex) {
            ex.printStackTrace();
            progressDialog.dismiss();
        }


    }

    @Override
    public void onItemClick(View view, int position) {

        /** @see - user to scroll view to that selected position */
        AppUtils.saveDataInPreferences(this, AppConstants.SELECTED_TEMPLATE_POSITION, position + "");

        selectedSkuName = modelArrayList.get(position).getSkuName();
        AppUtils.saveDataInPreferences(this, AppConstants.SELECTED_SKU_NAME, selectedSkuName);
        AppUtils.saveDataInPreferences(this, AppConstants.SELECTED_TEMPLATE_NAME, modelArrayList.get(position).getTemplateName());

        showProgressDialog(getResources().getString(R.string.changingTemplateTheme));
        /** Do not change the default color from here */
        theme_color = 0;
        ResumeUtils.createResumeTask(theme_color, selectedSkuName, PDFPreviewActivity.this);


    }

    public void showTemplateChooserShowcaseView() {

        PreviewShowCaseUtils.showTemplateChooserShowcaseView(this, horizontal_recycler_view);

    }

    public void showTemplateChooserShowcaseView2() {

        try {

            horizontal_recycler_view.smoothScrollToPosition(0);

            String val = AppUtils.getDataFromPreferences(this, AppConstants.IS_FREE_TUTOR_DIALOG_SHOWN);
            if (val.isEmpty()) {
                val = "0"; /** Need to initialize cause the field is empty in first case */
                AppUtils.saveDataInPreferences(this, AppConstants.IS_FREE_TUTOR_DIALOG_SHOWN, "1");
            } else {
                int intVal = Integer.parseInt(val);
                intVal++;
                AppUtils.saveDataInPreferences(this, AppConstants.IS_FREE_TUTOR_DIALOG_SHOWN, intVal + "");
            }

            if (Integer.parseInt(val) < 2) {
                PreviewShowCaseUtils.showTemplateChooserShowcaseView2(this, horizontal_recycler_view);

            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }


    }

    public void showThemeColorSelectorShowcaseView() {

        PreviewShowCaseUtils.showThemeColorSelectorShowcaseView(this, fab_color_selector_3);

    }

    public void showResumeSettingsShowcaseView() {

        PreviewShowCaseUtils.showResumeSettingsShowcaseView(this, resumeSettings);
    }

    public void showSendShowcaseView() {

        PreviewShowCaseUtils.showSendShowcaseView(this, fab);

    }

    @Override
    public void onChooseFontClicked(View v) {

        showFontStyleFragment();

//        String fontModule = "module_font";
//        if (splitInstallManager.getInstalledModules().contains(fontModule)) {
//
//            AppUtils.showToast(this, "Already Installed module.");
//            showFontStyleFragment();
//
//        } else {
//            requestInstall(fontModule);
//        }

    }

    private void showFontStyleFragment() {
        FontStyleDialogFragment.newInstance().show(getSupportFragmentManager(), "");
    }

    @Override
    public void onFontSelectedAt(FontModel fontModel) {

        navDrawerTaskResume.onFontSelected(fontModel);

    }

    /**
     * @read For now this is only called in onCreate. Better if we call this method in onResume method. Need more testing and research.
     */
    public void showDialogIfDeviceMemoryIsLow() {

        /**
         * Before doing something that requires a lot of memory, check to see whether the device is in a low memory state.
         */
        if (ShowCaseUtils.isShowCaseAlreadyShown(this, ShowCaseConstants.PREVIEW_SHOWCASE_DONE)) {

            try {
                ActivityManager.MemoryInfo memoryInfo = getAvailableMemory();
                if (memoryInfo != null) {
                    long availableMemory = memoryInfo.availMem / 1048576L;  // In MB
                    if (memoryInfo.lowMemory || availableMemory <= 10) {
                        if (memoryInfo.lowMemory) {

                            AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.MyHackerDialogTheme)
                                    .setTitle(getResources().getString(R.string.low_memory))
                                    .setMessage(getResources().getString(R.string.low_memory_message))
                                    .setCancelable(true)
                                    .setNegativeButton(getResources().getString(R.string.ok_sure), new DialogInterface.OnClickListener() {
                                                @Override
                                                public void onClick(DialogInterface dialog, int which) {

                                                    dialog.dismiss();

                                                }
                                            }
                                    );

                            AlertDialog dialog = builder.create();
                            dialog.show();

                            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(getResources().getColor(R.color.white));
                            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(getResources().getColor(R.color.transparent_light_white));

                        }
                    }
                }

            } catch (Exception ex) {
                ex.printStackTrace();
            }

        }

    }

    /**
     * Get a MemoryInfo object for the device's current memory status.
     */
    private ActivityManager.MemoryInfo getAvailableMemory() {
        try {
            ActivityManager activityManager = (ActivityManager) this.getSystemService(ACTIVITY_SERVICE);
            ActivityManager.MemoryInfo memoryInfo = new ActivityManager.MemoryInfo();
            activityManager.getMemoryInfo(memoryInfo);
            return memoryInfo;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }


    private void requestInstall(String moduleName) {

//        SplitInstallRequest request = SplitInstallRequest.newBuilder()
//                .addModule(moduleName)
//                .build();
//        splitInstallManager.startInstall(request);


    }

    /**
     * Perform actions on callbacks of state updates for the install session.
     */
//    private SplitInstallStateUpdatedListener stateListener =
//            splitInstallSessionState -> {
//                if (splitInstallSessionState.status() == SplitInstallSessionStatus.FAILED &&
//                        splitInstallSessionState.sessionId() < 0) {
//                    AppUtils.showLog(TAG, "Service process died");
//                    return;
//                }
//                if (splitInstallSessionState.status() == SplitInstallSessionStatus.DOWNLOADING) {
//                    long size = splitInstallSessionState.totalBytesToDownload();
//                    long downloaded = splitInstallSessionState.bytesDownloaded();
//                    int percentage = (int) ((downloaded * 100) / size);
//
////                    double completedPercent = Double.parseDouble(downloaded + "") * 100 / Double.parseDouble(size + "");
//                    AppUtils.showToast(PDFPreviewActivity.this, percentage + "% Completed. Total MB: " + size / 1000000 + " Downloaded: " + downloaded / 1000000 + "MB");
//                    AppUtils.showLog(TAG, "SplitInstallSessionStatus.DOWNLOADING: " + downloaded);
//
//                    // Update progress bar.
//                } else if (splitInstallSessionState.status() == SplitInstallSessionStatus.CANCELED) {
//                    AppUtils.showLog(TAG, "Installation cancelled");
//                } else if (splitInstallSessionState.status() == SplitInstallSessionStatus.FAILED) {
//                    Log.e(TAG, "Install failed");
//                } else if (splitInstallSessionState.status() == SplitInstallSessionStatus.INSTALLED) {
//                    AppUtils.showLog(TAG, "Split successfully installed, launching GreetActivity");
//                    //Module is downloaded successfully
//                    AppUtils.showToast(PDFPreviewActivity.this, "SplitInstallSessionStatus.INSTALLED: ");
//                    SplitInstallHelper.updateAppInfo(PDFPreviewActivity.this);
//
//                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//                        // Update app context with the code and resources of the installed module.
//                        SplitInstallHelper.updateAppInfo(PDFPreviewActivity.this);
//                    }
//                    SplitCompat.installActivity(this);
//                    showFontStyleFragment();
//                }
//
//            };
//
//    @Override
//    protected void onResume() {
//        super.onResume();
//        splitInstallManager.registerListener(stateListener);
//    }
//
//    @Override
//    protected void onPause() {
//        super.onPause();
//        splitInstallManager.unregisterListener(stateListener);
//    }

//    @Override
//    protected void attachBaseContext(Context newBase) {
//        super.attachBaseContext(newBase);
////        SplitCompat.installActivity(this);
//        SplitCompat.install(this);
//    }
}
