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
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.module.settings.ResumeSettingsPreferences;
import com.mobotechnology.cvmaker.module.settings.settings_fonts.utils.SettingConstants;
import com.mobotechnology.cvmaker.templates.constants.FontConstants;
import com.mobotechnology.cvmaker.templates.constants.PageConstants;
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
public class Model_6_ar {

    private float font_size_name = FontConstants.FONT_SIZE_NAME + 20;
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

    public Model_6_ar(UserDetailsModel userDetailsModel, FileOutputStream fileOutputStream, Context context, String baseColorString) {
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
            baseColor = new BaseColor(247, 247, 247);
        } else {
            baseColor = new BaseColor(Color.parseColor(baseColorString));
        }

        Document doc = null;
        try {

            settingUpFontSizeAccToPrefs();
            selectedFontName = UnicodeUtils.getFontName(context);


            /**
             * TODO Create table
             * */
            float relativeWidth[] = {4, 6};
            PdfPTable table = new PdfPTable(relativeWidth);
            table.setWidthPercentage(100);
            table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);


            /**TODO Fonts and Colors*/
            Font headerTitleFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_name, Font.NORMAL, BaseColor.BLACK);
            Font descriptionTitleFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title, Font.BOLD, BaseColor.DARK_GRAY);
            Font descriptionSubTitleFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_sub_title, Font.BOLD, BaseColor.GRAY);
            Font descriptionContentFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.BLACK);


            /**TODO Header Cell*/
            PdfPCell titleHeaderCell = new PdfPCell(new Phrase());
            titleHeaderCell.setBorder(Rectangle.NO_BORDER);
            titleHeaderCell.setPadding(30);
            titleHeaderCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            titleHeaderCell.setBackgroundColor(baseColor);

            /**TODO Header Description Cell*/
            PdfPCell descriptionHeaderCell = new PdfPCell(new Phrase());
            descriptionHeaderCell.setBackgroundColor(baseColor);
            descriptionHeaderCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            descriptionHeaderCell.setBorder(Rectangle.NO_BORDER);
            descriptionHeaderCell.setPaddingRight(30);
            descriptionHeaderCell.setPaddingLeft(30);
            descriptionHeaderCell.setPaddingBottom(50);
            descriptionHeaderCell.setPaddingTop(40);
            descriptionHeaderCell.setBackgroundColor(baseColor);


            /**TODO Left Cell*/
            PdfPCell leftCell = new PdfPCell(new Phrase());
            leftCell.setBorder(Rectangle.NO_BORDER);
            leftCell.setPaddingLeft(40);
            leftCell.setPaddingRight(20);
            leftCell.setPaddingTop(30);
            leftCell.setBackgroundColor(baseColor);

            /**TODO Right Cell*/
            PdfPCell rightCell = new PdfPCell(new Phrase());
            rightCell.setPaddingRight(40);
            rightCell.setPaddingLeft(20);
            rightCell.setPaddingTop(10);
            rightCell.setPaddingBottom(10);
            rightCell.setBackgroundColor(baseColor);
            rightCell.setBorder(Rectangle.NO_BORDER);


            /**TODO Full Name*/

            String firstName = userDetailsModel.getAboutModel().getName();
            String lastName = userDetailsModel.getAboutModel().getLastName();
            Phrase fnPhrase = CvUtils.getFromFontSelector2(firstName, headerTitleFont);
            Phrase lnPhrase = CvUtils.getFromFontSelector2(lastName, headerTitleFont);


            Paragraph firstNameParagraph = new Paragraph(fnPhrase);
            Paragraph lastNameParagraph = new Paragraph(lnPhrase);
            descriptionHeaderCell.addElement(firstNameParagraph);
            descriptionHeaderCell.addElement(lastNameParagraph);


            /** ADD IMAGE USING URI*/
            String profileUri = userDetailsModel.getAboutModel().getUserProfilePicUri();
            if (!profileUri.isEmpty()) {
                Image image = CvUtils.getImageFromUri(context, profileUri, 500, 500, 250);
                rightCell.addElement(image);
            } else {
                /** IF EMPTY URI*/
                Image image = CvUtils.getDefaultImageIfEmptyUri(context, 250);
                rightCell.addElement(image);
            }

            /**TODO UserInfo */

            contactMeTask(descriptionContentFont, titleHeaderCell, rightCell);
            /**
             * TODO Social Profile ends
             * */

            /**TODO MySummary*/
            if (!userDetailsModel.getAboutModel().getAboutYourself().isEmpty()) {
                leftCell.addElement(singleCellTable(
                        ResumeSettingsPreferences.getSummary(context)));

                Paragraph paragraphSummary = new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getAboutModel().getAboutYourself(),
                        descriptionContentFont));
                paragraphSummary.setSpacingBefore(10);
                leftCell.addElement(paragraphSummary);
                leftCell.addElement(new Paragraph("\n\n"));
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
                leftCell.addElement(singleCellTable(
                        ResumeSettingsPreferences.getEducation(context)));
                for (int i = 0; i < userDetailsModel.getEducationModelArrayList().size(); i++) {
                    String collegeName = userDetailsModel.getEducationModelArrayList().get(i).getCollegeName();
                    String degreeName = userDetailsModel.getEducationModelArrayList().get(i).getDegreeName();
                    String date = userDetailsModel.getEducationModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                            userDetailsModel.getEducationModelArrayList().get(i).getEndDate();
                    String collegeSummary = userDetailsModel.getEducationModelArrayList().get(i).getSummary();

                    Paragraph collegeNamParagraph = new Paragraph(CvUtils.getFromFontSelector(collegeName, descriptionTitleFont));
                    collegeNamParagraph.setSpacingBefore(10);
                    leftCell.addElement(collegeNamParagraph);
                    if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
                    leftCell.addElement(new Paragraph(CvUtils.getFromFontSelector(degreeName + "  " + date, descriptionSubTitleFont)));
                    leftCell.addElement(new Paragraph(CvUtils.getFromFontSelector(collegeSummary, descriptionContentFont)));

                }
                leftCell.addElement(new Paragraph("\n\n"));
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

                leftCell.addElement(singleCellTable(
                        ResumeSettingsPreferences.getExperience(context)));
                for (int i = 0; i < userDetailsModel.getWorkExperienceModelArrayList().size(); i++) {
                    String companyName = userDetailsModel.getWorkExperienceModelArrayList().get(i).getCompanyName();
                    String jobTitle = userDetailsModel.getWorkExperienceModelArrayList().get(i).getJobTitle();
                    String date = userDetailsModel.getWorkExperienceModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                            userDetailsModel.getWorkExperienceModelArrayList().get(i).getEndDate();
                    String summary = userDetailsModel.getWorkExperienceModelArrayList().get(i).getSummary();

                    Paragraph companyNameParagraph = new Paragraph(CvUtils.getFromFontSelector(companyName, descriptionTitleFont));
                    companyNameParagraph.setSpacingBefore(10);
                    leftCell.addElement(companyNameParagraph);
                    if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
                    leftCell.addElement(new Paragraph(CvUtils.getFromFontSelector(jobTitle + "  " + date, descriptionSubTitleFont)));
                    leftCell.addElement(new Paragraph(CvUtils.getFromFontSelector(summary, descriptionContentFont)));

                }

                leftCell.addElement(new Paragraph("\n\n"));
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

                leftCell.addElement(singleCellTable(
                        ResumeSettingsPreferences.getProjects(context)));
                for (int i = 0; i < userDetailsModel.getProjectModelArrayList().size(); i++) {
                    String companyName = userDetailsModel.getProjectModelArrayList().get(i).getCompanyName();
                    String projectTitle = userDetailsModel.getProjectModelArrayList().get(i).getProjectTitle();
                    String date = userDetailsModel.getProjectModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                            userDetailsModel.getProjectModelArrayList().get(i).getEndDate();
                    String summary = userDetailsModel.getProjectModelArrayList().get(i).getSummary();

                    Paragraph companyNameParagraph = new Paragraph(CvUtils.getFromFontSelector(companyName, descriptionTitleFont));
                    companyNameParagraph.setSpacingBefore(10);
                    leftCell.addElement(companyNameParagraph);
                    if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
                    leftCell.addElement(new Paragraph(CvUtils.getFromFontSelector(projectTitle + "  " + date, descriptionSubTitleFont)));
                    leftCell.addElement(new Paragraph(CvUtils.getFromFontSelector(summary, descriptionContentFont)));
                }
                leftCell.addElement(new Paragraph("\n\n"));
//                }
            }

            /**
             * TODO PROJECT Row END
             * */


            /**
             * TODO Awards
             * */
            if (!userDetailsModel.getOtherModel().getAwards().isEmpty()) {
                rightCell.addElement(singleCellTableCenterTitle(ResumeSettingsPreferences.getAwards(context)));
                rightCell.addElement(singleCellTableCenterDescription(userDetailsModel.getOtherModel().getAwards()));
                rightCell.addElement(new Paragraph("\n\n"));
            }


            /**
             * TODO Additional Information
             * */

            /** SKILLS*/
            if (!userDetailsModel.getOtherModel().getSkills().isEmpty()) {
                rightCell.addElement(singleCellTableCenterTitle(ResumeSettingsPreferences.getSkills(context)));
                rightCell.addElement(
                        singleCellTableCenterDescription(userDetailsModel.getOtherModel().getSkills()));
                rightCell.addElement(new Paragraph("\n\n"));
            }


            /** LANGUAGES*/
            if (!userDetailsModel.getOtherModel().getLanguage().trim().isEmpty()) {
                rightCell.addElement(singleCellTableCenterTitle(
                        ResumeSettingsPreferences.getLanguage(context)));
                rightCell.addElement(singleCellTableCenterDescription(userDetailsModel.getOtherModel().getLanguage()));
                rightCell.addElement(new Paragraph("\n\n"));
            }


            /** INTEREST*/
            if (!userDetailsModel.getOtherModel().getInterest().trim().isEmpty()) {
                rightCell.addElement(singleCellTableCenterTitle(
                        ResumeSettingsPreferences.getInterest(context)));
                rightCell.addElement(singleCellTableCenterDescription(userDetailsModel.getOtherModel().getInterest()));
                rightCell.addElement(new Paragraph("\n\n"));
            }

            /** CERTIFICATES*/
            if (!userDetailsModel.getOtherModel().getReferences().isEmpty()) {
                rightCell.addElement(singleCellTableCenterTitle(
                        ResumeSettingsPreferences.getReference(context)));
                rightCell.addElement(singleCellTableCenterDescription(userDetailsModel.getOtherModel().getReferences()));
                rightCell.addElement(new Paragraph("\n\n"));
            }


            /** OTHERS*/
            if (!userDetailsModel.getOtherModel().getOther().isEmpty()) {
                rightCell.addElement(singleCellTableCenterTitle(
                        ResumeSettingsPreferences.getOthers(context)));
                rightCell.addElement(singleCellTableCenterDescription(userDetailsModel.getOtherModel().getOther()));

                rightCell.addElement(new Paragraph("\n\n"));
            }

            /**
             * TODO Additional Info Ends
             * */

            PdfPCell footerCell = new PdfPCell();
            footerCell.setBorder(Rectangle.NO_BORDER);
            footerCell.setColspan(2);

            Font createdAtFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, 10, Font.NORMAL, BaseColor.DARK_GRAY);
            String createdAt = "";
            if (!userDetailsModel.getOtherModel().getPersonalWebsite().trim().isEmpty()) {
                createdAt = userDetailsModel.getOtherModel().getPersonalWebsite();
            }
            Paragraph paragraph = new Paragraph(createdAt, createdAtFont);
            paragraph.setAlignment(Element.ALIGN_CENTER);
            footerCell.addElement(paragraph);
            footerCell.setPadding(5);
            footerCell.setPaddingTop(-1);
            footerCell.setBackgroundColor(baseColor);


            table.addCell(descriptionHeaderCell);
            table.addCell(titleHeaderCell);
            table.addCell(leftCell);
            table.addCell(rightCell);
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

    private void contactMeTask(Font descriptionContentFont, PdfPCell titleHeaderCell, PdfPCell rightCell) throws BadElementException, IOException {
//        String mobile = userDetailsModel.getAboutModel().getPhone();
//        String email = userDetailsModel.getAboutModel().getEmail();
//
//        String address =
//                userDetailsModel.getAboutModel().getStreetAddress() + " " +
//                        userDetailsModel.getAboutModel().getCity() + "," +
//                        userDetailsModel.getAboutModel().getCountry();
//
//
//        Bitmap mobileBitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.mobile_black);
//        ByteArrayOutputStream mobileStream = new ByteArrayOutputStream();
//        mobileBitmap.compress(Bitmap.CompressFormat.PNG, 100, mobileStream);
//        byte[] byteArray = mobileStream.toByteArray();
//        Image mobileImage = Image.getInstance(byteArray);
//        mobileImage.setSpacingBefore(8);
//        mobileImage.setWidthPercentage(50);
//
//        Bitmap mailBitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.email_black);
//        ByteArrayOutputStream mailStream = new ByteArrayOutputStream();
//        mailBitmap.compress(Bitmap.CompressFormat.PNG, 100, mailStream);
//        byte[] facebookByteArray = mailStream.toByteArray();
//        Image mailImage = Image.getInstance(facebookByteArray);
//        mailImage.setSpacingBefore(15);
//        mailImage.setWidthPercentage(50);
//
//        Bitmap addressBitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.location_black);
//        ByteArrayOutputStream addressStream = new ByteArrayOutputStream();
//        addressBitmap.compress(Bitmap.CompressFormat.PNG, 100, addressStream);
//        byte[] twitterByteArray = addressStream.toByteArray();
//        Image addressImage = Image.getInstance(twitterByteArray);
//        addressImage.setSpacingBefore(15);
//        addressImage.setWidthPercentage(50);
//
//        float relativeWidthSocialProfile[] = {1, 5};
//        PdfPTable socialProfileTable = new PdfPTable(relativeWidthSocialProfile);
//        socialProfileTable.setWidthPercentage(100);
//
//        /** Logo Cell*/
//        PdfPCell logoCell = new PdfPCell();
//        logoCell.setBorder(Rectangle.NO_BORDER);
//
//        /** Link Cell*/
//        PdfPCell linkCell = new PdfPCell();
//        linkCell.setBorder(Rectangle.NO_BORDER);
//
//        logoCell.addElement(mobileImage);
//        Paragraph mobileParagraph = new Paragraph(mobile, descriptionContentFont);
//        mobileParagraph.setSpacingBefore(30);
//        linkCell.addElement(mobileParagraph);
//
//        logoCell.addElement(mailImage);
//        Paragraph emailParagraph = new Paragraph(email, descriptionContentFont);
//        emailParagraph.setSpacingBefore(10);
//        linkCell.addElement(emailParagraph);
//
//
//        logoCell.addElement(addressImage);
//        Paragraph addressParagraph = new Paragraph(address, descriptionContentFont);
//        addressParagraph.setSpacingBefore(10);
//        linkCell.addElement(addressParagraph);
//
//        socialProfileTable.addCell(logoCell);
//        socialProfileTable.addCell(linkCell);
//        titleHeaderCell.addElement(socialProfileTable);
//        rightCell.addElement(new Paragraph("\n"));

        /**
         * Contact Me Starts
         * */

        String address = userDetailsModel.getAboutModel().getStreetAddress() + "\n" +
                userDetailsModel.getAboutModel().getCity() + "," +
                userDetailsModel.getAboutModel().getCountry();

        float relativeWidthContactMe[] = {5, 1};
        PdfPTable contactMeTable = new PdfPTable(relativeWidthContactMe);
        contactMeTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);
        contactMeTable.setWidthPercentage(100);

        /** Single Cell*/
        PdfPCell singleCell = new PdfPCell();
        singleCell.setBorder(Rectangle.NO_BORDER);
        singleCell.setColspan(2);

        if (!userDetailsModel.getAboutModel().getPhone().isEmpty()) {
            singleCell.addElement(cellContactMeWithImageAndText(R.drawable.phone_black,
                    userDetailsModel.getAboutModel().getPhone(), descriptionContentFont));
        }

        if (!userDetailsModel.getAboutModel().getEmail().isEmpty()) {
            singleCell.addElement(cellContactMeWithImageAndText(R.drawable.email_64_black,
                    userDetailsModel.getAboutModel().getEmail(), descriptionContentFont));
        }

        if (!userDetailsModel.getAboutModel().getStreetAddress().isEmpty()) {
            singleCell.addElement(cellContactMeWithImageAndText(R.drawable.location_2_black,
                    address, descriptionContentFont));
        }

        contactMeTable.addCell(singleCell);
        titleHeaderCell.addElement(contactMeTable);
        rightCell.addElement(new Paragraph("\n"));

    }

    private Image getBitmapImageContactMe(int drawableId) throws IOException, BadElementException {

        Bitmap bitmap = BitmapFactory.decodeResource(context.getResources(), drawableId);
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        byte[] twitterByteArray = stream.toByteArray();
        Image image = Image.getInstance(twitterByteArray);
        image.setSpacingBefore(8);
        image.setWidthPercentage(60);

        return image;

    }

    private PdfPTable cellContactMeWithImageAndText(int drawableId, String text, Font descriptionContentFont) throws IOException, BadElementException {


        float relativeWidth[] = {5, 1};
        PdfPTable table = new PdfPTable(relativeWidth);
        table.setWidthPercentage(100);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell iconCell = new PdfPCell();
        iconCell.setBorder(Rectangle.NO_BORDER);
        iconCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        iconCell.addElement(getBitmapImageContactMe(drawableId));

        PdfPCell textCell = new PdfPCell();
        textCell.setBorder(Rectangle.NO_BORDER);
        textCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        Paragraph paragraph = new Paragraph(CvUtils.getFromFontSelector(text, descriptionContentFont));
        textCell.addElement(paragraph);

        table.addCell(iconCell);
        table.addCell(textCell);
        return table;
    }

    /**
     * Single cell table
     *
     * @param titleName
     */
    private PdfPTable singleCellTable(String titleName) {

        BaseColor titleBackgroundColor = new BaseColor(240, 240, 240);
        Font font = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title + 5, Font.BOLD, BaseColor.DARK_GRAY);

        PdfPTable pdfPTable = new PdfPTable(1);
        pdfPTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);
        pdfPTable.setWidthPercentage(100);
        PdfPCell pdfPCell = new PdfPCell(new Phrase(titleName, font));
        pdfPCell.setPaddingBottom(10);
        pdfPCell.setPaddingRight(5);
        pdfPCell.setBorder(Rectangle.NO_BORDER);
        pdfPCell.setBackgroundColor(titleBackgroundColor);
        pdfPCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

        pdfPTable.addCell(pdfPCell);
        return pdfPTable;

    }


    /**
     * Single cell table Center title
     *
     * @param titleName
     */
    private PdfPTable singleCellTableCenterTitle(String titleName) {

        BaseColor titleBackgroundColor = new BaseColor(240, 240, 240);
        Font font = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title + 5, Font.BOLD, BaseColor.DARK_GRAY);

        PdfPTable pdfPTable = new PdfPTable(1);
        pdfPTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);
        pdfPTable.setWidthPercentage(100);
        PdfPCell pdfPCell = new PdfPCell(CvUtils.getFromFontSelector(titleName, font));
        pdfPCell.setPaddingBottom(10);
        pdfPCell.setPaddingRight(5);
        pdfPCell.setBorder(Rectangle.NO_BORDER);
        pdfPCell.setBackgroundColor(titleBackgroundColor);
        pdfPCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        pdfPTable.addCell(pdfPCell);
        return pdfPTable;
    }


    /**
     * Single cell table enter description
     *
     * @param description
     */
    private PdfPTable singleCellTableCenterDescription(String description) {

        Font font = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.DARK_GRAY);

        PdfPTable pdfPTable = new PdfPTable(1);
        pdfPTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);
        pdfPTable.setWidthPercentage(100);
        PdfPCell pdfPCell = new PdfPCell(CvUtils.getFromFontSelector(description, font));
        pdfPCell.setPaddingLeft(10);
        pdfPCell.setPaddingTop(10);
        pdfPCell.setBorder(Rectangle.NO_BORDER);
        pdfPTable.addCell(pdfPCell);
        return pdfPTable;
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
