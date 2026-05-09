package com.mobotechnology.cvmaker.module.resume_home.resume_preview.utils;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Typeface;
import android.text.Editable;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.SeekBar;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatCheckBox;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatSeekBar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.LanguageUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.module.resume_home.resume_preview.event.ChooseFontViewClickEvent;
import com.mobotechnology.cvmaker.module.settings.ResumeSettingsPreferences;
import com.mobotechnology.cvmaker.module.settings.settings_fonts.model.FontModel;
import com.mobotechnology.cvmaker.module.settings.settings_fonts.utils.SettingConstants;
import com.mobotechnology.cvmaker.templates.model_utils.ResumeConstants;

//import com.google.android.material.navigation.NavigationView;
//import android.support.v4.content.ContextCompat;
//import android.support.v4.widget.DrawerLayout;
//import android.support.v7.app.AlertDialog;
//import androidx.appcompat.widget.AppCompatCheckBox;
//import androidx.appcompat.widget.AppCompatEditText;
//import androidx.appcompat.widget.AppCompatSeekBar;

public class NavDrawerTaskResume implements SeekBar.OnSeekBarChangeListener, View.OnTouchListener {

    private Context context;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;

    private ImageView imageViewDone;
    private ImageView imageViewUndo;
    private Button chooseFontStyle;

    private AppCompatCheckBox cbSinglePage;
    private AppCompatCheckBox cbCoverLetter;
    private AppCompatCheckBox cbSignature;
    private AppCompatCheckBox cbLetterSignature;

    private AppCompatSeekBar seekBarPageMargin;
    private AppCompatSeekBar seekBarAllFontSize;
    private AppCompatSeekBar seekBarNameFontSize;
    private AppCompatSeekBar seekBarTitleFontSize;
    private AppCompatSeekBar seekBarSubTitleFontSize;
    private AppCompatSeekBar seekBarProfessionFontSize;
    private AppCompatSeekBar seekBarDescFontSize;

    private AppCompatEditText aboutMe;
    private AppCompatEditText contactMe;
    private AppCompatEditText education;
    private AppCompatEditText experience;
    private AppCompatEditText projects;
    private AppCompatEditText skills;
    private AppCompatEditText interest;
    private AppCompatEditText languages;
    private AppCompatEditText awards;
    private AppCompatEditText references;
    private AppCompatEditText socialProfile;
    private AppCompatEditText address;
    private AppCompatEditText detailInfo;
    private AppCompatEditText birthData;
    private AppCompatEditText summary;
    private AppCompatEditText others;
    private AppCompatEditText otherInfo;

    private AppCompatEditText dateSeparator;
    private AppCompatEditText titleSeparator;

    private static int defaultProgress = 50;
    private ChooseFontViewClickEvent clickEvent;

    public NavDrawerTaskResume(Context context, DrawerLayout drawerLayout, NavigationView navigationView) {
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
                // todo 1. if module not installed, install it
                // todo 2. and show the font from assets
                // todo else case is todoFunc()

            }
        });

        cbSinglePage = navigationView.findViewById(R.id.enableSinglePage);
        cbCoverLetter = navigationView.findViewById(R.id.enableCoverLetter);
        cbSignature = navigationView.findViewById(R.id.enableSignature);
        cbLetterSignature = navigationView.findViewById(R.id.enableLetterSignature);
        checkBoxListener();

        seekBarPageMargin = navigationView.findViewById(R.id.seekBarPageMargin);


        seekBarAllFontSize = navigationView.findViewById(R.id.seekBarAllFontSize);
        seekBarNameFontSize = navigationView.findViewById(R.id.seekBarNameFontSize);
        seekBarTitleFontSize = navigationView.findViewById(R.id.seekBarTitleFontSize);
        seekBarSubTitleFontSize = navigationView.findViewById(R.id.seekBarSubTitleFontSize);
        seekBarProfessionFontSize = navigationView.findViewById(R.id.seekBarProfessionFontSize);
        seekBarDescFontSize = navigationView.findViewById(R.id.seekBarDescFontSize);
        seekBarListener();

        aboutMe = navigationView.findViewById(R.id.aboutMe);
        contactMe = navigationView.findViewById(R.id.contactMe);
        education = navigationView.findViewById(R.id.education);
        experience = navigationView.findViewById(R.id.experience);
        projects = navigationView.findViewById(R.id.projects);
        skills = navigationView.findViewById(R.id.skills);
        interest = navigationView.findViewById(R.id.interest);
        languages = navigationView.findViewById(R.id.languages);
        awards = navigationView.findViewById(R.id.awards);
        references = navigationView.findViewById(R.id.references);
        socialProfile = navigationView.findViewById(R.id.socialProfile);
        address = navigationView.findViewById(R.id.address);
        detailInfo = navigationView.findViewById(R.id.detailInfo);
        birthData = navigationView.findViewById(R.id.birthData);
        summary = navigationView.findViewById(R.id.summary);
        others = navigationView.findViewById(R.id.others);
        otherInfo = navigationView.findViewById(R.id.otherInfo);

        dateSeparator = navigationView.findViewById(R.id.dateSeparator);
        titleSeparator = navigationView.findViewById(R.id.titleSeparator);
        saveDataEditTextListener();

    }

    private void checkBoxListener() {

        new CheckBoxChangedWatcher()
                .registerView(cbCoverLetter, AppConstants.COVER_LETTER_SECTION_ENABLED)
                .registerView(cbSignature, AppConstants.SIGNATURE_RESUME_ENABLED)
                .registerView(cbLetterSignature, AppConstants.SIGNATURE_LETTER_ENABLED)
                .registerView(cbSinglePage, AppConstants.SINGLE_PAGE_RESUME_ENABLED)
                .setCallback(new CheckBoxChangedWatcher.WatcherInstance() {
                    @Override
                    public void onCheckedChanged(String viewKey, CompoundButton buttonView, boolean isChecked) {

                        AppUtils.saveDataInPreferences(context, viewKey, isChecked + "");
                        AppUtils.saveDataInPreferences(context, AppConstants.IS_RESUME_SETTINGS_CHANGED, true + "");

                        if (viewKey.equals(AppConstants.SIGNATURE_LETTER_ENABLED) && isChecked) {
                            if (!cbCoverLetter.isChecked()) {
                                cbCoverLetter.setChecked(true);
                            }
                        }

                    }
                });

        settingUpSavedCheckboxPrefs();

    }

    private void settingUpSavedCheckboxPrefs() {

        cbCoverLetter.setChecked(Boolean.parseBoolean(AppUtils.getDataFromPreferences(context,
                AppConstants.COVER_LETTER_SECTION_ENABLED)));
        cbSignature.setChecked(Boolean.parseBoolean(AppUtils.getDataFromPreferences(context,
                AppConstants.SIGNATURE_RESUME_ENABLED)));
        cbLetterSignature.setChecked(Boolean.parseBoolean(AppUtils.getDataFromPreferences(context,
                AppConstants.SIGNATURE_LETTER_ENABLED)));
        cbSinglePage.setChecked(Boolean.parseBoolean(AppUtils.getDataFromPreferences(context,
                AppConstants.SINGLE_PAGE_RESUME_ENABLED)));

    }

    private void settingUpSavedSeekbarPrefsValue() {

        // TODO later
//        String pageMargin = AppUtils.getDataFromPreferences(this, SettingConstants.SEEK_BAR_PAGE_MARGIN);
//        if (!pageMargin.isEmpty()) {
//            seekBarPageMargin.setProgress(Integer.parseInt(pageMargin));
//        }

        String pageMargin = AppUtils.getDataFromPreferences(context, SettingConstants.SEEK_BAR_PAGE_MARGIN);
        if (!pageMargin.isEmpty()) {
            seekBarPageMargin.setProgress(Integer.parseInt(pageMargin));
        } else {
            seekBarPageMargin.setProgress(0);
        }

        String fontSize = AppUtils.getDataFromPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_PROGRESS);
        if (!fontSize.isEmpty()) {
            seekBarAllFontSize.setProgress(Integer.parseInt(fontSize));
        } else {
            seekBarAllFontSize.setProgress(defaultProgress);
        }

        String fontSizeName = AppUtils.getDataFromPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_NAME_PROGRESS);
        if (!fontSizeName.isEmpty()) {
            seekBarNameFontSize.setProgress(Integer.parseInt(fontSizeName));
        } else {
            seekBarNameFontSize.setProgress(defaultProgress);
        }

        String fontSizeTitle = AppUtils.getDataFromPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_TITLE_PROGRESS);
        if (!fontSizeTitle.isEmpty()) {
            seekBarTitleFontSize.setProgress(Integer.parseInt(fontSizeTitle));
        } else {
            seekBarTitleFontSize.setProgress(defaultProgress);
        }

        String fontSizeSubTitle = AppUtils.getDataFromPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_SUB_TITLE_PROGRESS);
        if (!fontSizeSubTitle.isEmpty()) {
            seekBarSubTitleFontSize.setProgress(Integer.parseInt(fontSizeSubTitle));
        } else {
            seekBarSubTitleFontSize.setProgress(defaultProgress);
        }

        String fontSizeProfession = AppUtils.getDataFromPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_PROFESSION_PROGRESS);
        if (!fontSizeProfession.isEmpty()) {
            seekBarProfessionFontSize.setProgress(Integer.parseInt(fontSizeProfession));
        } else {
            seekBarProfessionFontSize.setProgress(defaultProgress);
        }

        String fontSizeDesc = AppUtils.getDataFromPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_DESC_PROGRESS);
        if (!fontSizeDesc.isEmpty()) {
            seekBarDescFontSize.setProgress(Integer.parseInt(fontSizeDesc));
        } else {
            seekBarDescFontSize.setProgress(defaultProgress);
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private void seekBarListener() {

        seekBarPageMargin.setOnSeekBarChangeListener(this);
        seekBarAllFontSize.setOnSeekBarChangeListener(this);
        seekBarNameFontSize.setOnSeekBarChangeListener(this);
        seekBarTitleFontSize.setOnSeekBarChangeListener(this);
        seekBarSubTitleFontSize.setOnSeekBarChangeListener(this);
        seekBarProfessionFontSize.setOnSeekBarChangeListener(this);
        seekBarDescFontSize.setOnSeekBarChangeListener(this);

        /** Handling slide with nav-drawer view issue */
        seekBarPageMargin.setOnTouchListener(this);
        seekBarAllFontSize.setOnTouchListener(this);
        seekBarNameFontSize.setOnTouchListener(this);
        seekBarTitleFontSize.setOnTouchListener(this);
        seekBarSubTitleFontSize.setOnTouchListener(this);
        seekBarProfessionFontSize.setOnTouchListener(this);
        seekBarDescFontSize.setOnTouchListener(this);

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

        AppUtils.saveDataInPreferences(context, AppConstants.IS_RESUME_SETTINGS_CHANGED, true + "");

        String seekBarValue = String.valueOf(seekBar.getProgress());

//        if (seekBar.getId() == R.id.seekBarPageMargin) {
//
//            AppUtils.saveDataInPreferences(context, SettingConstants.SEEK_BAR_PAGE_MARGIN, seekBarValue);
//
//        } else

        if (seekBar.getId() == R.id.seekBarAllFontSize) {

            int progress = seekBar.getProgress();
            progress = progress - defaultProgress;

            double doubleValue = progress / 10;

            AppUtils.saveDataInPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE, "" + doubleValue);
            AppUtils.saveDataInPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_PROGRESS, "" + seekBarValue);

        } else if (seekBar.getId() == R.id.seekBarNameFontSize) {

            int progress = seekBar.getProgress();
            progress = progress - defaultProgress;

            double doubleValue = progress / 8;

            AppUtils.saveDataInPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_NAME, "" + doubleValue);
            AppUtils.saveDataInPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_NAME_PROGRESS, "" + seekBarValue);

        } else if (seekBar.getId() == R.id.seekBarTitleFontSize) {

            int progress = seekBar.getProgress();
            progress = progress - defaultProgress;

            double doubleValue = progress / 8;

            AppUtils.saveDataInPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_TITLE, "" + doubleValue);
            AppUtils.saveDataInPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_TITLE_PROGRESS, "" + seekBarValue);


        } else if (seekBar.getId() == R.id.seekBarSubTitleFontSize) {

            int progress = seekBar.getProgress();
            progress = progress - defaultProgress;

            double doubleValue = progress / 8;

            AppUtils.saveDataInPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_SUB_TITLE, "" + doubleValue);
            AppUtils.saveDataInPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_SUB_TITLE_PROGRESS, "" + seekBarValue);

        } else if (seekBar.getId() == R.id.seekBarProfessionFontSize) {

            int progress = seekBar.getProgress();
            progress = progress - defaultProgress;

            double doubleValue = progress / 8;

            AppUtils.saveDataInPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_PROFESSION, "" + doubleValue);
            AppUtils.saveDataInPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_PROFESSION_PROGRESS, "" + seekBarValue);

        } else if (seekBar.getId() == R.id.seekBarDescFontSize) {

            int progress = seekBar.getProgress();
            progress = progress - defaultProgress;

            double doubleValue = progress / 8;

            AppUtils.saveDataInPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_DESC, "" + doubleValue);
            AppUtils.saveDataInPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_DESC_PROGRESS, "" + seekBarValue);

        } else if (seekBar.getId() == R.id.seekBarPageMargin) {

            int progress = seekBar.getProgress();
            AppUtils.saveDataInPreferences(context, SettingConstants.SEEK_BAR_PAGE_MARGIN, "" + progress);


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

    private void saveDataEditTextListener() {

        new MultiTextWatcher()
                .registerEditText(aboutMe, ResumeSettingsPreferences.SETTING_ABOUT_ME)
                .registerEditText(contactMe, ResumeSettingsPreferences.SETTING_CONTACT_ME)
                .registerEditText(education, ResumeSettingsPreferences.SETTING_EDUCATION)
                .registerEditText(experience, ResumeSettingsPreferences.SETTING_EXPERIENCE)
                .registerEditText(projects, ResumeSettingsPreferences.SETTING_PROJECTS)
                .registerEditText(skills, ResumeSettingsPreferences.SETTING_SKILLS)
                .registerEditText(interest, ResumeSettingsPreferences.SETTING_INTEREST)
                .registerEditText(languages, ResumeSettingsPreferences.SETTING_LANGUAGES)
                .registerEditText(awards, ResumeSettingsPreferences.SETTING_AWARDS)
                .registerEditText(references, ResumeSettingsPreferences.SETTING_REFERENCES)
                .registerEditText(socialProfile, ResumeSettingsPreferences.SETTING_SOCIAL_PROFILE)
                .registerEditText(address, ResumeSettingsPreferences.SETTING_ADDRESS)
                .registerEditText(detailInfo, ResumeSettingsPreferences.SETTING_DETAIL_INFO)
                .registerEditText(birthData, ResumeSettingsPreferences.SETTING_BIRTH_DATE)
                .registerEditText(summary, ResumeSettingsPreferences.SETTING_SUMMARY)
                .registerEditText(others, ResumeSettingsPreferences.SETTING_OTHERS)
                .registerEditText(otherInfo, ResumeSettingsPreferences.SETTING_OTHER_INFO)
                .registerEditText(dateSeparator, ResumeSettingsPreferences.SETTING_DATE_SEPARATOR)
                .registerEditText(titleSeparator, ResumeSettingsPreferences.SETTING_TITLE_SEPARATOR)
                .setCallback(new MultiTextWatcher.TextWatcherWithInstance() {
                    @Override
                    public void beforeTextChanged(EditText editText, String editTextKey, CharSequence s, int start, int count, int after) {
                    }

                    @Override
                    public void onTextChanged(EditText editText, String editTextKey, CharSequence s, int start, int before, int count) {
                    }

                    @Override
                    public void afterTextChanged(EditText editText, String editTextKey, Editable editable) {
                        AppUtils.saveDataInPreferences(context, editTextKey, editText.getText().toString());
                        AppUtils.saveDataInPreferences(context, AppConstants.IS_RESUME_SETTINGS_CHANGED, true + "");
                    }
                });

        settingUpSavedExitTextPrefs();

    }

    private void settingUpSavedExitTextPrefs() {

        settingUpDataToEditText(aboutMe, ResumeSettingsPreferences.SETTING_ABOUT_ME, context.getResources().getString(R.string.about_me));
        settingUpDataToEditText(contactMe, ResumeSettingsPreferences.SETTING_CONTACT_ME, context.getResources().getString(R.string.contact_me));
        settingUpDataToEditText(education, ResumeSettingsPreferences.SETTING_EDUCATION, context.getResources().getString(R.string.education));
        settingUpDataToEditText(experience, ResumeSettingsPreferences.SETTING_EXPERIENCE, context.getResources().getString(R.string.experience));
        settingUpDataToEditText(projects, ResumeSettingsPreferences.SETTING_PROJECTS, context.getResources().getString(R.string.projects));
        settingUpDataToEditText(skills, ResumeSettingsPreferences.SETTING_SKILLS, context.getResources().getString(R.string.skills));
        settingUpDataToEditText(interest, ResumeSettingsPreferences.SETTING_INTEREST, context.getResources().getString(R.string.interest));
        settingUpDataToEditText(languages, ResumeSettingsPreferences.SETTING_LANGUAGES, context.getResources().getString(R.string.languages));
        settingUpDataToEditText(awards, ResumeSettingsPreferences.SETTING_AWARDS, context.getResources().getString(R.string.awards));
        settingUpDataToEditText(references, ResumeSettingsPreferences.SETTING_REFERENCES, context.getResources().getString(R.string.references));
        settingUpDataToEditText(socialProfile, ResumeSettingsPreferences.SETTING_SOCIAL_PROFILE, context.getResources().getString(R.string.socialProfile));
        settingUpDataToEditText(address, ResumeSettingsPreferences.SETTING_ADDRESS, context.getResources().getString(R.string.address));
        settingUpDataToEditText(detailInfo, ResumeSettingsPreferences.SETTING_DETAIL_INFO, context.getResources().getString(R.string.detailInfo));
        settingUpDataToEditText(birthData, ResumeSettingsPreferences.SETTING_BIRTH_DATE, context.getResources().getString(R.string.birthDate));
        settingUpDataToEditText(summary, ResumeSettingsPreferences.SETTING_SUMMARY, context.getResources().getString(R.string.summary));
        settingUpDataToEditText(others, ResumeSettingsPreferences.SETTING_OTHERS, context.getResources().getString(R.string.others));
        settingUpDataToEditText(otherInfo, ResumeSettingsPreferences.SETTING_OTHER_INFO, context.getResources().getString(R.string.otherInfo));

        settingUpDataToEditText(dateSeparator, ResumeSettingsPreferences.SETTING_DATE_SEPARATOR, ResumeConstants.DATE_SEPARATOR);
        settingUpDataToEditText(titleSeparator, ResumeSettingsPreferences.SETTING_TITLE_SEPARATOR, ResumeConstants.TITLE_SEPARATOR);

    }

    private void settingUpDataToEditText(AppCompatEditText editText, String prefsKey, String defaultValue) {

        String _some_var = AppUtils.getDataFromPreferences(context, prefsKey);
        if (!_some_var.isEmpty()) {
            editText.setText(_some_var);
        } else {
            editText.setText(defaultValue);
        }

    }


    private void removeSeekBarChanges() {

        seekBarAllFontSize.setProgress(defaultProgress);
        seekBarNameFontSize.setProgress(defaultProgress);
        seekBarTitleFontSize.setProgress(defaultProgress);
        seekBarSubTitleFontSize.setProgress(defaultProgress);
        seekBarProfessionFontSize.setProgress(defaultProgress);
        seekBarDescFontSize.setProgress(defaultProgress);

        AppUtils.removeSingleSharedPreference(context, SettingConstants.SEEK_BAR_PAGE_MARGIN);

        AppUtils.removeSingleSharedPreference(context, SettingConstants.SEEK_BAR_FONT_SIZE);
        AppUtils.removeSingleSharedPreference(context, SettingConstants.SEEK_BAR_FONT_SIZE_PROGRESS);

        AppUtils.removeSingleSharedPreference(context, SettingConstants.SEEK_BAR_FONT_SIZE_NAME);
        AppUtils.removeSingleSharedPreference(context, SettingConstants.SEEK_BAR_FONT_SIZE_NAME_PROGRESS);

        AppUtils.removeSingleSharedPreference(context, SettingConstants.SEEK_BAR_FONT_SIZE_TITLE);
        AppUtils.removeSingleSharedPreference(context, SettingConstants.SEEK_BAR_FONT_SIZE_TITLE_PROGRESS);

        AppUtils.removeSingleSharedPreference(context, SettingConstants.SEEK_BAR_FONT_SIZE_SUB_TITLE);
        AppUtils.removeSingleSharedPreference(context, SettingConstants.SEEK_BAR_FONT_SIZE_SUB_TITLE_PROGRESS);

        AppUtils.removeSingleSharedPreference(context, SettingConstants.SEEK_BAR_FONT_SIZE_PROFESSION);
        AppUtils.removeSingleSharedPreference(context, SettingConstants.SEEK_BAR_FONT_SIZE_PROFESSION_PROGRESS);

        AppUtils.removeSingleSharedPreference(context, SettingConstants.SEEK_BAR_FONT_SIZE_DESC);
        AppUtils.removeSingleSharedPreference(context, SettingConstants.SEEK_BAR_FONT_SIZE_DESC_PROGRESS);

        removeFontStylePreference();
    }

    private void removeEditTextChanges() {

        /**
         *
         * ****** Default Values ***** ResumeSettingsPreferences.java
         * SETTING_ABOUT_ME
         * SETTING_CONTACT_ME
         * SETTING_EDUCATION
         * SETTING_EXPERIENCE
         * SETTING_PROJECTS
         * SETTING_SKILLS
         * SETTING_INTEREST
         * SETTING_LANGUAGES
         * SETTING_AWARDS
         * SETTING_OTHERS
         * SETTING_REFERENCES
         * SETTING_SOCIAL_PROFILE
         * SETTING_ADDRESS
         * SETTING_DETAIL_INFO
         * SETTING_BIRTH_DATE
         * SETTING_SUMMARY
         * SETTING_OTHER_INFO
         *
         * */

        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_ABOUT_ME);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_CONTACT_ME);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_EDUCATION);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_EXPERIENCE);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_PROJECTS);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_SKILLS);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_INTEREST);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_LANGUAGES);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_AWARDS);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_OTHERS);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_REFERENCES);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_SOCIAL_PROFILE);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_ADDRESS);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_DETAIL_INFO);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_BIRTH_DATE);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_SUMMARY);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_OTHER_INFO);

        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_DATE_SEPARATOR);
        AppUtils.removeSingleSharedPreference(context, ResumeSettingsPreferences.SETTING_TITLE_SEPARATOR);


    }

    private void removeCheckboxChanges() {

        /**
         *
         * ****** Section Enabled ***** AppConstants.java
         * SIGNATURE_RESUME_ENABLED
         * SIGNATURE_LETTER_ENABLED
         * SINGLE_PAGE_RESUME_ENABLED
         * COVER_LETTER_SECTION_ENABLED
         *
         * */
        AppUtils.removeSingleSharedPreference(context, AppConstants.SIGNATURE_RESUME_ENABLED);
        AppUtils.removeSingleSharedPreference(context, AppConstants.SIGNATURE_LETTER_ENABLED);
        AppUtils.removeSingleSharedPreference(context, AppConstants.SINGLE_PAGE_RESUME_ENABLED);
        AppUtils.removeSingleSharedPreference(context, AppConstants.COVER_LETTER_SECTION_ENABLED);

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

                removeEditTextChanges();
                removeSeekBarChanges();
                removeCheckboxChanges();
                removeFontStylePreference();

                AppUtils.saveDataInPreferences(context, AppConstants.IS_RESUME_SETTINGS_CHANGED, true + "");
                getViewAndInitAccordingly();

            }
        });
        alertDialogBuilder.show();

    }

    private void removeFontStylePreference() {

        if (LanguageUtils.checkIfFontIsEnglish(context))
            AppUtils.removeSingleSharedPreference(context, AppConstants.SELECTED_FONT_STYLE);
//        AppUtils.removeSingleSharedPreference(context, AppConstants.SELECTED_FONT_STYLE);

    }


    public void onFontSelected(FontModel fontModel) {

//        AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_FONT_STYLE, "/assets/" + fontModel.getFontStyle());
        LanguageUtils.saveSelectedFontTTF(context, fontModel.getFontStyle());
        AppUtils.saveDataInPreferences(context, AppConstants.IS_RESUME_SETTINGS_CHANGED, true + "");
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
                return Typeface.SANS_SERIF;
            } else {
                return Typeface.createFromAsset(context.getAssets(), fontName);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return null;
    }



}
