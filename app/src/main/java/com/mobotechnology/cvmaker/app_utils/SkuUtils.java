package com.mobotechnology.cvmaker.app_utils;

import android.content.Context;

import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.utils.SkuConstants;

import org.json.JSONArray;
import org.json.JSONException;

/**
 * Created by bpn on 12/30/17.
 */

public class SkuUtils {

    public static boolean checkIfTemplateIsAlreadyBought(Context context) {

        /**  If already subscribed */
        if (checkIfAlreadySubscribed(context))
            return true;

        String selectedSku = AppUtils.getDataFromPreferences(context, AppConstants.SELECTED_SKU_NAME);

        try {
            String purchasedTemplateStringArray = AppUtils.getDataFromPreferences(context, AppConstants.PURCHASED_TEMPLATE_JSON_STRING_ARRAY);
            JSONArray jsonArray = new JSONArray(purchasedTemplateStringArray);
            if (jsonArray.toString().contains(selectedSku)) {
                return true;
            } else {
                return false;
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return false;
    }

    public static boolean checkIfTemplateIsAlreadyBought(Context context, String selectedSkuName) {

        if (checkIfAlreadySubscribed(context))
            return true;

        if (checkIfTemplateIsAlreadyFree(context, selectedSkuName))
            return true;

        try {
            String purchasedTemplateStringArray = AppUtils.getDataFromPreferences(context, AppConstants.PURCHASED_TEMPLATE_JSON_STRING_ARRAY);
            if (purchasedTemplateStringArray != null && !purchasedTemplateStringArray.isEmpty()) {
                JSONArray jsonArray = new JSONArray(purchasedTemplateStringArray);
                for (int i = 0; i < jsonArray.length(); i++) {
                    if (selectedSkuName != null && selectedSkuName.equalsIgnoreCase(jsonArray.optString(i))) {
                        return true;
                    }
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return false;
    }

    public static boolean checkIfTemplateIsAlreadyFree(Context context) {

        String selectedSku = AppUtils.getDataFromPreferences(context, AppConstants.SELECTED_SKU_NAME);

        if (selectedSku.equalsIgnoreCase(SkuConstants.sku_free_1) ||
                selectedSku.equalsIgnoreCase(SkuConstants.sku_free_2) ||
                selectedSku.equalsIgnoreCase(SkuConstants.sku_free_3) ||
                selectedSku.equalsIgnoreCase(SkuConstants.sku_free_4) ||
                selectedSku.equalsIgnoreCase(SkuConstants.sku_free_5) ||
                selectedSku.equalsIgnoreCase(SkuConstants.sku_free_6) ||
                selectedSku.equalsIgnoreCase(SkuConstants.sku_free_7) ||
                selectedSku.equalsIgnoreCase(SkuConstants.sku_free_8) ||
                selectedSku.equalsIgnoreCase(SkuConstants.sku_free_9) ||
                selectedSku.equalsIgnoreCase(SkuConstants.sku_free_10)
        ) {
            return true;
        } else {
            return false;
        }
    }

    public static boolean checkIfTemplateIsAlreadyFree(Context context, String selectedSku) {


        if (selectedSku.equalsIgnoreCase(SkuConstants.sku_free_1) ||
                selectedSku.equalsIgnoreCase(SkuConstants.sku_free_2) ||
                selectedSku.equalsIgnoreCase(SkuConstants.sku_free_3) ||
                selectedSku.equalsIgnoreCase(SkuConstants.sku_free_4) ||
                selectedSku.equalsIgnoreCase(SkuConstants.sku_free_5) ||
                selectedSku.equalsIgnoreCase(SkuConstants.sku_free_6) ||
                selectedSku.equalsIgnoreCase(SkuConstants.sku_free_7) ||
                selectedSku.equalsIgnoreCase(SkuConstants.sku_free_8) ||
                selectedSku.equalsIgnoreCase(SkuConstants.sku_free_9) ||
                selectedSku.equalsIgnoreCase(SkuConstants.sku_free_10)
        ) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * @read Expiry case is handled because @PURCHASED_SUBSCRIPTION flag is checked
     */
    public static boolean checkIfAlreadySubscribed(Context context) {
        String subscribedOption = AppUtils.getDataFromPreferences(context, SkuConstants.PURCHASED_SUBSCRIPTION);
        if (subscribedOption.equalsIgnoreCase(SkuConstants.SKU_MONTHLY) ||
                subscribedOption.equalsIgnoreCase(SkuConstants.SKU_MONTHLY_NEW) ||
                subscribedOption.equalsIgnoreCase(SkuConstants.SKU_YEARLY) ||
                subscribedOption.equalsIgnoreCase(SkuConstants.SKU_YEARLY_NEW
                )) {
            return true;
        }
        return false;
    }

    public static boolean isUserHasBoughtAtLeastOneTemplate(Context context) {

        boolean flag = false;
        try {
            String purchasedTemplateStringArray = AppUtils.getDataFromPreferences(context, AppConstants.PURCHASED_TEMPLATE_JSON_STRING_ARRAY);
            if (!purchasedTemplateStringArray.isEmpty()) {
                JSONArray jsonArray = new JSONArray(purchasedTemplateStringArray);
                if (jsonArray.length() > 0) {
                    flag = true;
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        } finally {
            return flag;
        }

    }

    public static JSONArray getBoughtTemplateIdAsJSONArray(Context context) {

        JSONArray jsonArray = new JSONArray();
        try {
            String purchasedTemplateStringArray = AppUtils.getDataFromPreferences(context, AppConstants.PURCHASED_TEMPLATE_JSON_STRING_ARRAY);
            if (!purchasedTemplateStringArray.isEmpty()) {

                jsonArray = new JSONArray(purchasedTemplateStringArray);
                if (jsonArray.length() > 0) {
                    return jsonArray;
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        } finally {
            return jsonArray;
        }

    }


    public static String getSelectedTemplateName(Context context) {

        return AppUtils.getDataFromPreferences(context, AppConstants.SELECTED_TEMPLATE_NAME);

    }

//    public static boolean isShowRewardedVideo(Context context) {
//        if (AppUtils.isCountryPoor(context)) {
//            return true;
//        } else {
//            if (AppUtils.isSpecialAppOfferEnabled(context)) {
//                if (SkuUtils.checkIfTemplateIsAlreadyBought(context)) {
//                    return false; // do not show rewarded video
//                }
//            }
//        }
//        return true;
//    }
}
