package com.mobotechnology.cvmaker.module.letters.preview.utils;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.SeekBar;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatCheckBox;
import androidx.appcompat.widget.AppCompatSeekBar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.LanguageUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.module.form.signature.UserSignatureActivity;
import com.mobotechnology.cvmaker.module.letters.constants.LetterConstants;
import com.mobotechnology.cvmaker.module.resume_home.resume_preview.event.ChooseFontViewClickEvent;
import com.mobotechnology.cvmaker.module.resume_home.resume_preview.utils.CheckBoxChangedWatcher;
import com.mobotechnology.cvmaker.module.settings.settings_fonts.model.FontModel;
import com.mobotechnology.cvmaker.module.settings.settings_fonts.utils.SettingConstants;

//import com.google.android.material.navigation.NavigationView;
//import android.support.v4.content.ContextCompat;
//import android.support.v4.widget.DrawerLayout;
//import android.support.v7.app.AlertDialog;
//import androidx.appcompat.widget.AppCompatCheckBox;
//import androidx.appcompat.widget.AppCompatSeekBar;

public class NavDrawerTaskLetter implements SeekBar.OnSeekBarChangeListener, View.OnTouchListener {

    private Context context;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;

    private ImageView imageViewDone;
    private ImageView imageViewUndo;
    private Button chooseFontStyle;
    private Button addOrChangeSignature;

    private AppCompatCheckBox cbMultiPage;
    private AppCompatCheckBox cbLetterSignature;
    private AppCompatSeekBar seekBarDescFontSize;
    private AppCompatSeekBar seekBarPageMargin;

    private static int defaultProgress = 50;
    private ChooseFontViewClickEvent clickEvent;

    public NavDrawerTaskLetter(Context context, DrawerLayout drawerLayout, NavigationView navigationView) {
        this.context = context;
        this.drawerLayout = drawerLayout;
        this.navigationView = navigationView;
        clickEvent = (ChooseFontViewClickEvent) context;
        getViewAndInitAccordingly();
    }


    private void getViewAndInitAccordingly() {

        imageViewUndo = navigationView.findViewById(R.id.undo);
//        imageViewUndo.setColorFilter(ContextCompat.getColor(context, R.color.accent), android.graphics.PorterDuff.Mode.MULTIPLY);
        imageViewUndo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onClearPreferenceClicked();

            }
        });

        imageViewDone = navigationView.findViewById(R.id.done);
//        imageViewDone.setColorFilter(ContextCompat.getColor(context, R.color.accent), android.graphics.PorterDuff.Mode.MULTIPLY);
        imageViewDone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawerLayout.closeDrawer(GravityCompat.END);

            }
        });


        chooseFontStyle = navigationView.findViewById(R.id.chooseFontStyle);
        try {
            chooseFontStyle.setTypeface(getSelectedFontTypeface());
            chooseFontStyle.setVisibility(LanguageUtils.checkIfFontIsEnglish(context) ? View.VISIBLE : View.GONE);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        chooseFontStyle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                clickEvent.onChooseFontClicked(v);

            }
        });

        addOrChangeSignature = navigationView.findViewById(R.id.addOrChangeSignature);
        addOrChangeSignature.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                navigateSignatureActivity(context);
                AppUtils.saveDataInPreferences(context, AppConstants.IS_LETTER_SETTINGS_CHANGED, true + "");

            }
        });

        cbMultiPage = navigationView.findViewById(R.id.enableMultiPage);
        cbLetterSignature = navigationView.findViewById(R.id.enableLetterSignature);
        checkBoxListener();

        seekBarDescFontSize = navigationView.findViewById(R.id.seekBarDescFontSize);
        seekBarPageMargin = navigationView.findViewById(R.id.seekBarPageMargin);
        seekBarListener();


    }

    private void navigateSignatureActivity(Context context) {

        Intent userSignIntent = new Intent(context, UserSignatureActivity.class);
        userSignIntent.putExtra(LetterConstants.NAVIGATE_FROM_OTHER_ACTIVITY, "true");
        context.startActivity(userSignIntent);

    }

    private void checkBoxListener() {

        new CheckBoxChangedWatcher()
                .registerView(cbLetterSignature, AppConstants.SIGNATURE_LETTER_ENABLED)
                .registerView(cbMultiPage, AppConstants.SINGLE_PAGE_LETTER_ENABLED)
                .setCallback(new CheckBoxChangedWatcher.WatcherInstance() {
                    @Override
                    public void onCheckedChanged(String viewKey, CompoundButton buttonView, boolean isChecked) {

                        AppUtils.saveDataInPreferences(context, viewKey, isChecked + "");
                        AppUtils.saveDataInPreferences(context, AppConstants.IS_LETTER_SETTINGS_CHANGED, true + "");

                    }
                });

        settingUpSavedCheckboxPrefs();

    }

    private void settingUpSavedCheckboxPrefs() {

        cbLetterSignature.setChecked(Boolean.parseBoolean(AppUtils.getDataFromPreferences(context,
                AppConstants.SIGNATURE_LETTER_ENABLED)));
        cbMultiPage.setChecked(Boolean.parseBoolean(AppUtils.getDataFromPreferences(context,
                AppConstants.SINGLE_PAGE_LETTER_ENABLED)));

    }

    private void settingUpSavedSeekbarPrefsValue() {

        String fontSizeDesc = AppUtils.getDataFromPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_DESC_PROGRESS);
        if (!fontSizeDesc.isEmpty()) {
            seekBarDescFontSize.setProgress(Integer.parseInt(fontSizeDesc));
        } else {
            seekBarDescFontSize.setProgress(defaultProgress);
        }

        String pageMargin = AppUtils.getDataFromPreferences(context, SettingConstants.SEEK_BAR_PAGE_MARGIN_LETTER);
        if (!pageMargin.isEmpty()) {
            seekBarPageMargin.setProgress(Integer.parseInt(pageMargin));
        } else {
            seekBarPageMargin.setProgress(0);
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private void seekBarListener() {

        seekBarDescFontSize.setOnSeekBarChangeListener(this);
        seekBarPageMargin.setOnSeekBarChangeListener(this);

        /** Handling slide with nav-drawer view issue */
        seekBarDescFontSize.setOnTouchListener(this);
        seekBarPageMargin.setOnTouchListener(this);

        settingUpSavedSeekbarPrefsValue();

    }


    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {

    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {

    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {

        AppUtils.saveDataInPreferences(context, AppConstants.IS_LETTER_SETTINGS_CHANGED, true + "");

        String seekBarValue = String.valueOf(seekBar.getProgress());

        if (seekBar.getId() == R.id.seekBarDescFontSize) {

            int progress = seekBar.getProgress();
            progress = progress - defaultProgress;

            double doubleValue = progress / 8;

            AppUtils.saveDataInPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_DESC, "" + doubleValue);
            AppUtils.saveDataInPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_DESC_PROGRESS, "" + seekBarValue);

        } else if (seekBar.getId() == R.id.seekBarPageMargin) {

            int progress = seekBar.getProgress();
            AppUtils.saveDataInPreferences(context, SettingConstants.SEEK_BAR_PAGE_MARGIN_LETTER, "" + progress);


        }


    }

    /**
     * Handling slide with nav-drawer view issue
     */
    @Override
    public boolean onTouch(View v, MotionEvent event) {
        int action = event.getAction();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                // Disallow Drawer to intercept touch events.
                v.getParent().requestDisallowInterceptTouchEvent(true);
                break;

            case MotionEvent.ACTION_UP:
                // Allow Drawer to intercept touch events.
                v.getParent().requestDisallowInterceptTouchEvent(false);
                break;
        }

        v.onTouchEvent(event);
        return true;
    }


    private void removeSeekBarChanges() {

        seekBarDescFontSize.setProgress(defaultProgress);
        AppUtils.removeSingleSharedPreference(context, SettingConstants.SEEK_BAR_FONT_SIZE_DESC);
        AppUtils.removeSingleSharedPreference(context, SettingConstants.SEEK_BAR_FONT_SIZE_DESC_PROGRESS);
        AppUtils.removeSingleSharedPreference(context, SettingConstants.SEEK_BAR_PAGE_MARGIN_LETTER);

    }

    private void removeFontStylePreference() {

        AppUtils.removeSingleSharedPreference(context, AppConstants.SELECTED_FONT_STYLE);

    }


    private void removeCheckboxChanges() {

        AppUtils.removeSingleSharedPreference(context, AppConstants.SIGNATURE_LETTER_ENABLED);
        AppUtils.removeSingleSharedPreference(context, AppConstants.SINGLE_PAGE_LETTER_ENABLED);

    }

    private void onClearPreferenceClicked() {

        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context,
                R.style.CustomAlertDialogTheme);
        alertDialogBuilder.setTitle(context.getResources().getString(R.string.alert) + "!!");
        alertDialogBuilder.setMessage(context.getResources().getString(R.string.clear_prefs_message2));
        alertDialogBuilder.setCancelable(true);
        alertDialogBuilder.setPositiveButton(context.getResources().getString(R.string.ok), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                removeSeekBarChanges();
                removeCheckboxChanges();
                removeFontStylePreference();

                AppUtils.saveDataInPreferences(context, AppConstants.IS_LETTER_SETTINGS_CHANGED, true + "");
                getViewAndInitAccordingly();

            }
        });
        alertDialogBuilder.show();

    }


    public void onFontSelected(FontModel fontModel) {

//        AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_FONT_STYLE, "/assets/" + fontModel.getFontStyle());
        LanguageUtils.saveSelectedFontTTF(context, fontModel.getFontStyle());
        AppUtils.saveDataInPreferences(context, AppConstants.IS_LETTER_SETTINGS_CHANGED, true + "");
        try {

            Typeface font = Typeface.createFromAsset(context.getAssets(), fontModel.getFontStyle());
            chooseFontStyle.setTypeface(font);

        } catch (Exception ex) {
            ex.printStackTrace();
        }
        AppUtils.showToast(context, context.getResources().getString(R.string.font_selected));

    }

    private Typeface getSelectedFontTypeface() {

        String fontName = AppUtils.getDataFromPreferences(context, AppConstants.SELECTED_FONT_STYLE);
        try {
            fontName = fontName.replace("/assets/", "");
            if (fontName.isEmpty()) {
                return Typeface.DEFAULT;
            } else {
                return Typeface.createFromAsset(context.getAssets(), fontName);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;

    }

    public void refreshCheckboxIfEnabledOrDisabled(){

        Boolean value = Boolean.parseBoolean(AppUtils.getDataFromPreferences(context, AppConstants.SIGNATURE_LETTER_ENABLED));
        if(value){
            cbLetterSignature.setChecked(true);
        }else {
            cbLetterSignature.setChecked(false);
        }

    }
}
