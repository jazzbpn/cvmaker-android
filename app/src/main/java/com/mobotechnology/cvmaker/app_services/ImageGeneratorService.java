package com.mobotechnology.cvmaker.app_services;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.AsyncTask;

import com.mobotechnology.cvmaker.templates.model_utils.CvUtils;
import com.mobotechnology.cvmaker.templates.model_utils.ImageGeneratorCallback;
import com.mobotechnology.cvmaker.templates.model_utils.PDFImageModel;

import java.io.File;


public class ImageGeneratorService extends AsyncTask<String, Integer, PDFImageModel> {

    @SuppressLint("StaticFieldLeak")
    private Context context;
    private File file;
    private ImageGeneratorCallback callback;

    public ImageGeneratorService(Context context, File file, ImageGeneratorCallback callback) {

        this.context = context;
        this.file = file;
        this.callback = callback;

    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
    }


    @Override
    protected PDFImageModel doInBackground(String... strings) {
        return createImage(context, file);
    }

    @Override
    protected void onPostExecute(PDFImageModel model) {
        super.onPostExecute(model);
        if (model != null && model.isNotNull()) {
            callback.onImageGenerated(model);
        } else {
            callback.onFailed();
        }

    }


    public PDFImageModel createImage(Context context, File file) {
        return CvUtils.renderPdf(context, file, 4);
    }

}
