package com.mobotechnology.cvmaker.module.other.exported_resume.model;

/**
 * Created by bpn on 12/15/16.
 */
public class CvListModel {

    private String fileName , fileUri;

    public CvListModel() {
    }

    public CvListModel(String fileName, String fileUri) {
        this.fileName = fileName;
        this.fileUri = fileUri;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFileUri() {
        return fileUri;
    }

    public void setFileUri(String fileUri) {
        this.fileUri = fileUri;
    }
}
