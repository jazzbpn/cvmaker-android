package com.mobotechnology.cvmaker.singleton;

import android.content.Context;

import com.mobotechnology.cvmaker.module.form.about.model.AboutModel;
import com.mobotechnology.cvmaker.module.form.other_info.model.OtherModel;
import com.mobotechnology.cvmaker.module.form.education.model.EducationModel;
import com.mobotechnology.cvmaker.module.form.projects.model.ProjectModel;
import com.mobotechnology.cvmaker.module.form.experience.model.WorkExperienceModel;
import com.mobotechnology.cvmaker.database.MySQLiteAdapter;
import com.mobotechnology.cvmaker.user_data.model.UserDetailsModel;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.AppUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class UserJsonObject {

    private static UserJsonObject userJsonObject;
    private static JSONObject jsonObject;

    private UserJsonObject() {
    }

    public static UserJsonObject getInstance() {
        if (userJsonObject == null) {
            userJsonObject = new UserJsonObject();
            if (MySQLiteAdapter.checkIfUserDataExists()) {
                try {
                    jsonObject = new JSONObject(MySQLiteAdapter.getUserDataFromTable());
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            } else {
                jsonObject = new JSONObject();
            }
        }

        return userJsonObject;
    }

    /**
     * Save user data as json Object
     */
    public void saveUserDetailModelToDatabaseMakingJsonObject(Context context, UserDetailsModel userDetailsModel, String template_name, Boolean defaultDataEnabled) {

        try {
            /** Template Name */
            String skuName = AppUtils.getDataFromPreferences(context , AppConstants.SELECTED_SKU_NAME);
            skuName = skuName.substring(skuName.lastIndexOf(".") + 1, skuName.length());

            jsonObject.put("template_name", skuName);

            /** About Model */
            if (userDetailsModel.getAboutModel() != null || defaultDataEnabled) {
                jsonObject.put("name", userDetailsModel.getAboutModel().getName());
                jsonObject.put("lastName", userDetailsModel.getAboutModel().getLastName());
                jsonObject.put("profession", userDetailsModel.getAboutModel().getProfession());
                jsonObject.put("phone", userDetailsModel.getAboutModel().getPhone());
                jsonObject.put("email", userDetailsModel.getAboutModel().getEmail());
                jsonObject.put("country", userDetailsModel.getAboutModel().getCountry());
                jsonObject.put("city", userDetailsModel.getAboutModel().getCity());
                jsonObject.put("streetAddress", userDetailsModel.getAboutModel().getStreetAddress());
                jsonObject.put("day", userDetailsModel.getAboutModel().getDay());
                jsonObject.put("month", userDetailsModel.getAboutModel().getMonth());
                jsonObject.put("year", userDetailsModel.getAboutModel().getYear());
                jsonObject.put("aboutYourself", userDetailsModel.getAboutModel().getAboutYourself());
                jsonObject.put("userProfilePicUri", userDetailsModel.getAboutModel().getUserProfilePicUri());
            }


            /** Other Model */
            if (userDetailsModel.getOtherModel() != null || defaultDataEnabled) {
                jsonObject.put("skills", userDetailsModel.getOtherModel().getSkills());
                jsonObject.put("language", userDetailsModel.getOtherModel().getLanguage());
                jsonObject.put("certification", userDetailsModel.getOtherModel().getReferences());
                jsonObject.put("interest", userDetailsModel.getOtherModel().getInterest());
                jsonObject.put("other", userDetailsModel.getOtherModel().getOther());
                jsonObject.put("linkedInProfile", userDetailsModel.getOtherModel().getLinkedInProfile());
                jsonObject.put("facebookProfile", userDetailsModel.getOtherModel().getFacebookProfile());
                jsonObject.put("twitterProfile", userDetailsModel.getOtherModel().getTwitterProfile());
                jsonObject.put("awards", userDetailsModel.getOtherModel().getAwards());
                jsonObject.put("personalWebsite", userDetailsModel.getOtherModel().getPersonalWebsite());
            }


            /** Education Model */
            if (userDetailsModel.getEducationModelArrayList() != null || defaultDataEnabled) {
                JSONArray educationJsonArray = new JSONArray();
                for (int i = 0; i < userDetailsModel.getEducationModelArrayList().size(); i++) {

                    JSONObject educationJsonObject = new JSONObject();
                    educationJsonObject.put("collegeName", userDetailsModel.getEducationModelArrayList().get(i).getCollegeName());
                    educationJsonObject.put("degreeName", userDetailsModel.getEducationModelArrayList().get(i).getDegreeName());
                    educationJsonObject.put("startDate", userDetailsModel.getEducationModelArrayList().get(i).getStartDate());
                    educationJsonObject.put("endDate", userDetailsModel.getEducationModelArrayList().get(i).getEndDate());
                    educationJsonObject.put("summary", userDetailsModel.getEducationModelArrayList().get(i).getSummary());

                    educationJsonArray.put(educationJsonObject);
                }
                jsonObject.put("education", educationJsonArray);
            }


            /** Work Experience Model */
            if (userDetailsModel.getWorkExperienceModelArrayList() != null || defaultDataEnabled) {
                JSONArray experienceJsonArray = new JSONArray();
                for (int i = 0; i < userDetailsModel.getWorkExperienceModelArrayList().size(); i++) {

                    JSONObject experienceJsonObject = new JSONObject();
                    experienceJsonObject.put("companyName", userDetailsModel.getWorkExperienceModelArrayList().get(i).getCompanyName());
                    experienceJsonObject.put("jobTitle", userDetailsModel.getWorkExperienceModelArrayList().get(i).getJobTitle());
                    experienceJsonObject.put("startDate", userDetailsModel.getWorkExperienceModelArrayList().get(i).getStartDate());
                    experienceJsonObject.put("endDate", userDetailsModel.getWorkExperienceModelArrayList().get(i).getEndDate());
                    experienceJsonObject.put("summary", userDetailsModel.getWorkExperienceModelArrayList().get(i).getSummary());

                    experienceJsonArray.put(experienceJsonObject);
                }
                jsonObject.put("work_experience", experienceJsonArray);
            }


            /** Project Model */
            if (userDetailsModel.getProjectModelArrayList() != null || defaultDataEnabled) {
                JSONArray projectJsonArray = new JSONArray();
                for (int i = 0; i < userDetailsModel.getProjectModelArrayList().size(); i++) {

                    JSONObject projectJsonObject = new JSONObject();
                    projectJsonObject.put("companyName", userDetailsModel.getProjectModelArrayList().get(i).getCompanyName());
                    projectJsonObject.put("projectTitle", userDetailsModel.getProjectModelArrayList().get(i).getProjectTitle());
                    projectJsonObject.put("startDate", userDetailsModel.getProjectModelArrayList().get(i).getStartDate());
                    projectJsonObject.put("endDate", userDetailsModel.getProjectModelArrayList().get(i).getEndDate());
                    projectJsonObject.put("summary", userDetailsModel.getProjectModelArrayList().get(i).getSummary());

                    projectJsonArray.put(projectJsonObject);
                }
                jsonObject.put("projects", projectJsonArray);
            }

            AppUtils.showLog("ShowJsonData: ", jsonObject.toString());
        } catch (JSONException e) {
            e.printStackTrace();
        }

        AppUtils.saveDataInPreferences(context , AppConstants.USER_JSON_OBJECT , jsonObject.toString());
        MySQLiteAdapter.insertIntoUserDataTable(jsonObject.toString(), template_name);

    }


    public static UserDetailsModel getUserDetailDetainModelJson(String userDetailJsonString, String model_name) {

        UserDetailsModel userDetailsModel = new UserDetailsModel();

        try {
            JSONObject jsonObject = new JSONObject(userDetailJsonString);

            /** Template Name */
            String template_name = jsonObject.optString("template_name");

            /** About Model */
            if (model_name.equals(AppConstants.ABOUT_MODEL)) {
                AboutModel aboutModel = new AboutModel();
                aboutModel.setName(jsonObject.optString("name"));
                aboutModel.setLastName(jsonObject.optString("lastName"));
                aboutModel.setProfession(jsonObject.optString("profession"));
                aboutModel.setPhone(jsonObject.optString("phone"));
                aboutModel.setEmail(jsonObject.optString("email"));
                aboutModel.setCountry(jsonObject.optString("country"));
                aboutModel.setCity(jsonObject.optString("city"));
                aboutModel.setStreetAddress(jsonObject.optString("streetAddress"));
                aboutModel.setDay(jsonObject.optString("day"));
                aboutModel.setMonth(jsonObject.optString("month"));
                aboutModel.setYear(jsonObject.optString("year"));
                aboutModel.setAboutYourself(jsonObject.optString("aboutYourself"));
                aboutModel.setUserProfilePicUri(jsonObject.optString("userProfilePicUri"));
                userDetailsModel.setAboutModel(aboutModel);

            }


            /** Other Model */
            if (model_name.equals(AppConstants.ADDITIONAL_INFO_MODEL)) {
                OtherModel otherModel = new OtherModel();
                otherModel.setSkills(jsonObject.optString("skills"));
                otherModel.setLanguage(jsonObject.optString("language"));
                otherModel.setReferences(jsonObject.optString("certification"));
                otherModel.setInterest(jsonObject.optString("interest"));
                otherModel.setOther(jsonObject.optString("other"));
                otherModel.setLinkedInProfile(jsonObject.optString("linkedInProfile"));
                otherModel.setFacebookProfile(jsonObject.optString("facebookProfile"));
                otherModel.setTwitterProfile(jsonObject.optString("twitterProfile"));
                otherModel.setAwards(jsonObject.optString("awards"));
                otherModel.setPersonalWebsite(jsonObject.optString("personalWebsite"));
                userDetailsModel.setOtherModel(otherModel);
            }


            /** Education Model */
            if (model_name.equals(AppConstants.EDUCATION_MODEL)) {
                ArrayList<EducationModel> educationModelArrayList = new ArrayList<>();
                if (jsonObject.has("education")) {
                    JSONArray educationJsonArray = jsonObject.getJSONArray("education");
                    for (int i = 0; i < educationJsonArray.length(); i++) {

                        JSONObject educationJsonObject = educationJsonArray.getJSONObject(i);
                        if (educationJsonObject.length() != 0) {
                            EducationModel educationModel = new EducationModel(
                                    educationJsonObject.optString("collegeName"),
                                    educationJsonObject.optString("degreeName")
                                    , educationJsonObject.optString("startDate"),
                                    educationJsonObject.optString("endDate"),
                                    educationJsonObject.optString("summary"));
                            educationModelArrayList.add(educationModel);
                        }
                    }
                    userDetailsModel.setEducationModelArrayList(educationModelArrayList);
                }
            }


            /** Work Experience Model */
            if (model_name.equals(AppConstants.EXPERIENCE_MODEL)) {
                ArrayList<WorkExperienceModel> experienceModelArrayList = new ArrayList<>();
                if (jsonObject.has("work_experience")) {
                    JSONArray experienceJsonArray = jsonObject.getJSONArray("work_experience");
                    for (int i = 0; i < experienceJsonArray.length(); i++) {

                        JSONObject experienceJsonObject = experienceJsonArray.getJSONObject(i);
                        if (experienceJsonObject.length() != 0) {
                            WorkExperienceModel workExperienceModel = new WorkExperienceModel(
                                    experienceJsonObject.optString("companyName"),
                                    experienceJsonObject.optString("jobTitle"),
                                    experienceJsonObject.optString("startDate"),
                                    experienceJsonObject.optString("endDate"),
                                    experienceJsonObject.optString("summary"));
                            experienceModelArrayList.add(workExperienceModel);
                        }
                    }
                    userDetailsModel.setWorkExperienceModelArrayList(experienceModelArrayList);
                }

            }


            /** Project Model */
            if (model_name.equals(AppConstants.PROJECT_MODEL)) {
                ArrayList<ProjectModel> projectModelArrayList = new ArrayList<>();
                if (jsonObject.has("projects")) {
                    JSONArray projectsJsonArray = jsonObject.getJSONArray("projects");
                    for (int i = 0; i < projectsJsonArray.length(); i++) {

                        JSONObject projectsJsonObject = projectsJsonArray.getJSONObject(i);
                        if (projectsJsonObject.length() != 0) {
                            ProjectModel projectModel = new ProjectModel(
                                    projectsJsonObject.optString("companyName"),
                                    projectsJsonObject.optString("projectTitle"),
                                    projectsJsonObject.optString("startDate"),
                                    projectsJsonObject.optString("endDate"),
                                    projectsJsonObject.optString("summary"));
                            projectModelArrayList.add(projectModel);
                        }
                    }
                    userDetailsModel.setProjectModelArrayList(projectModelArrayList);
                }

            }

            AppUtils.showLog("ShowJsonData: ", jsonObject.toString());
        } catch (JSONException e) {
            e.printStackTrace();
        }


        return userDetailsModel;

    }


    public static UserDetailsModel getUserDetailDetainModelJson(String userDetailJsonString){

        UserDetailsModel userDetailsModel = new UserDetailsModel();

        try {
            JSONObject jsonObject = new JSONObject(userDetailJsonString);

            /** Template Name */
            String template_name = jsonObject.optString("template_name");

            /** About Model */
            AboutModel aboutModel = new AboutModel();
            aboutModel.setName(jsonObject.optString("name"));
            aboutModel.setLastName(jsonObject.optString("lastName"));
            aboutModel.setProfession(jsonObject.optString("profession"));
            aboutModel.setPhone(jsonObject.optString("phone"));
            aboutModel.setEmail(jsonObject.optString("email"));
            aboutModel.setCountry(jsonObject.optString("country"));
            aboutModel.setCity(jsonObject.optString("city"));
            aboutModel.setStreetAddress(jsonObject.optString("streetAddress"));
            aboutModel.setDay(jsonObject.optString("day"));
            aboutModel.setMonth(jsonObject.optString("month"));
            aboutModel.setYear(jsonObject.optString("year"));
            aboutModel.setAboutYourself(jsonObject.optString("aboutYourself"));
            aboutModel.setUserProfilePicUri(jsonObject.optString("userProfilePicUri"));

            /** Other Model */
            OtherModel otherModel = new OtherModel();
            otherModel.setSkills(jsonObject.optString("skills"));
            otherModel.setLanguage(jsonObject.optString("language"));
            otherModel.setReferences(jsonObject.optString("certification"));
            otherModel.setInterest(jsonObject.optString("interest"));
            otherModel.setOther(jsonObject.optString("other"));
            otherModel.setLinkedInProfile(jsonObject.optString("linkedInProfile"));
            otherModel.setFacebookProfile(jsonObject.optString("facebookProfile"));
            otherModel.setTwitterProfile(jsonObject.optString("twitterProfile"));
            otherModel.setAwards(jsonObject.optString("awards"));
            otherModel.setPersonalWebsite(jsonObject.optString("personalWebsite"));

            /** Education Model */
            ArrayList<EducationModel> educationModelArrayList = new ArrayList<>();
            JSONArray educationJsonArray = jsonObject.has("education") ? jsonObject.getJSONArray("education") : new JSONArray(); // missing in data from older versions
            for(int i = 0 ; i < educationJsonArray.length(); i++ ){

                JSONObject educationJsonObject = educationJsonArray.getJSONObject(i);
                if(educationJsonObject.length() != 0){
                    EducationModel educationModel = new EducationModel(
                            educationJsonObject.optString("collegeName") ,
                            educationJsonObject.optString("degreeName")
                            , educationJsonObject.optString("startDate") ,
                            educationJsonObject.optString("endDate") ,
                            educationJsonObject.optString("summary"));
                    educationModelArrayList.add(educationModel);
                }
            }

            /** Work Experience Model */
            ArrayList<WorkExperienceModel> experienceModelArrayList = new ArrayList<>();
            JSONArray experienceJsonArray = jsonObject.has("work_experience") ? jsonObject.getJSONArray("work_experience") : new JSONArray(); // missing in data from older versions
            for(int i = 0 ; i < experienceJsonArray.length(); i++ ){

                JSONObject experienceJsonObject = experienceJsonArray.getJSONObject(i);
                if(experienceJsonObject.length() != 0) {
                    WorkExperienceModel workExperienceModel = new WorkExperienceModel(
                            experienceJsonObject.optString("companyName") ,
                            experienceJsonObject.optString("jobTitle"),
                            experienceJsonObject.optString("startDate") ,
                            experienceJsonObject.optString("endDate") ,
                            experienceJsonObject.optString("summary"));
                    experienceModelArrayList.add(workExperienceModel);
                }
            }

            /** Project Model */
            ArrayList<ProjectModel> projectModelArrayList = new ArrayList<>();
            JSONArray projectsJsonArray = jsonObject.has("projects") ? jsonObject.getJSONArray("projects") : new JSONArray(); // missing in data from older versions
            for(int i = 0 ; i < projectsJsonArray.length(); i++ ){

                JSONObject projectsJsonObject = projectsJsonArray.getJSONObject(i);
                if(projectsJsonObject.length() != 0){
                    ProjectModel projectModel = new ProjectModel(
                            projectsJsonObject.optString("companyName") ,
                            projectsJsonObject.optString("projectTitle"),
                            projectsJsonObject.optString("startDate") ,
                            projectsJsonObject.optString("endDate") ,
                            projectsJsonObject.optString("summary"));
                    projectModelArrayList.add(projectModel);
                }
            }


            userDetailsModel.setAboutModel(aboutModel);
            userDetailsModel.setOtherModel(otherModel);
            userDetailsModel.setEducationModelArrayList(educationModelArrayList);
            userDetailsModel.setWorkExperienceModelArrayList(experienceModelArrayList);
            userDetailsModel.setProjectModelArrayList(projectModelArrayList);

            AppUtils.showLog("ShowJsonData: " , jsonObject.toString());
        } catch (JSONException e) {
            e.printStackTrace();
        }


        return userDetailsModel;

    }

}