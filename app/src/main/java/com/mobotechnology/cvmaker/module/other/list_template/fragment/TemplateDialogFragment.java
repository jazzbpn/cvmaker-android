package com.mobotechnology.cvmaker.module.other.list_template.fragment;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_analytics.FirebaseUserAnalytics;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.SkuUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.view_utils.BitmapUtils;
import com.mobotechnology.cvmaker.module.other.list_template.event_bus.TemplateSelection;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.utils.SkuConstants;

import java.util.Objects;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

//import android.support.annotation.NonNull;
//import android.support.annotation.Nullable;
//import android.support.v4.app.DialogFragment;


public class TemplateDialogFragment extends DialogFragment {

    private static final String TEMPLATE_IMAGE_ID = "template_image_id";
    private static final String TEMPLATE_SKU_NAME = "template_sku_name";

    @BindView(R.id.close)
    ImageView close;

    @BindView(R.id.templateView)
    ImageView templateView;

    @BindView(R.id.paidStatus)
    TextView templatePaidStatus;

    private TemplateSelection templateSelection;

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        templateSelection = (TemplateSelection) context;
    }

    public static TemplateDialogFragment newInstance(Integer templateImageId, String skuName) {
        TemplateDialogFragment fragment = new TemplateDialogFragment();
        Bundle args = new Bundle();
        args.putInt(TEMPLATE_IMAGE_ID, templateImageId);
        args.putString(TEMPLATE_SKU_NAME, skuName);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            int width = ViewGroup.LayoutParams.MATCH_PARENT;
            int height = ViewGroup.LayoutParams.MATCH_PARENT;
            assert dialog.getWindow() != null;
            dialog.getWindow().setLayout(width, height);
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        Objects.requireNonNull(Objects.requireNonNull(getDialog()).getWindow()).requestFeature(Window.FEATURE_NO_TITLE);
        View view = inflater.inflate(R.layout.fragment_template_dialog, container, false);
        ButterKnife.bind(this, view);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view,  Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        try {

            templateView.setImageBitmap(BitmapUtils.decodeSampledBitmapFromResource(getResources(),
                    getArguments().getInt(TEMPLATE_IMAGE_ID), 1653, 2672
            ));


            if (getArguments().getString(TEMPLATE_SKU_NAME).equals(SkuConstants.sku_free_1) ||
                    getArguments().getString(TEMPLATE_SKU_NAME).equals(SkuConstants.sku_free_2) ||
                    getArguments().getString(TEMPLATE_SKU_NAME).equals(SkuConstants.sku_free_3) ||
                    getArguments().getString(TEMPLATE_SKU_NAME).equals(SkuConstants.sku_free_4) ||
                    getArguments().getString(TEMPLATE_SKU_NAME).equals(SkuConstants.sku_free_5) ||
                    getArguments().getString(TEMPLATE_SKU_NAME).equals(SkuConstants.sku_free_6) ||
                    getArguments().getString(TEMPLATE_SKU_NAME).equals(SkuConstants.sku_free_7) ||
                    getArguments().getString(TEMPLATE_SKU_NAME).equals(SkuConstants.sku_free_8) ||
                    getArguments().getString(TEMPLATE_SKU_NAME).equals(SkuConstants.sku_free_9) ||
                    getArguments().getString(TEMPLATE_SKU_NAME).equals(SkuConstants.sku_free_10)
                    ) {

//                templatePaidStatus.setText(getActivity().getResources().getString(R.string.free));
                templatePaidStatus.setText(getActivity().getResources().getString(R.string.select));

            } else {
                if (SkuUtils.checkIfTemplateIsAlreadyBought(getActivity())) {

                    templatePaidStatus.setText(getActivity().getResources().getString(R.string.select));

                } else {

                    if (AppUtils.isCountryPoor(getActivity())) {
                        templatePaidStatus.setText(getActivity().getResources().getString(R.string.select));
                    } else {
                        templatePaidStatus.setText(getActivity().getResources().getString(R.string.try_now));
                    }

                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }


    @OnClick(R.id.close)
    public void close(View view) {

        logSelectedEventToFirebase();

        getDialog().dismiss();
        templateSelection.onTemplateSelected();

    }

    /**
     * Selected sku Event to firebase
     */
    private void logSelectedEventToFirebase() {
        String selectedSKU = AppUtils.getDataFromPreferences(getActivity(), AppConstants.SELECTED_SKU_NAME);
        FirebaseUserAnalytics.logFirebaseEvent(FirebaseAnalytics.Event.VIEW_ITEM, selectedSKU);
    }

    @OnClick(R.id.paidStatus)
    public void onClickPaidStatus(View view) {

        logSelectedEventToFirebase();

        getDialog().dismiss();
        templateSelection.onTemplateSelected();


    }

    @OnClick(R.id.cancel)
    public void onCancelButtonClick(View view) {

        getDialog().dismiss();

    }
}
