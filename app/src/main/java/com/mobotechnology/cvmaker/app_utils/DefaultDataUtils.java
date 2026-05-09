package com.mobotechnology.cvmaker.app_utils;

import android.content.Context;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.database.MySQLiteAdapter;
import com.mobotechnology.cvmaker.module.form.about.model.AboutModel;
import com.mobotechnology.cvmaker.module.form.education.model.EducationModel;
import com.mobotechnology.cvmaker.module.form.experience.model.WorkExperienceModel;
import com.mobotechnology.cvmaker.module.form.other_info.model.OtherModel;
import com.mobotechnology.cvmaker.module.form.projects.model.ProjectModel;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.utils.SkuConstants;
import com.mobotechnology.cvmaker.singleton.UserJsonObject;
import com.mobotechnology.cvmaker.user_data.model.UserDetailsModel;

import java.util.ArrayList;

public class DefaultDataUtils {

    public static void setUpDefaultData(Context context) {

        settingUpEmptyDataToDatabase(context);
        saveCoverLetterDefaultData(context);

    }

    /**
     * Initialize default data
     */
    private static void settingUpEmptyDataToDatabase(Context context) {

        if (!MySQLiteAdapter.checkIfUserDataExists()) {
            AboutModel aboutModel = new AboutModel("", "", "", "", "", "", "", "", "", "", "", "", "");
            OtherModel otherModel = new OtherModel("", "", "", "", "", "", "", "", "", "");
            ArrayList<EducationModel> educationModelArrayList = new ArrayList<>();
            educationModelArrayList.add(new EducationModel("", "", "", "", ""));
            ArrayList<WorkExperienceModel> experienceModelArrayList = new ArrayList<>();
            experienceModelArrayList.add(new WorkExperienceModel("", "", "", "", ""));
            ArrayList<ProjectModel> projectModelArrayList = new ArrayList<>();
            projectModelArrayList.add(new ProjectModel("", "", "", "", ""));


            UserDetailsModel userDetailsModel = new UserDetailsModel(context,
                    aboutModel,
                    educationModelArrayList,
                    experienceModelArrayList,
                    projectModelArrayList,
                    otherModel);


            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_TEMPLATE_POSITION, 0 + ""); /** positing 0 represent template_1 **/
            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_TEMPLATE_NAME,
                    SkuConstants.template_1);
//            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_MODEL_NAME, "BASIC-FREE 1");
            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_MODEL_NAME, context.getResources().getString(R.string.basic) + " 1");
            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_SKU_NAME, SkuConstants.sku_free_1);
            AppUtils.saveDataInPreferences(context, AppConstants.USER_NAME, AppConstants.DEFAULT_NAME);


            UserJsonObject.getInstance().saveUserDetailModelToDatabaseMakingJsonObject(context, userDetailsModel, SkuConstants.template_1, true);

            /*** Save cover letter default data */
            DefaultDataUtils.saveCoverLetterDefaultData(context);

        }

    }

    public static void saveCoverLetterDefaultData(Context context) {

        if(AppUtils.getDataFromPreferences(context, AppConstants.COVER_LETTER_HEADER).isEmpty()){


            AppUtils.saveDataInPreferences(context, AppConstants.COVER_LETTER_HEADER, context.getResources().getString(R.string.addressed_to_message));
            AppUtils.saveDataInPreferences(context, AppConstants.COVER_LETTER_BODY, context.getResources().getString(R.string.body_message));
            AppUtils.saveDataInPreferences(context, AppConstants.COVER_LETTER_FOOTER, context.getResources().getString(R.string.footer_message));


        }
    }

}
