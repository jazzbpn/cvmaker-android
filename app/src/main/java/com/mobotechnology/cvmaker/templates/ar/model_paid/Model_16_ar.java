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
public class Model_16_ar {

    private float font_size_name = FontConstants.FONT_SIZE_NAME - 4;
    private float font_size_description = FontConstants.FONT_SIZE_DESCRIPTION + 2;
    private float font_size_title = FontConstants.FONT_SIZE_TITLE;
    private float font_size_sub_title = FontConstants.FONT_SIZE_SUB_TITLE;
    private float font_size_profession = FontConstants.FONT_SIZE_PROFESSION;

    private UserDetailsModel userDetailsModel;
    private FileOutputStream fileOutputStream;
    private Context context;
    private String baseColorString = "";
    private BaseColor baseColor;

    private String selectedFontName = "";


    /**
     * TODO Fonts and Colors
     */
    BaseColor backgroundColor = new BaseColor(233, 233, 233);

    public Model_16_ar(UserDetailsModel userDetailsModel, FileOutputStream fileOutputStream, Context context, String baseColorString) {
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
            baseColor = new BaseColor(144, 91, 92);
        } else {
            baseColor = new BaseColor(Color.parseColor(baseColorString));
        }


        Document doc = null;
        try {

            settingUpFontSizeAccToPrefs();
            selectedFontName = UnicodeUtils.getFontName(context);


            Font nameFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_name, Font.NORMAL, baseColor);
            Font aboutFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title + 7, Font.NORMAL, BaseColor.DARK_GRAY);
            Font websiteFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.WHITE);
            Font descriptionContentFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.BLACK);
            Font titleFontLeftMedium = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_sub_title + 2, Font.BOLD, BaseColor.DARK_GRAY);
            Font titleFontLeftSmall = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.DARK_GRAY);

            float relativeWidth[] = {1};

            /** TODO Main Table */
            PdfPTable mainTable = new PdfPTable(relativeWidth);
            mainTable.setWidthPercentage(100);
            mainTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

            /** Header Cell in Main table*/
            PdfPCell blankHeaderCell = new PdfPCell(new Phrase());
            blankHeaderCell.setBorder(Rectangle.NO_BORDER);
            blankHeaderCell.setFixedHeight(30);
            blankHeaderCell.setBackgroundColor(backgroundColor);
            mainTable.addCell(blankHeaderCell);

            /** Header Cell in Main table*/
            PdfPCell headerCell = new PdfPCell(new Phrase());
            headerCell.setBorder(Rectangle.NO_BORDER);
            headerCell.setBackgroundColor(baseColor);

            /** TODO Header Table in Header Cell*/
            float relativeWidthHeader[] = {3, 2, 3};
            PdfPTable tableHeader = new PdfPTable(relativeWidthHeader);
            tableHeader.setWidthPercentage(100);
            tableHeader.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

            /**Title Header Cell in Header Table*/
            PdfPCell contactMeHeaderCell = new PdfPCell(new Phrase());
            contactMeHeaderCell.setBorder(Rectangle.NO_BORDER);
            contactMeHeaderCell.setPaddingRight(40);
            contactMeHeaderCell.setPaddingTop(30);
            try {
                contactMeTask(contactMeHeaderCell);
            } catch (IOException e) {
                e.printStackTrace();
            }


            /** Image Header Cell in Header Table*/
            PdfPCell imageHeaderCell = new PdfPCell(new Phrase());
            imageHeaderCell.setBorder(Rectangle.NO_BORDER);
            imageHeaderCell.setBackgroundColor(baseColor);
            imageHeaderCell.setPaddingTop(12);
            imageHeaderCell.setFixedHeight(150);
            try {
                imageHeaderCell.addElement(getProfileBitmapImage());
            } catch (IOException e) {
                e.printStackTrace();
            }

            /** Description Header Cell in Header table*/
            PdfPCell socialMediaHeaderCell = new PdfPCell(new Phrase());
            socialMediaHeaderCell.setBackgroundColor(baseColor);
            socialMediaHeaderCell.setBorder(Rectangle.NO_BORDER);
            socialMediaHeaderCell.setMinimumHeight(100);
            socialMediaHeaderCell.setPaddingLeft(40);
            socialMediaHeaderCell.setPaddingTop(30);
            socialMediaHeaderCell.setPaddingRight(20);
            try {
                socialMediaTask(socialMediaHeaderCell);
            } catch (IOException e) {
                e.printStackTrace();
            }

            tableHeader.addCell(contactMeHeaderCell);
            tableHeader.addCell(imageHeaderCell);
            tableHeader.addCell(socialMediaHeaderCell);
            headerCell.addElement(tableHeader);
            mainTable.addCell(headerCell);

            /** About Cell*/
            PdfPCell aboutCell = new PdfPCell(new Phrase());
            aboutCell.setBorder(Rectangle.NO_BORDER);
            aboutCell.setBackgroundColor(backgroundColor);
            aboutCellTask(aboutCell, nameFont, aboutFont, descriptionContentFont);

            /** Content Cell*/
            PdfPCell contentCell = new PdfPCell(new Phrase());
            contentCell.setBorder(Rectangle.NO_BORDER);
            contentCell.setBackgroundColor(baseColor);
            contentCell.setBackgroundColor(backgroundColor);
            contentCell.setPaddingTop(20);
            contentCell.setPaddingBottom(20);
            contentCell.setPaddingRight(40);
            contentCell.setPaddingLeft(40);

            /** EDUCATION Row START  */
            try {
                if (userDetailsModel.getEducationModelArrayList().size() > 0) {
//                    if (!userDetailsModel.getEducationModelArrayList().get(0).getCollegeName().isEmpty() &&
//                            !userDetailsModel.getEducationModelArrayList().get(0).getDegreeName().isEmpty()) {

                    contentCell.addElement(contentWithImageAndTitle(R.drawable.education_white,
                            ResumeSettingsPreferences.getEducation(context)));
                    for (int i = 0; i < userDetailsModel.getEducationModelArrayList().size(); i++) {
                        String collegeName = userDetailsModel.getEducationModelArrayList().get(i).getCollegeName();
                        String degreeName = userDetailsModel.getEducationModelArrayList().get(i).getDegreeName();
                        String date = userDetailsModel.getEducationModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                                userDetailsModel.getEducationModelArrayList().get(i).getEndDate();
                        String collegeSummary = userDetailsModel.getEducationModelArrayList().get(i).getSummary();

                        contentCell.addElement(contentWithDateTitleAndDescription(
                                date, collegeName, degreeName, collegeSummary
                        ));

                    }

                    contentCell.addElement(new Paragraph("\n"));

//                    }
                }

            } catch (Exception ex) {
                ex.printStackTrace();
            }


            /** WORK EXPERIENCE Row START */
            try {
                if (userDetailsModel.getWorkExperienceModelArrayList().size() > 0) {
//                    if (!userDetailsModel.getWorkExperienceModelArrayList().get(0).getCompanyName().isEmpty() &&
//                            !userDetailsModel.getWorkExperienceModelArrayList().get(0).getJobTitle().isEmpty()) {

                    contentCell.addElement(contentWithImageAndTitle(R.drawable.work_white,
                            ResumeSettingsPreferences.getExperience(context)));
                    for (int i = 0; i < userDetailsModel.getWorkExperienceModelArrayList().size(); i++) {
                        String companyName = userDetailsModel.getWorkExperienceModelArrayList().get(i).getCompanyName();
                        String jobTitle = userDetailsModel.getWorkExperienceModelArrayList().get(i).getJobTitle();
                        String date = userDetailsModel.getWorkExperienceModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                                userDetailsModel.getWorkExperienceModelArrayList().get(i).getEndDate();
                        String summary = userDetailsModel.getWorkExperienceModelArrayList().get(i).getSummary();

                        contentCell.addElement(contentWithDateTitleAndDescription(
                                date, companyName, jobTitle, summary
                        ));
                    }

                    contentCell.addElement(new Paragraph("\n"));
//                    }
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }


            /** PROJECT Row START  */
            try {
                if (userDetailsModel.getProjectModelArrayList().size() > 0) {

//                    if (!userDetailsModel.getProjectModelArrayList().get(0).getCompanyName().isEmpty() &&
//                            !userDetailsModel.getProjectModelArrayList().get(0).getProjectTitle().isEmpty()) {
                    contentCell.addElement(contentWithImageAndTitle(R.drawable.project_white,
                            ResumeSettingsPreferences.getProjects(context)));
                    for (int i = 0; i < userDetailsModel.getProjectModelArrayList().size(); i++) {
                        String companyName = userDetailsModel.getProjectModelArrayList().get(i).getCompanyName();
                        String projectTitle = userDetailsModel.getProjectModelArrayList().get(i).getProjectTitle();
                        String date = userDetailsModel.getProjectModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                                userDetailsModel.getProjectModelArrayList().get(i).getEndDate();
                        String summary = userDetailsModel.getProjectModelArrayList().get(i).getSummary();

                        contentCell.addElement(contentWithDateTitleAndDescription(
                                date, companyName, projectTitle, summary
                        ));
                    }
                    contentCell.addElement(new Paragraph("\n"));

//                    }

                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            additionalInfoTask(titleFontLeftMedium, titleFontLeftSmall, contentCell);

            /** Footer Cell*/
            PdfPCell footerCell = new PdfPCell(new Phrase());
            footerCell.setBorder(Rectangle.NO_BORDER);
            footerCell.setPadding(10);
            footerCell.setFixedHeight(50);
            footerCell.setBackgroundColor(baseColor);
            if (!userDetailsModel.getOtherModel().getPersonalWebsite().isEmpty()) {

                Paragraph paragraph = new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getPersonalWebsite(), websiteFont));
                paragraph.setAlignment(Element.ALIGN_CENTER);
                footerCell.addElement(paragraph);

            }

            /** Footer Blank Spacing */
            PdfPCell pdfPCell = new PdfPCell();
            pdfPCell.setBorder(Rectangle.NO_BORDER);
            pdfPCell.setPadding(2);
            pdfPCell.setFixedHeight(10);
            pdfPCell.setBackgroundColor(backgroundColor);

            mainTable.addCell(aboutCell);
            mainTable.addCell(contentCell);
            mainTable.addCell(footerCell);
            mainTable.addCell(pdfPCell);

            /**TODO Dynamic table height*/
            mainTable.setTotalWidth(PageConstants.templateWidth2);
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

        } catch (DocumentException e) {
            e.printStackTrace();
            AppUtils.showToastFromBackgroundThread(e, context);
            AppUtils.reportFirebaseCrash(e);
        } finally {
            if (doc != null) doc.close();
        }
    }

    /**
     * About cell task
     */
    private void aboutCellTask(PdfPCell aboutCell, Font nameFont, Font aboutFont, Font descriptionContentFont) {
        Paragraph nameParagraph = new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getAboutModel().getName() + " " +
                userDetailsModel.getAboutModel().getLastName(), nameFont));
        nameParagraph.setAlignment(Element.ALIGN_CENTER);
        nameParagraph.setSpacingBefore(10);
        nameParagraph.setSpacingAfter(10);
        aboutCell.addElement(nameParagraph);

        PdfPTable pdfPTable = new PdfPTable(1);
        pdfPTable.setWidthPercentage(60);
        pdfPTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);



        if (!userDetailsModel.getAboutModel().getAboutYourself().trim().isEmpty()) {
            PdfPCell aboutMeDescCell = new PdfPCell();
            aboutMeDescCell.setBorderColor(baseColor);
            aboutMeDescCell.setPaddingLeft(20);
            aboutMeDescCell.setPaddingRight(20);
            aboutMeDescCell.setPaddingBottom(20);
            Paragraph aboutTitleParagraph = new Paragraph(CvUtils.getFromFontSelector(ResumeSettingsPreferences.getAboutMe(context), aboutFont));
            aboutTitleParagraph.setAlignment(Element.ALIGN_CENTER);

            Paragraph aboutDescParagraph = new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getAboutModel().getAboutYourself(), descriptionContentFont));
            aboutDescParagraph.setAlignment(Element.ALIGN_CENTER);
            aboutDescParagraph.setSpacingBefore(10);
            aboutDescParagraph.setSpacingAfter(10);

            aboutMeDescCell.addElement(aboutTitleParagraph);
            aboutMeDescCell.addElement(aboutDescParagraph);
            pdfPTable.addCell(aboutMeDescCell);
        }

        aboutCell.addElement(pdfPTable);
    }


    private void additionalInfoTask(Font titleFontLeftMedium, Font titleFontLeftSmall, PdfPCell titleCell) {

        if (!CheckUtils.ifOtherInfoNotEmpty(userDetailsModel.getOtherModel())) return;

        /**
         * Header highlighted cell
         * */
        try {
            titleCell.addElement(contentWithImageAndTitle(R.drawable.others,
                    ResumeSettingsPreferences.getOtherInfo(context)));

        } catch (IOException | BadElementException e) {
            e.printStackTrace();
        }

        PdfPTable pdfPTable = new PdfPTable(1);
        pdfPTable.setWidthPercentage(100);
        pdfPTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell infoCell = new PdfPCell();
        infoCell.setBorder(Rectangle.NO_BORDER);
        infoCell.setPaddingRight(50);

        float relativeWidth[] = { 1, 1,(float) 0.6};
        PdfPTable additionalInfo = new PdfPTable(relativeWidth);
        additionalInfo.setWidthPercentage(100);
        additionalInfo.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell blankCell = new PdfPCell();
        blankCell.setBorder(Rectangle.NO_BORDER);

        PdfPCell leftCell = new PdfPCell();
        leftCell.setPaddingRight(10);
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


        /** OTHERS */
        if (!userDetailsModel.getOtherModel().getOther().isEmpty()) {
            rightCell.addElement(new Paragraph(
                    ResumeSettingsPreferences.getOthers(context), titleFontLeftMedium));
            rightCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getOther(),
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


        /** References */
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

        additionalInfo.addCell(blankCell);
        additionalInfo.addCell(leftCell);
        additionalInfo.addCell(rightCell);
        infoCell.addElement(additionalInfo);

        pdfPTable.addCell(infoCell);
        titleCell.addElement(pdfPTable);

    }


    private void contactMeTask(PdfPCell titleCell) throws IOException, BadElementException {
        /**
         * Contact Me Starts
         * */

        String address = userDetailsModel.getAboutModel().getStreetAddress() + "\n" +
                userDetailsModel.getAboutModel().getCity() + "," +
                userDetailsModel.getAboutModel().getCountry();

        float relativeWidthContactMe[] = {5,1};
        PdfPTable contactMeTable = new PdfPTable(relativeWidthContactMe);
        contactMeTable.setWidthPercentage(100);
        contactMeTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        /** Single Cell*/
        PdfPCell singleCell = new PdfPCell();
        singleCell.setBorder(Rectangle.NO_BORDER);
        singleCell.setColspan(2);

        if (!userDetailsModel.getAboutModel().getPhone().isEmpty()) {
            singleCell.addElement(cellContactMeWithImageAndText(R.drawable.phone_white,
                    userDetailsModel.getAboutModel().getPhone()));
        }

        if (!userDetailsModel.getAboutModel().getEmail().isEmpty()) {
            singleCell.addElement(cellContactMeWithImageAndText(R.drawable.email_64_white,
                    userDetailsModel.getAboutModel().getEmail()));
        }

        if (!userDetailsModel.getAboutModel().getStreetAddress().isEmpty()) {
            singleCell.addElement(cellContactMeWithImageAndText(R.drawable.location_2_white,
                    address));
        }

        contactMeTable.addCell(singleCell);
        titleCell.addElement(contactMeTable);
        titleCell.addElement(new Paragraph("\n\n"));

    }


    private void socialMediaTask(PdfPCell titleCell) throws IOException, BadElementException {
        /**
         * Contact Me Starts
         * */

        float relativeWidthSocialProfile[] = {5,1};
        PdfPTable socialProfileTable = new PdfPTable(relativeWidthSocialProfile);
        socialProfileTable.setWidthPercentage(100);
        socialProfileTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);


        /** Single Cell*/
        PdfPCell singleCell = new PdfPCell();
        singleCell.setBorder(Rectangle.NO_BORDER);
        singleCell.setColspan(2);

        if (!userDetailsModel.getOtherModel().getLinkedInProfile().isEmpty()) {
            singleCell.addElement(cellContactMeWithImageAndText(R.drawable.linkedin_white,
                    userDetailsModel.getOtherModel().getLinkedInProfile()));
        }

        if (!userDetailsModel.getOtherModel().getFacebookProfile().isEmpty()) {
            singleCell.addElement(cellContactMeWithImageAndText(R.drawable.facebook_white,
                    userDetailsModel.getOtherModel().getFacebookProfile()));
        }


        if (!userDetailsModel.getOtherModel().getTwitterProfile().isEmpty()) {
            singleCell.addElement(cellContactMeWithImageAndText(R.drawable.twitter_white,
                    userDetailsModel.getOtherModel().getTwitterProfile()));
        }

        socialProfileTable.addCell(singleCell);
        titleCell.addElement(socialProfileTable);
        titleCell.addElement(new Paragraph("\n\n"));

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


    private Image getProfileBitmapImage() throws IOException, BadElementException {

        /** ADD IMAGE USING URI*/
        String profileUri = userDetailsModel.getAboutModel().getUserProfilePicUri();
        if (!profileUri.isEmpty()) {
            Image image = CvUtils.getImageFromUri(context, profileUri, 500, 500, 250);
            image.setAlignment(Element.ALIGN_CENTER);
            return image;
        } else {
            /** IF EMPTY URI*/
            Image image = CvUtils.getDefaultImageIfEmptyUri(context, 500, 500, 250);
            return image;
        }

    }


    private PdfPTable cellContactMeWithImageAndText(int drawableId, String text) throws IOException, BadElementException {


        Font font = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.WHITE);

        float relativeWidth[] = {5,1};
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
        Paragraph paragraph = new Paragraph(CvUtils.getFromFontSelector(text, font));
        textCell.addElement(paragraph);

        table.addCell(iconCell);
        table.addCell(textCell);
        return table;
    }

    public static Bitmap tintBitmap(Bitmap bitmap, int color) {
        Paint paint = new Paint();
        paint.setColorFilter(new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN));
        Bitmap bitmapResult = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapResult);
        canvas.drawBitmap(bitmap, 0, 0, paint);
        return bitmapResult;
    }


    private PdfPTable contentWithImageAndTitle(int drawableId, String title) throws IOException, BadElementException {

        Font font = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title + 3, Font.BOLD, BaseColor.DARK_GRAY);

        float relativeWidth[] = {8,1};
        PdfPTable table = new PdfPTable(relativeWidth);
        table.setWidthPercentage(100);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell iconCell = new PdfPCell();
        iconCell.setBorder(Rectangle.NO_BORDER);
        iconCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        iconCell.setPaddingRight(15);
        iconCell.addElement(getBitmapImageContentTitle(drawableId));
        iconCell.setPaddingBottom(5);

        PdfPCell textCell = new PdfPCell();
        textCell.setBorder(Rectangle.NO_BORDER);
        textCell.setVerticalAlignment(Element.ALIGN_LEFT);
        Paragraph paragraph = new Paragraph(CvUtils.getFromFontSelector(title, font));
        textCell.addElement(paragraph);
        textCell.setPaddingBottom(15);

        PdfPCell lineSeparatorCell = new PdfPCell();
        lineSeparatorCell.setBorder(Rectangle.NO_BORDER);
        lineSeparatorCell.setColspan(2);
        lineSeparatorCell.addElement(horizontalLineSeparator());

        table.addCell(iconCell);
        table.addCell(textCell);
        table.addCell(lineSeparatorCell);
        return table;

    }


    private PdfPTable contentWithDateTitleAndDescription(String date, String companyName, String position, String description) throws IOException, BadElementException {

        Font dateFont = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.BOLD, baseColor);

        Font titleFont = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_sub_title + 2, Font.BOLD, BaseColor.DARK_GRAY);

        Font descriptionFont = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.DARK_GRAY);

        float relativeWidth[] = {7,3};
        PdfPTable table = new PdfPTable(relativeWidth);
        table.setWidthPercentage(100);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell dateCell = new PdfPCell();
        dateCell.setBorder(Rectangle.NO_BORDER);
        /** // When using row_span this issue will occurs::
         * com.itextpdf.text.DocumentException: java.lang.NullPointerException:
         * Attempt to read from field 'float com.itextpdf.text.pdf.ColumnText.maxY' on a null object reference
         * */
//        dateCell.setRowspan(2);
        dateCell.setVerticalAlignment(Element.ALIGN_LEFT);
        dateCell.setPaddingTop(7);
        if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
        Paragraph dateParagraph = new Paragraph(CvUtils.getFromFontSelector(date, dateFont));
        dateCell.addElement(dateParagraph);

        PdfPCell dateCellEmpty = new PdfPCell();
        dateCellEmpty.setBorder(Rectangle.NO_BORDER);

        PdfPCell titleCell = new PdfPCell();
        titleCell.setBorder(Rectangle.NO_BORDER);
        titleCell.setVerticalAlignment(Element.ALIGN_LEFT);
        Paragraph titleParagraph = new Paragraph(CvUtils.getFromFontSelector(companyName + ResumeUtils.getTitleSeparator(context) + position, titleFont));
        titleCell.addElement(titleParagraph);
        titleCell.setPaddingLeft(20);

        PdfPCell descriptionCell = new PdfPCell();
        descriptionCell.setBorder(Rectangle.NO_BORDER);
        descriptionCell.setVerticalAlignment(Element.ALIGN_LEFT);
        Paragraph descriptionParagraph = new Paragraph(CvUtils.getFromFontSelector(description, descriptionFont));
        descriptionCell.addElement(descriptionParagraph);
        descriptionCell.setPaddingLeft(20);

        table.addCell(dateCell);
        table.addCell(titleCell);
        table.addCell(dateCellEmpty);
        table.addCell(descriptionCell);
        return table;

    }


    private Image getBitmapImageContentTitle(int drawableId) throws IOException, BadElementException {

        Bitmap bitmap = BitmapFactory.decodeResource(context.getResources(), drawableId);
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap = tintBitmap(bitmap, Color.parseColor("#444444"));
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        byte[] twitterByteArray = stream.toByteArray();
        Image image = Image.getInstance(twitterByteArray);
        image.setSpacingBefore(3);
        image.setWidthPercentage(55);

        return image;

    }

    /**
     * Dotted line saperator main bold task
     */
    private LineSeparator horizontalLineSeparator() {

        LineSeparator dottedLine = new LineSeparator();
        dottedLine.setLineColor(baseColor);
        dottedLine.setLineWidth(2);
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
