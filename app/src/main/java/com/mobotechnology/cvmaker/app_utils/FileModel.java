package com.mobotechnology.cvmaker.app_utils;

import android.net.Uri;

public class FileModel {
    public String displayName;
    public Uri fileUri;

    FileModel(String displayName, Uri fileUri) {
        this.displayName = displayName;
        this.fileUri = fileUri;
    }
}
