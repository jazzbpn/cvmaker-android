package com.mobotechnology.cvmaker.module.form.education.model;

import java.io.Serializable;

/**
 * Created by bpn on 11/18/16.
 */
public class EducationModel implements Serializable {

    private String collegeName, degreeName, startDate, endDate, summary;

    public EducationModel() {
    }

    public EducationModel(String collegeName, String degreeName, String startDate, String endDate, String summary) {
        this.collegeName = collegeName;
        this.degreeName = degreeName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.summary = summary;
    }

    public String getCollegeName() {
        return collegeName;
    }

    public void setCollegeName(String collegeName) {
        this.collegeName = collegeName;
    }

    public String getDegreeName() {
        return degreeName;
    }

    public void setDegreeName(String degreeName) {
        this.degreeName = degreeName;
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

        if (collegeName.isEmpty() &&
                degreeName.isEmpty() &&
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

            if (collegeName.isEmpty() ||
                    degreeName.isEmpty() ||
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
