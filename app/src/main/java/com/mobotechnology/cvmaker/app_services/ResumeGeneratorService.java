package com.mobotechnology.cvmaker.app_services;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.AsyncTask;

import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.LanguageUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.module.resume_home.section.event_bus.PDFGeneratorEvents;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.utils.SkuConstants;
import com.mobotechnology.cvmaker.templates.ar.model_free.Model_Free_10_ar;
import com.mobotechnology.cvmaker.templates.ar.model_free.Model_Free_4_ar;
import com.mobotechnology.cvmaker.templates.ar.model_free.Model_Free_5_ar;
import com.mobotechnology.cvmaker.templates.ar.model_free.Model_Free_6_ar;
import com.mobotechnology.cvmaker.templates.ar.model_free.Model_Free_7_ar;
import com.mobotechnology.cvmaker.templates.ar.model_free.Model_Free_8_ar;
import com.mobotechnology.cvmaker.templates.ar.model_free.Model_Free_9_ar;
import com.mobotechnology.cvmaker.templates.ar.model_free.Model_free_1_ar;
import com.mobotechnology.cvmaker.templates.ar.model_free.Model_free_2_ar;
import com.mobotechnology.cvmaker.templates.ar.model_free.Model_free_3_ar;
import com.mobotechnology.cvmaker.templates.ar.model_paid.Model_10_ar;
import com.mobotechnology.cvmaker.templates.ar.model_paid.Model_11_ar;
import com.mobotechnology.cvmaker.templates.ar.model_paid.Model_12_ar;
import com.mobotechnology.cvmaker.templates.ar.model_paid.Model_13_ar;
import com.mobotechnology.cvmaker.templates.ar.model_paid.Model_14_ar;
import com.mobotechnology.cvmaker.templates.ar.model_paid.Model_15_ar;
import com.mobotechnology.cvmaker.templates.ar.model_paid.Model_16_ar;
import com.mobotechnology.cvmaker.templates.ar.model_paid.Model_17_ar;
import com.mobotechnology.cvmaker.templates.ar.model_paid.Model_18_ar;
import com.mobotechnology.cvmaker.templates.ar.model_paid.Model_19_ar;
import com.mobotechnology.cvmaker.templates.ar.model_paid.Model_20_ar;
import com.mobotechnology.cvmaker.templates.ar.model_paid.Model_3_ar;
import com.mobotechnology.cvmaker.templates.ar.model_paid.Model_4_ar;
import com.mobotechnology.cvmaker.templates.ar.model_paid.Model_5_ar;
import com.mobotechnology.cvmaker.templates.ar.model_paid.Model_6_ar;
import com.mobotechnology.cvmaker.templates.ar.model_paid.Model_7_ar;
import com.mobotechnology.cvmaker.templates.ar.model_paid.Model_8_ar;
import com.mobotechnology.cvmaker.templates.ar.model_paid.Model_9_ar;
import com.mobotechnology.cvmaker.templates.model_free.Model_Free_10;
import com.mobotechnology.cvmaker.templates.model_free.Model_Free_3;
import com.mobotechnology.cvmaker.templates.model_free.Model_Free_4;
import com.mobotechnology.cvmaker.templates.model_free.Model_Free_5;
import com.mobotechnology.cvmaker.templates.model_free.Model_Free_6;
import com.mobotechnology.cvmaker.templates.model_free.Model_Free_7;
import com.mobotechnology.cvmaker.templates.model_free.Model_Free_8;
import com.mobotechnology.cvmaker.templates.model_free.Model_Free_9;
import com.mobotechnology.cvmaker.templates.model_free.Model_free_1;
import com.mobotechnology.cvmaker.templates.model_free.Model_free_2;
import com.mobotechnology.cvmaker.templates.model_paid.Model_10;
import com.mobotechnology.cvmaker.templates.model_paid.Model_11;
import com.mobotechnology.cvmaker.templates.model_paid.Model_12;
import com.mobotechnology.cvmaker.templates.model_paid.Model_13;
import com.mobotechnology.cvmaker.templates.model_paid.Model_14;
import com.mobotechnology.cvmaker.templates.model_paid.Model_15;
import com.mobotechnology.cvmaker.templates.model_paid.Model_16;
import com.mobotechnology.cvmaker.templates.model_paid.Model_17;
import com.mobotechnology.cvmaker.templates.model_paid.Model_18;
import com.mobotechnology.cvmaker.templates.model_paid.Model_19;
import com.mobotechnology.cvmaker.templates.model_paid.Model_20;
import com.mobotechnology.cvmaker.templates.model_paid.Model_3;
import com.mobotechnology.cvmaker.templates.model_paid.Model_4;
import com.mobotechnology.cvmaker.templates.model_paid.Model_5;
import com.mobotechnology.cvmaker.templates.model_paid.Model_6;
import com.mobotechnology.cvmaker.templates.model_paid.Model_7;
import com.mobotechnology.cvmaker.templates.model_paid.Model_8;
import com.mobotechnology.cvmaker.templates.model_paid.Model_9;
import com.mobotechnology.cvmaker.user_data.model.UserDetailsModel;

import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Created by bpn on 6/3/16.
 */
public class ResumeGeneratorService extends AsyncTask<String, Integer, Boolean> {

    private String TAG = ResumeGeneratorService.class.getSimpleName();
    private UserDetailsModel userDetailsModel;
    private String modelName;
    @SuppressLint("StaticFieldLeak")
    private Context context;
    private PDFGeneratorEvents eventBus;
    private String baseColorString;
    private Exception exception;

    public ResumeGeneratorService(UserDetailsModel userDetailsModel, String modelName, Context context , String baseColorString) {

        this.userDetailsModel = userDetailsModel;
        this.modelName = modelName;
        this.context = context;
        this.baseColorString = baseColorString;
        eventBus = (PDFGeneratorEvents) context;
    }


    @Override
    protected void onPreExecute() {
    }


    @Override
    protected Boolean doInBackground(String... params) {

        return createPdf(userDetailsModel, modelName , baseColorString);
    }


    @Override
    protected void onPostExecute(Boolean result) {
        super.onPostExecute(result);
        eventBus.onPDFGenerated(result);

    }


    /**
     * Method for creating a pdf file from text, saving it then opening it for display
     */
    public boolean createPdf(UserDetailsModel userDetailsModel, String modelName, String baseColorString) {

        AppUtils.showLog(TAG, "createPdf");
        boolean isArabic = LanguageUtils.isRightToLeft(context);

        try {
            String path = AppConstants.CACHE_FILE_NAME + ".pdf";

            FileOutputStream fOut = context.openFileOutput(
                    path,
                    Context.MODE_PRIVATE);

            switch (modelName) {
                case SkuConstants.sku_free_2:

                    if (isArabic) {
                        new Model_free_2_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_free_2(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;
                case SkuConstants.sku_free_3:

                    if (isArabic) {
                        new Model_free_3_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_Free_3(userDetailsModel, fOut, context, baseColorString);
                    }


                    break;
                case SkuConstants.sku_free_4:

                    if (isArabic) {
                        new Model_Free_4_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_Free_4(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;
                case SkuConstants.sku_free_5:

                    if (isArabic) {
                        new Model_Free_5_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_Free_5(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;
                case SkuConstants.sku_free_6:

                    if (isArabic) {
                        new Model_Free_6_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_Free_6(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;
                case SkuConstants.sku_free_7:

                    if (isArabic) {
                        new Model_Free_7_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_Free_7(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;
                case SkuConstants.sku_free_8:

                    if (isArabic) {
                        new Model_Free_8_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_Free_8(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;
                case SkuConstants.sku_free_9:

                    if (isArabic) {
                        new Model_Free_9_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_Free_9(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;
                case SkuConstants.sku_free_10:

                    if (isArabic) {
                        new Model_Free_10_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_Free_10(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;

                case SkuConstants.sku3:

                    if (isArabic) {
                        new Model_3_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_3(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;
                case SkuConstants.sku4:

                    if (isArabic) {
                        new Model_4_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_4(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;
                case SkuConstants.sku5:

                    if (isArabic) {
                        new Model_5_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_5(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;
                case SkuConstants.sku6:

                    if (isArabic) {
                        new Model_6_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_6(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;
                case SkuConstants.sku7:

                    if (isArabic) {
                        new Model_7_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_7(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;
                case SkuConstants.sku8:

                    if (isArabic) {
                        new Model_8_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_8(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;
                case SkuConstants.sku9:

                    if (isArabic) {
                        new Model_9_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_9(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;
                case SkuConstants.sku10:

                    if (isArabic) {
                        new Model_10_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_10(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;
                case SkuConstants.sku11:

                    if (isArabic) {
                        new Model_11_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_11(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;
                case SkuConstants.sku12:

                    if (isArabic) {
                        new Model_12_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_12(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;

                case SkuConstants.sku13:

                    if (isArabic) {
                        new Model_13_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_13(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;

                case SkuConstants.sku14:

                    if (isArabic) {
                        new Model_14_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_14(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;
                case SkuConstants.sku15:

                    if (isArabic) {
                        new Model_15_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_15(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;
                case SkuConstants.sku16:

                    if (isArabic) {
                        new Model_16_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_16(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;
                case SkuConstants.sku17:

                    if (isArabic) {
                        new Model_17_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_17(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;
                case SkuConstants.sku18:

                    if (isArabic) {
                        new Model_18_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_18(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;
                case SkuConstants.sku19:

                    if (isArabic) {
                        new Model_19_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_19(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;
                case SkuConstants.sku20:

                    if (isArabic) {
                        new Model_20_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_20(userDetailsModel, fOut, context, baseColorString);
                    }

                    break;
                default:

                    if (isArabic) {
                        new Model_free_1_ar(userDetailsModel, fOut, context, baseColorString);
                    } else {
                        new Model_free_1(userDetailsModel, fOut, context, baseColorString);
                    }
                    break;

            }

            return true;
        } catch (IOException e) {
            e.printStackTrace();
            AppUtils.showToastFromBackgroundThread(e, context);
            AppUtils.reportFirebaseCrash(e);
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            AppUtils.showToastFromBackgroundThread(e, context);
            AppUtils.reportFirebaseCrash(e);
            return false;
        } catch (OutOfMemoryError e) {
            // A very long resume on a low-memory phone: tell the user instead of crashing the app
            AppUtils.reportFirebaseCrash(e);
            AppUtils.showToastFromBackgroundThread(new Exception("Not enough memory to make this resume. Close other apps or shorten long sections, then try again."), context);
            return false;
        }

    }


}
