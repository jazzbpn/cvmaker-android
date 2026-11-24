package com.mobotechnology.cvmaker.module.other.exported_resume.fragment;


import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.FileUtilsQ;
import com.mobotechnology.cvmaker.app_utils.Io;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.module.other.exported_resume.listener.OnDeletePDFButtonClicked;
import com.mobotechnology.cvmaker.templates.model_utils.CvUtils;
import com.mobotechnology.cvmaker.templates.model_utils.PDFImageModel;
import com.ortiz.touchview.TouchImageView;

import java.io.File;
import java.util.Objects;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

//import android.support.annotation.NonNull;
//import android.support.annotation.Nullable;
//import android.support.v4.app.DialogFragment;
//import android.support.v4.app.Fragment;
//import android.support.v7.app.AlertDialog;
//import androidx.cardview.widget.CardView;

/**
 * A simple {@link androidx.fragment.app.Fragment} subclass.
 */
public class PdfViewFragment extends DialogFragment
//        implements OnErrorListener, OnPageErrorListener
{

    private static final String TAG = PdfViewFragment.class.getSimpleName();

//    @BindView(R.id.pdfView)
//    PDFView pdfView;

    @BindView(R.id.pdfView)
    TouchImageView pdfView;

    @BindView(R.id.close)
    CardView close;

    @BindView(R.id.share)
    FloatingActionButton share;

    @BindView(R.id.print)
    FloatingActionButton print;

    @BindView(R.id.email)
    FloatingActionButton email;

    @BindView(R.id.delete)
    FloatingActionButton delete;

    private OnDeletePDFButtonClicked onDeletePDFButtonClicked;

    public static PdfViewFragment newInstance(String fileUri, Integer position) {
        PdfViewFragment fragment = new PdfViewFragment();
        Bundle args = new Bundle();
        args.putInt("position", position);
        args.putString(AppConstants.EXPORTED_FILE_URI, fileUri);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        onDeletePDFButtonClicked = (OnDeletePDFButtonClicked) context;
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            int width = ViewGroup.LayoutParams.MATCH_PARENT;
            int height = ViewGroup.LayoutParams.WRAP_CONTENT;
            dialog.getWindow().setLayout(width, height);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        Objects.requireNonNull(Objects.requireNonNull(getDialog()).getWindow()).requestFeature(Window.FEATURE_NO_TITLE);
        Objects.requireNonNull(getDialog().getWindow()).setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        View view = inflater.inflate(R.layout.fragment_pdf_view, container, false);
        ButterKnife.bind(this, view);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        /** Print feature will not work before SDK_INT 19*/
        if (Build.VERSION.SDK_INT <= 18) {
            print.setVisibility(View.GONE);
        }
//        pdfView.fromUri(getFileUri()).onError(this).onPageError(this).spacing(5).load();

        final String uri = getArguments() == null ? null : getArguments().getString(AppConstants.EXPORTED_FILE_URI);
        if (uri == null || getActivity() == null) return;
        AppUtils.showToast2(getActivity(), getString(R.string.loading));
        // copy + render off the main thread (this used to block the UI and run out of memory)
        final android.content.Context app = requireContext().getApplicationContext();
        Io.run(requireActivity(), () -> {
            File file = Build.VERSION.SDK_INT > 28 ? FileUtilsQ.createFileFromContentUri(app, Uri.parse(uri)) : new File(uri);
            return CvUtils.pdfToBitmap(app, file);
        }, model -> {
            if (!isAdded() || pdfView == null || model == null || !model.isNotNull()) return;
            pdfView.setImageBitmap(model.getBitmap());
        });

    }


    private Uri getFileUri() {

        String uri = getArguments().getString(AppConstants.EXPORTED_FILE_URI);
        if (Build.VERSION.SDK_INT > 28) {
            return Uri.parse(uri);
        }
        return Uri.fromFile(new File(uri));

    }

    @OnClick(R.id.close)
    public void close(View view) {

        getDialog().dismiss();

    }

    @OnClick(R.id.share)
    public void onShareViewClick(View view) {

        AppUtils.shareResumeFileViaExternal(getActivity(), getArguments().getString(AppConstants.EXPORTED_FILE_URI));

    }

    @OnClick(R.id.print)
    public void onPrintViewClick(View view) {

        final String val = getArguments() == null ? null : getArguments().getString(AppConstants.EXPORTED_FILE_URI);
        if (val == null || getActivity() == null) return;
        if (Build.VERSION.SDK_INT <= 28) {
            AppUtils.printFeature(getActivity(), val, "File name");
            return;
        }
        final android.content.Context app = requireContext().getApplicationContext();
        Io.run(requireActivity(), () -> FileUtilsQ.createFileFromContentUri(app, Uri.parse(val)), file -> {
            if (!isAdded()) return;
            if (file == null || !file.exists()) {
                AppUtils.showToast(getActivity(), getString(R.string.stringfailedToSaveResume));
                return;
            }
            AppUtils.printFeature(getActivity(), file.getPath(), "File name");
        });

    }

    @OnClick(R.id.email)
    public void onEmailViewClick(View view) {

        AppUtils.emailResumeFileViaExternal(getActivity(), getArguments().getString(AppConstants.EXPORTED_FILE_URI));

    }

    @OnClick(R.id.delete)
    public void onDeleteViewClick(View view) {

        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(getActivity(),
                R.style.CustomAlertDialogTheme);
        alertDialogBuilder.setTitle(getResources().getString(R.string.deleteResume));
        alertDialogBuilder.setMessage(getResources().getString(R.string.deleteFileMessage2));
        alertDialogBuilder.setCancelable(true);
        alertDialogBuilder.setPositiveButton(getResources().getString(R.string.yes), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                onDeletePDFButtonClicked.onDeleteButtonClicked(getArguments().getInt("position"));
                getDialog().dismiss();
            }
        });
        alertDialogBuilder.setNegativeButton(getResources().getString(R.string.no), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        alertDialogBuilder.show();

    }

//    @Override
//    public void onError(Throwable t) {
//        AppUtils.showLog(TAG, "");
//    }
//
//    @Override
//    public void onPageError(int page, Throwable t) {
//        AppUtils.showLog(TAG, "");
//    }

}
