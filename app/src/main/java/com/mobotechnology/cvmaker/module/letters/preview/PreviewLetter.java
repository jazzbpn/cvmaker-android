package com.mobotechnology.cvmaker.module.letters.preview;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.TypedArray;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_analytics.FirebaseUserAnalytics;
import com.mobotechnology.cvmaker.app_services.LetterGeneratorService;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.Io;
import com.mobotechnology.cvmaker.app_utils.ReviewPrompt;
import com.mobotechnology.cvmaker.app_utils.FileUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.view_utils.AppProminantDialogs;
import com.mobotechnology.cvmaker.app_utils.view_utils.RippleBackground;
import com.mobotechnology.cvmaker.module.letters.constants.LetterConstants;
import com.mobotechnology.cvmaker.module.letters.letter_grid.data_source.CoverLetterData;
import com.mobotechnology.cvmaker.module.letters.letter_grid.data_source.JobPromotionLetterData;
import com.mobotechnology.cvmaker.module.letters.letter_grid.data_source.ResignationLetterData;
import com.mobotechnology.cvmaker.module.letters.letter_grid.model.LetterListModel;
import com.mobotechnology.cvmaker.module.letters.preview.adapter.LetterRecyclerViewAdapter;
import com.mobotechnology.cvmaker.module.letters.preview.utils.NavDrawerTaskLetter;
import com.mobotechnology.cvmaker.module.main.BaseActivity;
import com.mobotechnology.cvmaker.module.other.exported_resume.ExportedResumeActivity;
import com.mobotechnology.cvmaker.module.resume_home.resume_preview.event.ChooseFontViewClickEvent;
import com.mobotechnology.cvmaker.module.resume_home.section.event_bus.PDFGeneratorEvents;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.listener.OnResumeSaved;
import com.mobotechnology.cvmaker.module.settings.settings_fonts.event.FontListClickEvent;
import com.mobotechnology.cvmaker.module.settings.settings_fonts.fragment.FontStyleDialogFragment;
import com.mobotechnology.cvmaker.module.settings.settings_fonts.model.FontModel;
import com.mobotechnology.cvmaker.singleton.AppSingleton;
import com.mobotechnology.cvmaker.templates.model_utils.CvUtils;
import com.mobotechnology.cvmaker.templates.model_utils.PDFImageModel;
import com.ortiz.touchview.TouchImageView;

import java.io.File;
import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

//import com.github.barteksc.pdfviewer.PDFView;
//import com.github.barteksc.pdfviewer.listener.OnErrorListener;
//import com.github.barteksc.pdfviewer.listener.OnPageErrorListener;

//import android.support.annotation.NonNull;
//import androidx.coordinatorlayout.widget.CoordinatorLayout;
//import com.google.android.material.floatingactionbutton.FloatingActionButton;
//import com.google.android.material.navigation.NavigationView;
//import android.support.design.widget.Snackbar;
//import android.support.v4.widget.DrawerLayout;
//import android.support.v7.app.ActionBarDrawerToggle;
//import android.support.v7.app.AlertDialog;
//import android.support.v7.app.AppCompatActivity;
//import android.support.v7.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//import androidx.appcompat.widget.Toolbar;

public class PreviewLetter extends BaseActivity implements
//        OnErrorListener, OnPageErrorListener,
        PDFGeneratorEvents, OnResumeSaved,
        ChooseFontViewClickEvent, FontListClickEvent,
        LetterRecyclerViewAdapter.ItemClickListener {

    @BindView(R.id.nav_view)
    NavigationView navigationView;

    @BindView(R.id.drawer_layout)
    DrawerLayout drawerLayout;

    private NavDrawerTaskLetter navDrawerTask;

    @BindView(R.id.toolbar)
    Toolbar toolbar;

    @BindView(R.id.fab)
    FloatingActionButton fab;

    @BindView(R.id.fab_edit)
    FloatingActionButton fab_edit;

//    @BindView(R.id.pdfView)
//    PDFView pdfView;

    @BindView(R.id.pdfView)
    TouchImageView pdfView;

    @BindView(R.id.horizontal_recycler_view)
    RecyclerView horizontal_recycler_view;

    private LetterRecyclerViewAdapter adapter;
    private ArrayList<LetterListModel> modelArrayList = new ArrayList<>();


    @BindView(R.id.rippleBackground)
    RippleBackground rippleBackground;

    @BindView(R.id.coordinator_layout)
    CoordinatorLayout coordinatorLayout;

    private ProgressDialog progressDialog;

    private static final int SETTING_REQUEST_CODE = 100;

    private static final int PDF_SPACING = 2;
    private String enteredFileName = "File-Name";
    private String selectedLetterContent = "";

    /**
     * @read handle file name case when permission enable case using instance variable
     */


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_preview_cover_letter);
        ButterKnife.bind(this);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getTitleName()); // TODO change it depends upon cover_letter type
        }

        progressDialogTask();
        setPdfInPDFView();

        navigationDrawerTask();
        rippleSettingTask();
        recyclerViewTask();
        selectedLetterContent = getBody();

        navDrawerTask = new NavDrawerTaskLetter(this, drawerLayout, navigationView);

        showBannerAds();
        showInterrestitialAds();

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
                AppUtils.hideKeyboard(PreviewLetter.this);

                if (Boolean.parseBoolean(
                        AppUtils.getDataFromPreferences(PreviewLetter.this, AppConstants.IS_LETTER_SETTINGS_CHANGED))) {

                    progressDialogTask();
                    new LetterGeneratorService(PreviewLetter.this, getHeaderName(), selectedLetterContent, getFooter(), "").execute();
                    AppUtils.saveDataInPreferences(PreviewLetter.this, AppConstants.IS_LETTER_SETTINGS_CHANGED, false + "");

                }
            }
        };
        drawerLayout.addDrawerListener(toggle);
        toggle.setDrawerIndicatorEnabled(false);
        toggle.syncState();


    }


    private String getTitleName() {
        return getIntent().getStringExtra(LetterConstants.TITLE);
    }


    private String getHeaderName() {
        return getIntent().getStringExtra(LetterConstants.HEADER);
    }

    private String getBody() {
        return getIntent().getStringExtra(LetterConstants.BODY);
    }

    private String getFooter() {
        return getIntent().getStringExtra(LetterConstants.FOOTER);
    }

    private void setPdfInPDFView() {
//        pdfView.fromUri(getFilePathUri()).onError(this).onPageError(this).spacing(PDF_SPACING).load();

        try {
            /** PDF will always be generated  and saved in  */
            File cacheFileSrc = new File(getFilesDir() + "/" + AppConstants.FILE_LETTER_CODE + ".pdf");

            final android.content.Context app = getApplicationContext();
            Io.run(this, () -> CvUtils.pdfToBitmap(app, cacheFileSrc), this::showPreview);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /** Shows the rendered letter; rendering runs off the main thread in setPdfInPDFView(). */
    private void showPreview(PDFImageModel model) {
        if (model == null || !model.isNotNull()) return;
        try {
            pdfView.setImageBitmap(model.getBitmap());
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
                default:
                    pdfView.setZoom(1f);
                    break;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }


    }


    private void progressDialogTask() {

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage(getResources().getString(R.string.generating_pdf));
        progressDialog.setCancelable(false);

    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.cover_letter_preview, menu);
        return true;
    }

    @OnClick(R.id.fab)
    public void onSaveFabClick() {

        shareFileTask();

    }

    @OnClick(R.id.fab_edit)
    public void onEditFabClick() {

        finishTask();

    }

    private void rippleSettingTask() {

        String value = AppUtils.getDataFromPreferences(this, LetterConstants.IS_LETTER_SETTINGS_SHOWN);
        if (!Boolean.parseBoolean(value))
            rippleBackground.startRippleAnimation();

        rippleBackground.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                rippleBackground.clearRippleAnimation();

                drawerLayout.openDrawer(GravityCompat.END);
                AppUtils.saveDataInPreferences(PreviewLetter.this,
                        LetterConstants.IS_LETTER_SETTINGS_SHOWN, "true");

            }
        });

    }

    private void recyclerViewTask() {
        LinearLayoutManager layoutManager
                = new LinearLayoutManager(PreviewLetter.this, LinearLayoutManager.HORIZONTAL, false);
        horizontal_recycler_view.setLayoutManager(layoutManager);
        adapter = new LetterRecyclerViewAdapter(this, modelArrayList);
        adapter.setClickListener(this);
        horizontal_recycler_view.setAdapter(adapter);
        horizontal_recycler_view.smoothScrollToPosition(AppUtils.autoScrollToPosition(this));

        initDataArrayListListAccToLetterType();
    }

    @Override
    public boolean onPrepareOptionsMenu(final Menu menu) {

//        MenuItem item = menu.findItem(R.id.action_settings);
//        LinearLayout actionView = (LinearLayout) item.getActionView();
//        final RippleBackground rippleBackground = actionView.findViewById(R.id.rippleBackground);
//
//        String value = AppUtils.getDataFromPreferences(this, LetterConstants.IS_LETTER_SETTINGS_SHOWN);
//        if (!Boolean.parseBoolean(value))
//            rippleBackground.startRippleAnimation();
//
//        rippleBackground.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//
//                rippleBackground.clearRippleAnimation();
//
//                drawerLayout.openDrawer(Gravity.END);
//                AppUtils.saveDataInPreferences(PreviewLetter.this,
//                        LetterConstants.IS_LETTER_SETTINGS_SHOWN, "true");
//
//            }
//        });
        return super.onPrepareOptionsMenu(menu);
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

        } else if (id == R.id.action_settings) {

            drawerLayout.openDrawer(GravityCompat.END);


        }

        return super.onOptionsItemSelected(item);
    }


    @Override
    public void onBackPressed() {

        if (drawerLayout.isDrawerOpen(GravityCompat.END)) {
            drawerLayout.closeDrawer(GravityCompat.END);
        } else {
            finishTask();
            super.onBackPressed();
        }

    }

    private void finishTask() {

        Intent intent = new Intent();
        if (!selectedLetterContent.isEmpty()) {
            intent.putExtra(AppConstants.LETTER_CONTENT, selectedLetterContent);
            setResult(RESULT_OK, intent);
        }
        finish();
        overridePendingTransition(R.anim.trans_right_in, R.anim.trans_right_out);

    }

    private Uri getFilePathUri() {

        String file_uri_string = getFilesDir() + "/" + AppConstants.FILE_LETTER_CODE + ".pdf";
        Uri fileUri = Uri.fromFile(new File(file_uri_string));
        AppUtils.showLog("TAG", fileUri + "");
        return fileUri;

    }

//    @Override
//    public void onError(Throwable t) {
//        // TODO some error popup
//    }
//
//    @Override
//    public void onPageError(int page, Throwable t) {
//        // TODO some error popup
//    }

    private void shareFileTask() {

        /** Rename file alert dialog */
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        LayoutInflater layoutInflater = LayoutInflater.from(this);
        View view = layoutInflater.inflate(R.layout.rename_exported_resume, null);

        final TextView titleTv = view.findViewById(R.id.textViewTitle);
        titleTv.setText(getString(R.string.download_file_with_name));
        final EditText input = view.findViewById(R.id.rename_resume);
        input.setText(getString(R.string.fileName));
        builder.setView(view);

        builder.setPositiveButton(getResources().getString(R.string.ok), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String inputName = input.getText().toString();

                if (Build.VERSION.SDK_INT <= 28 ) {
                    enteredFileName = inputName;
                } else {
                    enteredFileName = inputName + " - " + System.currentTimeMillis() / 1000;
                }

                if (inputName.isEmpty()) {
                    AppUtils.showToast(PreviewLetter.this, getResources().getString(R.string.empty));
                } else {
                    sharingOptionEnabled(enteredFileName);
                }
            }
        });
        builder.setNegativeButton(getResources().getString(R.string.cancel), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });

        builder.show();

    }

    private void sharingOptionEnabled(String enteredFileName) {

        /** FIREBASE ANALYTICS user_properties */
        FirebaseUserAnalytics.setUserPropertiesToFirebaseAnalytics(this);

        if (AppUtils.checkIfAlreadyHaveStoragePermission(this) || Build.VERSION.SDK_INT > 28) {

            /** No idea nut used some where. Without temporary saving, the file is not saving in PreviewLetter*/
            FileUtils.saveFilesToExternalStorageTemporary(this, enteredFileName, AppConstants.FILE_LETTER_CODE);
            FileUtils.saveFilesToExternalStorage(this, enteredFileName, AppConstants.FILE_LETTER_CODE);
            ReviewPrompt.markExported(this);


        } else {

            AppUtils.requestForStoragePermission(this);

        }

    }


    @Override
    public void onFileSavedToExternalStorageSuccess(Boolean status) {

        openResumeListActivity();

    }

    @Override
    public void onFileSavedToExternalStorageFailed(Exception exception) {

        AppUtils.showToast(this, getResources().getString(R.string.faileToSaveFile) + exception.getLocalizedMessage());
        AppUtils.sendEmailToDeveloperTask(this, true);

    }

    private void openResumeListActivity() {

        if (AppUtils.checkIfAlreadyHaveStoragePermission(this) || Build.VERSION.SDK_INT > 28) {

            startActivity(new Intent(this, ExportedResumeActivity.class));

        } else {

            requestForStoragePermission();

        }

    }

    private void requestForStoragePermission() {
        Snackbar.make(findViewById(android.R.id.content),
                R.string.enable_storage_permission, Snackbar.LENGTH_LONG).setAction(getResources().getString(R.string.settings), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AppUtils.openRequestPermissionSettingsPage(PreviewLetter.this);
            }
        }).show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode) {

            case SETTING_REQUEST_CODE:
                if (resultCode == RESULT_OK) {
                    progressDialog.show();
                    new LetterGeneratorService(this, getHeaderName(), selectedLetterContent, getFooter(), "").execute();
                }
                break;
            default:
                break;

        }

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {

        switch (requestCode) {
            case 1001:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                    AppUtils.showToast(this, getResources().getString(R.string.permissionGranted));
                    sharingOptionEnabled(enteredFileName);
                } else {

                    requestForStoragePermission();

                }
                break;
            default:
                super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        }
    }

    @Override
    public void onPDFGenerated(boolean result) {

        try {
            if (result) {

                setPdfInPDFView();
                progressDialog.dismiss();
                showInterrestitialAds();

            } else {

                AppUtils.sendEmailToDeveloperTask(this, true);
                AppUtils.showToast(this, getResources().getString(R.string.resumeCreateErrorMessageFeedback));
                progressDialog.dismiss();

            }
        } catch (Exception ex) {
            ex.printStackTrace();
            progressDialog.dismiss();
        }

    }

    @Override
    public void onChooseFontClicked(View v) {
        FontStyleDialogFragment.newInstance().show(getSupportFragmentManager(), "");
    }

    @Override
    public void onFontSelectedAt(FontModel fontModel) {
        navDrawerTask.onFontSelected(fontModel);
    }

    @Override
    protected void onResume() {
        super.onResume();
        navDrawerTask.refreshCheckboxIfEnabledOrDisabled();
    }

    private void showBannerAds() {

        AppSingleton.getInstance().showBannedAd(this, coordinatorLayout);

    }

    private void showInterrestitialAds() {
        if (AppUtils.isCountryPoor(this)) {

            if (AppUtils.getRandomValueWithBound(2) == 1) {

                AppSingleton.getInstance().showInterstitialAds(this);

            } else {

                workOutToGetRating();

            }

        } else {

            if (AppUtils.getRandomValueWithBound(3) == 1) {

                AppSingleton.getInstance().showInterstitialAds(this);

            } else {

                workOutToGetRating();

            }

        }

    }

    private void workOutToGetRating() {

        if (AppUtils.getRandomValueWithBound(3) == 1) {

            AppProminantDialogs.showEnjoyingAppDialog(this);

        }

    }

    @Override
    public void onItemClick(View view, int position) {

        progressDialog.show();
        selectedLetterContent = modelArrayList.get(position).getContent();
        new LetterGeneratorService(this, getHeaderName(), selectedLetterContent, getFooter(), "").execute();

    }

    private String getLetterType() {

        return getIntent().getStringExtra(LetterConstants.LETTER_TYPE);

    }

    private void initDataArrayListListAccToLetterType() {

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

        @SuppressLint("Recycle") TypedArray letterColorArray = getResources().obtainTypedArray(R.array.letter_color);
        for (int i = 0; i < letterTitleArray.size(); i++) {
            modelArrayList.add(
                    new LetterListModel(
                            letterIdArray.get(i),
                            letterTitleArray.get(i),
                            letterContentArray.get(i),
                            letterColorArray.getColor(i, 000000)));

        }

    }

}
