package com.mobotechnology.cvmaker.templates.ar.model_free;

import android.content.Context;
import android.graphics.Color;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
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
public class Model_Free_9_ar {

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

    public Model_Free_9_ar(UserDetailsModel userDetailsModel, FileOutputStream fileOutputStream, Context context, String baseColorString) {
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
            baseColor = new BaseColor(163, 13, 31);
        } else {
            baseColor = new BaseColor(Color.parseColor(baseColorString));
        }


        Document doc = null;
        try {

            settingUpFontSizeAccToPrefs();
            String selectedFontName = UnicodeUtils.getFontName(context);

            /**
             * Full Name Task
             * */

            String firstName = userDetailsModel.getAboutModel().getName();
            String lastName = " " + userDetailsModel.getAboutModel().getLastName();

//            Chunk firstNameChunk = new Chunk(firstName,
//                    FontFactory.getFont(selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_name, Font.BOLD));
//            Chunk lastNameChunk = new Chunk(lastName,
//                    FontFactory.getFont(selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_name, Font.BOLD, baseColor));

//            /**
//             * Address and Mobile Task
//             * */
//            String address =  context.getResources().getString(R.string.address) + ": "
//                    + userDetailsModel.getAboutModel().getCity();
//            String mobile = context.getResources().getString(R.string.mobile)
//                    + ": " + userDetailsModel.getAboutModel().getPhone();
//            String email = userDetailsModel.getAboutModel().getEmail();
//            Paragraph paragraphAddress = new Paragraph(address, FontFactory.getFont(
//                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.LIGHT_GRAY));
//            Paragraph paragraphMobile = new Paragraph(mobile, FontFactory.getFont(
//                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.LIGHT_GRAY));
//            Paragraph paragraphEmail = new Paragraph(email, FontFactory.getFont(
//                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.LIGHT_GRAY));
//            paragraphEmail.add(dottedLineSeparatorBold()); /**Dotted line Saperator */


            float relativeWidth[] = {7,3};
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

            PdfPCell headerCell = new PdfPCell();
            headerCell.setBorder(Rectangle.NO_BORDER);
            headerCell.setBackgroundColor(BaseColor.WHITE);
            headerCell.setColspan(2);
            headerCell.setPaddingLeft(50);
            headerCell.setPaddingRight(50);
            headerCell.setPaddingTop(40);

            Font firstNameFont = FontFactory.getFont(selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_name, Font.BOLD);
            Font lastNameFont = FontFactory.getFont(selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_name, Font.BOLD, baseColor);
            Phrase phrase = new Phrase();
            phrase.add(CvUtils.getFromFontSelector2(firstName, firstNameFont));
            phrase.add(CvUtils.getFromFontSelector2(lastName, lastNameFont));
            phrase.setMultipliedLeading(1.2f);
            headerCell.addElement(new Paragraph(phrase));
            headerCell.addElement(new Paragraph("\n"));

            /**
             * Address and Mobile Task
             * */
//            if (!userDetailsModel.getAboutModel().getCity().trim().isEmpty()) {
//                String address = context.getResources().getString(R.string.address) + ": "
//                        + userDetailsModel.getAboutModel().getCity();
//                Paragraph paragraphAddress = new Paragraph(CvUtils.getFromFontSelector(address, FontFactory.getFont(
//                        selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.LIGHT_GRAY)));
//                headerCell.addElement(paragraphAddress);
//            }

            if (!userDetailsModel.getAboutModel().getPhone().trim().isEmpty()) {
                String mobile = context.getResources().getString(R.string.mobile)
                        + ": " + userDetailsModel.getAboutModel().getPhone();
                Paragraph paragraphMobile = new Paragraph(CvUtils.getFromFontSelector(mobile, FontFactory.getFont(
                        selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.LIGHT_GRAY)));
                headerCell.addElement(paragraphMobile);
            }


            if (!userDetailsModel.getAboutModel().getEmail().trim().isEmpty()) {
                String email = context.getResources().getString(R.string.email) +
                        ": " + userDetailsModel.getAboutModel().getEmail();
                Paragraph paragraphEmail = new Paragraph(CvUtils.getFromFontSelector(email, FontFactory.getFont(
                        selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.LIGHT_GRAY)));
                headerCell.addElement(paragraphEmail);
//                paragraphEmail.add(dottedLineSeparatorBold());
            }
            headerCell.addElement(dottedLineSeparatorBold()); /**Dotted line Saperator */
            headerCell.setPaddingBottom(10);


//            headerCell.addElement(paragraphAddress);
//            headerCell.addElement(paragraphMobile);
//            headerCell.addElement(paragraphEmail);


            /**
             * TODO About Row START
             * */

            /** Title Cell*/
            PdfPCell titleCellAbout = new PdfPCell(new Phrase());
            int padding = 50;
            titleCellAbout.setPaddingRight(padding);
            titleCellAbout.setBorder(Rectangle.NO_BORDER);
            titleCellAbout.setPaddingTop(5);
            titleCellAbout.setBackgroundColor(BaseColor.WHITE);

            /** Description Cell*/
            PdfPCell descriptionCellAbout = new PdfPCell(new Phrase());
            descriptionCellAbout.setPaddingLeft(padding);
            descriptionCellAbout.setBorder(Rectangle.NO_BORDER);
            descriptionCellAbout.setPaddingTop(5);
            descriptionCellAbout.setBackgroundColor(BaseColor.WHITE);


            titleCellAbout.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getAboutMe(context), titleFont)));
            descriptionCellAbout.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getDetailInfo(context), descriptionTitleFont)));


            /** Address*/
            if (CheckUtils.ifAddressNotEmpty(userDetailsModel.getAboutModel())) {
                descriptionCellAbout.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getAddress(context), descriptionSubTitleFont)));
                String addressDetails =
                        userDetailsModel.getAboutModel().getStreetAddress() + " " +
                                userDetailsModel.getAboutModel().getCity() + "\n" +
                                userDetailsModel.getAboutModel().getCountry();
                descriptionCellAbout.addElement(new Paragraph(CvUtils.getFromFontSelector(addressDetails, descriptionContentFont)));
            }


            /** BirthDay*/
            if (CheckUtils.ifDOBNotEmpty(userDetailsModel.getAboutModel())) {
                descriptionCellAbout.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getBirthDate(context), descriptionSubTitleFont)));
                String birthDay =
                        userDetailsModel.getAboutModel().getDay() + "/" +
                        userDetailsModel.getAboutModel().getMonth() + "/" +
                        userDetailsModel.getAboutModel().getYear();
                descriptionCellAbout.addElement(new Paragraph(CvUtils.getFromFontSelector(birthDay, descriptionContentFont)));
            }


            /** MySummary*/
            if (!userDetailsModel.getAboutModel().getAboutYourself().isEmpty()) {
                descriptionCellAbout.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getSummary(context), descriptionSubTitleFont)));
                descriptionCellAbout.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(userDetailsModel.getAboutModel().getAboutYourself(),
                                descriptionContentFont)));
            }

            descriptionCellAbout.addElement(CvUtils.createSpacing(-10));
            descriptionCellAbout.addElement(dottedLineSeparatorLight());
            descriptionCellAbout.addElement(CvUtils.createSpacing(-10));
            descriptionCellAbout.addElement(new Paragraph("\n"));
            /**
             * TODO About Row END
             * */


            /**
             * TODO Skills Row START
             * */

            /** Title Cell*/
            PdfPCell titleCellSkills = new PdfPCell(new Phrase());
            titleCellSkills.setPaddingRight(padding);
            titleCellSkills.setPaddingTop(-5);
            titleCellSkills.setBorder(Rectangle.NO_BORDER);
            titleCellSkills.setBackgroundColor(BaseColor.WHITE);


            /** Description Cell*/
            PdfPCell descriptionCellSkills = new PdfPCell(new Phrase());
            descriptionCellSkills.setPaddingLeft(padding);
            descriptionCellSkills.setBorder(Rectangle.NO_BORDER);
            descriptionCellSkills.setBackgroundColor(BaseColor.WHITE);

            titleCellSkills.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getSkills(context), titleFont)));
            descriptionCellSkills.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getSkills(), descriptionContentFont)));
            descriptionCellSkills.addElement(CvUtils.createSpacing(-10));
            descriptionCellSkills.addElement(dottedLineSeparatorLight());
            descriptionCellSkills.addElement(CvUtils.createSpacing(-10));
            descriptionCellSkills.addElement(new Paragraph("\n"));

            /**
             * TODO Skills Row END
             * */


            /**
             * TODO LANGUAGE Row START
             * */

            /** Title Cell*/
            PdfPCell titleCellLanguage = new PdfPCell(new Phrase());
            titleCellLanguage.setPaddingRight(padding);
            titleCellLanguage.setPaddingTop(-5);
            titleCellLanguage.setBorder(Rectangle.NO_BORDER);
            titleCellLanguage.setBackgroundColor(BaseColor.WHITE);


            /** Description Cell*/
            PdfPCell descriptionCellLanguage = new PdfPCell(new Phrase());
            descriptionCellLanguage.setPaddingLeft(padding);
            descriptionCellLanguage.setBorder(Rectangle.NO_BORDER);
            descriptionCellLanguage.setBackgroundColor(BaseColor.WHITE);


            if (!userDetailsModel.getOtherModel().getLanguage().trim().isEmpty()) {
                titleCellLanguage.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getLanguage(context), titleFont)));
                descriptionCellLanguage.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getLanguage(), descriptionContentFont)));
                descriptionCellLanguage.addElement(CvUtils.createSpacing(-10));
                descriptionCellLanguage.addElement(dottedLineSeparatorLight());
                descriptionCellLanguage.addElement(CvUtils.createSpacing(-10));
                descriptionCellLanguage.addElement(new Paragraph("\n"));
            }


            /**
             * TODO LANGUAGE Row END
             * */


            /**
             * TODO INTEREST Row START
             * */

            /** Title Cell*/
            PdfPCell titleCellInterest = new PdfPCell(new Phrase());
            titleCellInterest.setPaddingRight(padding);
            titleCellInterest.setPaddingTop(-5);
            titleCellInterest.setBorder(Rectangle.NO_BORDER);
            titleCellInterest.setBackgroundColor(BaseColor.WHITE);


            /** Description Cell*/
            PdfPCell descriptionCellInterest = new PdfPCell(new Phrase());
            descriptionCellInterest.setPaddingLeft(padding);
            descriptionCellInterest.setBorder(Rectangle.NO_BORDER);
            descriptionCellInterest.setBackgroundColor(BaseColor.WHITE);


            if (!userDetailsModel.getOtherModel().getInterest().trim().isEmpty()) {
                titleCellInterest.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getInterest(context), titleFont)));
                descriptionCellInterest.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getInterest(), descriptionContentFont)));
                descriptionCellInterest.addElement(CvUtils.createSpacing(-10));
                descriptionCellInterest.addElement(dottedLineSeparatorLight());
                descriptionCellInterest.addElement(CvUtils.createSpacing(-10));
                descriptionCellInterest.addElement(new Paragraph("\n"));
            }

            /**
             * TODO INTEREST Row END
             * */


            /**
             * TODO CERTIFICATE Row START
             * */

            /** Title Cell*/
            PdfPCell titleCellCertificate = new PdfPCell(new Phrase());
            titleCellCertificate.setPaddingRight(padding);
            titleCellCertificate.setPaddingTop(-5);
            titleCellCertificate.setBorder(Rectangle.NO_BORDER);
            titleCellCertificate.setBackgroundColor(BaseColor.WHITE);


            /** Description Cell*/
            PdfPCell descriptionCellCertificate = new PdfPCell(new Phrase());
            descriptionCellCertificate.setPaddingLeft(padding);
            descriptionCellCertificate.setBorder(Rectangle.NO_BORDER);
            descriptionCellCertificate.setBackgroundColor(BaseColor.WHITE);


            titleCellCertificate.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getReference(context), titleFont)));
            descriptionCellCertificate.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getReferences(), descriptionContentFont)));
            descriptionCellCertificate.addElement(CvUtils.createSpacing(-10));
            descriptionCellCertificate.addElement(dottedLineSeparatorLight());
            descriptionCellCertificate.addElement(CvUtils.createSpacing(-10));
            descriptionCellCertificate.addElement(new Paragraph("\n"));

            /**
             * TODO CERTIFICATE Row END
             * */


            /**
             * TODO AWARDS Row START
             * */

            /** Title Cell*/
            PdfPCell titleCellAwards = new PdfPCell(new Phrase());
            titleCellAwards.setPaddingRight(padding);
            titleCellAwards.setPaddingTop(-5);
            titleCellAwards.setBorder(Rectangle.NO_BORDER);
            titleCellAwards.setBackgroundColor(BaseColor.WHITE);


            /** Description Cell*/
            PdfPCell descriptionCellAwards = new PdfPCell(new Phrase());
            descriptionCellAwards.setPaddingLeft(padding);
            descriptionCellAwards.setBorder(Rectangle.NO_BORDER);
            descriptionCellAwards.setBackgroundColor(BaseColor.WHITE);


            titleCellAwards.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getAwards(context), titleFont)));
            descriptionCellAwards.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getAwards(), descriptionContentFont)));
            descriptionCellAwards.addElement(CvUtils.createSpacing(-10));
            descriptionCellAwards.addElement(dottedLineSeparatorLight());
            descriptionCellAwards.addElement(CvUtils.createSpacing(-10));
            descriptionCellAwards.addElement(new Paragraph("\n"));

            /**
             * TODO AWARDS Row END
             * */


            /**
             * TODO AWARDS Row START
             * */

            /** Title Cell*/
            PdfPCell titleCellSocial = new PdfPCell(new Phrase());
            titleCellSocial.setPaddingRight(padding);
            titleCellSocial.setPaddingTop(-1);
            titleCellSocial.setBorder(Rectangle.NO_BORDER);
            titleCellSocial.setBackgroundColor(BaseColor.WHITE);


            /** Description Cell*/
            PdfPCell descriptionCellSocial = new PdfPCell(new Phrase());
            descriptionCellSocial.setPaddingLeft(padding);
            descriptionCellSocial.setBorder(Rectangle.NO_BORDER);
            descriptionCellSocial.setBackgroundColor(BaseColor.WHITE);


            String linkedIn = userDetailsModel.getOtherModel().getLinkedInProfile();
            String facebook = userDetailsModel.getOtherModel().getFacebookProfile();
            String twitter = userDetailsModel.getOtherModel().getTwitterProfile();

            if (!userDetailsModel.getOtherModel().getLinkedInProfile().isEmpty() ||
                    !userDetailsModel.getOtherModel().getFacebookProfile().isEmpty() ||
                    !userDetailsModel.getOtherModel().getTwitterProfile().isEmpty()) {

                titleCellSocial.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getSocialProfile(context), titleFont)));

                if (!linkedIn.isEmpty()) {
                    descriptionCellSocial.addElement(new Paragraph(
                            CvUtils.getFromFontSelector(context.getResources().getString(R.string.linkedIn) + ": ", descriptionSubTitleFont)));
                    descriptionCellSocial.addElement(new Paragraph(CvUtils.getFromFontSelector(linkedIn, descriptionContentFont)));
                }

                if (!facebook.isEmpty()) {
                    descriptionCellSocial.addElement(new Paragraph(
                            CvUtils.getFromFontSelector(context.getResources().getString(R.string.facebook) + ": ", descriptionSubTitleFont)));
                    descriptionCellSocial.addElement(new Paragraph(CvUtils.getFromFontSelector(facebook, descriptionContentFont)));
                }

                if (!twitter.isEmpty()) {
                    descriptionCellSocial.addElement(new Paragraph(
                            CvUtils.getFromFontSelector(context.getResources().getString(R.string.twitter) + ": ", descriptionSubTitleFont)));
                    descriptionCellSocial.addElement(new Paragraph(CvUtils.getFromFontSelector(twitter, descriptionContentFont)));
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
            titleCellOther.setPaddingRight(padding);
            titleCellOther.setPaddingTop(-1);
            titleCellOther.setBorder(Rectangle.NO_BORDER);
            titleCellOther.setBackgroundColor(BaseColor.WHITE);


            /** Description Cell*/
            PdfPCell descriptionCellOther = new PdfPCell(new Phrase());
            descriptionCellOther.setPaddingLeft(padding);
            descriptionCellOther.setBorder(Rectangle.NO_BORDER);
            descriptionCellOther.setBackgroundColor(BaseColor.WHITE);

            titleCellOther.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getOthers(context), titleFont)));
            descriptionCellOther.addElement(
                    new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getOther(), descriptionContentFont)));
            descriptionCellOther.addElement(CvUtils.createSpacing(-10));
            descriptionCellOther.addElement(dottedLineSeparatorLight());
            descriptionCellOther.addElement(CvUtils.createSpacing(-10));
            descriptionCellOther.addElement(new Paragraph("\n"));

            /**
             * TODO OTHER Row END
             * */


            /**
             * TODO EDUCATION Row START
             * */

            /** Title Cell*/
            PdfPCell titleCellEducation = new PdfPCell(new Phrase());
            titleCellEducation.setPaddingRight(padding);
            titleCellEducation.setBorder(Rectangle.NO_BORDER);
            titleCellEducation.setBackgroundColor(BaseColor.WHITE);


            /** Description Cell*/
            PdfPCell descriptionCellEducation = new PdfPCell(new Phrase());
            descriptionCellEducation.setPaddingLeft(padding);
            descriptionCellEducation.setBorder(Rectangle.NO_BORDER);
            descriptionCellEducation.setBackgroundColor(BaseColor.WHITE);


            titleCellEducation.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getEducation(context), titleFont)));
            for (int i = 0; i < userDetailsModel.getEducationModelArrayList().size(); i++) {
                String collegeName = userDetailsModel.getEducationModelArrayList().get(i).getCollegeName();
                String degreeName =
                        userDetailsModel.getEducationModelArrayList().get(i).getDegreeName();
                String date = userDetailsModel.getEducationModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                        userDetailsModel.getEducationModelArrayList().get(i).getEndDate();
                String collegeSummary = userDetailsModel.getEducationModelArrayList().get(i).getSummary();

                descriptionCellEducation.addElement(new Paragraph(CvUtils.getFromFontSelector(collegeName, descriptionTitleFont)));
                if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
                descriptionCellEducation.addElement(new Paragraph(CvUtils.getFromFontSelector(date, descriptionSubTitleFont)));
                descriptionCellEducation.addElement(new Paragraph(CvUtils.getFromFontSelector(degreeName, descriptionContentFont)));
                descriptionCellEducation.addElement(new Paragraph(CvUtils.getFromFontSelector(collegeSummary, descriptionContentFont)));

            }

            descriptionCellEducation.addElement(CvUtils.createSpacing(-10));
            descriptionCellEducation.addElement(dottedLineSeparatorLight());
            descriptionCellEducation.addElement(CvUtils.createSpacing(-10));
            descriptionCellEducation.addElement(new Paragraph("\n"));

            /**
             * TODO EDUCATION Row END
             * */


            /**
             * TODO WORK EXPERIENCE Row START
             * */

            /** Title Cell*/
            PdfPCell titleCellWork = new PdfPCell(new Phrase());
            titleCellWork.setPaddingRight(padding);
            titleCellWork.setBorder(Rectangle.NO_BORDER);
            titleCellWork.setBackgroundColor(BaseColor.WHITE);


            /** Description Cell*/
            PdfPCell descriptionCellWork = new PdfPCell(new Phrase());
            descriptionCellWork.setPaddingLeft(padding);
            descriptionCellWork.setBorder(Rectangle.NO_BORDER);
            descriptionCellWork.setBackgroundColor(BaseColor.WHITE);


            titleCellWork.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getExperience(context), titleFont)));
            for (int i = 0; i < userDetailsModel.getWorkExperienceModelArrayList().size(); i++) {
                String companyName = userDetailsModel.getWorkExperienceModelArrayList().get(i).getCompanyName();
                String jobTitle = userDetailsModel.getWorkExperienceModelArrayList().get(i).getJobTitle();
                String date = userDetailsModel.getWorkExperienceModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                        userDetailsModel.getWorkExperienceModelArrayList().get(i).getEndDate();
                String summary = userDetailsModel.getWorkExperienceModelArrayList().get(i).getSummary();

                descriptionCellWork.addElement(new Paragraph(CvUtils.getFromFontSelector(companyName, descriptionTitleFont)));
                if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
                descriptionCellWork.addElement(new Paragraph(CvUtils.getFromFontSelector(date, descriptionSubTitleFont)));
                descriptionCellWork.addElement(new Paragraph(CvUtils.getFromFontSelector(jobTitle, descriptionContentFont)));
                descriptionCellWork.addElement(new Paragraph(CvUtils.getFromFontSelector(summary, descriptionContentFont)));

            }
            descriptionCellWork.addElement(CvUtils.createSpacing(-10));
            descriptionCellWork.addElement(dottedLineSeparatorLight());
            descriptionCellWork.addElement(CvUtils.createSpacing(-10));
            descriptionCellWork.addElement(new Paragraph("\n"));

            /**
             * TODO WORK EXPERIENCE Row END
             * */


            /**
             * TODO WORK EXPERIENCE Row START
             * */

            /** Title Cell*/
            PdfPCell titleCellProject = new PdfPCell(new Phrase());
            titleCellProject.setPaddingRight(padding);
            titleCellProject.setBorder(Rectangle.NO_BORDER);
            titleCellProject.setBackgroundColor(BaseColor.WHITE);


            /** Description Cell*/
            PdfPCell descriptionCellProject = new PdfPCell(new Phrase());
            descriptionCellProject.setPaddingLeft(padding);
            descriptionCellProject.setBorder(Rectangle.NO_BORDER);
            descriptionCellProject.setBackgroundColor(BaseColor.WHITE);


            titleCellProject.addElement(new Paragraph(CvUtils.getFromFontSelector(ResumeSettingsPreferences.getProjects(context), titleFont)));
            for (int i = 0; i < userDetailsModel.getProjectModelArrayList().size(); i++) {
                String companyName = userDetailsModel.getProjectModelArrayList().get(i).getCompanyName();
                String projectTitle = userDetailsModel.getProjectModelArrayList().get(i).getProjectTitle();
                String date = userDetailsModel.getProjectModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                        userDetailsModel.getProjectModelArrayList().get(i).getEndDate();
                String summary = userDetailsModel.getProjectModelArrayList().get(i).getSummary();

                descriptionCellProject.addElement(new Paragraph(CvUtils.getFromFontSelector(companyName, descriptionTitleFont)));
                if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
                descriptionCellProject.addElement(new Paragraph(CvUtils.getFromFontSelector(date, descriptionSubTitleFont)));
                descriptionCellProject.addElement(new Paragraph(CvUtils.getFromFontSelector(projectTitle, descriptionContentFont)));
                descriptionCellProject.addElement(new Paragraph(CvUtils.getFromFontSelector(summary, descriptionContentFont)));

            }

            descriptionCellProject.addElement(CvUtils.createSpacing(-10));
            descriptionCellProject.addElement(dottedLineSeparatorLight());
            descriptionCellProject.addElement(CvUtils.createSpacing(-10));
            descriptionCellProject.addElement(new Paragraph("\n"));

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
            table.addCell(descriptionCellAbout);


//            table.addCell(titleCellEducation);
//            table.addCell(descriptionCellEducation);
//
//            if (!userDetailsModel.getWorkExperienceModelArrayList().get(0).getCompanyName().isEmpty() ||
//                    !userDetailsModel.getWorkExperienceModelArrayList().get(0).getJobTitle().isEmpty()) {
//                table.addCell(titleCellWork);
//                table.addCell(descriptionCellWork);
//            }
//
//
//            if (!userDetailsModel.getProjectModelArrayList().get(0).getCompanyName().isEmpty() ||
//                    !userDetailsModel.getProjectModelArrayList().get(0).getProjectTitle().isEmpty()) {
//                table.addCell(titleCellProject);
//                table.addCell(descriptionCellProject);
//            }

            if (userDetailsModel.getEducationModelArrayList().size() > 0) {

//                if (!userDetailsModel.getEducationModelArrayList().get(0).getCollegeName().isEmpty() ||
//                        !userDetailsModel.getEducationModelArrayList().get(0).getDegreeName().isEmpty()) {

                table.addCell(titleCellEducation);
                table.addCell(descriptionCellEducation);

//                }

            }

            if (userDetailsModel.getWorkExperienceModelArrayList().size() > 0) {

//                if (!userDetailsModel.getWorkExperienceModelArrayList().get(0).getCompanyName().isEmpty() ||
//                        !userDetailsModel.getWorkExperienceModelArrayList().get(0).getJobTitle().isEmpty()) {
                table.addCell(titleCellWork);
                table.addCell(descriptionCellWork);
//                }

            }


            if (userDetailsModel.getProjectModelArrayList().size() > 0) {

//                if (!userDetailsModel.getProjectModelArrayList().get(0).getCompanyName().isEmpty() ||
//                        !userDetailsModel.getProjectModelArrayList().get(0).getProjectTitle().isEmpty()) {
                table.addCell(titleCellProject);
                table.addCell(descriptionCellProject);
//                }

            }


            if (!userDetailsModel.getOtherModel().getSkills().isEmpty()) {
                table.addCell(titleCellSkills);
                table.addCell(descriptionCellSkills);
            }

            table.addCell(titleCellInterest);
            table.addCell(descriptionCellInterest);

            if (!userDetailsModel.getOtherModel().getReferences().isEmpty()) {
                table.addCell(titleCellCertificate);
                table.addCell(descriptionCellCertificate);
            }

            table.addCell(titleCellLanguage);
            table.addCell(descriptionCellLanguage);

            if (!userDetailsModel.getOtherModel().getAwards().isEmpty()) {
                table.addCell(titleCellAwards);
                table.addCell(descriptionCellAwards);
            }

            if (!userDetailsModel.getOtherModel().getOther().isEmpty()) {
                table.addCell(titleCellOther);
                table.addCell(descriptionCellOther);
            }

            table.addCell(titleCellSocial);
            table.addCell(descriptionCellSocial);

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
        dottedLine.setOffset(-10);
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
        dottedLine.setOffset(-16);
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
