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

public class Model_free_2_ar {

    private float font_size_name = FontConstants.FONT_SIZE_NAME + 5;
    private float font_size_description = FontConstants.FONT_SIZE_DESCRIPTION;
    private float font_size_title = FontConstants.FONT_SIZE_TITLE;
    private float font_size_sub_title = FontConstants.FONT_SIZE_SUB_TITLE;
    private float font_size_profession = FontConstants.FONT_SIZE_PROFESSION;

    private UserDetailsModel userDetailsModel;
    private FileOutputStream fileOutputStream;
    private Context context;
    private String baseColorString = "";
    private BaseColor baseColor;

    public Model_free_2_ar(UserDetailsModel userDetailsModel, FileOutputStream fileOutputStream, Context context, String baseColorString) {
        this.userDetailsModel = userDetailsModel;
        this.fileOutputStream = fileOutputStream;
        this.context = context;
        this.baseColorString = baseColorString;
        generatePdfTask();
    }


    /**
     * TODO Generate Model_2 PDF task
     */
    private void generatePdfTask() {

        if (baseColorString.isEmpty()) {
            baseColor = new BaseColor(232, 232, 232);
        } else {
            baseColor = new BaseColor(Color.parseColor(baseColorString));
        }

        Document doc = null;
        try {

            settingUpFontSizeAccToPrefs();
            String selectedFontName = UnicodeUtils.getFontName(context);

            /**
             * TODO Create table
             * */
            float relativeWidth[] = {3, 5};
            PdfPTable table = new PdfPTable(relativeWidth);
            table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);
            table.setWidthPercentage(100);


            /**TODO Fonts and Colors*/
            Font titleFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_name, Font.BOLD, BaseColor.BLACK);
            Font titleFontSmall = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.BLACK);
            Font createdAtFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.BLACK);
            Font descriptionTitleFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title, Font.BOLD, BaseColor.DARK_GRAY);
            Font descriptionTitleFont2 = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title, Font.BOLD, BaseColor.BLACK);
            Font descriptionSubTitleFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_sub_title, Font.BOLD, BaseColor.LIGHT_GRAY);
            Font descriptionContentFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.BLACK);


            /**TODO Header Cell*/
            PdfPCell titleHeaderCell = new PdfPCell(new Phrase());
            titleHeaderCell.setBorder(Rectangle.NO_BORDER);
            titleHeaderCell.setPaddingRight(40);
            titleHeaderCell.setPaddingBottom(20);
            titleHeaderCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            titleHeaderCell.setHorizontalAlignment(Element.ALIGN_LEFT);
            titleHeaderCell.setBackgroundColor(baseColor);
            titleHeaderCell.setMinimumHeight(150);

            /**TODO Header Description Cell*/
            PdfPCell descriptionHeaderCell = new PdfPCell(new Phrase());
            descriptionHeaderCell.setPadding(40);
            descriptionHeaderCell.setPaddingTop(30);
            descriptionHeaderCell.setBorder(Rectangle.NO_BORDER);
            descriptionHeaderCell.setBackgroundColor(baseColor);


            /**TODO Title Cell*/
            PdfPCell titleCell = new PdfPCell(new Phrase());
            titleCell.setBorder(Rectangle.NO_BORDER);
            titleCell.setPaddingLeft(40);
            titleCell.setPaddingRight(40);
            titleCell.setPaddingTop(20);

            /**TODO Description Cell*/
            PdfPCell descriptionCell = new PdfPCell(new Phrase());
            descriptionCell.setPaddingRight(40);
            descriptionCell.setPaddingLeft(40);
            descriptionCell.setPaddingTop(20);
            descriptionCell.setPaddingBottom(50);
            descriptionCell.setBorder(Rectangle.NO_BORDER);


            /**TODO Split FullName*/
            String firstName = userDetailsModel.getAboutModel().getName().toUpperCase();
            String lastName = userDetailsModel.getAboutModel().getLastName().toUpperCase();


            /**TODO Full Name*/
//            String fullName = firstName.toUpperCase() + "\n" + lastName.toUpperCase() + "\n";
//            Paragraph nameParagraph = new Paragraph(CvUtils.getFromFontSelector(fullName, titleFont));
//            nameParagraph.setAlignment(Element.ALIGN_LEFT);
//            titleHeaderCell.addElement(nameParagraph);
            Phrase fName = CvUtils.getFromFontSelector2(firstName, titleFont);
            Phrase lName = CvUtils.getFromFontSelector2(lastName, titleFont);
            Paragraph fNameParagraph = new Paragraph(fName);
            Paragraph lNameParagraph = new Paragraph(lName);
//            fNameParagraph.setAlignment(Element.ALIGN_LEFT);
            titleHeaderCell.addElement(fNameParagraph);
//            Paragraph spacing = new Paragraph("\n");
//            spacing.setExtraParagraphSpace(10);
//            titleHeaderCell.addElement(spacing);
            titleHeaderCell.addElement(lNameParagraph);


            /**TODO UserInfo */
            String mobile = "";
            String email = "";
            String address = "";
            String birthDay = "";

            if (!userDetailsModel.getAboutModel().getPhone().trim().isEmpty()) {
                mobile = "\n" + userDetailsModel.getAboutModel().getPhone();
            }

            if (!userDetailsModel.getAboutModel().getEmail().trim().isEmpty()) {
                email = "\n" + userDetailsModel.getAboutModel().getEmail();
            }

            if (CheckUtils.ifAddressNotEmpty(userDetailsModel.getAboutModel())) {
                address = "\n" +
                        userDetailsModel.getAboutModel().getStreetAddress() + " " +
                        userDetailsModel.getAboutModel().getCity() + " " +
                        userDetailsModel.getAboutModel().getCountry();
            }

            if (CheckUtils.ifDOBNotEmpty(userDetailsModel.getAboutModel())) {
                birthDay = "\n" +
                        userDetailsModel.getAboutModel().getDay() + "/" +
                        userDetailsModel.getAboutModel().getMonth() + "/" +
                        userDetailsModel.getAboutModel().getYear();
            }

            Paragraph paragraphUserInfo = new Paragraph(CvUtils.getFromFontSelector(mobile + email + address + birthDay,
                    titleFontSmall));
//            paragraphUserInfo.setAlignment(Element.ALIGN_RIGHT);
            descriptionHeaderCell.addElement(paragraphUserInfo);


            /**TODO MySummary*/
            if (!userDetailsModel.getAboutModel().getAboutYourself().isEmpty()) {
                titleCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getSummary(context), descriptionTitleFont)));
                titleCell.addElement(CvUtils.createSpacing(-15));
                titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getAboutModel().getAboutYourself(),
                        descriptionContentFont)));
                titleCell.addElement(CvUtils.createSpacing(-6));
                titleCell.addElement(dottedLineSeparatorLight());
                titleCell.addElement(CvUtils.createSpacing(-6));
                titleCell.addElement(new Paragraph("\n"));
            }


            /**
             * TODO About Row END
             * */


            /**
             * TODO EDUCATION Row START
             * */
            if (userDetailsModel.getEducationModelArrayList().size() > 0) {
//                if (!userDetailsModel.getEducationModelArrayList().get(0).getDegreeName().isEmpty() &&
//                        !userDetailsModel.getEducationModelArrayList().get(0).getCollegeName().isEmpty()) {

                titleCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getEducation(context), descriptionTitleFont)));
                titleCell.addElement(CvUtils.createSpacing(-10));

                for (int i = 0; i < userDetailsModel.getEducationModelArrayList().size(); i++) {
                    String collegeName = userDetailsModel.getEducationModelArrayList().get(i).getCollegeName();
                    String degreeName =
                            userDetailsModel.getEducationModelArrayList().get(i).getDegreeName();
                    String date = userDetailsModel.getEducationModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                            userDetailsModel.getEducationModelArrayList().get(i).getEndDate();
                    String collegeSummary = userDetailsModel.getEducationModelArrayList().get(i).getSummary();

                    titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(collegeName, descriptionTitleFont2)));
                    if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
                    titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(date, descriptionSubTitleFont)));
                    titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(degreeName, descriptionContentFont)));
                    titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(collegeSummary, descriptionContentFont)));
                    titleCell.addElement(CvUtils.createSpacing(-15));

                }

//                }
            }


            /**
             * TODO EDUCATION Row END
             * */


            /**
             * TODO WORK EXPERIENCE Row START
             * */
            if (userDetailsModel.getWorkExperienceModelArrayList().size() > 0) {
//                if (!userDetailsModel.getWorkExperienceModelArrayList().get(0).getCompanyName().isEmpty() &&
//                        !userDetailsModel.getWorkExperienceModelArrayList().get(0).getJobTitle().isEmpty()) {
                titleCell.addElement(CvUtils.createSpacing(-6));
                titleCell.addElement(dottedLineSeparatorLight());
                titleCell.addElement(CvUtils.createSpacing(-6));
                titleCell.addElement(new Paragraph("\n"));

                titleCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getExperience(context), descriptionTitleFont)));
                titleCell.addElement(CvUtils.createSpacing(-10));

                for (int i = 0; i < userDetailsModel.getWorkExperienceModelArrayList().size(); i++) {
                    String companyName = userDetailsModel.getWorkExperienceModelArrayList().get(i).getCompanyName();
                    String jobTitle = userDetailsModel.getWorkExperienceModelArrayList().get(i).getJobTitle();
                    String date = userDetailsModel.getWorkExperienceModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                            userDetailsModel.getWorkExperienceModelArrayList().get(i).getEndDate();
                    String summary = userDetailsModel.getWorkExperienceModelArrayList().get(i).getSummary();

                    titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(companyName, descriptionTitleFont2)));
                    if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
                    titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(date, descriptionSubTitleFont)));
                    titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(jobTitle, descriptionContentFont)));
                    titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(summary, descriptionContentFont)));
                    titleCell.addElement(CvUtils.createSpacing(-15));

                }
                if (userDetailsModel.getProjectModelArrayList().size() == 0) {
                    titleCell.addElement(new Paragraph("\n"));
                }
//                }
            }


            /**
             * TODO WORK EXPERIENCE Row END
             * */


            /**
             * TODO WORK EXPERIENCE Row START
             * */
            if (userDetailsModel.getProjectModelArrayList().size() > 0) {
//                if (!userDetailsModel.getProjectModelArrayList().get(0).getCompanyName().isEmpty() &&
//                        !userDetailsModel.getProjectModelArrayList().get(0).getProjectTitle().isEmpty()) {
                titleCell.addElement(CvUtils.createSpacing(-6));
                titleCell.addElement(dottedLineSeparatorLight());
                titleCell.addElement(CvUtils.createSpacing(-6));
                titleCell.addElement(new Paragraph("\n"));

                titleCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getProjects(context), descriptionTitleFont)));
                titleCell.addElement(CvUtils.createSpacing(-10));

                for (int i = 0; i < userDetailsModel.getProjectModelArrayList().size(); i++) {
                    String companyName = userDetailsModel.getProjectModelArrayList().get(i).getCompanyName();
                    String projectTitle = userDetailsModel.getProjectModelArrayList().get(i).getProjectTitle();
                    String date = userDetailsModel.getProjectModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                            userDetailsModel.getProjectModelArrayList().get(i).getEndDate();
                    String summary = userDetailsModel.getProjectModelArrayList().get(i).getSummary();

                    titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(companyName, descriptionTitleFont2)));
                    if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
                    titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(date, descriptionSubTitleFont)));
                    titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(projectTitle, descriptionContentFont)));
                    titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(summary, descriptionContentFont)));
                    titleCell.addElement(CvUtils.createSpacing(-15));

                }
                titleCell.addElement(new Paragraph("\n\n"));

//                }
            }


            /**
             * TODO WORK EXPERIENCE Row END
             * */


            /**
             * TODO Additional Information
             * */
            /** SKILLS*/
            if (!userDetailsModel.getOtherModel().getSkills().isEmpty()) {
                descriptionCell.addElement(
                        new Paragraph(CvUtils.getFromFontSelector(ResumeSettingsPreferences.getSkills(context), descriptionTitleFont)));
                descriptionCell.addElement(CvUtils.createSpacing(-15));
                descriptionCell.addElement(
                        new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getSkills(), descriptionContentFont)));
                descriptionCell.addElement(new Paragraph("\n\n"));
            }


            /** LANGUAGES*/
            if (!userDetailsModel.getOtherModel().getLanguage().trim().isEmpty()) {
                descriptionCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getLanguage(context), descriptionTitleFont)));
                descriptionCell.addElement(CvUtils.createSpacing(-15));
                descriptionCell.addElement(
                        new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getLanguage(),
                                descriptionContentFont)));
                descriptionCell.addElement(new Paragraph("\n\n"));
            }

            /** INTEREST*/
            if (!userDetailsModel.getOtherModel().getInterest().trim().isEmpty()) {
                descriptionCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getInterest(context), descriptionTitleFont)));
                descriptionCell.addElement(CvUtils.createSpacing(-15));
                descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getInterest(),
                        descriptionContentFont)));
                descriptionCell.addElement(new Paragraph("\n\n"));
            }


            /** CERTIFICATES*/
            if (!userDetailsModel.getOtherModel().getReferences().isEmpty()) {
                descriptionCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getReference(context), descriptionTitleFont)));
                descriptionCell.addElement(CvUtils.createSpacing(-15));
                descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getReferences(),
                        descriptionContentFont)));
                descriptionCell.addElement(new Paragraph("\n\n"));
            }


            /** OTHERS*/
            if (!userDetailsModel.getOtherModel().getOther().isEmpty()) {
                descriptionCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getOthers(context), descriptionTitleFont)));
                descriptionCell.addElement(CvUtils.createSpacing(-15));
                descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getOther(),
                        descriptionContentFont)));
                descriptionCell.addElement(new Paragraph("\n\n"));
            }


            /**
             * TODO Awards
             * */
            if (!userDetailsModel.getOtherModel().getAwards().isEmpty()) {
                descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(ResumeSettingsPreferences.getAwards(context), descriptionTitleFont)));
                descriptionCell.addElement(CvUtils.createSpacing(-15));
                descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getAwards(),
                        descriptionContentFont)));
                descriptionCell.addElement(new Paragraph("\n\n"));
            }


            /**
             * TODO Social Profile
             * */
            if (!userDetailsModel.getOtherModel().getLinkedInProfile().isEmpty() ||
                    !userDetailsModel.getOtherModel().getFacebookProfile().isEmpty() ||
                    !userDetailsModel.getOtherModel().getTwitterProfile().isEmpty()) {

                descriptionCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getSocialProfile(context), descriptionTitleFont)));
                descriptionCell.addElement(CvUtils.createSpacing(-15));

                /** LINKED IN*/
                if (!userDetailsModel.getOtherModel().getLinkedInProfile().isEmpty()) {
                    descriptionCell.addElement(
                            new Paragraph(CvUtils.getFromFontSelector(context.getResources().getString(R.string.linkedIn) + ": ", descriptionSubTitleFont)));
                    descriptionCell.addElement(
                            new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getLinkedInProfile(), descriptionContentFont)));

                }

                /** FACEBOOK*/
                if (!userDetailsModel.getOtherModel().getFacebookProfile().isEmpty()) {
                    descriptionCell.addElement(new Paragraph(
                            CvUtils.getFromFontSelector(context.getResources().getString(R.string.facebook) + ": ", descriptionSubTitleFont)));
                    descriptionCell.addElement(new Paragraph(
                            CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getFacebookProfile(), descriptionContentFont)));

                }

                /** TWITTER*/
                if (!userDetailsModel.getOtherModel().getTwitterProfile().isEmpty()) {
                    descriptionCell.addElement(new Paragraph(
                            CvUtils.getFromFontSelector(context.getResources().getString(R.string.twitter) + ": ", descriptionSubTitleFont)));
                    descriptionCell.addElement(new Paragraph(
                            CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getTwitterProfile(), descriptionContentFont)));

                }

//                descriptionCell.addElement(new Paragraph("\n"));

            }


            /**
             * TODO Additional Info Ends
             * */
            PdfPCell footerCell = new PdfPCell();
            footerCell.setBorder(Rectangle.NO_BORDER);
            footerCell.setColspan(2);

            String createdAt = CvUtils.getCreatedAt(context , userDetailsModel);

            Paragraph paragraph = new Paragraph(CvUtils.getFromFontSelector(createdAt, createdAtFont));
            paragraph.setAlignment(Element.ALIGN_CENTER);
            footerCell.addElement(paragraph);
            footerCell.setPadding(5);
            footerCell.setPaddingTop(-1);
            footerCell.setBackgroundColor(baseColor);


            table.addCell(titleHeaderCell);
            table.addCell(descriptionHeaderCell);
            table.addCell(titleCell);
            table.addCell(descriptionCell);
            if (!createdAt.trim().isEmpty())
                table.addCell(footerCell);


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

            if (tableHeight > 600) {
                doc = new Document(new Rectangle(table.getTotalWidth(), tableHeight), pageMargin, pageMargin, pageMargin, pageMargin);
            } else {
                doc = new Document(new Rectangle(table.getTotalWidth(), tableHeight + 200), pageMargin, pageMargin, pageMargin, pageMargin);
            }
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
            if (doc != null) doc.close();
        }
    }


    /**
     * TODO Dotted line separator main bold task
     */
    private DottedLineSeparator dottedLineSeparatorLight() {

        DottedLineSeparator dottedLine = new DottedLineSeparator();
        dottedLine.setOffset(-16);
        dottedLine.setLineColor(BaseColor.LIGHT_GRAY);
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
            font_size_title = font_size_title + fontSizeFloat;
            font_size_sub_title = font_size_sub_title + fontSizeFloat;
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
