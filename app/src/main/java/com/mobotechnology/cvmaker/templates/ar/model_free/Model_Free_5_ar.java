package com.mobotechnology.cvmaker.templates.ar.model_free;

import android.content.Context;
import android.graphics.Color;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.draw.DottedLineSeparator;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.module.settings.ResumeSettingsPreferences;
import com.mobotechnology.cvmaker.module.settings.settings_fonts.utils.SettingConstants;
import com.mobotechnology.cvmaker.templates.constants.FontConstants;
import com.mobotechnology.cvmaker.templates.constants.PageConstants;
import com.mobotechnology.cvmaker.templates.model_utils.CheckUtils;
import com.mobotechnology.cvmaker.templates.model_utils.CoverLetter;
import com.mobotechnology.cvmaker.templates.model_utils.CvUtils;
import com.mobotechnology.cvmaker.templates.model_utils.ResumeConstants;
import com.mobotechnology.cvmaker.templates.model_utils.ResumeUtils;
import com.mobotechnology.cvmaker.templates.model_utils.UnicodeUtils;
import com.mobotechnology.cvmaker.templates.model_utils.UserSignatureResume;
import com.mobotechnology.cvmaker.user_data.model.UserDetailsModel;

import java.io.FileOutputStream;

/**
 * Created by bpn on 11/24/16.
 */
public class Model_Free_5_ar {

    private float font_size_name = FontConstants.FONT_SIZE_NAME;
    private float font_size_description = FontConstants.FONT_SIZE_DESCRIPTION;
    private float font_size_title = FontConstants.FONT_SIZE_TITLE;
    private float font_size_sub_title = FontConstants.FONT_SIZE_SUB_TITLE;
    private float font_size_profession = FontConstants.FONT_SIZE_PROFESSION;

    private UserDetailsModel userDetailsModel;
    private FileOutputStream fileOutputStream;
    private Context context;
    private String baseColorString = "";
    private BaseColor baseColor;

    public Model_Free_5_ar(UserDetailsModel userDetailsModel, FileOutputStream fileOutputStream, Context context, String baseColorString) {
        this.userDetailsModel = userDetailsModel;
        this.fileOutputStream = fileOutputStream;
        this.context = context;
        this.baseColorString = baseColorString;
        generatePdfTask();
    }
    

    /**
     * Generate Model_2 PDF task
     */
    private void generatePdfTask() {

        if (baseColorString.isEmpty()) {
            baseColor = new BaseColor(5, 62, 114);
        } else {
            baseColor = new BaseColor(Color.parseColor(baseColorString));
        }

        Document doc = null;
        try {

            settingUpFontSizeAccToPrefs();
            String selectedFontName = UnicodeUtils.getFontName(context);


            int padding = 50;

            float relativeWidth[] = {7, 3};
            PdfPTable table = new PdfPTable(relativeWidth);
            table.setWidthPercentage(100);
            table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

            Font titleFont = FontFactory.getFont(selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title, Font.BOLD, baseColor);
            Font descriptionTitleFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title, Font.BOLD, BaseColor.DARK_GRAY);
            Font descriptionSubTitleFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_sub_title, Font.BOLD, BaseColor.LIGHT_GRAY);
            Font descriptionContentFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.BLACK);
            Font created_at_font = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, baseColor);


            /**
             * Full Name Task
             * */


            Font nameFont = FontFactory.getFont(selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_name, Font.BOLD, baseColor);
            Phrase mPhrase = CvUtils.getFromFontSelector2(userDetailsModel.getAboutModel().getName()
                    + " " + userDetailsModel.getAboutModel().getLastName(), nameFont);
            Paragraph paragraphName = new Paragraph(mPhrase);


            PdfPTable nameAddressTable = new PdfPTable(relativeWidth);
            nameAddressTable.setWidthPercentage(100);
            nameAddressTable.setHorizontalAlignment(Element.ALIGN_CENTER);
            nameAddressTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

            PdfPCell nameAddressCell = new PdfPCell();
            nameAddressCell.setBorder(Rectangle.NO_BORDER);
            nameAddressCell.setColspan(2);
            nameAddressCell.addElement(CvUtils.createSpacing(-10));
            nameAddressCell.addElement(paragraphName);

            /**
             * Address and Mobile Task
             * */
            String address = userDetailsModel.getAboutModel().getStreetAddress() + " " + userDetailsModel.getAboutModel().getCity() + " " + userDetailsModel.getAboutModel().getCountry();
            String mobile = userDetailsModel.getAboutModel().getPhone();
            String email = userDetailsModel.getAboutModel().getEmail();
            String birthDay = "";
            if (CheckUtils.ifDOBNotEmpty(userDetailsModel.getAboutModel())) {
                birthDay = userDetailsModel.getAboutModel().getDay() + "/" +
                        userDetailsModel.getAboutModel().getMonth() + "/" +
                        userDetailsModel.getAboutModel().getYear();
            }
            String userInfo = address + "   " + birthDay + "\n" + mobile + "   " + email;
            if (!userInfo.trim().isEmpty()) {
                Paragraph paragraphAddress = new Paragraph(CvUtils.getFromFontSelector(userInfo, descriptionSubTitleFont));
                paragraphAddress.setSpacingBefore(4);
                paragraphAddress.setSpacingAfter(20);
                paragraphAddress.setAlignment(Element.ALIGN_LEFT);
//            paragraphAddress.setAlignment(Element.ALIGN_CENTER);
                nameAddressCell.addElement(paragraphAddress);
                nameAddressCell.addElement(dottedLineSeparatorBold()); /**Dotted line Saperator */
            }

//            nameAddressCell.setPaddingBottom(20);
            nameAddressCell.setHorizontalAlignment(Element.ALIGN_MIDDLE);
            nameAddressTable.addCell(nameAddressCell);

            PdfPCell headerCell = new PdfPCell();
            headerCell.setBorder(Rectangle.NO_BORDER);
            headerCell.setBackgroundColor(BaseColor.WHITE);
            headerCell.setColspan(2);
            headerCell.setPaddingLeft(padding);
            headerCell.setPaddingRight(padding);
            headerCell.setPaddingTop(20);
            headerCell.addElement(nameAddressTable);


            /**
             * TODO About Row START
             * */

            /** Title Cell*/
            PdfPCell titleCellAbout = new PdfPCell(new Phrase());
            titleCellAbout.setPaddingLeft(padding);
            titleCellAbout.setPaddingRight(padding);
            titleCellAbout.setBorder(Rectangle.NO_BORDER);
            titleCellAbout.setPaddingTop(5);
            titleCellAbout.setColspan(2);
            titleCellAbout.setBackgroundColor(BaseColor.WHITE);

            /** Description Cell*/
//            PdfPCell descriptionCellAbout = new PdfPCell(new Phrase());
//            descriptionCellAbout.setPaddingRight(padding);
//            descriptionCellAbout.setBorder(Rectangle.NO_BORDER);
//            descriptionCellAbout.setPaddingTop(5);
//            descriptionCellAbout.setBackgroundColor(BaseColor.WHITE);


//            titleCellAbout.addElement(new Paragraph(
//                    context.getResources().getString(R.string.aboutMe), titleFont));
//            descriptionCellAbout.addElement(new Paragraph(
//                    context.getResources().getString(R.string.detailInfo), descriptionTitleFont));

            /** MySummary*/
            if (!userDetailsModel.getAboutModel().getAboutYourself().isEmpty()) {
                titleCellAbout.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getSummary(context), titleFont)));
                titleCellAbout.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(userDetailsModel.getAboutModel().getAboutYourself(),
                                descriptionContentFont)));
            }

            titleCellAbout.addElement(new Paragraph("\n"));
            /**
             * TODO About Row END
             * */


            /**
             * TODO Skills Row START
             * */

            /** Title Cell*/
            PdfPCell titleCellSkills = new PdfPCell(new Phrase());
            titleCellSkills.setPaddingLeft(padding);
            titleCellSkills.setPaddingRight(padding);
            titleCellSkills.setColspan(2);
            titleCellSkills.setBorder(Rectangle.NO_BORDER);
            titleCellSkills.setBackgroundColor(BaseColor.WHITE);


            /** Description Cell*/
//            PdfPCell descriptionCellSkills = new PdfPCell(new Phrase());
//            descriptionCellSkills.setPaddingRight(padding);
//            descriptionCellSkills.setBorder(Rectangle.NO_BORDER);
//            descriptionCellSkills.setBackgroundColor(BaseColor.WHITE);

            titleCellSkills.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getSkills(context), titleFont)));
            titleCellSkills.addElement(dottedLineSeparatorLight());
            titleCellSkills.addElement(new Paragraph("\n"));
            titleCellSkills.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getSkills(), descriptionContentFont)));
            titleCellSkills.addElement(new Paragraph("\n"));

            /**
             * TODO Skills Row END
             * */


            /**
             * TODO LANGUAGE Row START
             * */

            /** Title Cell*/
            PdfPCell titleCellLanguage = new PdfPCell(new Phrase());
            titleCellLanguage.setPaddingLeft(padding);
            titleCellLanguage.setPaddingRight(padding);
            titleCellLanguage.setColspan(2);
            titleCellLanguage.setBorder(Rectangle.NO_BORDER);
            titleCellLanguage.setBackgroundColor(BaseColor.WHITE);


            /** Description Cell*/
//            PdfPCell descriptionCellLanguage = new PdfPCell(new Phrase());
//            descriptionCellLanguage.setPaddingRight(padding);
//            descriptionCellLanguage.setBorder(Rectangle.NO_BORDER);
//            descriptionCellLanguage.setBackgroundColor(BaseColor.WHITE);

            if (!userDetailsModel.getOtherModel().getLanguage().trim().isEmpty()) {
                titleCellLanguage.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getLanguage(context), titleFont)));
                titleCellLanguage.addElement(dottedLineSeparatorLight());
                titleCellLanguage.addElement(new Paragraph("\n"));
                titleCellLanguage.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getLanguage(), descriptionContentFont)));
                titleCellLanguage.addElement(new Paragraph("\n"));
            }

            /**
             * TODO LANGUAGE Row END
             * */


            /**
             * TODO INTEREST Row START
             * */

            /** Title Cell*/
            PdfPCell titleCellInterest = new PdfPCell(new Phrase());
            titleCellInterest.setPaddingLeft(padding);
            titleCellInterest.setPaddingRight(padding);
            titleCellInterest.setColspan(2);
            titleCellInterest.setBorder(Rectangle.NO_BORDER);
            titleCellInterest.setBackgroundColor(BaseColor.WHITE);


            /** Description Cell*/
//            PdfPCell descriptionCellInterest = new PdfPCell(new Phrase());
//            descriptionCellInterest.setPaddingRight(padding);
//            descriptionCellInterest.setBorder(Rectangle.NO_BORDER);
//            descriptionCellInterest.setBackgroundColor(BaseColor.WHITE);


            if (!userDetailsModel.getOtherModel().getInterest().trim().isEmpty()) {
                titleCellInterest.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getInterest(context), titleFont)));
                titleCellInterest.addElement(dottedLineSeparatorLight());
                titleCellInterest.addElement(new Paragraph("\n"));
                titleCellInterest.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getInterest(), descriptionContentFont)));
                titleCellInterest.addElement(new Paragraph("\n"));
            }

            /**
             * TODO INTEREST Row END
             * */


            /**
             * TODO CERTIFICATE Row START
             * */

            /** Title Cell*/
            PdfPCell titleCellCertificate = new PdfPCell(new Phrase());
            titleCellCertificate.setPaddingLeft(padding);
            titleCellCertificate.setPaddingRight(padding);
            titleCellCertificate.setColspan(2);
            titleCellCertificate.setBorder(Rectangle.NO_BORDER);
            titleCellCertificate.setBackgroundColor(BaseColor.WHITE);


            /** Description Cell*/
//            PdfPCell descriptionCellCertificate = new PdfPCell(new Phrase());
//            descriptionCellCertificate.setPaddingRight(padding);
//            descriptionCellCertificate.setBorder(Rectangle.NO_BORDER);
//            descriptionCellCertificate.setBackgroundColor(BaseColor.WHITE);


            titleCellCertificate.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getReference(context), titleFont)));
            titleCellCertificate.addElement(dottedLineSeparatorLight());
            titleCellCertificate.addElement(new Paragraph("\n"));
            titleCellCertificate.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getReferences(), descriptionContentFont)));
            titleCellCertificate.addElement(new Paragraph("\n"));

            /**
             * TODO CERTIFICATE Row END
             * */


            /**
             * TODO AWARDS Row START
             * */

            /** Title Cell*/
            PdfPCell titleCellAwards = new PdfPCell(new Phrase());
            titleCellAwards.setPaddingLeft(padding);
            titleCellAwards.setPaddingRight(padding);
            titleCellAwards.setColspan(2);
            titleCellAwards.setBorder(Rectangle.NO_BORDER);
            titleCellAwards.setBackgroundColor(BaseColor.WHITE);


            /** Description Cell*/
//            PdfPCell descriptionCellAwards = new PdfPCell(new Phrase());
//            descriptionCellAwards.setPaddingRight(padding);
//            descriptionCellAwards.setBorder(Rectangle.NO_BORDER);
//            descriptionCellAwards.setBackgroundColor(BaseColor.WHITE);


            titleCellAwards.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getAwards(context), titleFont)));
            titleCellAwards.addElement(dottedLineSeparatorLight());
            titleCellAwards.addElement(new Paragraph("\n"));
            titleCellAwards.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getAwards(), descriptionContentFont)));
            titleCellAwards.addElement(new Paragraph("\n"));

            /**
             * TODO AWARDS Row END
             * */


            /**
             * TODO AWARDS Row START
             * */

            /** Title Cell*/
            PdfPCell titleCellSocial = new PdfPCell(new Phrase());
            titleCellSocial.setPaddingLeft(padding);
            titleCellSocial.setPaddingRight(padding);
            titleCellSocial.setColspan(2);
            titleCellSocial.setBorder(Rectangle.NO_BORDER);
            titleCellSocial.setBackgroundColor(BaseColor.WHITE);


            /** Description Cell*/
//            PdfPCell descriptionCellSocial = new PdfPCell(new Phrase());
//            descriptionCellSocial.setPaddingRight(padding);
//            descriptionCellSocial.setBorder(Rectangle.NO_BORDER);
//            descriptionCellSocial.setBackgroundColor(BaseColor.WHITE);


            String linkedIn = userDetailsModel.getOtherModel().getLinkedInProfile();
            String facebook = userDetailsModel.getOtherModel().getFacebookProfile();
            String twitter = userDetailsModel.getOtherModel().getTwitterProfile();

            if (!userDetailsModel.getOtherModel().getLinkedInProfile().isEmpty() ||
                    !userDetailsModel.getOtherModel().getFacebookProfile().isEmpty() ||
                    !userDetailsModel.getOtherModel().getTwitterProfile().isEmpty()) {

                titleCellSocial.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getSocialProfile(context), titleFont)));
                titleCellSocial.addElement(dottedLineSeparatorLight());
                titleCellSocial.addElement(new Paragraph("\n"));

                if (!linkedIn.isEmpty()) {
                    titleCellSocial.addElement(new Paragraph(
                           CvUtils.getFromFontSelector( context.getResources().getString(R.string.linkedIn) + ": ", descriptionSubTitleFont)));
                    titleCellSocial.addElement(new Paragraph(CvUtils.getFromFontSelector(linkedIn, descriptionContentFont)));
                }

                if (!facebook.isEmpty()) {
                    titleCellSocial.addElement(new Paragraph(
                            CvUtils.getFromFontSelector(context.getResources().getString(R.string.facebook) + ": ", descriptionSubTitleFont)));
                    titleCellSocial.addElement(new Paragraph(CvUtils.getFromFontSelector(facebook, descriptionContentFont)));
                }

                if (!twitter.isEmpty()) {
                    titleCellSocial.addElement(new Paragraph(
                            CvUtils.getFromFontSelector(context.getResources().getString(R.string.twitter) + ": ", descriptionSubTitleFont)));
                    titleCellSocial.addElement(new Paragraph(CvUtils.getFromFontSelector(twitter, descriptionContentFont)));
                }
            }
            /**
             * TODO AWARDS Row END
             * */


            /**
             * TODO OTHER Row START
             * */

            /** Title Cell*/
            PdfPCell titleCellOther = new PdfPCell(new Phrase());
            titleCellOther.setPaddingLeft(padding);
            titleCellOther.setPaddingRight(padding);
            titleCellOther.setColspan(2);
            titleCellOther.setBorder(Rectangle.NO_BORDER);
            titleCellOther.setBackgroundColor(BaseColor.WHITE);


            /** Description Cell*/
//            PdfPCell descriptionCellOther = new PdfPCell(new Phrase());
//            descriptionCellOther.setPaddingRight(padding);
//            descriptionCellOther.setBorder(Rectangle.NO_BORDER);
//            descriptionCellOther.setBackgroundColor(BaseColor.WHITE);

            titleCellOther.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getOthers(context), titleFont)));
            titleCellOther.addElement(dottedLineSeparatorLight());
            titleCellOther.addElement(new Paragraph("\n"));
            titleCellOther.addElement(
                    new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getOther(), descriptionContentFont)));
            titleCellOther.addElement(new Paragraph("\n"));

            /**
             * TODO OTHER Row END
             * */


            /**
             * TODO EDUCATION Row START
             * */

            /** Title Cell*/
            PdfPCell titleCellEducation = new PdfPCell(new Phrase());
            titleCellEducation.setPaddingLeft(padding);
            titleCellEducation.setPaddingRight(padding);
            titleCellEducation.setColspan(2);
            titleCellEducation.setBorder(Rectangle.NO_BORDER);
            titleCellEducation.setBackgroundColor(BaseColor.WHITE);


            /** Description Cell*/
//            PdfPCell descriptionCellEducation = new PdfPCell(new Phrase());
//            descriptionCellEducation.setPaddingRight(padding);
//            descriptionCellEducation.setBorder(Rectangle.NO_BORDER);
//            descriptionCellEducation.setBackgroundColor(BaseColor.WHITE);


            titleCellEducation.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getEducation(context), titleFont)));
            titleCellEducation.addElement(dottedLineSeparatorLight());
            titleCellEducation.addElement(new Paragraph("\n"));
            for (int i = 0; i < userDetailsModel.getEducationModelArrayList().size(); i++) {
                String collegeName = userDetailsModel.getEducationModelArrayList().get(i).getCollegeName();
                String degreeName =
                        userDetailsModel.getEducationModelArrayList().get(i).getDegreeName();
                String date = userDetailsModel.getEducationModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                        userDetailsModel.getEducationModelArrayList().get(i).getEndDate();
                String collegeSummary = userDetailsModel.getEducationModelArrayList().get(i).getSummary();

                titleCellEducation.addElement(new Paragraph(CvUtils.getFromFontSelector(collegeName, descriptionTitleFont)));
                if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
                titleCellEducation.addElement(new Paragraph(CvUtils.getFromFontSelector(date + ResumeUtils.getTitleSeparator(context) + degreeName, descriptionSubTitleFont)));
//                descriptionCellEducation.addElement(new Paragraph(degreeName, descriptionContentFont));
                titleCellEducation.addElement(new Paragraph(CvUtils.getFromFontSelector(collegeSummary, descriptionContentFont)));

            }


            titleCellEducation.addElement(new Paragraph("\n"));

            /**
             * TODO EDUCATION Row END
             * */


            /**
             * TODO WORK EXPERIENCE Row START
             * */

            /** Title Cell*/
            PdfPCell titleCellWork = new PdfPCell(new Phrase());
            titleCellWork.setPaddingLeft(padding);
            titleCellWork.setPaddingRight(padding);
            titleCellWork.setColspan(2);
            titleCellWork.setBorder(Rectangle.NO_BORDER);
            titleCellWork.setBackgroundColor(BaseColor.WHITE);


            /** Description Cell*/
//            PdfPCell descriptionCellWork = new PdfPCell(new Phrase());
//            descriptionCellWork.setPaddingRight(padding);
//            descriptionCellWork.setBorder(Rectangle.NO_BORDER);
//            descriptionCellWork.setBackgroundColor(BaseColor.WHITE);


            titleCellWork.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getExperience(context), titleFont)));
            titleCellWork.addElement(dottedLineSeparatorLight());
            titleCellWork.addElement(new Paragraph("\n"));
            for (int i = 0; i < userDetailsModel.getWorkExperienceModelArrayList().size(); i++) {
                String companyName = userDetailsModel.getWorkExperienceModelArrayList().get(i).getCompanyName();
                String jobTitle = userDetailsModel.getWorkExperienceModelArrayList().get(i).getJobTitle();
                String date = userDetailsModel.getWorkExperienceModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                        userDetailsModel.getWorkExperienceModelArrayList().get(i).getEndDate();
                String summary = userDetailsModel.getWorkExperienceModelArrayList().get(i).getSummary();

                titleCellWork.addElement(new Paragraph(CvUtils.getFromFontSelector(companyName, descriptionTitleFont)));
                if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
                titleCellWork.addElement(new Paragraph(CvUtils.getFromFontSelector(date + ResumeUtils.getTitleSeparator(context) + jobTitle, descriptionSubTitleFont)));
//                descriptionCellWork.addElement(new Paragraph(jobTitle, descriptionContentFont));
                titleCellWork.addElement(new Paragraph(CvUtils.getFromFontSelector(summary, descriptionContentFont)));

            }

            titleCellWork.addElement(new Paragraph("\n"));

            /**
             * TODO WORK EXPERIENCE Row END
             * */


            /**
             * TODO WORK EXPERIENCE Row START
             * */

            /** Title Cell*/
            PdfPCell titleCellProject = new PdfPCell(new Phrase());
            titleCellProject.setPaddingLeft(padding);
            titleCellProject.setPaddingRight(padding);
            titleCellProject.setColspan(2);
            titleCellProject.setBorder(Rectangle.NO_BORDER);
            titleCellProject.setBackgroundColor(BaseColor.WHITE);


            /** Description Cell*/
//            PdfPCell descriptionCellProject = new PdfPCell(new Phrase());
//            descriptionCellProject.setPaddingRight(padding);
//            descriptionCellProject.setBorder(Rectangle.NO_BORDER);
//            descriptionCellProject.setBackgroundColor(BaseColor.WHITE);


            titleCellProject.addElement(new Paragraph(CvUtils.getFromFontSelector(ResumeSettingsPreferences.getProjects(context), titleFont)));
            titleCellProject.addElement(dottedLineSeparatorLight());
            titleCellProject.addElement(new Paragraph("\n"));
            for (int i = 0; i < userDetailsModel.getProjectModelArrayList().size(); i++) {
                String companyName = userDetailsModel.getProjectModelArrayList().get(i).getCompanyName();
                String projectTitle = userDetailsModel.getProjectModelArrayList().get(i).getProjectTitle();
                String date = userDetailsModel.getProjectModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                        userDetailsModel.getProjectModelArrayList().get(i).getEndDate();
                String summary = userDetailsModel.getProjectModelArrayList().get(i).getSummary();

                titleCellProject.addElement(new Paragraph(CvUtils.getFromFontSelector(companyName, descriptionTitleFont)));
                if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
                titleCellProject.addElement(new Paragraph(CvUtils.getFromFontSelector(date + ResumeUtils.getTitleSeparator(context) + projectTitle, descriptionSubTitleFont)));
//                descriptionCellProject.addElement(new Paragraph(projectTitle, descriptionContentFont));
                titleCellProject.addElement(new Paragraph(CvUtils.getFromFontSelector(summary, descriptionContentFont)));


            }


            titleCellProject.addElement(new Paragraph("\n"));

            /**
             * TODO WORK EXPERIENCE Row END
             * */


            /**
             * TODO EMAIL Row START
             * */

            PdfPCell titleCellCreatedAt = new PdfPCell(new Phrase());
            titleCellCreatedAt.setBorder(Rectangle.NO_BORDER);
            titleCellCreatedAt.setBackgroundColor(BaseColor.WHITE);
            titleCellCreatedAt.setPaddingBottom(20);


            PdfPCell descriptionCellCreatedAt = new PdfPCell(new Phrase());
            descriptionCellCreatedAt.setBorder(Rectangle.NO_BORDER);
            descriptionCellCreatedAt.addElement(new Paragraph("\n\n"));

            String createdAt = CvUtils.getCreatedAt(context , userDetailsModel);

//            String createdAt = " ";
//            if (!SkuUtils.checkIfAlreadySubscribed(context)) {
//                if (AppUtils.isWaterMarkEnabled(context)) {
//                    createdAt = context.getResources().getString(R.string.created_at) + " " + AppConstants.WEB_URL;
//                } else {
//                    if (!userDetailsModel.getAboutModel().getEmail().trim().isEmpty()) {
//                        createdAt = context.getResources().getString(R.string.email) + ": " + userDetailsModel.getAboutModel().getEmail();
//                    }
//                }
//            } else {
//                if (!userDetailsModel.getAboutModel().getEmail().trim().isEmpty()) {
//                    createdAt = context.getResources().getString(R.string.email) + ": " + userDetailsModel.getAboutModel().getEmail();
//                }
//            }

            Paragraph createdAtparagraph = new Paragraph(CvUtils.getFromFontSelector(createdAt, created_at_font));
            createdAtparagraph.setIndentationLeft(padding);
            descriptionCellCreatedAt.addElement(createdAtparagraph);
            descriptionCellCreatedAt.setBackgroundColor(BaseColor.WHITE);
            descriptionCellCreatedAt.setPaddingBottom(20);


            /**
             * TODO EMAIL Row END
             * */


            table.addCell(headerCell);
            table.addCell(titleCellAbout);
//            table.addCell(descriptionCellAbout);

//            table.addCell(titleCellEducation);
////            table.addCell(descriptionCellEducation);
//
//            if (!userDetailsModel.getWorkExperienceModelArrayList().get(0).getCompanyName().isEmpty() ||
//                    !userDetailsModel.getWorkExperienceModelArrayList().get(0).getJobTitle().isEmpty()) {
//                table.addCell(titleCellWork);
////                table.addCell(descriptionCellWork);
//            }
//
//
//            if (!userDetailsModel.getProjectModelArrayList().get(0).getCompanyName().isEmpty() ||
//                    !userDetailsModel.getProjectModelArrayList().get(0).getProjectTitle().isEmpty()) {
//                table.addCell(titleCellProject);
////                table.addCell(descriptionCellProject);
//            }
//
//

            if (userDetailsModel.getEducationModelArrayList().size() > 0) {

//                if (!userDetailsModel.getEducationModelArrayList().get(0).getCollegeName().isEmpty() ||
//                        !userDetailsModel.getEducationModelArrayList().get(0).getDegreeName().isEmpty()) {

                table.addCell(titleCellEducation);
//                    table.addCell(descriptionCellEducation);

//                }

            }

            if (userDetailsModel.getWorkExperienceModelArrayList().size() > 0) {

//                if (!userDetailsModel.getWorkExperienceModelArrayList().get(0).getCompanyName().isEmpty() ||
//                        !userDetailsModel.getWorkExperienceModelArrayList().get(0).getJobTitle().isEmpty()) {
                table.addCell(titleCellWork);
//                    table.addCell(descriptionCellWork);
//                }

            }


            if (userDetailsModel.getProjectModelArrayList().size() > 0) {
//                if (!userDetailsModel.getProjectModelArrayList().get(0).getCompanyName().isEmpty() ||
//                        !userDetailsModel.getProjectModelArrayList().get(0).getProjectTitle().isEmpty()) {
                table.addCell(titleCellProject);
//                    table.addCell(descriptionCellProject);
//                }
            }


            if (!userDetailsModel.getOtherModel().getSkills().isEmpty()) {
                table.addCell(titleCellSkills);
//                table.addCell(descriptionCellSkills);
            }

            table.addCell(titleCellInterest);
//            table.addCell(descriptionCellInterest);

            if (!userDetailsModel.getOtherModel().getReferences().isEmpty()) {
                table.addCell(titleCellCertificate);
//                table.addCell(descriptionCellCertificate);
            }

            table.addCell(titleCellLanguage);
//            table.addCell(descriptionCellLanguage);

            if (!userDetailsModel.getOtherModel().getAwards().isEmpty()) {
                table.addCell(titleCellAwards);
//                table.addCell(descriptionCellAwards);
            }

            if (!userDetailsModel.getOtherModel().getOther().isEmpty()) {
                table.addCell(titleCellOther);
//                table.addCell(descriptionCellOther);
            }

            table.addCell(titleCellSocial);
//            table.addCell(titleCellSocial);

            table.addCell(titleCellCreatedAt);
            table.addCell(descriptionCellCreatedAt);

            /**TODO Dynamic table height*/
            table.setTotalWidth(PageConstants.templateWidth);
//            table.setLockedWidth(true);
            table.setSplitRows(true);
            table.setSplitLate(false);

            Float tableHeight;
            if (AppUtils.isMultiPageResumeEnabled(context)) {
                if (table.getTotalHeight() >= PageSize.A4.getHeight()) {
                    tableHeight = PageSize.A4.getHeight();
                } else {
                    tableHeight = ResumeUtils.getTableHeight(table);
                }
            } else {
                tableHeight = table.getTotalHeight();
            }
            float pageMargin = CvUtils.getPageMargin(context);
            doc = new Document(new Rectangle(table.getTotalWidth(),
                    tableHeight), pageMargin, pageMargin, pageMargin, pageMargin);
            doc.addKeywords(ResumeConstants.META1);
            doc.addCreator(ResumeConstants.META2);
            PdfWriter.getInstance(doc, fileOutputStream);
            // ResumeUtils.settingUpPageMarginAccToPrefs(doc, context);(doc, context);
            doc.open();

            /*** Cover letter task **/
            CoverLetter.taskForCoverLetter(context, doc, descriptionContentFont, tableHeight);

            doc.add(table);

            /** User Signature task */
            UserSignatureResume.taskForSignatureInLetter(context, descriptionContentFont, doc);

        } catch (DocumentException e) {
            e.printStackTrace();
            AppUtils.showToastFromBackgroundThread(e, context);
            AppUtils.reportFirebaseCrash(e);
        } finally {
            if (doc != null)
                doc.close();
        }
    }


    /**
     * Dotted line saperator main bold task
     */
    private DottedLineSeparator dottedLineSeparatorBold() {

        DottedLineSeparator dottedLine = new DottedLineSeparator();
        dottedLine.setOffset(5);
        dottedLine.setLineColor(baseColor);
        dottedLine.setGap(2f);
        dottedLine.setLineWidth(2);
        return dottedLine;

    }

    /**
     * Dotted line saperator main bold task
     */
    private DottedLineSeparator dottedLineSeparatorLight() {

        DottedLineSeparator dottedLine = new DottedLineSeparator();
        dottedLine.setOffset(-12);
        dottedLine.setLineColor(baseColor);
        dottedLine.setGap(2f);
        dottedLine.setLineWidth(1);
        return dottedLine;

    }

    private void settingUpFontSizeAccToPrefs() {


        String fontSize = AppUtils.getDataFromPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE);
        if (!fontSize.isEmpty()) {

            double fontSizeDoubleValue = Double.parseDouble(fontSize);

            float fontSizeFloat = (float) fontSizeDoubleValue;
            font_size_name = font_size_name + fontSizeFloat;
            font_size_description = font_size_description + fontSizeFloat;
            font_size_sub_title = font_size_sub_title + fontSizeFloat;
            font_size_title = font_size_title + fontSizeFloat;
            font_size_profession = font_size_profession + fontSizeFloat;

        }

        String fontSizeName = AppUtils.getDataFromPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_NAME);
        if (!fontSizeName.isEmpty()) {

            double fontSizeDoubleValue = Double.parseDouble(fontSizeName);
            float fontSizeFloat = (float) fontSizeDoubleValue;
            font_size_name = font_size_name + fontSizeFloat;

        }


        String fontSizeTitle = AppUtils.getDataFromPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_TITLE);
        if (!fontSizeTitle.isEmpty()) {

            double fontSizeDoubleValue = Double.parseDouble(fontSizeTitle);
            float fontSizeFloat = (float) fontSizeDoubleValue;
            font_size_title = font_size_title + fontSizeFloat;

        }

        String fontSizeSubTitle = AppUtils.getDataFromPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_SUB_TITLE);
        if (!fontSizeSubTitle.isEmpty()) {

            double fontSizeDoubleValue = Double.parseDouble(fontSizeSubTitle);
            float fontSizeFloat = (float) fontSizeDoubleValue;
            font_size_sub_title = font_size_sub_title + fontSizeFloat;

        }

        String fontSizeProfession = AppUtils.getDataFromPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_PROFESSION);
        if (!fontSizeProfession.isEmpty()) {

            double fontSizeDoubleValue = Double.parseDouble(fontSizeProfession);
            float fontSizeFloat = (float) fontSizeDoubleValue;
            font_size_profession = font_size_profession + fontSizeFloat;

        }

        String fontSizeDesc = AppUtils.getDataFromPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_DESC);
        if (!fontSizeDesc.isEmpty()) {

            double fontSizeDoubleValue = Double.parseDouble(fontSizeDesc);
            float fontSizeFloat = (float) fontSizeDoubleValue;
            font_size_description = font_size_description + fontSizeFloat;

        }

        font_size_name = Math.max(FontConstants.MIN_FONT_SIZE, font_size_name);
        font_size_description = Math.max(FontConstants.MIN_FONT_SIZE, font_size_description);
        font_size_title = Math.max(FontConstants.MIN_FONT_SIZE, font_size_title);
        font_size_sub_title = Math.max(FontConstants.MIN_FONT_SIZE, font_size_sub_title);
        font_size_profession = Math.max(FontConstants.MIN_FONT_SIZE, font_size_profession);
    }
}
