package com.mobotechnology.cvmaker.templates.ar.model_paid;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;

import com.itextpdf.text.BadElementException;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.draw.LineSeparator;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.module.settings.ResumeSettingsPreferences;
import com.mobotechnology.cvmaker.module.settings.settings_fonts.utils.SettingConstants;
import com.mobotechnology.cvmaker.templates.constants.FontConstants;
import com.mobotechnology.cvmaker.templates.constants.PageConstants;
import com.mobotechnology.cvmaker.templates.model_utils.CheckUtils;
import com.mobotechnology.cvmaker.templates.model_utils.ColorUtils;
import com.mobotechnology.cvmaker.templates.model_utils.CoverLetter;
import com.mobotechnology.cvmaker.templates.model_utils.CvUtils;
import com.mobotechnology.cvmaker.templates.model_utils.ResumeConstants;
import com.mobotechnology.cvmaker.templates.model_utils.ResumeUtils;
import com.mobotechnology.cvmaker.templates.model_utils.UnicodeUtils;
import com.mobotechnology.cvmaker.templates.model_utils.UserSignatureResume;
import com.mobotechnology.cvmaker.user_data.model.UserDetailsModel;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Created by bpn on 11/24/16.
 */
public class Model_20_ar {

    private float font_size_name = FontConstants.FONT_SIZE_NAME + 10;
    private float font_size_description = FontConstants.FONT_SIZE_DESCRIPTION + 2;
    private float font_size_title = FontConstants.FONT_SIZE_TITLE;
    private float font_size_sub_title = FontConstants.FONT_SIZE_SUB_TITLE;
    private float font_size_profession = FontConstants.FONT_SIZE_PROFESSION;

    private UserDetailsModel userDetailsModel;
    private FileOutputStream fileOutputStream;
    private Context context;
    private String baseColorString = "";
    private BaseColor baseColor;

    /**
     * TODO Fonts and Colors
     */
    private BaseColor mainHeaderColor = new BaseColor(45, 50, 55);
    private BaseColor fontColor = BaseColor.DARK_GRAY;
    private BaseColor subHeaderColor = new BaseColor(185, 195, 200);

    private String selectedFontName = "";

    public Model_20_ar(UserDetailsModel userDetailsModel, FileOutputStream fileOutputStream, Context context, String baseColorString) {
        this.userDetailsModel = userDetailsModel;
        this.fileOutputStream = fileOutputStream;
        this.baseColorString = baseColorString;
        this.context = context;
        generatePdfTask();
    }


    /**
     * TODO Generate Model_2 PDF task
     */
    private void generatePdfTask() {

        if (baseColorString.isEmpty()) {
            baseColor = new BaseColor(65, 80, 85);
        } else {
            baseColor = new BaseColor(Color.parseColor(baseColorString));
            mainHeaderColor = new BaseColor(ColorUtils.darken(Color.parseColor(baseColorString), 0.4));
        }

        Document doc = null;
        try {

            settingUpFontSizeAccToPrefs();
            selectedFontName = UnicodeUtils.getFontName(context);


            Font titleFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_name, Font.NORMAL, BaseColor.WHITE);
            Font descriptionTitleFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title, Font.BOLD, baseColor);
            Font professionFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_profession, Font.BOLD, BaseColor.WHITE);
            Font resumeFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_profession, Font.BOLD, BaseColor.WHITE);
            Font dateFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.BOLD, fontColor);
            Font descriptionTitleFont2 = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_sub_title, Font.BOLD, BaseColor.DARK_GRAY);
            Font descriptionSubTitleFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_sub_title, Font.BOLD, BaseColor.LIGHT_GRAY);
            Font descriptionContentFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.BLACK);

            /**
             * TODO Create table
             * */
            float relativeWidth[] = {5,3};
            PdfPTable table = new PdfPTable(relativeWidth);
            table.setWidthPercentage(100);
            table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

            /**TODO Header Cell*/
            PdfPCell headerCell = new PdfPCell(new Phrase());
            headerCell.setBorder(Rectangle.NO_BORDER);
            headerCell.setColspan(2);
            headerCell.setPaddingRight(25);
            headerCell.setBackgroundColor(baseColor);


            /** Header Table*/
            float relativeWidthHeader[] = {2,5};
            PdfPTable tableHeader = new PdfPTable(relativeWidthHeader);
            tableHeader.setWidthPercentage(100);
            tableHeader.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

            headerCell.addElement(tableHeader);


            /** Blank Header cell */
            blankMainHeaderCell(table, resumeFont);

            /**TODO Header Cell*/
            PdfPCell titleHeaderCell = new PdfPCell(new Phrase());
            titleHeaderCell.setBorder(Rectangle.NO_BORDER);
            titleHeaderCell.setPadding(30);
            titleHeaderCell.setBackgroundColor(baseColor);

            /**TODO Header Description Cell*/
            PdfPCell descriptionHeaderCell = new PdfPCell(new Phrase());
            descriptionHeaderCell.setVerticalAlignment(Element.ALIGN_CENTER);
            descriptionHeaderCell.setBackgroundColor(baseColor);
            descriptionHeaderCell.setVerticalAlignment(Element.ALIGN_BOTTOM);
            descriptionHeaderCell.setBorder(Rectangle.NO_BORDER);

            /**TODO Blank Sub Header Cell*/
            PdfPCell blankSubHeader = new PdfPCell(new Phrase());
            blankSubHeader.setBorder(Rectangle.NO_BORDER);
            blankSubHeader.setColspan(2);
            blankSubHeader.setPadding(30);
            blankSubHeader.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getAboutModel().getAboutYourself(), descriptionContentFont)));
            blankSubHeader.setBackgroundColor(subHeaderColor);

            /**TODO  Description Cell*/
            PdfPCell descriptionCell = new PdfPCell(new Phrase());
            descriptionCell.setBorder(Rectangle.NO_BORDER);
            descriptionCell.setPaddingLeft(30);
            descriptionCell.setPaddingTop(20);
            descriptionCell.setPaddingBottom(20);

            /**TODO Title Cell*/
            PdfPCell titleCell = new PdfPCell(new Phrase());
            titleCell.setPaddingRight(30);
            titleCell.setPaddingLeft(30);
            titleCell.setPaddingTop(20);
            titleCell.setPaddingBottom(20);
            titleCell.setBorder(Rectangle.NO_BORDER);

            /**TODO Blank Sub Header Cell*/
            PdfPCell footerCell = new PdfPCell(new Phrase());
            footerCell.setBorder(Rectangle.NO_BORDER);
            footerCell.setColspan(2);
            footerCell.setBackgroundColor(baseColor);


            /**TODO Full Name*/
            String name = userDetailsModel.getAboutModel().getName().toUpperCase() + " " +
                    userDetailsModel.getAboutModel().getLastName().toUpperCase();
            Paragraph nameParagraph = new Paragraph(CvUtils.getFromFontSelector2(name, titleFont));
            nameParagraph.setAlignment(Element.ALIGN_LEFT);
            descriptionHeaderCell.setPadding(10);
            descriptionHeaderCell.addElement(nameParagraph);

            /** PROFESSION*/
            String profession = userDetailsModel.getAboutModel().getProfession().toUpperCase();
            Paragraph professionParagraph = new Paragraph(CvUtils.getFromFontSelector(" " + profession, professionFont));
            professionParagraph.setAlignment(Element.ALIGN_LEFT);
            professionParagraph.setSpacingBefore(15);
            professionParagraph.setSpacingAfter(30);
            descriptionHeaderCell.addElement(professionParagraph);

            /** ADD IMAGE USING URI*/
            String profileUri = userDetailsModel.getAboutModel().getUserProfilePicUri();
            if (!profileUri.isEmpty()) {
                Image image = CvUtils.getImageFromUri(context, profileUri, 500, 500, 250);
                titleHeaderCell.addElement(image);
            } else {
                /** IF EMPTY URI*/
                Image image = CvUtils.getDefaultImageIfEmptyUri(context, 250);
                titleHeaderCell.addElement(image);
            }

            /**TODO UserInfo */

            titleCell.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getContactMe(context), descriptionTitleFont)));
            String mobile = userDetailsModel.getAboutModel().getPhone() + "\n";
            String email = userDetailsModel.getAboutModel().getEmail() + "\n";

            String address = userDetailsModel.getAboutModel().getStreetAddress() + " " +
                    userDetailsModel.getAboutModel().getCity() + " " +
                    userDetailsModel.getAboutModel().getCountry() + "\n";

            String birthDay =
                    userDetailsModel.getAboutModel().getDay() + "/" +
                            userDetailsModel.getAboutModel().getMonth() + "/" +
                            userDetailsModel.getAboutModel().getYear() + "\n";

            Paragraph paragraphUserInfo = new Paragraph(
                    CvUtils.getFromFontSelector(context.getResources().getString(R.string.mobile), descriptionSubTitleFont));
            paragraphUserInfo.setAlignment(Element.ALIGN_LEFT);
            paragraphUserInfo.setSpacingBefore(10);

            if (!userDetailsModel.getAboutModel().getPhone().trim().isEmpty()) {
                titleCell.addElement(paragraphUserInfo);
                titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(mobile, descriptionContentFont)));
            }

            if (!userDetailsModel.getAboutModel().getEmail().trim().isEmpty()) {
                titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(context.getResources().getString(R.string.email), descriptionSubTitleFont)));
                titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(email, descriptionContentFont)));
            }

            if (CheckUtils.ifAddressNotEmpty(userDetailsModel.getAboutModel())) {
                titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(context.getResources().getString(R.string.address), descriptionSubTitleFont)));
                titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(address, descriptionContentFont)));
            }

            if (CheckUtils.ifDOBNotEmpty(userDetailsModel.getAboutModel())) {
                titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(ResumeSettingsPreferences.getBirthDate(context), descriptionSubTitleFont)));
                titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(birthDay, descriptionContentFont)));
            }
            titleCell.addElement(new Paragraph("\n\n"));


            /**TODO MySummary*/
//            if (!userDetailsModel.getAboutModel().getAboutYourself().isEmpty()) {
//                descriptionCell.addElement(new Chunk(
//                        context.getResources().getString(R.string.summary).toUpperCase(), descriptionTitleFont));
//                Paragraph paragraphSummary = new Paragraph(userDetailsModel.getAboutModel().getAboutYourself(),
//                        descriptionContentFont);
//                paragraphSummary.setSpacingBefore(10);
//                descriptionCell.addElement(paragraphSummary);
//                descriptionCell.addElement(new Paragraph("\n\n"));
//            }

            /**
             * TODO About Row END
             * */


            /**
             * TODO EDUCATION Row START
             * */

            if (userDetailsModel.getEducationModelArrayList().size() > 0) {
//                if (!userDetailsModel.getEducationModelArrayList().get(0).getCollegeName().isEmpty() &&
//                        !userDetailsModel.getEducationModelArrayList().get(0).getDegreeName().isEmpty()) {

                descriptionCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getEducation(context), descriptionTitleFont)));
                for (int i = 0; i < userDetailsModel.getEducationModelArrayList().size(); i++) {
                    String collegeName = userDetailsModel.getEducationModelArrayList().get(i).getCollegeName();
                    String degreeName = userDetailsModel.getEducationModelArrayList().get(i).getDegreeName();
                    String date = userDetailsModel.getEducationModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                            userDetailsModel.getEducationModelArrayList().get(i).getEndDate();
                    String collegeSummary = userDetailsModel.getEducationModelArrayList().get(i).getSummary();

                    Paragraph collegeNamParagraph = new Paragraph(CvUtils.getFromFontSelector(collegeName, descriptionTitleFont2));
                    descriptionCell.addElement(horizontalLineWithText(date));
                    descriptionCell.addElement(collegeNamParagraph);
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(degreeName, dateFont)));
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(collegeSummary, descriptionContentFont)));

                }
                descriptionCell.addElement(new Paragraph("\n\n"));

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

                    Paragraph companyNameParagraph = new Paragraph(CvUtils.getFromFontSelector(companyName, descriptionTitleFont2));
                    descriptionCell.addElement(horizontalLineWithText(date));
                    descriptionCell.addElement(companyNameParagraph);
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(jobTitle, dateFont)));
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(summary, descriptionContentFont)));

                }

                descriptionCell.addElement(new Paragraph("\n\n"));
//                }

            }

            /**
             * TODO WORK EXPERIENCE Row END
             * */


            /**
             * TODO PROJECT Row START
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

                    Paragraph companyNameParagraph = new Paragraph(CvUtils.getFromFontSelector(companyName, descriptionTitleFont2));
                    descriptionCell.addElement(horizontalLineWithText(date));
                    descriptionCell.addElement(companyNameParagraph);
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(projectTitle, dateFont)));
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(summary, descriptionContentFont)));
                }
                descriptionCell.addElement(new Paragraph("\n\n"));
//                }

            }


            /**
             * TODO PROJECT Row END
             * */


            /**
             * TODO Awards
             * */
            if (!userDetailsModel.getOtherModel().getAwards().isEmpty()) {
                titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(ResumeSettingsPreferences.getAwards(context), descriptionTitleFont)));
                Paragraph awardParagraph = new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getAwards(),
                        descriptionContentFont));
                titleCell.addElement(awardParagraph);
                awardParagraph.setSpacingBefore(10);
                titleCell.addElement(new Paragraph("\n\n"));
            }


            /**
             * TODO Additional Information
             * */

            /** SKILLS*/
            if (!userDetailsModel.getOtherModel().getSkills().isEmpty()) {
                Paragraph skillsParagraph = new Paragraph(CvUtils.getFromFontSelector(ResumeSettingsPreferences.getSkills(context), descriptionTitleFont));
                skillsParagraph.setSpacingBefore(10);
                titleCell.addElement(skillsParagraph);
                titleCell.addElement(
                        new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getSkills(), descriptionContentFont)));
                titleCell.addElement(new Paragraph("\n\n"));
            }


            /** LANGUAGES*/
            if (!userDetailsModel.getOtherModel().getLanguage().trim().isEmpty()) {
                titleCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getLanguage(context), descriptionTitleFont)));
                titleCell.addElement(
                        new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getLanguage(),
                                descriptionContentFont)));
                titleCell.addElement(new Paragraph("\n\n"));
            }


            /** INTEREST*/
            if (!userDetailsModel.getOtherModel().getInterest().trim().isEmpty()) {
                titleCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getInterest(context), descriptionTitleFont)));
                titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getInterest(),
                        descriptionContentFont)));
                titleCell.addElement(new Paragraph("\n\n"));
            }


            /** CERTIFICATES*/
            if (!userDetailsModel.getOtherModel().getReferences().isEmpty()) {
                titleCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getReference(context), descriptionTitleFont)));
                titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getReferences(),
                        descriptionContentFont)));
                titleCell.addElement(new Paragraph("\n\n"));
            }


            /** OTHERS*/
            if (!userDetailsModel.getOtherModel().getOther().isEmpty()) {
                titleCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getOthers(context), descriptionTitleFont)));
                titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getOther(),
                        descriptionContentFont)));
            }

            /**
             * TODO Additional Info Ends
             * */


            /**
             * TODO Social Profile Starts
             * */
            footerCell.addElement(socialMediaTask());

            /**
             * TODO Social Profile ends
             * */


            tableHeader.addCell(descriptionHeaderCell);
            tableHeader.addCell(titleHeaderCell);
            table.addCell(headerCell);
            table.addCell(blankSubHeader);

            table.addCell(titleCell);
            table.addCell(descriptionCell);
            if (CheckUtils.ifSocialProfileNotEmpty(userDetailsModel.getOtherModel())) {
                table.addCell(footerCell);
                blankMainFooterCell(table);
            }


            /**TODO Dynamic table height*/
            table.setTotalWidth(PageConstants.templateWidth2);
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
            doc = new Document(new Rectangle(table.getTotalWidth(), tableHeight), pageMargin, pageMargin, pageMargin, pageMargin);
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

        } catch (DocumentException | IOException e) {
            e.printStackTrace();
            AppUtils.showToastFromBackgroundThread(e, context);
            AppUtils.reportFirebaseCrash(e);
        } finally {
            if (doc != null) doc.close();
        }
    }


    private void blankMainHeaderCell(PdfPTable pdfPTable, Font resumeFont) {

        /**BLANK Cell*/
        PdfPCell titleHeaderCell = new PdfPCell(new Phrase());
        titleHeaderCell.setBorder(Rectangle.NO_BORDER);
        titleHeaderCell.setColspan(2);
        titleHeaderCell.setPaddingTop(15);
        titleHeaderCell.setPaddingRight(32);
        titleHeaderCell.setPaddingBottom(5);
        titleHeaderCell.setBackgroundColor(mainHeaderColor);
        Paragraph paragraph = new Paragraph(CvUtils.getFromFontSelector(context.getResources().getString(R.string.resume).toUpperCase(), resumeFont));
        paragraph.add(smallLineSeperator());
        paragraph.setAlignment(Element.ALIGN_LEFT);
        titleHeaderCell.addElement(paragraph);
        pdfPTable.addCell(titleHeaderCell);

    }

    private void blankMainFooterCell(PdfPTable pdfPTable) {

        /**BLANK Cell*/
        try {
            PdfPCell titleHeaderCell = new PdfPCell(new Phrase());
            titleHeaderCell.setBorder(Rectangle.NO_BORDER);
            titleHeaderCell.setColspan(2);
            titleHeaderCell.setBackgroundColor(mainHeaderColor);
            titleHeaderCell.addElement(footerCelltask());
            pdfPTable.addCell(titleHeaderCell);
        } catch (IOException | BadElementException e) {
            e.printStackTrace();
        }

    }


    private PdfPTable horizontalLineWithText(String date) {

        Font font = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.BOLD, baseColor);

        /** table*/
        float relativeWidth[] = {2,5};
        PdfPTable table = new PdfPTable(relativeWidth);
        table.setWidthPercentage(100);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        /** Horizontal Cells*/
        PdfPCell lineCell = new PdfPCell();
        lineCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        lineCell.setBorder(Rectangle.NO_BORDER);
        lineCell.setPaddingTop(12);
//        lineCell.setPaddingTop(-5);
        lineCell.addElement(simpleNameLineSeparatorBold());

        /** Date Cell*/
        PdfPCell dateCell = new PdfPCell();
        dateCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
        Paragraph paragraph = new Paragraph(CvUtils.getFromFontSelector(date, font));
        dateCell.setBorder(Rectangle.NO_BORDER);
        dateCell.setPaddingTop(12);
//        dateCell.setPaddingTop(-5);
        dateCell.addElement(paragraph);

        /** Add cells to table*/
        if (!date.isEmpty()) {
            table.addCell(lineCell);
            table.addCell(dateCell);
        }

        return table;
    }

    /**
     * Line separator main bold task
     */
    private LineSeparator simpleNameLineSeparatorBold() {

        LineSeparator lineSeparator = new LineSeparator();
        lineSeparator.setOffset(-4);
        lineSeparator.setLineColor(BaseColor.LIGHT_GRAY);
        lineSeparator.setLineWidth(1);
        lineSeparator.setAlignment(Element.ALIGN_CENTER);
        lineSeparator.setPercentage(100);
        return lineSeparator;

    }

    /**
     * Line separator main bold task
     */
    private LineSeparator smallLineSeperator() {

        LineSeparator lineSeparator = new LineSeparator();
        lineSeparator.setOffset((float) -5);
        lineSeparator.setLineColor(BaseColor.WHITE);
        lineSeparator.setLineWidth(1);
        lineSeparator.setAlignment(Element.ALIGN_LEFT);
        lineSeparator.setPercentage(10);
        return lineSeparator;

    }

    /**
     * Contact Me task
     */
    private PdfPTable socialMediaTask() throws IOException, BadElementException {

        float relativeWidthSocialProfile[] = {1, 1, 1};
        PdfPTable infoTable = new PdfPTable(relativeWidthSocialProfile);
        infoTable.setWidthPercentage(100);
        infoTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        /** Single Cell*/
        PdfPCell firstCell = new PdfPCell();
        firstCell.setBorder(Rectangle.NO_BORDER);


        PdfPCell secondCell = new PdfPCell();
        secondCell.setBorder(Rectangle.NO_BORDER);


        PdfPCell thirdCell = new PdfPCell();
        thirdCell.setBorder(Rectangle.NO_BORDER);


        if (!userDetailsModel.getOtherModel().getFacebookProfile().isEmpty()) {
            firstCell.addElement(cellSocialMediaWithImageAndText(R.drawable.facebook_white,
                    userDetailsModel.getOtherModel().getFacebookProfile()));
        }

        if (!userDetailsModel.getOtherModel().getTwitterProfile().isEmpty()) {
            secondCell.addElement(cellSocialMediaWithImageAndText(R.drawable.twitter_white,
                    userDetailsModel.getOtherModel().getTwitterProfile()));
        }

        if (!userDetailsModel.getOtherModel().getLinkedInProfile().isEmpty()) {
            thirdCell.addElement(cellSocialMediaWithImageAndText(R.drawable.linkedin_white,
                    userDetailsModel.getOtherModel().getLinkedInProfile()));
        }

        infoTable.addCell(firstCell);
        infoTable.addCell(secondCell);
        infoTable.addCell(thirdCell);
        return infoTable;

    }

    /**
     * SocialMedial with image and text table
     */
    private PdfPTable cellSocialMediaWithImageAndText(int drawableId, String text) throws IOException, BadElementException {

        Font font = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description - 1, Font.NORMAL, BaseColor.WHITE);

        float relativeWidth[] = {1};
        PdfPTable table = new PdfPTable(relativeWidth);
        table.setWidthPercentage(100);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell iconCell = new PdfPCell();
        iconCell.setBorder(Rectangle.NO_BORDER);
        iconCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        iconCell.addElement(getBitmapImageIcon(drawableId, Color.WHITE));
        iconCell.setPaddingTop(15);

        PdfPCell textCell = new PdfPCell();
        textCell.setBorder(Rectangle.NO_BORDER);
        textCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        Paragraph paragraph = new Paragraph(CvUtils.getFromFontSelector(text, font));
        paragraph.setAlignment(Element.ALIGN_CENTER);
        textCell.addElement(paragraph);
        textCell.setPaddingBottom(15);

        table.addCell(iconCell);
        table.addCell(textCell);
        return table;
    }

    /**
     * SocialMedial with image and text table
     */
    private PdfPTable footerCellText(String text) throws IOException, BadElementException {

        Font font = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description - 1, Font.NORMAL, BaseColor.LIGHT_GRAY);

        float relativeWidth[] = {1};
        PdfPTable table = new PdfPTable(relativeWidth);
        table.setWidthPercentage(100);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell textCell = new PdfPCell();
        textCell.setBorder(Rectangle.NO_BORDER);
        textCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        Paragraph paragraph = new Paragraph(CvUtils.getFromFontSelector(text, font));
        paragraph.setAlignment(Element.ALIGN_CENTER);
        textCell.addElement(paragraph);
        textCell.setPaddingBottom(10);

        table.addCell(textCell);
        return table;
    }

    /**
     * Get bitmap image icon
     */
    private Image getBitmapImageIcon(int drawableId, int color) throws IOException, BadElementException {

        Bitmap bitmap = BitmapFactory.decodeResource(context.getResources(), drawableId);
        bitmap = tintBitmap(bitmap, color);
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        byte[] twitterByteArray = stream.toByteArray();
        Image image = Image.getInstance(twitterByteArray);
        image.setSpacingBefore(8);
        image.setWidthPercentage(18);
        image.setAlignment(Element.ALIGN_CENTER);

        return image;
    }

    /**
     * Tint bitmap
     */
    private static Bitmap tintBitmap(Bitmap bitmap, int color) {
        Paint paint = new Paint();
        paint.setColorFilter(new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN));
        Bitmap bitmapResult = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapResult);
        canvas.drawBitmap(bitmap, 0, 0, paint);
        return bitmapResult;
    }


    /**
     * Contact Me task
     */
    private PdfPTable footerCelltask() throws IOException, BadElementException {

        float relativeWidthSocialProfile[] = {1, 1, 1};
        PdfPTable infoTable = new PdfPTable(relativeWidthSocialProfile);
        infoTable.setWidthPercentage(100);
        infoTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        /** Single Cell*/
        PdfPCell firstCell = new PdfPCell();
        firstCell.setBorder(Rectangle.NO_BORDER);
        firstCell.setColspan(3);


        if (!userDetailsModel.getOtherModel().getPersonalWebsite().isEmpty()) {
            String createdAt = userDetailsModel.getOtherModel().getPersonalWebsite();
            firstCell.addElement(footerCellText(createdAt));
        }

        infoTable.addCell(firstCell);
        return infoTable;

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
