package com.mobotechnology.cvmaker.module.other.list_template.model;

import java.util.ArrayList;

public class SectionDataModel {


    private String headerTitle;
    private ArrayList<SingleTemplateModel> templateModelArrayList;


    public SectionDataModel() {

    }

    public SectionDataModel(String headerTitle, ArrayList<SingleTemplateModel> templateModelArrayList) {
        this.headerTitle = headerTitle;
        this.templateModelArrayList = templateModelArrayList;
    }


    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public ArrayList<SingleTemplateModel> getTemplateModelArrayList() {
        return templateModelArrayList;
    }

    public void setTemplateModelArrayList(ArrayList<SingleTemplateModel> templateModelArrayList) {
        this.templateModelArrayList = templateModelArrayList;
    }


}