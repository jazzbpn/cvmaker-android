package com.mobotechnology.cvmaker.module.resume_home.resume_preview.utils;

//import androidx.appcompat.widget.AppCompatCheckBox;

import android.widget.CompoundButton;

import androidx.appcompat.widget.AppCompatCheckBox;

public class CheckBoxChangedWatcher {

    private WatcherInstance callback;

    public CheckBoxChangedWatcher setCallback(WatcherInstance callback) {
        this.callback = callback;
        return this;
    }

    public CheckBoxChangedWatcher registerView(final AppCompatCheckBox checkBox, final String checkBoxKey) {

        checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                callback.onCheckedChanged(checkBoxKey, buttonView, isChecked);
            }
        });

        return this;
    }

    public interface WatcherInstance {

        void onCheckedChanged(String viewKey, CompoundButton buttonView, boolean isChecked);

    }
}