package com.mobotechnology.cvmaker.module.letters.letter_grid.fragment;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.DialogFragment;
import androidx.viewpager.widget.ViewPager;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.module.letters.letter_grid.adapter.LetterPagerAdapter;
import com.mobotechnology.cvmaker.module.letters.letter_grid.listener.PagerSelection;
import com.mobotechnology.cvmaker.module.letters.letter_grid.model.LetterListModel;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Objects;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

//import android.support.annotation.NonNull;
//import android.support.annotation.Nullable;
//import android.support.v4.app.DialogFragment;
//import androidx.viewpager.widget.ViewPager;
//import androidx.cardview.widget.CardView;


public class PagerFragment extends DialogFragment {

    private PagerSelection pagerSelection;

    @BindView(R.id.cancel)
    CardView cancel;

    @BindView(R.id.select)
    CardView select;

    @BindView(R.id.view_pager)
    ViewPager viewPager;

    private LetterPagerAdapter adapter;
    private Context context;
    private int SELECTED_PAGE = 0;

    private static final String SERIALIZABLE_ARRAY_MODEL_KEY = "SERIALIZABLE_ARRAY_MODEL_KEY";

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        this.context = context;
        pagerSelection = (PagerSelection) context;
    }

    public static PagerFragment newInstance(Serializable serializeObj, int itemPosition) {
        PagerFragment fragment = new PagerFragment();
        Bundle args = new Bundle();
        args.putInt("ITEM_POSITION", itemPosition);
        args.putSerializable(SERIALIZABLE_ARRAY_MODEL_KEY, serializeObj);
        fragment.setArguments(args);
        return fragment;
    }

    private ArrayList<LetterListModel> getArrayFromSerializeObject() {

        return (ArrayList<LetterListModel>) getArguments().getSerializable(SERIALIZABLE_ARRAY_MODEL_KEY);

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
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        Objects.requireNonNull(Objects.requireNonNull(getDialog()).getWindow()).requestFeature(Window.FEATURE_NO_TITLE);
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_pager, container, false);
        ButterKnife.bind(this, view);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view,  Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new LetterPagerAdapter(context, getArrayFromSerializeObject());
        viewPager.setAdapter(adapter);
        int itemPosition = getArguments().getInt("ITEM_POSITION");
        viewPager.setCurrentItem(itemPosition);
        SELECTED_PAGE = itemPosition;
        setUpPagerListener();

    }

    private void setUpPagerListener() {

        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int i, float v, int i1) {

            }

            @Override
            public void onPageSelected(int i) {
                SELECTED_PAGE = i;
            }

            @Override
            public void onPageScrollStateChanged(int i) {

            }
        });

    }

    @OnClick(R.id.cancel)
    public void cancel(View view) {

        getDialog().dismiss();

    }


    @OnClick(R.id.select)
    public void onSelectButtonClick(View view) {

        pagerSelection.onTemplateSelected(SELECTED_PAGE, getArrayFromSerializeObject().get(SELECTED_PAGE));

    }
}
