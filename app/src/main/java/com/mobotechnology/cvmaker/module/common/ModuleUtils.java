package com.mobotechnology.cvmaker.module.common;

import android.content.Context;
import android.net.Uri;

import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;

import java.io.File;

public class ModuleUtils {

    public static Uri getFilePathUri(Context context) {

        String file_uri_string = context.getFilesDir() + "/" + AppConstants.CACHE_FILE_NAME + ".pdf";
        return Uri.fromFile(new File(file_uri_string));

    }

}
