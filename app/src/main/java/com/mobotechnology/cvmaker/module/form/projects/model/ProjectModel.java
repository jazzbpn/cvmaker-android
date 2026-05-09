package com.mobotechnology.cvmaker.module.form.projects.model;

import java.io.Serializable;

/**
 * Created by bpn on 11/18/16.
 */
public class ProjectModel implements Serializable {

    private String companyName, projectTitle, startDate , endDate, summary;

    public ProjectModel() {
    }

    public ProjectModel(String companyName, String projectTitle, String startDate, String endDate, String summary) {
        this.companyName = companyName;
        this.projectTitle = projectTitle;
        this.startDate = startDate;
        this.endDate = endDate;
        this.summary = summary;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public boolean isAllFieldsEmpty() {

        if (companyName.isEmpty() &&
                projectTitle.isEmpty() &&
                startDate.isEmpty() &&
                endDate.isEmpty() &&
                summary.isEmpty()) {
            return true;
        } else {
            return false;
        }

    }

    public boolean isAnyFieldsEmpty() {

        try {

            if (companyName.isEmpty() ||
                    projectTitle.isEmpty() ||
                    startDate.isEmpty() ||
                    endDate.isEmpty()) {
                return true;
            } else {
                return false;
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            return true;
        }


    }
}
