package com.mobotechnology.cvmaker.templates.model_utils;

public interface ImageGeneratorCallback {
    void onImageGenerated(PDFImageModel model);

    void onFailed();
}