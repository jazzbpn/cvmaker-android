package com.mobotechnology.cvmaker.module.resume_home.send_resume.listener;

/**
 * Created by bpn on 12/28/17.
 */

public interface OnResumeSaved {

    void onFileSavedToExternalStorageSuccess(Boolean status);
    void onFileSavedToExternalStorageFailed(Exception exception);


}
