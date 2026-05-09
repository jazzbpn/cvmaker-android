package com.mobotechnology.cvmaker.module.form.other_info.model;

import java.io.Serializable;

/**
 * Created by bpn on 11/22/16.
 */
public class OtherModel implements Serializable {

    private String skills, language, references, interest, other, linkedInProfile, facebookProfile, twitterProfile, awards, personalWebsite;

    public OtherModel() {
    }


    public OtherModel(String skills, String language, String references, String interest, String other, String linkedInProfile, String facebookProfile, String twitterProfile, String awards, String personalWebsite) {
        this.skills = skills;
        this.language = language;
        this.references = references;
        this.interest = interest;
        this.other = other;
        this.linkedInProfile = linkedInProfile;
        this.facebookProfile = facebookProfile;
        this.twitterProfile = twitterProfile;
        this.awards = awards;
        this.personalWebsite = personalWebsite;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getReferences() {
        return references;
    }

    public void setReferences(String references) {
        this.references = references;
    }

    public String getInterest() {
        return interest;
    }

    public void setInterest(String interest) {
        this.interest = interest;
    }

    public String getOther() {
        return other;
    }

    public void setOther(String other) {
        this.other = other;
    }

    public String getLinkedInProfile() {
        return linkedInProfile;
    }

    public void setLinkedInProfile(String linkedInProfile) {
        this.linkedInProfile = linkedInProfile;
    }

    public String getFacebookProfile() {
        return facebookProfile;
    }

    public void setFacebookProfile(String facebookProfile) {
        this.facebookProfile = facebookProfile;
    }

    public String getTwitterProfile() {
        return twitterProfile;
    }

    public void setTwitterProfile(String twitterProfile) {
        this.twitterProfile = twitterProfile;
    }

    public String getAwards() {
        return awards;
    }

    public void setAwards(String awards) {
        this.awards = awards;
    }

    public String getPersonalWebsite() {
        return personalWebsite;
    }

    public void setPersonalWebsite(String personalWebsite) {
        this.personalWebsite = personalWebsite;
    }


    public boolean isAllFieldsEmpty() {

        if (skills.isEmpty() &&
                language.isEmpty() &&
                references.isEmpty() &&
                interest.isEmpty() &&
                other.isEmpty() &&
                linkedInProfile.isEmpty() &&
                facebookProfile.isEmpty() &&
                twitterProfile.isEmpty() &&
                awards.isEmpty() &&
                personalWebsite.isEmpty()
                ) {
            return true;
        } else {
            return false;
        }

    }

    public boolean isAnyFieldsEmpty() {

        if (skills.isEmpty() ||
                language.isEmpty() ||
                interest.isEmpty() ||
                other.isEmpty() ||
                linkedInProfile.isEmpty() ||
                facebookProfile.isEmpty() ||
                twitterProfile.isEmpty()
                ) {
            return true;
        } else {
            return false;
        }

    }
}
