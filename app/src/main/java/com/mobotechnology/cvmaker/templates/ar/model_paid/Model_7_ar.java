package com.mobotechnology.cvmaker.templates.ar.model_paid;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;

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
public class Model_7_ar {

    private float font_size_name = FontConstants.FONT_SIZE_NAME + 15;
    private float font_size_description = FontConstants.FONT_SIZE_DESCRIPTION + 2;
    private float font_size_title = FontConstants.FONT_SIZE_TITLE;
    private float font_size_sub_title = FontConstants.FONT_SIZE_SUB_TITLE;
    private float font_size_profession = FontConstants.FONT_SIZE_PROFESSION;

    private UserDetailsModel userDetailsModel;
    private FileOutputStream fileOutputStream;
    private Context context;
    private String baseColorString = "";
    private BaseColor baseColor;

    String selectedFontName = "";

    public Model_7_ar(UserDetailsModel userDetailsModel, FileOutputStream fileOutputStream, Context context, String baseColorString) {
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
            baseColor = new BaseColor(80, 80, 80);
        } else {
            baseColor = new BaseColor(Color.parseColor(baseColorString));
        }

        Document doc = null;
        try {

            settingUpFontSizeAccToPrefs();
            selectedFontName = UnicodeUtils.getFontName(context);


            /** Fonts and Colors*/
            Font titleFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_name, Font.NORMAL, BaseColor.WHITE);
            Font titleFontSmall = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_profession, Font.NORMAL, BaseColor.WHITE);
            Font descriptionTitleFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title + 2, Font.BOLD, baseColor);
            Font descriptionTitleFont2 = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title, Font.BOLD, BaseColor.DARK_GRAY);
            Font descriptionSubTitleFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_sub_title, Font.BOLD, BaseColor.LIGHT_GRAY);
            Font descriptionContentFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.BLACK);


            /** Create Table */
            float relativeWidth[] = {2, 4, 2};
            float relativeWidthInnerTable[] = {4,2};
            int cellPadding = 30;

            PdfPTable mainTable = new PdfPTable(relativeWidth);
            mainTable.setWidthPercentage(100);
            mainTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

            /** Main Header Cell*/
            PdfPCell cellMainHeader = new PdfPCell();
            cellMainHeader.setBorder(Rectangle.NO_BORDER);
            cellMainHeader.setColspan(3);
            cellMainHeader.setPadding(cellPadding);
            cellMainHeader.setBackgroundColor(baseColor);


            /** Main Footer Cell*/
            Font createdAtFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description - 4, Font.NORMAL, BaseColor.WHITE);
//            String createdAt = context.getResources().getString(R.string.Email) + ": " + userDetailsModel.getAboutModel().getEmail();
            String createdAt = userDetailsModel.getOtherModel().getPersonalWebsite();


            Paragraph createdAtparagraph = new Paragraph(CvUtils.getFromFontSelector(createdAt, createdAtFont));
            createdAtparagraph.setAlignment(Element.ALIGN_CENTER);
            createdAtparagraph.setSpacingAfter(5);

            PdfPCell cellMainFooter = new PdfPCell();
            cellMainFooter.setBorder(Rectangle.NO_BORDER);
            cellMainFooter.addElement(createdAtparagraph);
            cellMainFooter.setColspan(3);
            cellMainFooter.setPadding(3);
            cellMainFooter.setPaddingTop(-1);
            cellMainFooter.setBackgroundColor(baseColor);


            /** Sub Header Cell*/
            PdfPCell cellSubHeaderImage = new PdfPCell();
            cellSubHeaderImage.setBorder(Rectangle.NO_BORDER);
            cellSubHeaderImage.setPadding(cellPadding);


            /** Sub Header Description*/
            PdfPCell cellSubHeaderDescription = new PdfPCell();
            cellSubHeaderDescription.setColspan(2);
            cellSubHeaderDescription.setBorder(Rectangle.NO_BORDER);
            cellSubHeaderDescription.setPaddingBottom(cellPadding);
            cellSubHeaderDescription.setPaddingTop(cellPadding);
            cellSubHeaderDescription.setPaddingLeft(cellPadding);

            /** Horizontal line Cell*/
            PdfPCell cellHorizontalLine = new PdfPCell();
            cellHorizontalLine.setBorder(Rectangle.NO_BORDER);
            cellHorizontalLine.setPadding(cellPadding);
            cellHorizontalLine.setColspan(3);

            /** Content cell Right*/
            PdfPCell contentCellRight = new PdfPCell();
            contentCellRight.setBorder(Rectangle.NO_BORDER);
//            contentCellRight.setPaddingBottom(cellPadding);
            contentCellRight.setPaddingLeft(cellPadding);
            contentCellRight.setPaddingTop(0);


            /** Content cell LEFT/MIDDLE*/
            PdfPCell contentCellLeftAndMiddle = new PdfPCell();
            contentCellLeftAndMiddle.setColspan(2);
//            contentCellLeftAndMiddle.setPaddingBottom(cellPadding);
            contentCellLeftAndMiddle.setPaddingRight(cellPadding);
            contentCellLeftAndMiddle.setPaddingTop(0);
            contentCellLeftAndMiddle.setPaddingLeft(cellPadding);
            contentCellLeftAndMiddle.setBorder(Rectangle.NO_BORDER);

            /** Inner table Left/Middle*/
            PdfPTable pdfPInnerTable = new PdfPTable(relativeWidthInnerTable);
            pdfPInnerTable.setWidthPercentage(100);
            pdfPInnerTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);


            /** Content cell left*/
            PdfPCell contentCellLeft1 = new PdfPCell();
            contentCellLeft1.setBorder(Rectangle.NO_BORDER);
            contentCellLeft1.setPaddingBottom(cellPadding);
            contentCellLeft1.setPaddingLeft(cellPadding);
            contentCellLeft1.setPaddingTop(0);

            PdfPCell contentCellLeft2 = new PdfPCell();
            contentCellLeft2.setBorder(Rectangle.NO_BORDER);
            contentCellLeft2.setPaddingBottom(cellPadding);
            contentCellLeft2.setPaddingLeft(cellPadding);
            contentCellLeft2.setPaddingTop(0);

            PdfPCell contentCellLeft3 = new PdfPCell();
            contentCellLeft3.setBorder(Rectangle.NO_BORDER);
            contentCellLeft3.setPaddingBottom(cellPadding);
            contentCellLeft3.setPaddingLeft(cellPadding);
            contentCellLeft3.setPaddingTop(0);

            /** Content cell middle*/
            PdfPCell contentCellMiddle1 = new PdfPCell(new Phrase());
            contentCellMiddle1.setBorder(Rectangle.NO_BORDER);
            contentCellMiddle1.setPaddingBottom(cellPadding);
            contentCellMiddle1.setPaddingTop(0);

            PdfPCell contentCellMiddle2 = new PdfPCell(new Phrase());
            contentCellMiddle2.setBorder(Rectangle.NO_BORDER);
            contentCellMiddle2.setPaddingBottom(cellPadding);
            contentCellMiddle2.setPaddingTop(0);

            PdfPCell contentCellMiddle3 = new PdfPCell(new Phrase());
            contentCellMiddle3.setBorder(Rectangle.NO_BORDER);
            contentCellMiddle3.setPaddingBottom(0);
            contentCellMiddle3.setPaddingTop(0);


            /** TODO Main Header Task */
            mainHeaderTask(titleFont, titleFontSmall, cellPadding, cellMainHeader);


            /** TODO Sub Header Image Task*/
            subHeaderImageTask(cellSubHeaderImage);


            /**
             * TODO SUB HEADER About Me  TASK
             * */
            Paragraph paragraph = new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getAboutModel().getAboutYourself(),
                    descriptionContentFont));
            cellSubHeaderDescription.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cellSubHeaderDescription.addElement(paragraph);


            /**
             * TODO SUB HEADER Contact Me  TASK
             * */
            subHeaderContactMeTask(cellSubHeaderDescription);


            /**
             *  TODO HORIZONTAL LINE task
             * */
            cellHorizontalLine.addElement(simpleLineSeparatorBoldGray(baseColor));


            /**
             * TODO Right cell content task
             * */
            rightCellContentTask(descriptionTitleFont, descriptionContentFont, contentCellRight);


            /**
             * TODO EDUCATION Row START
             * */
            if (userDetailsModel.getEducationModelArrayList().size() > 0) {
//                if (!userDetailsModel.getEducationModelArrayList().get(0).getCollegeName().isEmpty() &&
//                        !userDetailsModel.getEducationModelArrayList().get(0).getDegreeName().isEmpty()) {
                contentCellLeft1.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getEducation(context), descriptionTitleFont)));
                for (int i = 0; i < userDetailsModel.getEducationModelArrayList().size(); i++) {
                    String collegeName = userDetailsModel.getEducationModelArrayList().get(i).getCollegeName();
                    String degreeName = userDetailsModel.getEducationModelArrayList().get(i).getDegreeName();
                    String date = userDetailsModel.getEducationModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                            userDetailsModel.getEducationModelArrayList().get(i).getEndDate();
                    String collegeSummary = userDetailsModel.getEducationModelArrayList().get(i).getSummary();

                    Paragraph collegeNamParagraph = new Paragraph(CvUtils.getFromFontSelector(collegeName, descriptionTitleFont2));
                    collegeNamParagraph.setSpacingBefore(10);
                    contentCellMiddle1.addElement(collegeNamParagraph);
                    if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
                    contentCellMiddle1.addElement(new Paragraph(CvUtils.getFromFontSelector(
                            degreeName + ResumeUtils.getTitleSeparator(context) + date, descriptionSubTitleFont)));
                    contentCellMiddle1.addElement(new Paragraph(CvUtils.getFromFontSelector(collegeSummary, descriptionContentFont)));
                }
//                }
            }


            /**
             * TODO WORK EXPERIENCE Row START
             * */
            if (userDetailsModel.getWorkExperienceModelArrayList().size() > 0) {
//                if (!userDetailsModel.getWorkExperienceModelArrayList().get(0).getCompanyName().isEmpty() &&
//                        !userDetailsModel.getWorkExperienceModelArrayList().get(0).getJobTitle().isEmpty()) {

                contentCellLeft2.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getExperience(context), descriptionTitleFont)));
                for (int i = 0; i < userDetailsModel.getWorkExperienceModelArrayList().size(); i++) {
                    String companyName = userDetailsModel.getWorkExperienceModelArrayList().get(i).getCompanyName();
                    String jobTitle = userDetailsModel.getWorkExperienceModelArrayList().get(i).getJobTitle();
                    String date = userDetailsModel.getWorkExperienceModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                            userDetailsModel.getWorkExperienceModelArrayList().get(i).getEndDate();
                    String summary = userDetailsModel.getWorkExperienceModelArrayList().get(i).getSummary();

                    Paragraph companyNameParagraph = new Paragraph(CvUtils.getFromFontSelector(companyName, descriptionTitleFont2));
                    companyNameParagraph.setSpacingBefore(10);
                    contentCellMiddle2.addElement(companyNameParagraph);
                    if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
                    contentCellMiddle2.addElement(new Paragraph(CvUtils.getFromFontSelector(jobTitle + ResumeUtils.getTitleSeparator(context) + date, descriptionSubTitleFont)));
                    contentCellMiddle2.addElement(new Paragraph(CvUtils.getFromFontSelector(summary, descriptionContentFont)));
                }
//                }
            }


            /**
             * TODO PROJECT Row START
             * */

            if (userDetailsModel.getProjectModelArrayList().size() > 0) {
//                if (!userDetailsModel.getProjectModelArrayList().get(0).getCompanyName().isEmpty() &&
//                        !userDetailsModel.getProjectModelArrayList().get(0).getProjectTitle().isEmpty()) {

                contentCellLeft3.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getProjects(context), descriptionTitleFont)));
                for (int i = 0; i < userDetailsModel.getProjectModelArrayList().size(); i++) {
                    String companyName = userDetailsModel.getProjectModelArrayList().get(i).getCompanyName();
                    String projectTitle = userDetailsModel.getProjectModelArrayList().get(i).getProjectTitle();
                    String date = userDetailsModel.getProjectModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                            userDetailsModel.getProjectModelArrayList().get(i).getEndDate();
                    String summary = userDetailsModel.getProjectModelArrayList().get(i).getSummary();

                    Paragraph companyNameParagraph = new Paragraph(CvUtils.getFromFontSelector(companyName, descriptionTitleFont2));
                    companyNameParagraph.setSpacingBefore(10);
                    contentCellMiddle3.addElement(companyNameParagraph);
                    if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
                    contentCellMiddle3.addElement(new Paragraph(CvUtils.getFromFontSelector(projectTitle + ResumeUtils.getTitleSeparator(context) + date, descriptionSubTitleFont)));
//                    contentCellMiddle3.addElement(new Paragraph(projectTitle, descriptionContentFont));
                    contentCellMiddle3.addElement(new Paragraph(CvUtils.getFromFontSelector(summary, descriptionContentFont)));
                }
                contentCellMiddle3.setPaddingBottom(10);
//                }
            }


            /** Add data to cells*/
            pdfPInnerTable.addCell(contentCellLeft1);
            pdfPInnerTable.addCell(contentCellMiddle1);
            pdfPInnerTable.addCell(contentCellLeft2);
            pdfPInnerTable.addCell(contentCellMiddle2);
            pdfPInnerTable.addCell(contentCellLeft3);
            pdfPInnerTable.addCell(contentCellMiddle3);
            contentCellLeftAndMiddle.addElement(pdfPInnerTable);

            mainTable.addCell(cellMainHeader);
            mainTable.addCell(cellSubHeaderImage);
            mainTable.addCell(cellSubHeaderDescription);
            mainTable.addCell(cellHorizontalLine);
            mainTable.addCell(contentCellLeftAndMiddle);
            mainTable.addCell(contentCellRight);
            if (!userDetailsModel.getOtherModel().getPersonalWebsite().trim().isEmpty()) {
                mainTable.addCell(cellMainFooter);
            }

            /**TODO Dynamic mainTable height*/
            mainTable.setTotalWidth(PageConstants.templateWidth);
//            mainTable.setLockedWidth(true);
            mainTable.setSplitRows(true);
            mainTable.setSplitLate(false);

            Float tableHeight;
            if (AppUtils.isMultiPageResumeEnabled(context)) {
                if (mainTable.getTotalHeight() >= PageSize.A4.getHeight()) {
                    tableHeight = PageSize.A4.getHeight();
                } else {
                    tableHeight = ResumeUtils.getTableHeight(mainTable);
                }
            } else {
                tableHeight = mainTable.getTotalHeight();
            }

            float pageMargin = CvUtils.getPageMargin(context);

            doc = new Document(new Rectangle(mainTable.getTotalWidth(), tableHeight), pageMargin, pageMargin, pageMargin, pageMargin);
            doc.addKeywords(ResumeConstants.META1);
            doc.addCreator(ResumeConstants.META2);
            PdfWriter.getInstance(doc, fileOutputStream);
            // ResumeUtils.settingUpPageMarginAccToPrefs(doc, context);(doc, context);
            doc.open();

            /*** Cover letter task **/
            CoverLetter.taskForCoverLetter(context, doc, descriptionContentFont, tableHeight);

            doc.add(mainTable);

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

    private void rightCellContentTask(Font descriptionTitleFont, Font descriptionContentFont, PdfPCell contentCellRight) {
        /**
         * TODO Awards
         * */
        if (!userDetailsModel.getOtherModel().getAwards().isEmpty()) {
            contentCellRight.addElement(new Paragraph(CvUtils.getFromFontSelector(ResumeSettingsPreferences.getAwards(context), descriptionTitleFont)));
            Paragraph awardParagraph = new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getAwards(),
                    descriptionContentFont));
            awardParagraph.setSpacingBefore(10);
            contentCellRight.addElement(awardParagraph);
            contentCellRight.addElement(new Paragraph("\n"));
        }


        /**
         * TODO Additional Information
         * */

        /** SKILLS*/
        if (!userDetailsModel.getOtherModel().getSkills().isEmpty()) {
            Paragraph skillsParagraph = new Paragraph(CvUtils.getFromFontSelector(ResumeSettingsPreferences.getSkills(context),
                    descriptionTitleFont));
            skillsParagraph.setSpacingBefore(10);
            contentCellRight.addElement(skillsParagraph);
            contentCellRight.addElement(
                    new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getSkills(), descriptionContentFont)));
            contentCellRight.addElement(new Paragraph("\n\n"));
        }


        /** LANGUAGES*/
        if (!userDetailsModel.getOtherModel().getLanguage().trim().isEmpty()) {
            contentCellRight.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getLanguage(context), descriptionTitleFont)));
            contentCellRight.addElement(
                    new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getLanguage(),
                            descriptionContentFont)));
            contentCellRight.addElement(new Paragraph("\n\n"));
        }


        /** INTEREST*/
        if (!userDetailsModel.getOtherModel().getInterest().trim().isEmpty()) {
            contentCellRight.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getInterest(context), descriptionTitleFont)));
            contentCellRight.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getInterest(),
                    descriptionContentFont)));
            contentCellRight.addElement(new Paragraph("\n\n"));
        }


        /** OTHERS*/
        if (!userDetailsModel.getOtherModel().getOther().isEmpty()) {
            contentCellRight.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getOthers(context), descriptionTitleFont)));
            contentCellRight.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getOther(),
                    descriptionContentFont)));

            contentCellRight.addElement(new Paragraph("\n\n"));
        }

        /** REFERENCES*/
        if (!userDetailsModel.getOtherModel().getReferences().isEmpty()) {
            contentCellRight.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getReference(context), descriptionTitleFont)));
            contentCellRight.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getReferences(),
                    descriptionContentFont)));

            contentCellRight.addElement(new Paragraph("\n\n"));
        }

        /**
         * TODO Additional Info Ends
         * */}

    private void subHeaderContactMeTask(PdfPCell cellSubHeaderDescription) {
        float relativeWidthContactMe[] = {1, 1, 1};
        PdfPTable contactInfoTable = new PdfPTable(relativeWidthContactMe);
        contactInfoTable.setWidthPercentage(100);
        contactInfoTable.setSpacingAfter(40);
        contactInfoTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        /** Phone Cell*/
        PdfPCell phoneCell = new PdfPCell();
        phoneCell.setBorder(Rectangle.NO_BORDER);

        /** Email Cell*/
        PdfPCell emailCell = new PdfPCell();
        emailCell.setBorder(Rectangle.NO_BORDER);

        /** Location Cell*/
        PdfPCell locationCell = new PdfPCell();
        locationCell.setBorder(Rectangle.NO_BORDER);


        if (!userDetailsModel.getAboutModel().getPhone().trim().isEmpty()) {
            phoneCell.addElement(cellWithImageAndText(R.drawable.phone_black,
                    userDetailsModel.getAboutModel().getPhone()));
        }

        if (!userDetailsModel.getAboutModel().getEmail().trim().isEmpty()) {
            emailCell.addElement(cellWithImageAndText(R.drawable.email_64_black,
                    userDetailsModel.getAboutModel().getEmail()));
        }

        if (CheckUtils.ifAddressNotEmpty(userDetailsModel.getAboutModel())) {
            String location = userDetailsModel.getAboutModel().getStreetAddress() + " " +
                    userDetailsModel.getAboutModel().getCity() + " " +
                    userDetailsModel.getAboutModel().getCountry();
            locationCell.addElement(cellWithImageAndText(R.drawable.location_2_black, location));
        }


        contactInfoTable.addCell(phoneCell);
        contactInfoTable.addCell(emailCell);
        contactInfoTable.addCell(locationCell);
        cellSubHeaderDescription.addElement(contactInfoTable);
    }

    private void subHeaderImageTask(PdfPCell cellSubHeaderImage) throws IOException, BadElementException {
        /** ADD IMAGE USING URI*/
        String profileUri1 = userDetailsModel.getAboutModel().getUserProfilePicUri();
        if (!profileUri1.isEmpty()) {
            Image image = CvUtils.getImageFromUri(context, profileUri1, 500, 500, 250);
            cellSubHeaderImage.addElement(image);
        } else {
            /** IF EMPTY URI*/
            Image image = CvUtils.getDefaultImageIfEmptyUri(context, 250);
            cellSubHeaderImage.addElement(image);
        }
    }

    private void mainHeaderTask(Font titleFont, Font titleFontSmall, int cellPadding, PdfPCell cellMainHeader) {
        /** Full Name*/
        Phrase namePhrase = CvUtils.getFromFontSelector2(userDetailsModel.getAboutModel().getName().toUpperCase() + " " +
                userDetailsModel.getAboutModel().getLastName().toUpperCase(), titleFont);
        Paragraph nameParagraph1 = new Paragraph(namePhrase);
        nameParagraph1.setAlignment(Element.ALIGN_CENTER);
        cellMainHeader.setPaddingTop(25);
        nameParagraph1.setSpacingBefore(cellPadding);
        cellMainHeader.addElement(nameParagraph1);

        /** Profession*/
        if (!userDetailsModel.getAboutModel().getProfession().isEmpty()) {
            Paragraph professionParagraph1 = new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getAboutModel().getProfession(), titleFontSmall));
            professionParagraph1.setAlignment(Element.ALIGN_CENTER);
            Paragraph aaa = new Paragraph("\n");
            cellMainHeader.addElement(aaa);
            professionParagraph1.setSpacingAfter(15);
            cellMainHeader.addElement(professionParagraph1);
        }
        cellMainHeader.addElement(simpleLineSeparatorBoldWhite(BaseColor.WHITE));

    }


    /**
     * Line separator main bold task
     */
    private LineSeparator simpleLineSeparatorBoldWhite(BaseColor baseColor) {

        LineSeparator lineSeparator = new LineSeparator();
        lineSeparator.setOffset(0);
        lineSeparator.setLineColor(baseColor);
        lineSeparator.setLineWidth(2);
        lineSeparator.setAlignment(Element.ALIGN_CENTER);
        lineSeparator.setPercentage(98);
        return lineSeparator;

    }


    /**
     * Line separator main bold task
     */
    private LineSeparator simpleLineSeparatorBoldGray(BaseColor baseColor) {

        LineSeparator lineSeparator = new LineSeparator();
        lineSeparator.setOffset(10);
        lineSeparator.setLineColor(baseColor);
        lineSeparator.setLineWidth(2);
        lineSeparator.setAlignment(Element.ALIGN_CENTER);
        lineSeparator.setPercentage(98);
        return lineSeparator;

    }


    /**
     * Table Cell with Image and text
     */
    private PdfPTable cellWithImageAndText(int drawableId, String text) {

        Font font = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description - 4, Font.NORMAL, BaseColor.BLACK);
        Image image = null;
        try {
            Bitmap bitmap = BitmapFactory.decodeResource(context.getResources(), drawableId);
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
            byte[] byteArray = stream.toByteArray();
            image = Image.getInstance(byteArray);
            image.setWidthPercentage(60);
            image.setSpacingBefore(5);
        } catch (BadElementException | IOException e) {
            e.printStackTrace();
        }

        float relativeWidth[] = {5,1};
        PdfPTable table = new PdfPTable(relativeWidth);
        table.setWidthPercentage(100);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        /** Image Cell*/
        PdfPCell imageCell = new PdfPCell();
        imageCell.setBorder(Rectangle.NO_BORDER);
        imageCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        imageCell.addElement(image);

        /** Text Cell*/
        PdfPCell textCell = new PdfPCell();
        textCell.setBorder(Rectangle.NO_BORDER);
        textCell.addElement(new Phrase(CvUtils.getFromFontSelector(text, font)));
        textCell.setPaddingRight(5);
        textCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

        table.addCell(imageCell);
        table.addCell(textCell);

        return table;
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
