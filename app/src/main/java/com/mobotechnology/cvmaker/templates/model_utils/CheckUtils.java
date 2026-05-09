package com.mobotechnology.cvmaker.templates.model_utils;

import com.mobotechnology.cvmaker.module.form.about.model.AboutModel;
import com.mobotechnology.cvmaker.module.form.other_info.model.OtherModel;

public class CheckUtils {

    public static boolean ifAddressNotEmpty(AboutModel aboutModel) {
        if (!aboutModel.getStreetAddress().trim().isEmpty() ||
                !aboutModel.getCity().trim().isEmpty() ||
                !aboutModel.getCountry().trim().isEmpty()
        ) {
            return true;
        }
        return false;
    }

    public static boolean ifDOBNotEmpty(AboutModel aboutModel) {
        if (!aboutModel.getDay().trim().isEmpty() ||
                !aboutModel.getMonth().trim().isEmpty() ||
                !aboutModel.getYear().trim().isEmpty()
        ) {
            return true;
        }
        return false;
    }

    public static boolean ifSocialProfileNotEmpty(OtherModel otherModel) {
        if (!otherModel.getFacebookProfile().trim().isEmpty() ||
                !otherModel.getTwitterProfile().trim().isEmpty() ||
                !otherModel.getLinkedInProfile().trim().isEmpty()
        ) {
            return true;
        }
        return false;
    }

    public static boolean ifOtherInfoNotEmpty(OtherModel otherModel) {
        if (!otherModel.getInterest().trim().isEmpty() ||
                !otherModel.getSkills().trim().isEmpty() ||
                !otherModel.getLanguage().trim().isEmpty() ||
                !otherModel.getReferences().trim().isEmpty() ||
                !otherModel.getOther().trim().isEmpty() ||
                !otherModel.getAwards().trim().isEmpty()
        ) {
            return true;
        }
        return false;
    }


}
