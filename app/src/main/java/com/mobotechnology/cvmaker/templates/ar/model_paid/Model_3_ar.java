package com.mobotechnology.cvmaker.templates.ar.model_paid;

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
public class Model_3_ar {

    private float font_size_name = FontConstants.FONT_SIZE_NAME;
    private float font_size_description = FontConstants.FONT_SIZE_DESCRIPTION + 2;
    private float font_size_title = FontConstants.FONT_SIZE_TITLE + 5;
    private float font_size_sub_title = FontConstants.FONT_SIZE_SUB_TITLE;
    private float font_size_profession = FontConstants.FONT_SIZE_PROFESSION;

    private UserDetailsModel userDetailsModel;
    private FileOutputStream fileOutputStream;
    private Context context;
    private String baseColorString = "";
    private BaseColor baseColor;

    public Model_3_ar(UserDetailsModel userDetailsModel, FileOutputStream fileOutputStream, Context context, String baseColorString) {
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
            baseColor = new BaseColor(0, 150, 136);
        } else {
            baseColor = new BaseColor(Color.parseColor(baseColorString));
        }

        Document doc = null;
        try {

            settingUpFontSizeAccToPrefs();
            String selectedFontName = UnicodeUtils.getFontName(context);


            Font titleFont = FontFactory.getFont(selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_name, Font.BOLD, BaseColor.WHITE);
            Font titleFontSmall = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.WHITE);
            Font descriptionTitleFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title, Font.BOLD, baseColor);
            Font descriptionTitleFont2 = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_sub_title, Font.BOLD, BaseColor.DARK_GRAY);
            Font descriptionSubTitleFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_sub_title, Font.BOLD, BaseColor.LIGHT_GRAY);
            Font descriptionContentFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.DARK_GRAY);


            float relativeWidth[] = {5, 3};
            PdfPTable table = new PdfPTable(relativeWidth);
            table.setWidthPercentage(100);
            table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

            /** TODO Title Cell*/
            PdfPCell titleCell = new PdfPCell(new Phrase());
            titleCell.setBorder(Rectangle.NO_BORDER);
            titleCell.setPaddingLeft(10);
            titleCell.setPaddingRight(10);
            titleCell.setPaddingBottom(20);
            titleCell.setBackgroundColor(baseColor);

            /** TODO Description Cell*/
            PdfPCell descriptionCell = new PdfPCell(new Phrase());
            descriptionCell.setPadding(20);
            descriptionCell.setBorder(Rectangle.NO_BORDER);


            String firstName = userDetailsModel.getAboutModel().getName();
            String lastName = userDetailsModel.getAboutModel().getLastName();


            /** TODO Full Name*/

            Phrase fNamePhrase = CvUtils.getFromFontSelector(firstName, titleFont);
            Phrase lNamePhrase = CvUtils.getFromFontSelector(lastName, titleFont);

            Paragraph fNameParagraph = new Paragraph(fNamePhrase);
            Paragraph lNameParagraph = new Paragraph(lNamePhrase);
            fNameParagraph.setAlignment(Element.ALIGN_CENTER);
            lNameParagraph.setAlignment(Element.ALIGN_CENTER);
//            titleCell.addElement(new Paragraph("\n\n"));
            titleCell.addElement(fNameParagraph);
//            Paragraph spacing = new Paragraph("\n");
//            spacing.setExtraParagraphSpace(10);
//            titleCell.addElement(spacing);
            titleCell.addElement(lNameParagraph);


            /** TODO UserInfo */
            String mobile = "\n\n" + userDetailsModel.getAboutModel().getPhone();
            String email = "\n" + userDetailsModel.getAboutModel().getEmail();
            String birthDay = "";
            if (CheckUtils.ifDOBNotEmpty(userDetailsModel.getAboutModel())) {
                birthDay = "\n" +
                        userDetailsModel.getAboutModel().getDay() + "/" +
                        userDetailsModel.getAboutModel().getMonth() + "/" +
                        userDetailsModel.getAboutModel().getYear();
            }

            String address = "\n" +
                    userDetailsModel.getAboutModel().getStreetAddress() + "\n" +
                    userDetailsModel.getAboutModel().getCity() + " " +
                    userDetailsModel.getAboutModel().getCountry();
            Paragraph paragraphUserInfo = new Paragraph(CvUtils.getFromFontSelector(mobile + email + birthDay + address,
                    titleFontSmall));
            paragraphUserInfo.setAlignment(Element.ALIGN_CENTER);
            titleCell.addElement(paragraphUserInfo);
            titleCell.addElement(new Paragraph("\n"));


            /** TODO MySummary*/
            if (!userDetailsModel.getAboutModel().getAboutYourself().isEmpty()) {
//                descriptionCell.setPaddingTop(50);
                descriptionCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getSummary(context), descriptionTitleFont)));
                descriptionCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(userDetailsModel.getAboutModel().getAboutYourself(), descriptionContentFont)));
                descriptionCell.addElement(CvUtils.createSpacing(-15));
                descriptionCell.addElement(dottedLineSeparatorBold());
                descriptionCell.addElement(CvUtils.createSpacing(-15));
                ;
                descriptionCell.addElement(new Paragraph("\n"));
            }

            /**
             * TODO About Row END
             * */


            /**
             * TODO EDUCATION Row START
             * */

            if (userDetailsModel.getEducationModelArrayList().size() > 0) {
//                if (!userDetailsModel.getEducationModelArrayList().get(0).getCollegeName().isEmpty() &&
//                        !userDetailsModel.getEducationModelArrayList().get(0).getDegreeName().isEmpty()) {

                descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(ResumeSettingsPreferences.getEducation(context), descriptionTitleFont)));
                for (int i = 0; i < userDetailsModel.getEducationModelArrayList().size(); i++) {
                    String collegeName = userDetailsModel.getEducationModelArrayList().get(i).getCollegeName();
                    String degreeName =
                            userDetailsModel.getEducationModelArrayList().get(i).getDegreeName();
                    String date = userDetailsModel.getEducationModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                            userDetailsModel.getEducationModelArrayList().get(i).getEndDate();
                    String collegeSummary = userDetailsModel.getEducationModelArrayList().get(i).getSummary();

                    descriptionCell.addElement(CvUtils.createSpacing(-10));
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(collegeName, descriptionTitleFont2)));
                    if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(date, descriptionSubTitleFont)));
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(degreeName, descriptionContentFont)));
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(collegeSummary, descriptionContentFont)));

                }

                descriptionCell.addElement(CvUtils.createSpacing(-15));
                descriptionCell.addElement(dottedLineSeparatorBold());
                descriptionCell.addElement(CvUtils.createSpacing(-15));
                ;
                descriptionCell.addElement(new Paragraph("\n"));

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
                descriptionCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getExperience(context), descriptionTitleFont)));
                for (int i = 0; i < userDetailsModel.getWorkExperienceModelArrayList().size(); i++) {
                    String companyName = userDetailsModel.getWorkExperienceModelArrayList().get(i).getCompanyName();
                    String jobTitle = userDetailsModel.getWorkExperienceModelArrayList().get(i).getJobTitle();
                    String date = userDetailsModel.getWorkExperienceModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                            userDetailsModel.getWorkExperienceModelArrayList().get(i).getEndDate();
                    String summary = userDetailsModel.getWorkExperienceModelArrayList().get(i).getSummary();

                    descriptionCell.addElement(CvUtils.createSpacing(-10));
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(companyName, descriptionTitleFont2)));
                    if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(date, descriptionSubTitleFont)));
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(jobTitle, descriptionContentFont)));
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(summary, descriptionContentFont)));

                }

                descriptionCell.addElement(CvUtils.createSpacing(-15));
                descriptionCell.addElement(dottedLineSeparatorBold());
                descriptionCell.addElement(CvUtils.createSpacing(-15));
                ;
                descriptionCell.addElement(new Paragraph("\n"));
//                }
            }


            /**
             * TODO WORK EXPERIENCE Row END
             * */


            /**
             * TODO WORK PROJECT Row START
             * */
            if (userDetailsModel.getProjectModelArrayList().size() > 0) {
//                if (!userDetailsModel.getProjectModelArrayList().get(0).getCompanyName().isEmpty() &&
//                        !userDetailsModel.getProjectModelArrayList().get(0).getProjectTitle().isEmpty()) {
                descriptionCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getProjects(context), descriptionTitleFont)));
                for (int i = 0; i < userDetailsModel.getProjectModelArrayList().size(); i++) {
                    String companyName = userDetailsModel.getProjectModelArrayList().get(i).getCompanyName();
                    String projectTitle = userDetailsModel.getProjectModelArrayList().get(i).getProjectTitle();
                    String date = userDetailsModel.getProjectModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                            userDetailsModel.getProjectModelArrayList().get(i).getEndDate();
                    String summary = userDetailsModel.getProjectModelArrayList().get(i).getSummary();

                    descriptionCell.addElement(CvUtils.createSpacing(-10));
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(companyName, descriptionTitleFont2)));
                    if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(date, descriptionSubTitleFont)));
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(projectTitle, descriptionContentFont)));
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(summary, descriptionContentFont)));
                }
                descriptionCell.addElement(CvUtils.createSpacing(-15));
                descriptionCell.addElement(dottedLineSeparatorBold());
                descriptionCell.addElement(CvUtils.createSpacing(-15));

//                }
            }

            /**
             * TODO WORK PROJECT Row END
             * */


            additionalInfoTask(descriptionCell, descriptionTitleFont2, descriptionContentFont);
            table.addCell(titleCell);
            table.addCell(descriptionCell);


            /**
             * TODO Additional Info Ends
             * */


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
            if (doc != null)
                doc.close();

        }
    }


    /**
     * TODO Dotted line Separator main bold task
     */
    private DottedLineSeparator dottedLineSeparatorBold() {

        DottedLineSeparator dottedLine = new DottedLineSeparator();
        dottedLine.setOffset(-16);
        dottedLine.setLineColor(BaseColor.LIGHT_GRAY);
        dottedLine.setGap(2f);
        dottedLine.setLineWidth(2);
        return dottedLine;

    }


    private void additionalInfoTask(PdfPCell descriptionCell, Font descriptionTitleFont2, Font descriptionContentFont) {

        descriptionCell.addElement(new Paragraph("\n"));

        float relativeWidth[] = {1, 1};
        PdfPTable additionalInfo = new PdfPTable(relativeWidth);
        additionalInfo.setWidthPercentage(100);
        additionalInfo.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);


        PdfPCell leftCell = new PdfPCell();
        leftCell.setBorder(Rectangle.NO_BORDER);

        PdfPCell rightCell = new PdfPCell();
        rightCell.setBorder(Rectangle.NO_BORDER);

        /** SKILLS*/
        if (!userDetailsModel.getOtherModel().getSkills().isEmpty()) {
            Paragraph skillsParagraph = new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getSkills(context), descriptionTitleFont2));
            leftCell.addElement(skillsParagraph);
            Paragraph skillsList = new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getSkills(),
                    descriptionContentFont));
            leftCell.addElement(skillsList);
            leftCell.addElement(new Paragraph("\n"));
        }

        /** LANGUAGES*/
        if (!userDetailsModel.getOtherModel().getLanguage().trim().isEmpty()) {
            rightCell.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getLanguage(context), descriptionTitleFont2)));
            rightCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getLanguage(),
                    descriptionContentFont)));
            rightCell.addElement(new Paragraph("\n"));
        }

        /** OTHERS */
        if (!userDetailsModel.getOtherModel().getOther().isEmpty()) {
            rightCell.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getOthers(context), descriptionTitleFont2)));
            rightCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getOther(),
                    descriptionContentFont)));
            rightCell.addElement(new Paragraph("\n"));
        }

        /** INTEREST */
        if (!userDetailsModel.getOtherModel().getInterest().trim().isEmpty()) {
            leftCell.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getInterest(context), descriptionTitleFont2)));
            leftCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getInterest(),
                    descriptionContentFont)));
            leftCell.addElement(new Paragraph("\n"));
        }


        /** References */
        if (!userDetailsModel.getOtherModel().getReferences().isEmpty()) {
            leftCell.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getReference(context), descriptionTitleFont2)));
            leftCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getReferences(),
                    descriptionContentFont)));
            leftCell.addElement(new Paragraph("\n"));
        }

        /** Awards */
        if (!userDetailsModel.getOtherModel().getAwards().isEmpty()) {
            leftCell.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getAwards(context), descriptionTitleFont2)));
            leftCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getAwards(),
                    descriptionContentFont)));
            leftCell.addElement(new Paragraph("\n"));
        }
//        leftCell.addElement(new Paragraph("\n")); // TODO just for spacing


        additionalInfo.addCell(leftCell);
        additionalInfo.addCell(rightCell);
        descriptionCell.addElement(additionalInfo);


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
