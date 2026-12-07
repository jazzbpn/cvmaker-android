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
public class Model_4_ar {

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

    public Model_4_ar(UserDetailsModel userDetailsModel, FileOutputStream fileOutputStream, Context context, String baseColorString) {
        this.userDetailsModel = userDetailsModel;
        this.fileOutputStream = fileOutputStream;
        this.context = context;
        this.baseColorString = baseColorString;
        generatePdfTask();
    }


    Phrase underlinePhrase(Phrase value) {
//        value.setFont(new Font(Font.FontFamily.ZAPFDINGBATS , 150, Font.BOLD | Font.UNDERLINE, BaseColor.BLACK));
        return value;
    }

    /**
     * TODO Generate Model_2 PDF task
     */
    private void generatePdfTask() {

        if (baseColorString.isEmpty()) {
            baseColor = new BaseColor(217, 212, 212);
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
            float relativeWidth[] = {5, 3};
            PdfPTable table = new PdfPTable(relativeWidth);
            table.setWidthPercentage(100);
            table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);


            /**TODO Fonts and Colors*/
            BaseColor sideLayoutColor = new BaseColor(253, 253, 253);
            Font titleFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_name, Font.BOLD, BaseColor.BLACK);
            Font titleFontProfession = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_profession, Font.NORMAL, BaseColor.BLACK);
            Font descriptionTitleFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title + 3, Font.BOLD, BaseColor.DARK_GRAY);
            Font descriptionTitleFont2 = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title, Font.BOLD, BaseColor.BLACK);
            Font descriptionSubTitleFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_sub_title, Font.BOLD, BaseColor.LIGHT_GRAY);
            Font descriptionContentFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.BLACK);

            /**TODO Header Cell*/
            PdfPCell titleHeaderCell = new PdfPCell(new Phrase());
            titleHeaderCell.setBorder(Rectangle.NO_BORDER);
            titleHeaderCell.setPadding(30);
            titleHeaderCell.setBackgroundColor(baseColor);

            /**TODO Header Description Cell*/
            PdfPCell descriptionHeaderCell = new PdfPCell(new Phrase());
            descriptionHeaderCell.setVerticalAlignment(Element.ALIGN_CENTER);
            descriptionHeaderCell.setBackgroundColor(baseColor);
            descriptionHeaderCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            descriptionHeaderCell.setBorder(Rectangle.NO_BORDER);
            descriptionHeaderCell.setPaddingBottom(20);
            descriptionHeaderCell.setPaddingRight(10);

            /**TODO Title Cell*/
            PdfPCell descriptionCell = new PdfPCell(new Phrase());
            descriptionCell.setBorder(Rectangle.NO_BORDER);
            descriptionCell.setPaddingLeft(40);
            descriptionCell.setPaddingRight(20);
            descriptionCell.setPaddingTop(20);

            /**TODO Description Cell*/
            PdfPCell titleCell = new PdfPCell(new Phrase());
            titleCell.setPaddingRight(25);
            titleCell.setPaddingLeft(20);
            titleCell.setPaddingTop(20);
            titleCell.setPaddingBottom(20);
            titleCell.setBackgroundColor(sideLayoutColor);
            titleCell.setBorder(Rectangle.NO_BORDER);


            /**TODO Full Name*/
            String name = userDetailsModel.getAboutModel().getName() + " " + userDetailsModel.getAboutModel().getLastName();
            Phrase namePhrase = CvUtils.getFromFontSelector2(name, titleFont);
            Paragraph nameParagraph = new Paragraph(namePhrase);
            nameParagraph.setAlignment(Element.ALIGN_CENTER);
            descriptionHeaderCell.addElement(nameParagraph);

            /** PROFESSION*/
            String profession = userDetailsModel.getAboutModel().getProfession();
            Paragraph professionParagraph = new Paragraph(CvUtils.getFromFontSelector(profession, titleFontProfession));
            professionParagraph.setSpacingBefore(10);
            professionParagraph.setAlignment(Element.ALIGN_CENTER);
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
                    underlinePhrase(CvUtils.getFromFontSelector(ResumeSettingsPreferences.getContactMe(context), descriptionTitleFont))));
            String mobile = userDetailsModel.getAboutModel().getPhone();
            String email = "\n" + userDetailsModel.getAboutModel().getEmail();

            String address = "\n" +
                    userDetailsModel.getAboutModel().getStreetAddress() + " " +
                    userDetailsModel.getAboutModel().getCity() + " " +
                    userDetailsModel.getAboutModel().getCountry();

            Paragraph paragraphUserInfo = new Paragraph(CvUtils.getFromFontSelector(mobile + email + address,
                    descriptionContentFont));
            paragraphUserInfo.setAlignment(Element.ALIGN_LEFT);
            paragraphUserInfo.setSpacingBefore(10);
            titleCell.addElement(paragraphUserInfo);
            titleCell.addElement(new Paragraph("\n"));

            /**
             * TODO Social Profile Starts
             * */

            socialProfileTask(descriptionContentFont, titleCell);
            /**
             * TODO Social Profile ends
             * */

            /**TODO MySummary*/
            if (!userDetailsModel.getAboutModel().getAboutYourself().isEmpty()) {
                Phrase ss = CvUtils.getFromFontSelector(ResumeSettingsPreferences.getSummary(context), descriptionTitleFont);
                descriptionCell.addElement(new Paragraph(underlinePhrase(ss)));
                Paragraph paragraphSummary = new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getAboutModel().getAboutYourself(),
                        descriptionContentFont));
                paragraphSummary.setSpacingBefore(10);
                descriptionCell.addElement(paragraphSummary);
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

                descriptionCell.addElement(new Paragraph(
                        underlinePhrase(CvUtils.getFromFontSelector(ResumeSettingsPreferences.getEducation(context), descriptionTitleFont))));
                for (int i = 0; i < userDetailsModel.getEducationModelArrayList().size(); i++) {
                    String collegeName = userDetailsModel.getEducationModelArrayList().get(i).getCollegeName();
                    String degreeName =
                            userDetailsModel.getEducationModelArrayList().get(i).getDegreeName();
                    String date = userDetailsModel.getEducationModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                            userDetailsModel.getEducationModelArrayList().get(i).getEndDate();
                    String collegeSummary = userDetailsModel.getEducationModelArrayList().get(i).getSummary();

                    Paragraph collegeNamParagraph = new Paragraph(CvUtils.getFromFontSelector(collegeName, descriptionTitleFont2));
                    collegeNamParagraph.setSpacingBefore(10);
                    descriptionCell.addElement(collegeNamParagraph);
                    if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(date, descriptionSubTitleFont)));
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(degreeName, descriptionContentFont)));
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(collegeSummary, descriptionContentFont)));

                }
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
                        underlinePhrase(CvUtils.getFromFontSelector(ResumeSettingsPreferences.getExperience(context), descriptionTitleFont))));
                for (int i = 0; i < userDetailsModel.getWorkExperienceModelArrayList().size(); i++) {
                    String companyName = userDetailsModel.getWorkExperienceModelArrayList().get(i).getCompanyName();
                    String jobTitle = userDetailsModel.getWorkExperienceModelArrayList().get(i).getJobTitle();
                    String date = userDetailsModel.getWorkExperienceModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                            userDetailsModel.getWorkExperienceModelArrayList().get(i).getEndDate();
                    String summary = userDetailsModel.getWorkExperienceModelArrayList().get(i).getSummary();

                    Paragraph companyNameParagraph = new Paragraph(CvUtils.getFromFontSelector(companyName, descriptionTitleFont2));
                    companyNameParagraph.setSpacingBefore(10);
                    descriptionCell.addElement(companyNameParagraph);
                    if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(date, descriptionSubTitleFont)));
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(jobTitle, descriptionContentFont)));
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(summary, descriptionContentFont)));

                }

                descriptionCell.addElement(new Paragraph("\n"));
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
                        underlinePhrase(CvUtils.getFromFontSelector(ResumeSettingsPreferences.getProjects(context), descriptionTitleFont))));
                for (int i = 0; i < userDetailsModel.getProjectModelArrayList().size(); i++) {
                    String companyName = userDetailsModel.getProjectModelArrayList().get(i).getCompanyName();
                    String projectTitle = userDetailsModel.getProjectModelArrayList().get(i).getProjectTitle();
                    String date = userDetailsModel.getProjectModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                            userDetailsModel.getProjectModelArrayList().get(i).getEndDate();
                    String summary = userDetailsModel.getProjectModelArrayList().get(i).getSummary();

                    Paragraph companyNameParagraph = new Paragraph(CvUtils.getFromFontSelector(companyName, descriptionTitleFont2));
                    companyNameParagraph.setSpacingBefore(10);
                    descriptionCell.addElement(companyNameParagraph);
                    if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(date, descriptionSubTitleFont)));
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(projectTitle, descriptionContentFont)));
                    descriptionCell.addElement(new Paragraph(CvUtils.getFromFontSelector(summary, descriptionContentFont)));
                }
                descriptionCell.addElement(new Paragraph("\n"));
//                }
            }


            /**
             * TODO PROJECT Row END
             * */


            /** DATE OF BIRTH*/
            if (CheckUtils.ifDOBNotEmpty(userDetailsModel.getAboutModel())) {
                titleCell.addElement(
                        new Paragraph(underlinePhrase(CvUtils.getFromFontSelector(ResumeSettingsPreferences.getBirthDate(context),
                                descriptionTitleFont))));

                String birthDay = userDetailsModel.getAboutModel().getDay() + "/" +
                        userDetailsModel.getAboutModel().getMonth() + "/" +
                        userDetailsModel.getAboutModel().getYear();
//                titleCell.addElement(new Paragraph(
//                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getBirthDate(context), descriptionTitleFont)));
                titleCell.addElement(CvUtils.createSpacing(-10));
                titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(birthDay, descriptionContentFont)));
                titleCell.addElement(CvUtils.createSpacing(-8));
                titleCell.addElement(new Paragraph("\n"));
            }


            /**
             * TODO Additional Information
             * */
            if (CheckUtils.ifOtherInfoNotEmpty(userDetailsModel.getOtherModel())) {
                titleCell.addElement(
                        new Paragraph(underlinePhrase(CvUtils.getFromFontSelector(ResumeSettingsPreferences.getOtherInfo(context),
                                descriptionTitleFont))));
                titleCell.addElement(CvUtils.createSpacing(-15));
            }


            /** SKILLS*/
            if (!userDetailsModel.getOtherModel().getSkills().isEmpty()) {
                Paragraph skillsParagraph = new Paragraph(CvUtils.getFromFontSelector(ResumeSettingsPreferences.getSkills(context), descriptionTitleFont));
                skillsParagraph.setSpacingBefore(10);
                titleCell.addElement(skillsParagraph);
                titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(
                        userDetailsModel.getOtherModel().getAwards(), descriptionContentFont)));
                titleCell.addElement(new Paragraph("\n"));
            }


            /** LANGUAGES*/
            if (!userDetailsModel.getOtherModel().getLanguage().trim().isEmpty()) {
                titleCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getLanguage(context), descriptionTitleFont)));
                titleCell.addElement(
                        new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getLanguage(),
                                descriptionContentFont)));
                titleCell.addElement(new Paragraph("\n"));
            }


            /** INTEREST*/
            if (!userDetailsModel.getOtherModel().getInterest().trim().isEmpty()) {
                titleCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getInterest(context), descriptionTitleFont)));
                titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getInterest(),
                        descriptionContentFont)));
                titleCell.addElement(new Paragraph("\n"));
            }


            /** CERTIFICATES*/
            if (!userDetailsModel.getOtherModel().getReferences().isEmpty()) {
                titleCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getReference(context), descriptionTitleFont)));
                titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getReferences(),
                        descriptionContentFont)));
                titleCell.addElement(new Paragraph("\n"));
            }


            /**
             * TODO Awards
             * */
            if (!userDetailsModel.getOtherModel().getAwards().isEmpty()) {
                titleCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getAwards(context), descriptionTitleFont)));
                titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getAwards(),
                        descriptionContentFont)));
                titleCell.addElement(new Paragraph("\n"));
            }


            /** OTHERS*/
            if (!userDetailsModel.getOtherModel().getOther().isEmpty()) {
                titleCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getOthers(context), descriptionTitleFont)));
                titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getOther(),
                        descriptionContentFont)));

                titleCell.addElement(new Paragraph("\n"));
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
                createdAt =  userDetailsModel.getOtherModel().getPersonalWebsite();
            }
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

    private void socialProfileTask(Font descriptionContentFont, PdfPCell titleCell) throws BadElementException, IOException {

//        Bitmap linkedInBitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.linkedin_black);
//        ByteArrayOutputStream linkedInStream = new ByteArrayOutputStream();
//        linkedInBitmap.compress(Bitmap.CompressFormat.PNG, 100, linkedInStream);
//        byte[] byteArray = linkedInStream.toByteArray();
//        Image linkedInImage = Image.getInstance(byteArray);
//        linkedInImage.setSpacingBefore(5);
//        linkedInImage.setWidthPercentage(60);
//
//        Bitmap facebookBitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.facebook_black);
//        ByteArrayOutputStream facebookStream = new ByteArrayOutputStream();
//        facebookBitmap.compress(Bitmap.CompressFormat.PNG, 100, facebookStream);
//        byte[] facebookByteArray = facebookStream.toByteArray();
//        Image facebookImage = Image.getInstance(facebookByteArray);
//        facebookImage.setSpacingBefore(5);
//        facebookImage.setWidthPercentage(60);
//
//        Bitmap twitterBitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.twitter_black);
//        ByteArrayOutputStream twitterStream = new ByteArrayOutputStream();
//        twitterBitmap.compress(Bitmap.CompressFormat.PNG, 100, twitterStream);
//        byte[] twitterByteArray = twitterStream.toByteArray();
//        Image twitterImage = Image.getInstance(twitterByteArray);
//        twitterImage.setSpacingBefore(5);
//        twitterImage.setWidthPercentage(60);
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
//
//        if (!userDetailsModel.getOtherModel().getLinkedInProfile().isEmpty()) {
//            logoCell.addElement(linkedInImage);
//            linkCell.addElement(new Chunk(userDetailsModel.getOtherModel().getLinkedInProfile(),
//                    descriptionContentFont));
//        }
//
//        if (!userDetailsModel.getOtherModel().getFacebookProfile().isEmpty()) {
//            logoCell.addElement(facebookImage);
//            linkCell.addElement(new Chunk(userDetailsModel.getOtherModel().getFacebookProfile(),
//                    descriptionContentFont));
//        }
//
//
//        if (!userDetailsModel.getOtherModel().getTwitterProfile().isEmpty()) {
//            logoCell.addElement(twitterImage);
//            linkCell.addElement(new Chunk(userDetailsModel.getOtherModel().getTwitterProfile(),
//                    descriptionContentFont));
//        }
//
//        socialProfileTable.addCell(logoCell);
//        socialProfileTable.addCell(linkCell);
//        titleCell.addElement(socialProfileTable);
//        titleCell.addElement(new Paragraph("\n"));

        float relativeWidthSocialProfile[] = {5, 1};
        PdfPTable socialProfileTable = new PdfPTable(relativeWidthSocialProfile);
        socialProfileTable.setWidthPercentage(100);
        socialProfileTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        /** Single Cell*/
        PdfPCell singleCell = new PdfPCell();
        singleCell.setBorder(Rectangle.NO_BORDER);
        singleCell.setColspan(2);

        if (!userDetailsModel.getOtherModel().getLinkedInProfile().isEmpty()) {
            singleCell.addElement(cellContactMeWithImageAndText(R.drawable.linkedin_black,
                    userDetailsModel.getOtherModel().getLinkedInProfile(), descriptionContentFont));

        }

        if (!userDetailsModel.getOtherModel().getFacebookProfile().isEmpty()) {
            singleCell.addElement(cellContactMeWithImageAndText(R.drawable.facebook_black,
                    userDetailsModel.getOtherModel().getFacebookProfile(), descriptionContentFont));
        }


        if (!userDetailsModel.getOtherModel().getTwitterProfile().isEmpty()) {
            singleCell.addElement(cellContactMeWithImageAndText(R.drawable.twitter_black,
                    userDetailsModel.getOtherModel().getTwitterProfile(), descriptionContentFont));
        }

        socialProfileTable.addCell(singleCell);
        titleCell.addElement(socialProfileTable);
        titleCell.addElement(new Paragraph("\n"));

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
