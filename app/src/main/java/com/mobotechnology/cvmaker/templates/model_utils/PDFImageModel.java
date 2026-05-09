package com.mobotechnology.cvmaker.templates.model_utils;

import android.graphics.Bitmap;

public class PDFImageModel {
    private Bitmap bitmap;
    private int pages;

    public PDFImageModel(Bitmap bitmap, int pages) {
        this.bitmap = bitmap;
        this.pages = pages;
    }

    public Bitmap getBitmap() {
        return bitmap;
    }

    public void setBitmap(Bitmap bitmap) {
        this.bitmap = bitmap;
    }

    public int getPages() {
        return pages;
    }

    public void setPages(int pages) {
        this.pages = pages;
    }

    public boolean isNotNull() {
        if (bitmap != null && pages != 0) {
            return  true;
        }
        return false;
    }
}