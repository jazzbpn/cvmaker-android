package com.mobotechnology.cvmaker.user_data.model;

import android.content.Context;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.module.form.about.model.AboutModel;
import com.mobotechnology.cvmaker.module.form.other_info.model.OtherModel;
import com.mobotechnology.cvmaker.module.form.education.model.EducationModel;
import com.mobotechnology.cvmaker.module.form.projects.model.ProjectModel;
import com.mobotechnology.cvmaker.module.form.experience.model.WorkExperienceModel;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Created by bpn on 11/23/16.
 */
public class UserDetailsModel implements Serializable {

    private Context context;
    private AboutModel aboutModel;
    private ArrayList<EducationModel> educationModelArrayList;
    private ArrayList<WorkExperienceModel> workExperienceModelArrayList;
    private ArrayList<ProjectModel> projectModelArrayList;
    private OtherModel otherModel;

    public UserDetailsModel() {
    }

    public UserDetailsModel(Context context, AboutModel aboutModel, ArrayList<EducationModel> educationModelArrayList, ArrayList<WorkExperienceModel> workExperienceModelArrayList, ArrayList<ProjectModel> projectModelArrayList, OtherModel otherModel) {
        this.context = context;
        this.aboutModel = aboutModel;
        this.educationModelArrayList = educationModelArrayList;
        this.workExperienceModelArrayList = workExperienceModelArrayList;
        this.projectModelArrayList = projectModelArrayList;
        this.otherModel = otherModel;
        replaceEmptyFieldWithData();
    }

    public AboutModel getAboutModel() {

        return aboutModel;
    }

    public void setAboutModel(AboutModel aboutModel) {
        this.aboutModel = aboutModel;
    }

    public ArrayList<EducationModel> getEducationModelArrayList() {
        return educationModelArrayList;
    }

    public void setEducationModelArrayList(ArrayList<EducationModel> educationModelArrayList) {
        this.educationModelArrayList = educationModelArrayList;
    }

    public ArrayList<WorkExperienceModel> getWorkExperienceModelArrayList() {
        return workExperienceModelArrayList;
    }

    public void setWorkExperienceModelArrayList(ArrayList<WorkExperienceModel> workExperienceModelArrayList) {
        this.workExperienceModelArrayList = workExperienceModelArrayList;
    }

    public ArrayList<ProjectModel> getProjectModelArrayList() {
        return projectModelArrayList;
    }

    public void setProjectModelArrayList(ArrayList<ProjectModel> projectModelArrayList) {
        this.projectModelArrayList = projectModelArrayList;
    }

    public OtherModel getOtherModel() {
        return otherModel;
    }

    public void setOtherModel(OtherModel otherModel) {
        this.otherModel = otherModel;
    }


    private void replaceEmptyFieldWithData() {

        if (aboutModel.isAllFieldsEmpty()
                && otherModel.isAllFieldsEmpty()
                && educationModelArrayList.get(0).isAllFieldsEmpty()
                && workExperienceModelArrayList.get(0).isAllFieldsEmpty()
                && projectModelArrayList.get(0).isAllFieldsEmpty()) {

            fillAllEmptyFieldsWithDemoDataTemplate();

        } else {

            if (aboutModel.getName().isEmpty()) {
                aboutModel.setName(context.getResources().getString(R.string.yourFirstName));
            }

            if (aboutModel.getLastName().isEmpty()) {
                aboutModel.setLastName(context.getResources().getString(R.string.yourLastName));
            }

            if (aboutModel.getPhone().isEmpty()) {
                aboutModel.setPhone(context.getResources().getString(R.string.yourPhoneNumber));
            }

            if (aboutModel.getEmail().isEmpty()) {
                aboutModel.setEmail(context.getResources().getString(R.string.youeEmailAddress));
            }

            if (aboutModel.getCountry().isEmpty()) {
                aboutModel.setCountry(context.getResources().getString(R.string.yourCountryName));
            }

            if (aboutModel.getCity().isEmpty()) {
                aboutModel.setCity(context.getResources().getString(R.string.yourCityName));
            }

            if (aboutModel.getStreetAddress().isEmpty()) {
                aboutModel.setStreetAddress(context.getResources().getString(R.string.yourStreetAddress));
            }

            if (aboutModel.getDay().isEmpty()) {
                aboutModel.setDay(context.getResources().getString(R.string.dobDay));
            }

            if (aboutModel.getMonth().isEmpty()) {
                aboutModel.setMonth(context.getResources().getString(R.string.dobMonth));
            }

            if (aboutModel.getYear().isEmpty()) {
                aboutModel.setYear(context.getResources().getString(R.string.dobYear));
            }


            if (otherModel.getSkills().isEmpty()) {
                otherModel.setSkills(context.getResources().getString(R.string.skillsList));
            }

            if (otherModel.getInterest().isEmpty()) {
                otherModel.setInterest(context.getResources().getString(R.string.yourInterest));
            }

            if (otherModel.getLanguage().isEmpty()) {
                otherModel.setLanguage(context.getResources().getString(R.string.languageYouKnow));
            }

            if (educationModelArrayList.get(0).getCollegeName().isEmpty()) {
                educationModelArrayList.get(0).setCollegeName(context.getResources().getString(R.string.yourUniversityName));
            }

            if (educationModelArrayList.get(0).getDegreeName().isEmpty()) {
                educationModelArrayList.get(0).setDegreeName(context.getResources().getString(R.string.yourDegree));
            }

            if (educationModelArrayList.get(0).getStartDate().isEmpty()) {
                educationModelArrayList.get(0).setStartDate("2010");
            }

            if (educationModelArrayList.get(0).getEndDate().isEmpty()) {
                educationModelArrayList.get(0).setEndDate("2015");
            }

        }

    }

    private void fillAllEmptyFieldsWithDemoDataTemplate() {

//        aboutModel.setName(context.getResources().getString(R.string.demo));
//        aboutModel.setLastName(context.getResources().getString(R.string.template));
//        aboutModel.setProfession(context.getResources().getString(R.string.designer));
//        aboutModel.setPhone("+1-541-754-3010");
//        aboutModel.setEmail("jazzbpn@gmail.com");
//        aboutModel.setCountry(context.getResources().getString(R.string.unitedState));
//        aboutModel.setCity(context.getResources().getString(R.string.losAngeles));
//        aboutModel.setStreetAddress(context.getResources().getString(R.string.alemedaStreet));
//        aboutModel.setDay("29");
//        aboutModel.setMonth("11");
//        aboutModel.setYear("1993");
//        aboutModel.setAboutYourself(context.getResources().getString(R.string.aboutYourselfMessage));
//
//        otherModel.setSkills(context.getResources().getString(R.string.skillsName));
//        otherModel.setLanguage(context.getResources().getString(R.string.languagesNames));
////        otherModel.setReferences(context.getResources().getString(R.string.certificationName));
//        otherModel.setInterest(context.getResources().getString(R.string.interestNames));
//        otherModel.setOther(context.getResources().getString(R.string.otherNameList));
//        otherModel.setLinkedInProfile("linkedin.com/yourname");
//        otherModel.setTwitterProfile("twitter.com/yourname");
//        otherModel.setFacebookProfile("facebook.com/yourname");
//        otherModel.setAwards(context.getResources().getString(R.string.awardsMessage));
//        otherModel.setPersonalWebsite("www.myblog.com");
//
//        educationModelArrayList.get(0).setCollegeName(context.getResources().getString(R.string.stanfordUniversity));
//        educationModelArrayList.get(0).setDegreeName(context.getResources().getString(R.string.bscIt));
//        educationModelArrayList.get(0).setStartDate("2010");
//        educationModelArrayList.get(0).setEndDate("2014");
//        educationModelArrayList.get(0).setSummary(context.getResources().getString(R.string.universitySummary));
//
//        workExperienceModelArrayList.get(0).setCompanyName(context.getResources().getString(R.string.companyName));
//        workExperienceModelArrayList.get(0).setJobTitle(context.getResources().getString(R.string.jobTitle));
//        workExperienceModelArrayList.get(0).setStartDate("2012");
//        workExperienceModelArrayList.get(0).setEndDate("2015");
//        workExperienceModelArrayList.get(0).setSummary(context.getResources().getString(R.string.workSummary));
//
//        projectModelArrayList.get(0).setCompanyName(context.getResources().getString(R.string.projectCompanyName));
//        projectModelArrayList.get(0).setProjectTitle(context.getResources().getString(R.string.projectTitleName));
//        projectModelArrayList.get(0).setStartDate("2012");
//        projectModelArrayList.get(0).setEndDate("2016");
//        projectModelArrayList.get(0).setSummary(context.getResources().getString(R.string.projectSummary));


        aboutModel.setName("Alan");
        aboutModel.setLastName("Walker");
        aboutModel.setProfession("Designer");
        aboutModel.setPhone("+1-541-754-3010");
        aboutModel.setEmail(AppConstants.DEFAULT_EMAIL);
        aboutModel.setCountry(context.getResources().getString(R.string.unitedState));
        aboutModel.setCity(context.getResources().getString(R.string.losAngeles));
        aboutModel.setStreetAddress(context.getResources().getString(R.string.alemedaStreet));
        aboutModel.setDay("29");
        aboutModel.setMonth("11");
        aboutModel.setYear("1993");
        aboutModel.setAboutYourself(context.getResources().getString(R.string.aboutYourselfMessage));

        otherModel.setSkills(context.getResources().getString(R.string.skillsName));
        otherModel.setLanguage(context.getResources().getString(R.string.languagesNames));
        otherModel.setReferences("");
        otherModel.setInterest(context.getResources().getString(R.string.interestNames));
        otherModel.setReferences("");
        otherModel.setOther(context.getResources().getString(R.string.otherNameList));
        otherModel.setLinkedInProfile("linkedin.com/ResumePDF.com");
        otherModel.setTwitterProfile("twitter.com/ResumePDF.com");
        otherModel.setFacebookProfile("facebook.com/ResumePDF.com");
        otherModel.setAwards(context.getResources().getString(R.string.awardsMessage));
        otherModel.setPersonalWebsite("www.myblog.com");

        educationModelArrayList.get(0).setCollegeName(context.getResources().getString(R.string.stanfordUniversity));
        educationModelArrayList.get(0).setDegreeName(context.getResources().getString(R.string.bscIt));
        educationModelArrayList.get(0).setStartDate("2010");
        educationModelArrayList.get(0).setEndDate("2014");
        educationModelArrayList.get(0).setSummary(context.getResources().getString(R.string.universitySummary));

        workExperienceModelArrayList.get(0).setCompanyName(context.getResources().getString(R.string.companyName));
        workExperienceModelArrayList.get(0).setJobTitle(context.getResources().getString(R.string.jobTitle));
        workExperienceModelArrayList.get(0).setStartDate("2012");
        workExperienceModelArrayList.get(0).setEndDate("2015");
        workExperienceModelArrayList.get(0).setSummary(context.getResources().getString(R.string.workSummary));

        projectModelArrayList.get(0).setCompanyName(context.getResources().getString(R.string.projectCompanyName));
        projectModelArrayList.get(0).setProjectTitle(context.getResources().getString(R.string.projectTitleName));
        projectModelArrayList.get(0).setStartDate("2012");
        projectModelArrayList.get(0).setEndDate("2016");
        projectModelArrayList.get(0).setSummary(context.getResources().getString(R.string.projectSummary));


    }
}
