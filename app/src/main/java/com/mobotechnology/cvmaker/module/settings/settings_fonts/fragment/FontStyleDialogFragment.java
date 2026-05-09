package com.mobotechnology.cvmaker.module.settings.settings_fonts.fragment;

import android.app.Dialog;
import android.content.Context;
import android.content.res.AssetManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.module.settings.settings_fonts.adapter.FontListAdapter;
import com.mobotechnology.cvmaker.module.settings.settings_fonts.event.FontListClickEvent;
import com.mobotechnology.cvmaker.module.settings.settings_fonts.model.FontModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import butterknife.BindView;
import butterknife.ButterKnife;

//import android.support.annotation.NonNull;
//import android.support.annotation.Nullable;
//import android.support.v4.app.DialogFragment;
//import android.support.v7.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;


public class FontStyleDialogFragment extends DialogFragment implements FontListClickEvent {

    @BindView(R.id.recyclerView)
    RecyclerView recyclerView;

    Context context;

    List<FontModel> modelList = new ArrayList<>();

    public static FontStyleDialogFragment newInstance() {
        FontStyleDialogFragment fragment = new FontStyleDialogFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        this.context = context;
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            int width = ViewGroup.LayoutParams.MATCH_PARENT;
            int height = ViewGroup.LayoutParams.WRAP_CONTENT;
            assert dialog.getWindow() != null;
            dialog.getWindow().setLayout(width, height);
        }
    }

    private void recyclerViewTask() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getActivity());
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setHasFixedSize(true);
        FontListAdapter sectionAdapter = new FontListAdapter(context, getFontItemDataSource(), getDialog());
        recyclerView.setAdapter(sectionAdapter);
    }

    private List<FontModel> getFontItemDataSource() {

//        modelList.add(new FontModel("Default-Helvetica-Font", "Tap here to change the font style of your resume.", "Default-Helvetica-Font.ttf"));
//        modelList.add(new FontModel("AlexBrush-Font", "Tap here to change the font style of your resume.", "AlexBrush-Font.ttf"));
//        modelList.add(new FontModel("Arial-Font", "Tap here to change the font style of your resume.", "Arial-Font.ttf"));
//        modelList.add(new FontModel("Sary-Soft-Light-Font", "Tap here to change the font style of your resume.", "Sary-Soft-Light-Font.otf"));
//        modelList.add(new FontModel("Cambria-Font", "Tap here to change the font style of your resume.", "Cambria-Font.ttf"));
//        modelList.add(new FontModel("Calibri-Font", "Tap here to change the font style of your resume.", "Calibri-Font.ttf"));
//        modelList.add(new FontModel("Didot-Font", "Tap here to change the font style of your resume.", "Didot-Font.ttf"));
//        modelList.add(new FontModel("Georgia-Font", "Tap here to change the font style of your resume.", "Georgia-Font.ttf"));
//        modelList.add(new FontModel("Normal-Regular-Font", "Tap here to change the font style of your resume.", "Normal-Regular-Font.otf"));
//        modelList.add(new FontModel("Subjectivity-Medium-Font", "Tap here to change the font style of your resume.", "Subjectivity-Medium-Font.otf"));
//        modelList.add(new FontModel("Times-New-Roman-Font", "Tap here to change the font style of your resume.", "Times-New-Roman-Font.ttf"));
//        modelList.add(new FontModel("Trebuchet-MS-Font", "Tap here to change the font style of your resume.", "Trebuchet-MS-Font.ttf"));
//        modelList.add(new FontModel("Verdana-Font", "Tap here to change the font style of your resume.", "Verdana-Font.ttf"));

        if (getActivity() != null) {
//            modelList.add(new FontModel("Default", getResources().getString(R.string.change_font)
//                    , ""));
            AssetManager assetManager = getActivity().getAssets();
            try {
//                for (String fileName : assetManager.list("")) {
                for (String fileName : assetManager.list("fonts")) {
                    if (fileName.contains(".ttf")) {

                        String[] array = fileName.split(".ttf");
                        String fileFirstName = array[0];
                        modelList.add(new FontModel(fileFirstName, getResources().getString(R.string.change_font)
                                , "fonts/" + fileName));

                    } else if (fileName.contains(".otf")) {

                        String[] array = fileName.split(".otf");
                        String fileFirstName = array[0];
                        modelList.add(new FontModel(fileFirstName, getResources().getString(R.string.change_font)
                                , "fonts/" + fileName));

                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }


        return modelList;
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        Objects.requireNonNull(Objects.requireNonNull(getDialog()).getWindow()).requestFeature(Window.FEATURE_NO_TITLE);
        View view = inflater.inflate(R.layout.fragment_font_style_dialog, container, false);
        ButterKnife.bind(this, view);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view,  Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        recyclerViewTask();
    }

    @Override
    public void onFontSelectedAt(FontModel fontModel) {

        AppUtils.showToast(getActivity(), fontModel.getMessage());

    }
}
