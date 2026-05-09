package com.mobotechnology.cvmaker.module.form.experience.model;

import java.io.Serializable;

/**
 * Created by bpn on 11/18/16.
 */
public class WorkExperienceModel implements Serializable {

    private String companyName, jobTitle, startDate, endDate, summary;

    public WorkExperienceModel() {
    }

    public WorkExperienceModel(String companyName, String jobTitle, String startDate, String endDate, String summary) {
        this.companyName = companyName;
        this.jobTitle = jobTitle;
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

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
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
                jobTitle.isEmpty() &&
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
                    jobTitle.isEmpty() ||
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
