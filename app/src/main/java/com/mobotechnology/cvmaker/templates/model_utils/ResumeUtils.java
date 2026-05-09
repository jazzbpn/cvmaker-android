package com.mobotechnology.cvmaker.templates.model_utils;

import android.content.Context;

import com.itextpdf.text.Document;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.pdf.PdfPTable;
import com.mobotechnology.cvmaker.app_services.ResumeGeneratorService;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.database.MySQLiteAdapter;
import com.mobotechnology.cvmaker.module.settings.settings_fonts.utils.SettingConstants;
import com.mobotechnology.cvmaker.module.settings.ResumeSettingsPreferences;
import com.mobotechnology.cvmaker.singleton.UserJsonObject;
import com.mobotechnology.cvmaker.user_data.model.UserDetailsModel;

public class ResumeUtils {

    public static void createResumeTask(int color, String selectedSkuName, Context context) {

        //                String hexColor = String.format("#%06X", (0xFFFFFF & Color.parseColor("#13772c")));
        String hexColor = String.format("#%06X", (0xFFFFFF & color));
        UserDetailsModel userDetailsModel = UserJsonObject.getUserDetailDetainModelJson(MySQLiteAdapter.getUserDataFromTable());
        if (color == 0) {
            hexColor = "";
        }
        new ResumeGeneratorService(userDetailsModel, selectedSkuName, context, hexColor).execute();

    }

    public static void settingUpPageMarginAccToPrefs(Document doc, Context context) {

        String pageMargin = AppUtils.getDataFromPreferences(context, SettingConstants.SEEK_BAR_PAGE_MARGIN);
        if (!pageMargin.isEmpty()) {
            Float margin = Float.parseFloat(pageMargin);
            doc.setMargins(margin, margin, margin, margin);
        }
    }

    public static Float getTableHeight(PdfPTable table) {

//        return table.getTotalHeight();
        return PageSize.A4.getHeight();
    }

    public static String getTitleSeparator(Context context) {

        return ResumeSettingsPreferences.getTitleSeparator(context);

    }

    public static String getDateSeparator(Context context) {

        return ResumeSettingsPreferences.getDateSeparator(context);

    }

}
