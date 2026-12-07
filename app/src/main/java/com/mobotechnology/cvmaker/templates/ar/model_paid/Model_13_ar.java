package com.mobotechnology.cvmaker.templates.ar.model_paid;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;

import androidx.annotation.NonNull;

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
import com.itextpdf.text.pdf.PdfPHeaderCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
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
public class Model_13_ar {

    private float font_size_name = FontConstants.FONT_SIZE_NAME;
    private float font_size_description = FontConstants.FONT_SIZE_DESCRIPTION + 2;
    private float font_size_title = FontConstants.FONT_SIZE_TITLE + 3;
    private float font_size_sub_title = FontConstants.FONT_SIZE_SUB_TITLE + 2;
    private float font_size_profession = FontConstants.FONT_SIZE_PROFESSION;

    private UserDetailsModel userDetailsModel;
    private FileOutputStream fileOutputStream;
    private Context context;
    private String baseColorString = "";
    private BaseColor baseColor;

    private String selectedFontName = "";


    public Model_13_ar(UserDetailsModel userDetailsModel, FileOutputStream fileOutputStream, Context context, String baseColorString) {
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
            baseColorString = "#009688";
            baseColor = new BaseColor(0, 150, 136);
        } else {
            baseColor = new BaseColor(Color.parseColor(baseColorString));
        }

        Document doc = null;
        try {

            settingUpFontSizeAccToPrefs();
            selectedFontName = UnicodeUtils.getFontName(context);


            Font titleFontLeftMedium = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title, Font.BOLD, BaseColor.DARK_GRAY);
            Font titleFontLeftSmall = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.DARK_GRAY);
            Font descriptionContentFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.BLACK);


            float relativeWidth[] = {1};

            /** Parent table MAIN*/
            PdfPTable parentTable = new PdfPTable(1);
            parentTable.setWidthPercentage(100);
            parentTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

            /** Content cell*/
            PdfPCell contentCell = new PdfPCell();
            contentCell.setBorder(Rectangle.NO_BORDER);
            contentCell.setPadding(0);
            contentCell.setBackgroundColor(BaseColor.WHITE);

            /** Divide ContentCell */
            PdfPTable contentDivisionTable = new PdfPTable(relativeWidth);
            contentDivisionTable.setWidthPercentage(100);
            contentDivisionTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

            /** Right Cell*/
            PdfPCell rightCell = new PdfPHeaderCell();
            rightCell.setBorder(Rectangle.NO_BORDER);
            rightCell.setBackgroundColor(BaseColor.WHITE);
            rightCell.setPaddingLeft(10);
            rightCell.setPaddingTop(5);
            rightCell.setPaddingRight(0);

            try {

                rightCell.addElement(getHeader());

                /** TODO MySummary*/
                if (!userDetailsModel.getAboutModel().getAboutYourself().isEmpty()) {

                    rightCell.addElement(
                            aboutMeContent(ResumeSettingsPreferences.getAboutMe(context),
                                    userDetailsModel.getAboutModel().getAboutYourself()));

                    rightCell.addElement(new Paragraph("\n"));
                }

                /**
                 * TODO About Row END
                 * */


                /**
                 * TODO WORK EXPERIENCE Row START
                 * */

                if (userDetailsModel.getWorkExperienceModelArrayList().size() > 0) {
//                    if (!userDetailsModel.getWorkExperienceModelArrayList().get(0).getCompanyName().isEmpty() &&
//                            !userDetailsModel.getWorkExperienceModelArrayList().get(0).getJobTitle().isEmpty()) {

                    rightCell.addElement(contentTitle(ResumeSettingsPreferences.getExperience(context)));
                    for (int i = 0; i < userDetailsModel.getWorkExperienceModelArrayList().size(); i++) {
                        String companyName = userDetailsModel.getWorkExperienceModelArrayList().get(i).getCompanyName();
                        String jobTitle = userDetailsModel.getWorkExperienceModelArrayList().get(i).getJobTitle();
                        String date = userDetailsModel.getWorkExperienceModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                                userDetailsModel.getWorkExperienceModelArrayList().get(i).getEndDate();
                        String summary = userDetailsModel.getWorkExperienceModelArrayList().get(i).getSummary();

                        rightCell.addElement(contentWithDateTitleAndDescription(
                                date, companyName, jobTitle, summary
                        ));
                    }

                    rightCell.addElement(new Paragraph("\n"));
//                    }

                }


                /**
                 * TODO WORK EXPERIENCE Row END
                 * */


                /**
                 * TODO EDUCATION Row START
                 * */

                if (userDetailsModel.getEducationModelArrayList().size() > 0) {
//                    if (!userDetailsModel.getEducationModelArrayList().get(0).getCollegeName().isEmpty() &&
//                            !userDetailsModel.getEducationModelArrayList().get(0).getDegreeName().isEmpty()) {

                    rightCell.addElement(contentTitle(ResumeSettingsPreferences.getEducation(context)));
                    for (int i = 0; i < userDetailsModel.getEducationModelArrayList().size(); i++) {
                        String collegeName = userDetailsModel.getEducationModelArrayList().get(i).getCollegeName();
                        String degreeName = userDetailsModel.getEducationModelArrayList().get(i).getDegreeName();
                        String date = userDetailsModel.getEducationModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                                userDetailsModel.getEducationModelArrayList().get(i).getEndDate();
                        String collegeSummary = userDetailsModel.getEducationModelArrayList().get(i).getSummary();

                        rightCell.addElement(contentWithDateTitleAndDescription(
                                date, collegeName, degreeName, collegeSummary
                        ));

                    }

                    rightCell.addElement(new Paragraph("\n"));


//                    }
                }


                /**
                 * TODO EDUCATION Row END
                 * */


                /**
                 * TODO PROJECT Row START
                 * */
                if (userDetailsModel.getProjectModelArrayList().size() > 0) {
//                    if (!userDetailsModel.getProjectModelArrayList().get(0).getCompanyName().isEmpty() &&
//                            !userDetailsModel.getProjectModelArrayList().get(0).getProjectTitle().isEmpty()) {
                    rightCell.addElement(contentTitle(ResumeSettingsPreferences.getProjects(context)));
                    for (int i = 0; i < userDetailsModel.getProjectModelArrayList().size(); i++) {
                        String companyName = userDetailsModel.getProjectModelArrayList().get(i).getCompanyName();
                        String projectTitle = userDetailsModel.getProjectModelArrayList().get(i).getProjectTitle();
                        String date = userDetailsModel.getProjectModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                                userDetailsModel.getProjectModelArrayList().get(i).getEndDate();
                        String summary = userDetailsModel.getProjectModelArrayList().get(i).getSummary();

                        rightCell.addElement(contentWithDateTitleAndDescription(
                                date, companyName, projectTitle, summary
                        ));
                    }
                    rightCell.addElement(new Paragraph("\n"));

//                    }
                }


                /**
                 * TODO PROJECT Row END
                 * */

                getAdditionalInfo(titleFontLeftMedium, titleFontLeftSmall, rightCell);

            } catch (IOException e) {
                e.printStackTrace();
            }


            /**
             * Footer Cell
             * */
            PdfPCell footerCell = new PdfPCell();
            footerCell.setBorder(Rectangle.NO_BORDER);
            footerCell.setBackgroundColor(baseColor);
            footerCell.setFixedHeight(45);
            footerCell.setPaddingRight(30);

            try {
                footerCell.addElement(socialMediaTask());
            } catch (IOException e) {
                e.printStackTrace();
            }

            /**
             * Footer cell white
             * */
            PdfPCell footerCellWhite = new PdfPCell();
            footerCellWhite.setBorder(Rectangle.NO_BORDER);
            footerCellWhite.setBackgroundColor(BaseColor.WHITE);
            footerCellWhite.setFixedHeight(7);

            /** Add content division cells*/
            contentDivisionTable.addCell(rightCell);
            contentDivisionTable.addCell(footerCell);
            contentDivisionTable.addCell(footerCellWhite);


            /** Add table on Content*/
            contentCell.addElement(contentDivisionTable);


            /** Add Content cell*/
            parentTable.addCell(contentCell);

            /**TODO Dynamic table height*/
            parentTable.setTotalWidth(PageConstants.templateWidth2);
//            parentTable.setLockedWidth(true);
            parentTable.setSplitRows(true);
            parentTable.setSplitLate(false);


            Float tableHeight;
            if (AppUtils.isMultiPageResumeEnabled(context)) {
                if (parentTable.getTotalHeight() >= PageSize.A4.getHeight()) {
                    tableHeight = PageSize.A4.getHeight();
                } else {
                    tableHeight = ResumeUtils.getTableHeight(parentTable);
                }
            } else {
                tableHeight = parentTable.getTotalHeight();
            }
            float pageMargin = CvUtils.getPageMargin(context);

            if (tableHeight > 400) {
                doc = new Document(new Rectangle(parentTable.getTotalWidth(), tableHeight), pageMargin, pageMargin, pageMargin, pageMargin);
            } else {
                doc = new Document(new Rectangle(parentTable.getTotalWidth(), tableHeight + 200), pageMargin, pageMargin, pageMargin, pageMargin);
            }
            doc.addKeywords(ResumeConstants.META1);
            doc.addCreator(ResumeConstants.META2);
            PdfWriter.getInstance(doc, fileOutputStream);
            // ResumeUtils.settingUpPageMarginAccToPrefs(doc, context);(doc, context);
            doc.open();

            /*** Cover letter task **/
            CoverLetter.taskForCoverLetter(context, doc, descriptionContentFont, tableHeight);

            doc.add(parentTable);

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
     * Header UI task
     */
    private PdfPTable getHeader() {

        float relativeWidth[] = {4.7f, 4, 7};
        PdfPTable pdfPTable = new PdfPTable(relativeWidth);
        pdfPTable.setWidthPercentage(100);
        pdfPTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell nameCell = new PdfPCell();
        nameCell.setBorder(Rectangle.NO_BORDER);
        nameCell.addElement(getNameAndProfession());
        nameCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        nameCell.setHorizontalAlignment(Element.ALIGN_MIDDLE);

        PdfPCell imageCell = new PdfPCell();
        imageCell.setBorder(Rectangle.NO_BORDER);
        imageCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        imageCell.setHorizontalAlignment(Element.ALIGN_MIDDLE);
        imageCell.addElement(getProfileImageCell());
        imageCell.setPadding(7);

        PdfPCell contactInfoCell = new PdfPCell();
        contactInfoCell.setBorder(Rectangle.NO_BORDER);
        contactInfoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        contactInfoCell.setHorizontalAlignment(Element.ALIGN_MIDDLE);

        try {
            contactInfoCell.addElement(contactMeTask());
        } catch (IOException | BadElementException e) {
            e.printStackTrace();
        }

        pdfPTable.addCell(nameCell);
        pdfPTable.addCell(imageCell);
        pdfPTable.addCell(contactInfoCell);
        return pdfPTable;

    }


    /**
     * Profile Image Cell
     */
    private PdfPTable getProfileImageCell() {

        PdfPTable pdfPTable = new PdfPTable(1);
        pdfPTable.setWidthPercentage(100);
        pdfPTable.setSpacingAfter(5);
        pdfPTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);
        PdfPCell pdfPCell = new PdfPCell();
        pdfPCell.setBorder(Rectangle.NO_BORDER);
        try {
            pdfPCell.addElement(getProfileBitmapImage());
            pdfPCell.setPaddingLeft(15);
            pdfPCell.setPaddingTop(15);
            pdfPCell.setPaddingBottom(15);
            pdfPTable.addCell(pdfPCell);
            return pdfPTable;
        } catch (IOException | BadElementException e) {
            e.printStackTrace();
            return new PdfPTable(1);
        }

    }

    /**
     * Get profile bitmap image
     */
    private Image getProfileBitmapImage() throws IOException, BadElementException {

        /** ADD IMAGE USING URI*/
        String profileUri = userDetailsModel.getAboutModel().getUserProfilePicUri();
        if (!profileUri.isEmpty()) {
            return CvUtils.getImageFromUri(context, profileUri, 500, 500, 250);
        } else {
            /** IF EMPTY URI*/
            return CvUtils.getDefaultImageIfEmptyUri(context, 500, 500, 250);
        }

    }

    @NonNull
    private Paragraph getFullName() {

        Font nameFont = FontFactory.getFont(selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_name - 5, Font.BOLD, baseColor);

        Phrase ph = CvUtils.getFromFontSelector(userDetailsModel.getAboutModel().getName().toUpperCase() + " " +
                userDetailsModel.getAboutModel().getLastName().toUpperCase(), nameFont);
        return new Paragraph(ph);

    }

    @NonNull
    private Paragraph getProfessionName() {

        Font professionFont = FontFactory.getFont(selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_profession + 4, Font.NORMAL, BaseColor.DARK_GRAY);

        Paragraph professionParagraph = new Paragraph(
                CvUtils.getFromFontSelector(userDetailsModel.getAboutModel().getProfession().toUpperCase(), professionFont));
        professionParagraph.setExtraParagraphSpace(15);
        professionParagraph.setSpacingBefore(5);
        professionParagraph.setSpacingAfter(10);
        return professionParagraph;
    }


    /**
     * Get name and profession
     */
    private PdfPTable getNameAndProfession() {


        PdfPTable pdfPTable = new PdfPTable(1);
        pdfPTable.setWidthPercentage(100);
        pdfPTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell pdfPCell = new PdfPCell();
        pdfPCell.setBorder(Rectangle.NO_BORDER);
        pdfPCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        pdfPCell.setPadding(30);

        pdfPCell.addElement(getFullName());
        pdfPCell.addElement(getProfessionName());
        pdfPTable.addCell(pdfPCell);
        return pdfPTable;


    }


    /**
     * Contact Me task
     */
    private PdfPTable contactMeTask() throws IOException, BadElementException {


        PdfPTable pdfPTable = new PdfPTable(1);
        pdfPTable.setWidthPercentage(100);
        pdfPTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);
        PdfPCell pdfPCell = new PdfPCell();
        pdfPCell.setBorder(Rectangle.NO_BORDER);
        pdfPCell.addElement(new Paragraph("\n"));
        pdfPCell.setPaddingRight(20);

        String address = userDetailsModel.getAboutModel().getStreetAddress() + "\n" +
                userDetailsModel.getAboutModel().getCity() + "," +
                userDetailsModel.getAboutModel().getCountry();

        float relativeWidthSocialProfile[] = {1, 5};
        PdfPTable infoTable = new PdfPTable(relativeWidthSocialProfile);
        infoTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);
        infoTable.setWidthPercentage(100);

        /** Single Cell*/
        PdfPCell singleCell = new PdfPCell();
        singleCell.setBorder(Rectangle.NO_BORDER);
        singleCell.setColspan(2);

        if (!userDetailsModel.getAboutModel().getPhone().isEmpty()) {
            singleCell.addElement(cellContactInfoWithImageAndText(R.drawable.phone_white,
                    userDetailsModel.getAboutModel().getPhone()));
        }

        if (!userDetailsModel.getAboutModel().getEmail().isEmpty()) {
            singleCell.addElement(cellContactInfoWithImageAndText(R.drawable.email_64_white,
                    userDetailsModel.getAboutModel().getEmail()));
        }

        if (!userDetailsModel.getAboutModel().getStreetAddress().isEmpty()) {
            singleCell.addElement(cellContactInfoWithImageAndText(R.drawable.location_2_white,
                    address));
        }

        if (!userDetailsModel.getOtherModel().getLinkedInProfile().isEmpty()) {
            singleCell.addElement(cellContactInfoWithImageAndText(R.drawable.website_white,
                    userDetailsModel.getOtherModel().getPersonalWebsite()));
        }

        infoTable.addCell(singleCell);
        pdfPCell.addElement(infoTable);
        pdfPCell.addElement(new Paragraph("\n\n"));

        pdfPTable.addCell(pdfPCell);
        return pdfPTable;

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


        if (!userDetailsModel.getOtherModel().getLinkedInProfile().isEmpty()) {
            firstCell.addElement(cellSocialMediaWithImageAndText(R.drawable.linkedin_white,
                    userDetailsModel.getOtherModel().getLinkedInProfile()));
        }

        if (!userDetailsModel.getOtherModel().getFacebookProfile().isEmpty()) {
            secondCell.addElement(cellSocialMediaWithImageAndText(R.drawable.facebook_white,
                    userDetailsModel.getOtherModel().getFacebookProfile()));
        }


        if (!userDetailsModel.getOtherModel().getTwitterProfile().isEmpty()) {
            thirdCell.addElement(cellSocialMediaWithImageAndText(R.drawable.twitter_white,
                    userDetailsModel.getOtherModel().getTwitterProfile()));
        }

        infoTable.addCell(firstCell);
        infoTable.addCell(secondCell);
        infoTable.addCell(thirdCell);
        return infoTable;

    }


    /**
     * Get additional information task
     */
    private PdfPCell getAdditionalInfo(Font titleFontLeftMedium, Font titleFontLeftSmall, PdfPCell titleCell) {

        if (!CheckUtils.ifOtherInfoNotEmpty(userDetailsModel.getOtherModel()))
            return titleCell;

        Font headerFont = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title, Font.BOLD, BaseColor.WHITE);


        /**
         * Header highlighted cell
         * */
        PdfPTable pdfPTable = new PdfPTable(1);
        pdfPTable.setWidthPercentage(100);
        pdfPTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell headerCell = new PdfPCell();
        headerCell.setBorder(Rectangle.NO_BORDER);
        headerCell.setPaddingRight(0);

        float relativeWidthHeader[] = {4, 2};
        PdfPTable headerTable = new PdfPTable(relativeWidthHeader);
        headerTable.setWidthPercentage(100);
        headerTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell headerCellLeft = new PdfPCell();
        headerCellLeft.setBorder(Rectangle.NO_BORDER);
        headerCellLeft.setBackgroundColor(baseColor);
        Paragraph headerParagraph = new Paragraph(23, ResumeSettingsPreferences.getOtherInfo(context), headerFont);
        headerParagraph.setIndentationLeft(30);
        headerCellLeft.addElement(headerParagraph);
        headerCellLeft.setFixedHeight(35);

        PdfPCell emptyCell = new PdfPCell();
        emptyCell.setBorder(Rectangle.NO_BORDER);

        headerTable.addCell(headerCellLeft);
        headerTable.addCell(emptyCell);
        headerCell.addElement(headerTable);

        PdfPCell infoCell = new PdfPCell();
        infoCell.setBorder(Rectangle.NO_BORDER);
        infoCell.setPaddingRight(50);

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
                    ResumeSettingsPreferences.getSkills(context), titleFontLeftMedium);
            leftCell.addElement(skillsParagraph);
            Paragraph skillsList = new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getSkills(),
                    titleFontLeftSmall));
            leftCell.addElement(skillsList);
            leftCell.addElement(new Paragraph("\n"));
        }

        /** LANGUAGES*/
        if (!userDetailsModel.getOtherModel().getLanguage().trim().isEmpty()) {
            rightCell.addElement(new Paragraph(
                    ResumeSettingsPreferences.getLanguage(context), titleFontLeftMedium));
            rightCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getLanguage(),
                    titleFontLeftSmall)));
            rightCell.addElement(new Paragraph("\n"));
        }

        /** INTEREST */
        if (!userDetailsModel.getOtherModel().getInterest().trim().isEmpty()) {
            leftCell.addElement(new Paragraph(
                    ResumeSettingsPreferences.getInterest(context), titleFontLeftMedium));
            leftCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getInterest(),
                    titleFontLeftSmall)));
            leftCell.addElement(new Paragraph("\n"));
        }


        /** OTHERS */
        if (!userDetailsModel.getOtherModel().getOther().isEmpty()) {
            rightCell.addElement(new Paragraph(
                    ResumeSettingsPreferences.getOthers(context), titleFontLeftMedium));
            rightCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getOther(),
                    titleFontLeftSmall)));
            rightCell.addElement(new Paragraph("\n"));
        }

        /** Awards */
        if (!userDetailsModel.getOtherModel().getReferences().isEmpty()) {
            leftCell.addElement(new Paragraph(
                    ResumeSettingsPreferences.getReference(context), titleFontLeftMedium));
            leftCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getReferences(),
                    titleFontLeftSmall)));
            leftCell.addElement(new Paragraph("\n"));
        }

        /** Awards */
        if (!userDetailsModel.getOtherModel().getAwards().isEmpty()) {
            rightCell.addElement(new Paragraph(
                    ResumeSettingsPreferences.getAwards(context), titleFontLeftMedium));
            rightCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getAwards(),
                    titleFontLeftSmall)));
            rightCell.addElement(new Paragraph("\n"));
        }


        additionalInfo.addCell(leftCell);
        additionalInfo.addCell(rightCell);
        infoCell.addElement(additionalInfo);

        pdfPTable.addCell(headerCell);
        pdfPTable.addCell(infoCell);
        titleCell.addElement(pdfPTable);

        return titleCell;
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
        image.setWidthPercentage(60);

        return image;

    }


    /**
     * ContactInfo with image and text table
     */
    private PdfPTable cellContactInfoWithImageAndText(int drawableId, String text) throws IOException, BadElementException {


        Font font = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.DARK_GRAY);

        float relativeWidth[] = {5,1};
        PdfPTable table = new PdfPTable(relativeWidth);
        table.setWidthPercentage(100);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell iconCell = new PdfPCell();
        iconCell.setBorder(Rectangle.NO_BORDER);
        iconCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        iconCell.addElement(getBitmapImageIcon(drawableId, Color.parseColor(baseColorString)));

        PdfPCell textCell = new PdfPCell();
        textCell.setBorder(Rectangle.NO_BORDER);
        textCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        Paragraph paragraph = new Paragraph(CvUtils.getFromFontSelector(text, font));
        textCell.addElement(paragraph);

        table.addCell(iconCell);
        table.addCell(textCell);
        return table;
    }


    /**
     * SocialMedial with image and text table
     */
    private PdfPTable cellSocialMediaWithImageAndText(int drawableId, String text) throws IOException, BadElementException {


        Font font = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.WHITE);

        float relativeWidth[] = {6,1};
        PdfPTable table = new PdfPTable(relativeWidth);
        table.setWidthPercentage(100);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell iconCell = new PdfPCell();
        iconCell.setBorder(Rectangle.NO_BORDER);
        iconCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        iconCell.addElement(getBitmapImageIcon(drawableId, Color.WHITE));

        PdfPCell textCell = new PdfPCell();
        textCell.setBorder(Rectangle.NO_BORDER);
        textCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        Paragraph paragraph = new Paragraph(CvUtils.getFromFontSelector(text, font));
        textCell.addElement(paragraph);
        textCell.setPaddingRight(-5);

        table.addCell(iconCell);
        table.addCell(textCell);
        return table;
    }


    /**
     * TINT bitmap image
     */
    private static Bitmap tintBitmap(Bitmap bitmap, int color) {
        Paint paint = new Paint();
        paint.setColorFilter(new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN));
        Bitmap bitmapResult = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapResult);
        canvas.drawBitmap(bitmap, 0, 0, paint);
        return bitmapResult;
    }


    private PdfPTable contentTitle(String headerName) {

        Font headerFont = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title, Font.BOLD, BaseColor.WHITE);


        float relativeWidth[] = {1};
        PdfPTable table = new PdfPTable(relativeWidth);
        table.setWidthPercentage(100);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);


        /**
         * Header highlighted cell
         * */
        PdfPCell headerCell = new PdfPCell();
        headerCell.setBorder(Rectangle.NO_BORDER);
        headerCell.setPaddingRight(0);

        float relativeWidthHeader[] = {4, 2};
        PdfPTable headerTable = new PdfPTable(relativeWidthHeader);
        headerTable.setWidthPercentage(100);
        headerTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell headerCellLeft = new PdfPCell();
        headerCellLeft.setBorder(Rectangle.NO_BORDER);
        headerCellLeft.setBackgroundColor(baseColor);
        Paragraph headerParagraph = new Paragraph(CvUtils.getFromFontSelector(headerName.toUpperCase(), headerFont));
        headerParagraph.setLeading(23);
        headerParagraph.setIndentationLeft(30);
        headerCellLeft.addElement(headerParagraph);
        headerCellLeft.setFixedHeight(35);

        PdfPCell emptyCell = new PdfPCell();
        emptyCell.setBorder(Rectangle.NO_BORDER);

        headerTable.addCell(headerCellLeft);
        headerTable.addCell(emptyCell);
        headerCell.addElement(headerTable);
        table.addCell(headerCell);

        return table;

    }

    private PdfPTable contentWithDateTitleAndDescription(String date, String companyName, String position, String description) throws IOException, BadElementException {

        Font positionFont = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description - 2, Font.BOLD, baseColor);

        Font titleFont = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_sub_title, Font.BOLD, BaseColor.DARK_GRAY);

        Font descriptionFont = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.DARK_GRAY);

        float relativeWidth[] = {1};
        PdfPTable table = new PdfPTable(relativeWidth);
        table.setWidthPercentage(100);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell titleCell = new PdfPCell();
        titleCell.setBorder(Rectangle.NO_BORDER);
        titleCell.setVerticalAlignment(Element.ALIGN_LEFT);
        if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
        Paragraph titleParagraph = new Paragraph(CvUtils.getFromFontSelector(companyName + ResumeUtils.getTitleSeparator(context) + date, titleFont));
        titleCell.addElement(titleParagraph);
        titleCell.setPaddingRight(50);

        PdfPCell positionCell = new PdfPCell();
        positionCell.setBorder(Rectangle.NO_BORDER);
        positionCell.setVerticalAlignment(Element.ALIGN_LEFT);
        positionCell.setPaddingTop(7);
        Paragraph dateParagraph = new Paragraph(CvUtils.getFromFontSelector(position, positionFont));
        positionCell.addElement(dateParagraph);
        positionCell.setPaddingRight(50);

        PdfPCell descriptionCell = new PdfPCell();
        descriptionCell.setBorder(Rectangle.NO_BORDER);
        descriptionCell.setVerticalAlignment(Element.ALIGN_LEFT);
        Paragraph descriptionParagraph = new Paragraph(CvUtils.getFromFontSelector(description, descriptionFont));
        descriptionCell.addElement(descriptionParagraph);
        descriptionCell.setPaddingBottom(15);
        descriptionCell.setPaddingRight(50);

        table.addCell(titleCell);
        table.addCell(positionCell);
        table.addCell(descriptionCell);
        return table;

    }


    /**
     * AboutMe table
     */
    private PdfPTable aboutMeContent(String title, String description) throws IOException, BadElementException {

        Font descriptionFont = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.DARK_GRAY);

        Font headerFont = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title, Font.BOLD, BaseColor.WHITE);

        float relativeWidth[] = {1};
        PdfPTable table = new PdfPTable(relativeWidth);
        table.setWidthPercentage(100);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        /**
         * Header highlighted cell
         * */
        PdfPCell headerCell = new PdfPCell();
        headerCell.setBorder(Rectangle.NO_BORDER);
        headerCell.setPaddingRight(0);

        float relativeWidthHeader[] = {4, 2};
        PdfPTable headerTable = new PdfPTable(relativeWidthHeader);
        headerTable.setWidthPercentage(100);
        headerTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell headerCellLeft = new PdfPCell();
        headerCellLeft.setBorder(Rectangle.NO_BORDER);
        headerCellLeft.setBackgroundColor(baseColor);
        Paragraph headerParagraph = new Paragraph(CvUtils.getFromFontSelector(title.toUpperCase(), headerFont));
        headerParagraph.setLeading(23);
        headerParagraph.setIndentationLeft(30);
        headerCellLeft.addElement(headerParagraph);
        headerCellLeft.setFixedHeight(35);

        PdfPCell emptyCell = new PdfPCell();
        emptyCell.setBorder(Rectangle.NO_BORDER);

        headerTable.addCell(headerCellLeft);
        headerTable.addCell(emptyCell);
        headerCell.addElement(headerTable);


        PdfPCell descriptionCell = new PdfPCell();
        descriptionCell.setBorder(Rectangle.NO_BORDER);
        descriptionCell.setVerticalAlignment(Element.ALIGN_LEFT);
        Paragraph descriptionParagraph = new Paragraph(CvUtils.getFromFontSelector(description, descriptionFont));
        descriptionCell.addElement(descriptionParagraph);
        descriptionCell.setPaddingBottom(15);
        descriptionCell.setPaddingRight(50);

        table.addCell(headerCell);
        table.addCell(descriptionCell);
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
