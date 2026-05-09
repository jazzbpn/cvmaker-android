package com.mobotechnology.cvmaker.module.letters.cover_letter.model;

import java.io.Serializable;

/**
 * Created by bpn on 12/28/17.
 */

public class CoverLetterModel implements Serializable{

    private String date, addressTo, body, footer;
    private Boolean includeCoverLetter;

    public CoverLetterModel(String date, String addressTo, String body, String footer, Boolean includeCoverLetter) {
        this.date = date;
        this.addressTo = addressTo;
        this.body = body;
        this.footer = footer;
        this.includeCoverLetter = includeCoverLetter;
    }

    public String getFooter() {
        return footer;
    }

    public void setFooter(String footer) {
        this.footer = footer;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getAddressTo() {
        return addressTo;
    }

    public void setAddressTo(String addressTo) {
        this.addressTo = addressTo;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public Boolean getIncludeCoverLetter() {
        return includeCoverLetter;
    }

    public void setIncludeCoverLetter(Boolean includeCoverLetter) {
        this.includeCoverLetter = includeCoverLetter;
    }
}
