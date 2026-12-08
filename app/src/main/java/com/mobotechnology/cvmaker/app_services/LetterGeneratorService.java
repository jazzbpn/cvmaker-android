package com.mobotechnology.cvmaker.app_services;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.AsyncTask;

import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.module.resume_home.section.event_bus.PDFGeneratorEvents;
import com.mobotechnology.cvmaker.templates.letter.MyLetter;

import java.io.FileOutputStream;
import java.io.IOException;

public class LetterGeneratorService extends AsyncTask<String, Integer, Boolean> {

    @SuppressLint("StaticFieldLeak")
    private Context context;
    private String header;
    private String content;
    private String footer;
    private PDFGeneratorEvents eventBus;
    private String baseColorString;

    public LetterGeneratorService(Context context, String header, String content, String footer, String baseColorString) {

        this.context = context;
        this.header = header;
        this.content = content;
        this.footer = footer;
        this.baseColorString = baseColorString;
        eventBus = (PDFGeneratorEvents) context;

    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
    }


    @Override
    protected Boolean doInBackground(String... strings) {
        return createPdf(header, content, footer, baseColorString);
    }

    @Override
    protected void onPostExecute(Boolean aBoolean) {
        super.onPostExecute(aBoolean);
        eventBus.onPDFGenerated(aBoolean);

    }


    /**
     * Method for creating a pdf file from text, saving it then opening it for display
     */
    public boolean createPdf(String header, String content, String footer, String baseColorString) {

        AppUtils.showLog("TAG", "createPdf");

        try {

            String path = AppConstants.FILE_LETTER_CODE + ".pdf";
            FileOutputStream fOut = context.openFileOutput(
                    path,
                    Context.MODE_PRIVATE);

            new MyLetter(context, fOut, header, content, footer, baseColorString);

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
            // Low-memory phone: tell the user instead of crashing the app
            AppUtils.reportFirebaseCrash(e);
            AppUtils.showToastFromBackgroundThread(new Exception("Not enough memory to make this letter. Close other apps and try again."), context);
            return false;
        }

    }


}
