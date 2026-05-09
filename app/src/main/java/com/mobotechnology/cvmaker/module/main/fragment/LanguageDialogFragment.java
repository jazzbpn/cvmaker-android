package com.mobotechnology.cvmaker.module.main.fragment;

import android.app.Dialog;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

import com.mobotechnology.cvmaker.R;

import java.util.Objects;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

//import android.support.annotation.NonNull;
//import android.support.annotation.Nullable;
//import android.support.v4.app.DialogFragment;


public class LanguageDialogFragment extends DialogFragment {

    @BindView(R.id.tv_okey)
    TextView tv_okey;

    @BindView(R.id.tv_change_language)
    TextView tv_change_language;

    @BindView(R.id.text_view)
    TextView supportedLang;

    public static LanguageDialogFragment newInstance() {
        LanguageDialogFragment fragment = new LanguageDialogFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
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


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        Objects.requireNonNull(Objects.requireNonNull(getDialog()).getWindow()).requestFeature(Window.FEATURE_NO_TITLE);
        View view = inflater.inflate(R.layout.fragment_language_dialog, container, false);
        ButterKnife.bind(this, view);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        supportedLang.setMovementMethod(new ScrollingMovementMethod());
    }

    @OnClick(R.id.tv_okey)
    public void onOkeyButtonClick() {

        getDialog().dismiss();

    }

    @OnClick(R.id.tv_change_language)
    public void onChangeLanguageButtonClick() {

//        LanguageUtils.showLanguageDialog(getActivity());
        getDialog().dismiss();

    }
}
