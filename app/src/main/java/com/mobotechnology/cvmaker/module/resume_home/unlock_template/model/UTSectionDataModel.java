package com.mobotechnology.cvmaker.module.resume_home.unlock_template.model;

import java.util.ArrayList;

public class UTSectionDataModel {


    private String headerTitle;
    private ArrayList<UTSingleTemplateModel> templateModelArrayList;


    public UTSectionDataModel() {

    }

    public UTSectionDataModel(String headerTitle, ArrayList<UTSingleTemplateModel> templateModelArrayList) {
        this.headerTitle = headerTitle;
        this.templateModelArrayList = templateModelArrayList;
    }


    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public ArrayList<UTSingleTemplateModel> getTemplateModelArrayList() {
        return templateModelArrayList;
    }

    public void setTemplateModelArrayList(ArrayList<UTSingleTemplateModel> templateModelArrayList) {
        this.templateModelArrayList = templateModelArrayList;
    }


}