package com.mobotechnology.cvmaker.module.other.exported_resume;

import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.snackbar.Snackbar;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.FileModel;
import com.mobotechnology.cvmaker.app_utils.FileUtilsQ;
import com.mobotechnology.cvmaker.app_utils.Io;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.show_case.constants.ShowCaseConstants;
import com.mobotechnology.cvmaker.app_utils.show_case.utils.ShowCaseUtils;
import com.mobotechnology.cvmaker.app_utils.view_utils.SpacesItemDecoration;
import com.mobotechnology.cvmaker.module.other.exported_resume.adapter.ExportedResumeGridAdapter;
import com.mobotechnology.cvmaker.module.other.exported_resume.fragment.PdfViewFragment;
import com.mobotechnology.cvmaker.module.other.exported_resume.listener.ExportRecyclerListItemClick;
import com.mobotechnology.cvmaker.module.other.exported_resume.listener.OnDeletePDFButtonClicked;
import com.mobotechnology.cvmaker.module.other.exported_resume.model.CvListModel;
import com.mobotechnology.cvmaker.singleton.AppSingleton;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

//import android.support.annotation.NonNull;
//import androidx.coordinatorlayout.widget.CoordinatorLayout;
//import android.support.design.widget.Snackbar;
//import android.support.v7.app.AlertDialog;
//import android.support.v7.app.AppCompatActivity;
//import android.support.v7.widget.GridLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//import androidx.appcompat.widget.Toolbar;

public class ExportedResumeActivity extends AppCompatActivity implements ExportRecyclerListItemClick, OnDeletePDFButtonClicked {

    private static final String TAG = ExportedResumeActivity.class.getSimpleName();
    private ArrayList<CvListModel> cvListModelArrayList = new ArrayList<>();
    ExportedResumeGridAdapter adapter;

    @BindView(R.id.toolbar)
    Toolbar toolbar;

    @BindView(R.id.recyclerView)
    RecyclerView recyclerView;

    @BindView(R.id.textView)
    TextView textView;

    @BindView(R.id.permissionButton)
    Button permissionButton;

    @BindView(R.id.coordinator_layout)
    CoordinatorLayout coordinatorLayout;

    @BindView(R.id.pull_to_refresh)
    SwipeRefreshLayout pull_to_refresh;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        LanguageUtils.setLocaleLanguage(getBaseContext());
        setContentView(R.layout.activity_exported_resume);
        ButterKnife.bind(this);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.downloads);
        }

        setDataToRecyclerView();

        AppSingleton.getInstance().showBannedAd(this, coordinatorLayout);
        showInterestitialAds();

        pull_to_refresh.setOnRefreshListener(() -> {

            reloadFiles();
        });

    }

    private void showInterestitialAds() {
        if (AppUtils.getRandomValueWithBound(2) == 1) {
            AppSingleton.getInstance().showInterstitialAds(this);
        }
    }

    private void setDataToRecyclerView() {
        recyclerViewJob();
        reloadFiles();
    }

    /** Lists exported PDFs off the main thread (MediaStore queries on the main thread caused ANRs). */
    private void reloadFiles() {
        final android.content.Context app = getApplicationContext();
        Io.run(this, () -> queryFiles(app), files -> {
            cvListModelArrayList.clear();
            if (files != null) cvListModelArrayList.addAll(files);
            adapter.notifyDataSetChanged();
            pull_to_refresh.setRefreshing(false);
            if (AppUtils.checkIfAlreadyHaveStoragePermission(this) || Build.VERSION.SDK_INT > 28) {
                showTextViewMessage();
            } else {
                AppUtils.requestForStoragePermission(this);
            }
        });
    }

    private static ArrayList<CvListModel> queryFiles(android.content.Context context) {
        ArrayList<CvListModel> list = new ArrayList<>();
        if (Build.VERSION.SDK_INT > 28) {
            for (FileModel model : FileUtilsQ.getExternalPDFFileList(context)) {
                CvListModel cvListModel = new CvListModel();
                cvListModel.setFileName(model.displayName);
                cvListModel.setFileUri(model.fileUri.toString());
                list.add(cvListModel);
            }
        } else {
            String folderPath = Environment.getExternalStorageDirectory() + "/" + AppConstants.RESUME_BUILDER_FOLDER;
            File f = new File(folderPath);
            if (!f.exists())
                f.mkdirs();
            File[] files = f.listFiles();
            if (files == null) return list;
            Arrays.sort(files, (o1, o2) -> Long.compare(o2.lastModified(), o1.lastModified())); // newest first
            for (File aFile : files) {
                CvListModel cvListModel = new CvListModel();
                cvListModel.setFileName(aFile.getName());
                cvListModel.setFileUri(folderPath + "/" + aFile.getName());
                list.add(cvListModel);
            }
        }
        return list;
    }

    private void showTextViewMessage() {
        if (cvListModelArrayList.size() == 0) {
            textView.setVisibility(View.VISIBLE);
        } else {
            textView.setVisibility(View.GONE);
        }
    }

    @OnClick(R.id.permissionButton)
    public void onPermissionbuttonClick(View v) {

        AppUtils.requestForStoragePermission(this);

    }

    private void recyclerViewJob() {

        AppUtils.showLog(TAG, "recyclerViewJob");
        if (adapter != null) return; // set up once; reloadFiles() refreshes the data
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 1));
        recyclerView.addItemDecoration(new SpacesItemDecoration(1, 25, false));
        adapter = new ExportedResumeGridAdapter(this, cvListModelArrayList);
        recyclerView.setAdapter(adapter);

    }


    @Override
    public void onListItemClick(int position) {

        try {
            if (Build.VERSION.SDK_INT > 28) {
                PdfViewFragment.newInstance(cvListModelArrayList.get(position).getFileUri(), position).show(getSupportFragmentManager(), "");
                showInterestitialAds();
                return;
            }

            File file = new File(cvListModelArrayList.get(position).getFileUri());
            if (file.exists()) {

                PdfViewFragment.newInstance(cvListModelArrayList.get(position).getFileUri(), position).show(getSupportFragmentManager(), "");
                showInterestitialAds();

            } else {
                AppUtils.showSnackBar(findViewById(android.R.id.content), getResources().getString(R.string.fileHasDeletedMsz), this);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }


    }


    @Override
    public void onRenameIconClicked(final int position, final View view) {

        PopupMenu popupMenu = new PopupMenu(this, view);
        popupMenu.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case R.id.item_rename:
                    renameFeature(position);
                    return true;
                case R.id.item_print:
                    printFeature(position);
                    return true;
                case R.id.item_share:
                    shareEmailFeature(position);
                    return true;
                case R.id.item_delete:
                    onDeleteButtonClicked(position);
                    return true;
            }
            return false;
        });
        popupMenu.inflate(R.menu.popup_menu_exported_act);
        popupMenu.show();

    }

    private void shareEmailFeature(int position) {

        int random = new Random().nextInt(2);
        if (random == 1) {
            AppUtils.shareResumeFileViaExternal(this, cvListModelArrayList.get(position).getFileUri());
        } else {
            AppUtils.emailResumeFileViaExternal(this, cvListModelArrayList.get(position).getFileUri());

        }

    }

    private void printFeature(int position) {
        final String uri = cvListModelArrayList.get(position).getFileUri();
        if (Build.VERSION.SDK_INT <= 28) {
            AppUtils.printFeature(this, uri, "File name");
            return;
        }
        // copy out of MediaStore in the background; the file can be gone (deleted outside the app)
        final android.content.Context app = getApplicationContext();
        Io.run(this, () -> FileUtilsQ.createFileFromContentUri(app, Uri.parse(uri)), file -> {
            if (file == null || !file.exists()) {
                AppUtils.showToast(this, getString(R.string.stringfailedToSaveResume));
                reloadFiles();
                return;
            }
            AppUtils.printFeature(this, file.getPath(), "File name");
        });
    }

    private void renameFeature(int position) {

        try {
            String fileUri, fromFileName, fileNameForEditText;
            fileUri = cvListModelArrayList.get(position).getFileUri();
            if (Build.VERSION.SDK_INT > 28) {
                fromFileName = cvListModelArrayList.get(position).getFileName();
                fileNameForEditText = fromFileName.substring(0, fromFileName.lastIndexOf("."));

            } else {
                fromFileName = fileUri.substring(fileUri.lastIndexOf("/"), fileUri.length());
                fileNameForEditText = fileUri.substring(fileUri.lastIndexOf("/") + 1, fileUri.lastIndexOf("."));

            }


            /** Rename file alert dialog */
            AlertDialog.Builder builder = new AlertDialog.Builder(this);

            LayoutInflater layoutInflater = LayoutInflater.from(this);
            View view = layoutInflater.inflate(R.layout.rename_exported_resume, null);

            final EditText input = view.findViewById(R.id.rename_resume);
            input.setText(fileNameForEditText);
            builder.setView(view);

            builder.setPositiveButton(getResources().getString(R.string.ok), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    String inputName = input.getText().toString() + ".pdf";
                    if (fromFileName.equals(inputName)) return;
                    if (isFileAlreadyExist(inputName)) {
                        AppUtils.showAlertDialog(ExportedResumeActivity.this, getResources().getString(R.string.fileAlreadyExist),
                                getResources().getString(R.string.fileAlreadyExistMsz));
                    } else {
                        renameFileTask(inputName, fromFileName, position, fileUri);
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

        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }

    private boolean isFileAlreadyExist(String inputName) {
        for (int i = 0; i < cvListModelArrayList.size(); i++) {
            if (cvListModelArrayList.get(i).getFileName().equals(inputName)) {
                return true;
            }
        }
        return false;
    }

    /** File Name Validation TODO not so important*/
//    private boolean fileNameValidation(String fileName) {
//        ArrayList<String> fileNameList = new ArrayList<>();
//        for (int i = 0; i < cvListModelArrayList.size(); i++) {
//            String fileNameFromList = cvListModelArrayList.get(i).getFileName();
//            fileNameList.add(fileNameFromList);
//        }
//        return false;
//    }

    /**
     * Rename file task
     */
    private void renameFileTask(String inputName, String fromFileName, int position, String fileUri) {

        if (Build.VERSION.SDK_INT > 28) {
            final android.content.Context app = getApplicationContext();
            Io.run(this, () -> FileUtilsQ.renameFile(app, inputName, fromFileName), val -> {
                if (val != null) {
                    reloadFiles();
                } else {
                    AppUtils.showAlertDialog(ExportedResumeActivity.this, getResources().getString(R.string.fileAlreadyExist),
                            getResources().getString(R.string.fileAlreadyExistMsz));
                }
            });
            return;
        }


        File sdcard = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/" + AppConstants.RESUME_BUILDER_FOLDER);
        File from = new File(sdcard, fromFileName);
        File to = new File(sdcard, inputName);
        if (from.renameTo(to)) {
            cvListModelArrayList.get(position).setFileName(inputName);
            String newFileUri = fileUri.substring(0, fileUri.lastIndexOf("/") + 1) + inputName;
            cvListModelArrayList.get(position).setFileUri(newFileUri);
            adapter.notifyDataSetChanged();
        }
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

            finishActivity();

        }

        return super.onOptionsItemSelected(item);

    }

    private void finishActivity() {

        finish();
        overridePendingTransition(R.anim.trans_right_in, R.anim.trans_right_out);

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finishActivity();
    }

    @Override
    public void onDeleteButtonClicked(int position) {

        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(this,
                R.style.CustomAlertDialogTheme);
        alertDialogBuilder.setTitle(cvListModelArrayList.get(position).getFileName());
        alertDialogBuilder.setMessage(getResources().getString(R.string.deleteFileMessage2));
        alertDialogBuilder.setCancelable(true);
        alertDialogBuilder.setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                if (Build.VERSION.SDK_INT > 28) {
                    final String name = cvListModelArrayList.get(position).getFileName();
                    final android.content.Context app = getApplicationContext();
                    Io.run(ExportedResumeActivity.this, () -> FileUtilsQ.deleteFileUsingDisplayName(app, name), deleted -> reloadFiles());
                    return;
                } else {
                    try {
                        String fileUri = cvListModelArrayList.get(position).getFileUri();

                        File file = new File(fileUri);
                        if (file.exists()) {
                            if (file.delete()) {
                                AppUtils.showLog("", "file Deleted :" + fileUri);
                                cvListModelArrayList.remove(position);
                                adapter.notifyDataSetChanged();
                            } else {
                                AppUtils.showLog("", "file not Deleted :" + fileUri);
                            }
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
                showTextViewMessage();

            }
        });
        alertDialogBuilder.setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.dismiss();
            }
        });
        alertDialogBuilder.show();


    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {

        switch (requestCode) {
            case 1001:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                    AppUtils.showToast(this, getResources().getString(R.string.permissionGranted));
                    setDataToRecyclerView();

                } else {

                    requestForStoragePermission();

                }
                break;
            default:
                super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        }
    }

    private void requestForStoragePermission() {
        Snackbar.make(findViewById(android.R.id.content),
                R.string.enable_storage_permission, Snackbar.LENGTH_LONG).setAction(getResources().getString(R.string.settings), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AppUtils.openRequestPermissionSettingsPage(ExportedResumeActivity.this);
            }
        }).show();
    }

}
