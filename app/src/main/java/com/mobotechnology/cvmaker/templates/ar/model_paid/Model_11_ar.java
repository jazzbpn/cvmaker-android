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
public class Model_11_ar {

    private float font_size_name = FontConstants.FONT_SIZE_NAME + 2;
    private float font_size_description = FontConstants.FONT_SIZE_DESCRIPTION + 2;
    private float font_size_title = FontConstants.FONT_SIZE_TITLE;
    private float font_size_sub_title = FontConstants.FONT_SIZE_SUB_TITLE + 2;
    private float font_size_profession = FontConstants.FONT_SIZE_PROFESSION + 6;

    private UserDetailsModel userDetailsModel;
    private FileOutputStream fileOutputStream;
    private Context context;
    private String baseColorString = "";
    private BaseColor baseColor;

    private BaseColor leftSideBgColor = new BaseColor(227, 214, 204);
    private BaseColor rightSideBgColor = new BaseColor(240, 240, 240);

    private String selectedFontName = "";

    public Model_11_ar(UserDetailsModel userDetailsModel, FileOutputStream fileOutputStream, Context context, String baseColorString) {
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
            baseColorString = "#444444";
            baseColor = new BaseColor(49, 49, 49);
        } else {
            baseColor = new BaseColor(Color.parseColor(baseColorString));
        }


        Document doc = null;
        try {

            settingUpFontSizeAccToPrefs();
            selectedFontName = UnicodeUtils.getFontName(context);


            Font nameFont = FontFactory.getFont(selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_name, Font.BOLD, BaseColor.WHITE);
            Font professionFont = FontFactory.getFont(selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_profession, Font.BOLD, BaseColor.WHITE);

            Font titleFontLeftMedium = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title + 3, Font.BOLD, BaseColor.DARK_GRAY);
            Font titleFontLeftSmall = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.DARK_GRAY);
            Font descriptionContentFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.BLACK);

            float relativeWidth[] = {14,7, 0.3f};

            /** Parent table MAIN ------------------------------------------*/
            PdfPTable parentTable = new PdfPTable(1);
            parentTable.setWidthPercentage(100);
            parentTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

            /** Header cell*/
            PdfPCell headerCell = new PdfPHeaderCell();
            headerCell.setBorder(Rectangle.NO_BORDER);
            int cellFixedHeight = 180;
            headerCell.setFixedHeight(cellFixedHeight);
            headerCell.setPadding(0); /** Remove extra boarder spacing*/
            headerCell.setBackgroundColor(baseColor);

            /** Divide HeaderCell -------------------------------------------*/
            PdfPTable headerDivisionTable = new PdfPTable(relativeWidth);
            headerDivisionTable.setWidthPercentage(100);
            headerDivisionTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

            /** Empty Cell*/
            PdfPCell emptyCell = new PdfPHeaderCell();
            emptyCell.setBorder(Rectangle.NO_BORDER);
            emptyCell.setBackgroundColor(baseColor);

            /** Image Cell*/
            PdfPCell imageCell = new PdfPHeaderCell();
            imageCell.setBorder(Rectangle.NO_BORDER);
            imageCell.setFixedHeight(cellFixedHeight);
            imageCell.setBackgroundColor(leftSideBgColor);

            /** Profile Bitmap Image*/
            int contentPaddingLeft = 40;
            int leftCellPadding = 30;
            try {
                imageCell.addElement(getProfileBitmapImage());
                imageCell.setPadding(leftCellPadding);
            } catch (IOException e) {
                e.printStackTrace();
            }

            /** Name and Profession Cell*/
            PdfPCell nameCell = new PdfPHeaderCell();
            nameCell.setBorder(Rectangle.NO_BORDER);
            nameCell.setBackgroundColor(baseColor);
            nameCell.setPaddingRight(contentPaddingLeft);
            nameCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

            /** Add Name And Profession to name cell*/
            nameCell.addElement(getFullName(nameFont));
            nameCell.addElement(getProfessionName(professionFont));


            /** Add division cells*/
            headerDivisionTable.addCell(emptyCell);
            headerDivisionTable.addCell(imageCell);
            headerDivisionTable.addCell(nameCell);

            /** Add table on header*/
            headerCell.addElement(headerDivisionTable);

            /** Content cell*/
            PdfPCell contentCell = new PdfPCell();
            contentCell.setBorder(Rectangle.NO_BORDER);
            contentCell.setPadding(0);
            contentCell.setBackgroundColor(rightSideBgColor);

            /** Divide ContentCell ------------------------------------------*/
            PdfPTable ContentDivisionTable = new PdfPTable(relativeWidth);
            ContentDivisionTable.setWidthPercentage(100);
            ContentDivisionTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

            /** Empty Cell*/
            PdfPCell emptyCellContent = new PdfPHeaderCell();
            emptyCellContent.setBorder(Rectangle.NO_BORDER);
            emptyCellContent.setBackgroundColor(rightSideBgColor);

            /** Left Cell*/
            PdfPCell leftCell = new PdfPHeaderCell();
            leftCell.setBorder(Rectangle.NO_BORDER);
            leftCell.setPaddingRight(20);
            leftCell.setPaddingLeft(5);
            leftCell.setBackgroundColor(leftSideBgColor);

            try {
                contactMeTask(titleFontLeftMedium, leftCell);
                socialMediaTask(titleFontLeftMedium, leftCell);
                getAdditionalInfo(titleFontLeftMedium, titleFontLeftSmall, leftCell);
            } catch (IOException e) {
                e.printStackTrace();
            }

            /** Right Cell*/
            PdfPCell rightCell = new PdfPHeaderCell();
            rightCell.setBorder(Rectangle.NO_BORDER);
            rightCell.setBackgroundColor(rightSideBgColor);
            rightCell.setPaddingLeft(10);
            rightCell.setPaddingTop(15);

            try {

                /** TODO MySummary*/
                if (!userDetailsModel.getAboutModel().getAboutYourself().isEmpty()) {

                    rightCell.addElement(contentWithImageAndTitle(R.drawable.about_black_128,
                            ResumeSettingsPreferences.getAboutMe(context)));
                    rightCell.addElement(aboutMeContent(userDetailsModel.getAboutModel().getAboutYourself()));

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

                    rightCell.addElement(contentWithImageAndTitle(R.drawable.work_black,
                            ResumeSettingsPreferences.getExperience(context)));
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

                    rightCell.addElement(contentWithImageAndTitle(R.drawable.education_black,
                            ResumeSettingsPreferences.getEducation(context)));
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
                    rightCell.addElement(contentWithImageAndTitle(R.drawable.project_black,
                            ResumeSettingsPreferences.getProjects(context)));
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

            } catch (IOException e) {
                e.printStackTrace();
            }


            /** Add content division cells*/
            ContentDivisionTable.addCell(emptyCellContent);
            ContentDivisionTable.addCell(leftCell);
            ContentDivisionTable.addCell(rightCell);

            /** Add table on Content*/
            contentCell.addElement(ContentDivisionTable);


            /** Add header and Content cell*/
            parentTable.addCell(headerCell);
            parentTable.addCell(contentCell);

            /**TODO Dynamic table height*/
            parentTable.setTotalWidth(PageConstants.templateWidth);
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

    private Image getProfileBitmapImage() throws IOException, BadElementException {

        /** ADD IMAGE USING URI*/
        String profileUri = userDetailsModel.getAboutModel().getUserProfilePicUri();
        if (!profileUri.isEmpty()) {
            return fitPhoto(CvUtils.getImageFromUri(context, profileUri, 500, 500, 250));
        } else {
            /** IF EMPTY URI*/
            return fitPhoto(CvUtils.getDefaultImageIfEmptyUri(context, 500, 500, 250));
        }

    }

    @NonNull
    private Paragraph getFullName(Font nameFont) {

        Phrase nPhrase = CvUtils.getFromFontSelector(userDetailsModel.getAboutModel().getName().toUpperCase() + " " +
                userDetailsModel.getAboutModel().getLastName().toUpperCase(), nameFont);
        return new Paragraph(nPhrase);

    }

    @NonNull
    private Paragraph getProfessionName(Font professionFont) {

        Phrase ph = CvUtils.getFromFontSelector(userDetailsModel.getAboutModel().getProfession(), professionFont);
        Paragraph professionParagraph = new Paragraph(ph);
        professionParagraph.setExtraParagraphSpace(15);
        professionParagraph.setSpacingAfter(10);
        return professionParagraph;
    }

    private PdfPCell contactMeTask(Font titleFontLeftMedium, PdfPCell pdfPCell) throws IOException, BadElementException {
        /**
         * Contact Me Starts
         * */

        pdfPCell.setPaddingTop(15);
        Paragraph contactMeParagraph = new Paragraph(CvUtils.getFromFontSelector(ResumeSettingsPreferences.getContactMe(context), titleFontLeftMedium));
        contactMeParagraph.setSpacingAfter(10);
        pdfPCell.addElement(contactMeParagraph);
        pdfPCell.addElement(lineSeparator());

        String address = userDetailsModel.getAboutModel().getStreetAddress() + "\n" +
                userDetailsModel.getAboutModel().getCity() + "," +
                userDetailsModel.getAboutModel().getCountry();

        float relativeWidthSocialProfile[] = {5,1};
        PdfPTable infoTable = new PdfPTable(relativeWidthSocialProfile);
        infoTable.setWidthPercentage(100);
        infoTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        /** Single Cell*/
        PdfPCell singleCell = new PdfPCell();
        singleCell.setBorder(Rectangle.NO_BORDER);
        singleCell.setColspan(2);

        if (!userDetailsModel.getAboutModel().getPhone().isEmpty()) {
            singleCell.addElement(cellContactMeWithImageAndText(R.drawable.phone_black,
                    userDetailsModel.getAboutModel().getPhone()));
        }

        if (!userDetailsModel.getAboutModel().getEmail().isEmpty()) {
            singleCell.addElement(cellContactMeWithImageAndText(R.drawable.email_64_black,
                    userDetailsModel.getAboutModel().getEmail()));
        }

        if (!userDetailsModel.getAboutModel().getStreetAddress().isEmpty()) {
            singleCell.addElement(cellContactMeWithImageAndText(R.drawable.location_2_black,
                    address));
        }

        if (!userDetailsModel.getOtherModel().getLinkedInProfile().isEmpty()) {
            singleCell.addElement(cellContactMeWithImageAndText(R.drawable.website_black,
                    userDetailsModel.getOtherModel().getPersonalWebsite()));
        }

        infoTable.addCell(singleCell);
        pdfPCell.addElement(infoTable);
        pdfPCell.addElement(new Paragraph("\n\n"));
        return pdfPCell;

    }


    private void socialMediaTask(Font titleFontLeftMedium, PdfPCell pdfPCell) throws IOException, BadElementException {
        /**
         * Contact Me Starts
         * */

        if (CheckUtils.ifSocialProfileNotEmpty(userDetailsModel.getOtherModel())) {

            Paragraph contactMeParagraph = new Paragraph(CvUtils.getFromFontSelector(ResumeSettingsPreferences.getSocialProfile(context), titleFontLeftMedium));
            contactMeParagraph.setSpacingAfter(10);
            pdfPCell.addElement(contactMeParagraph);
            pdfPCell.addElement(lineSeparator());

            float relativeWidthSocialProfile[] = { 5, 1};
            PdfPTable infoTable = new PdfPTable(relativeWidthSocialProfile);
            infoTable.setWidthPercentage(100);
            infoTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

            /** Single Cell*/
            PdfPCell singleCell = new PdfPCell();
            singleCell.setBorder(Rectangle.NO_BORDER);
            singleCell.setColspan(2);

            if (!userDetailsModel.getOtherModel().getLinkedInProfile().isEmpty()) {
                singleCell.addElement(cellContactMeWithImageAndText(R.drawable.linkedin_black,
                        userDetailsModel.getOtherModel().getLinkedInProfile()));
            }

            if (!userDetailsModel.getOtherModel().getFacebookProfile().isEmpty()) {
                singleCell.addElement(cellContactMeWithImageAndText(R.drawable.facebook_black,
                        userDetailsModel.getOtherModel().getFacebookProfile()));
            }

            if (!userDetailsModel.getOtherModel().getTwitterProfile().isEmpty()) {
                singleCell.addElement(cellContactMeWithImageAndText(R.drawable.twitter_black,
                        userDetailsModel.getOtherModel().getTwitterProfile()));
            }

            infoTable.addCell(singleCell);
            pdfPCell.addElement(infoTable);
            pdfPCell.addElement(new Paragraph("\n\n"));

        }
    }

    private PdfPCell getAdditionalInfo(Font titleFontLeftMedium, Font titleFontLeftSmall, PdfPCell titleCell) {

        if (!CheckUtils.ifOtherInfoNotEmpty(userDetailsModel.getOtherModel()))
            return titleCell;

        Paragraph additionalinfo = new Paragraph(
                CvUtils.getFromFontSelector(ResumeSettingsPreferences.getOtherInfo(context), titleFontLeftMedium));
        additionalinfo.setSpacingAfter(10);
        titleCell.addElement(additionalinfo);
        titleCell.addElement(lineSeparator());


        /** SKILLS*/
        if (!userDetailsModel.getOtherModel().getSkills().isEmpty()) {
            Paragraph skillsParagraph = new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getSkills(context), titleFontLeftMedium));
            titleCell.addElement(skillsParagraph);
            Paragraph skillsList = new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getSkills(),
                    titleFontLeftSmall));
            titleCell.addElement(skillsList);
            titleCell.addElement(new Paragraph("\n\n"));
        }

        /** Awards */
        if (!userDetailsModel.getOtherModel().getAwards().isEmpty()) {
            titleCell.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getAwards(context), titleFontLeftMedium)));
            titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getAwards(),
                    titleFontLeftSmall)));
            titleCell.addElement(new Paragraph("\n\n"));
        }


        /** LANGUAGES*/
        if (!userDetailsModel.getOtherModel().getLanguage().trim().isEmpty()) {
            titleCell.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getLanguage(context), titleFontLeftMedium)));
            titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getLanguage(),
                    titleFontLeftSmall)));
            titleCell.addElement(new Paragraph("\n\n"));
        }


        /** INTEREST */
        if (!userDetailsModel.getOtherModel().getInterest().trim().isEmpty()) {
            titleCell.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getInterest(context), titleFontLeftMedium)));
            titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getInterest(),
                    titleFontLeftSmall)));
            titleCell.addElement(new Paragraph("\n\n"));
        }


        /** OTHERS */
        if (!userDetailsModel.getOtherModel().getOther().isEmpty()) {
            titleCell.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getOthers(context), titleFontLeftMedium)));
            titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getOther(),
                    titleFontLeftSmall)));
            titleCell.addElement(new Paragraph("\n\n"));
        }

        /** REFERENCES */
        if (!userDetailsModel.getOtherModel().getReferences().isEmpty()) {
            titleCell.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getReference(context), titleFontLeftMedium)));
            titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getReferences(),
                    titleFontLeftSmall)));
            titleCell.addElement(new Paragraph("\n\n"));
        }
        return titleCell;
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


    private PdfPTable cellContactMeWithImageAndText(int drawableId, String text) throws IOException, BadElementException {


        Font font = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.DARK_GRAY);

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
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title + 5, Font.BOLD, baseColor);

        float relativeWidth[] = {7, 2};
        PdfPTable table = new PdfPTable(relativeWidth);
        table.setWidthPercentage(100);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell iconCell = new PdfPCell();
        iconCell.setBorder(Rectangle.NO_BORDER);
        iconCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        iconCell.setPaddingRight(25);
        iconCell.setPaddingLeft(-10);
        iconCell.addElement(getBitmapImageContentTitle(drawableId));

        PdfPCell textCell = new PdfPCell();
        textCell.setBorder(Rectangle.NO_BORDER);
        textCell.setVerticalAlignment(Element.ALIGN_LEFT);
        Phrase ph = CvUtils.getFromFontSelector(title, font);
        Paragraph paragraph = new Paragraph(ph);
        textCell.addElement(paragraph);
        textCell.setPaddingBottom(15);
//        textCell.setPaddingTop(20);

        table.addCell(iconCell);
        table.addCell(textCell);
        return table;

    }


    private PdfPTable contentWithDateTitleAndDescription(String date, String companyName, String position, String description) throws IOException, BadElementException {

        Font dateFont = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description - 2, Font.BOLD, BaseColor.DARK_GRAY);

        Font titleFont = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_sub_title, Font.BOLD, BaseColor.DARK_GRAY);

        Font descriptionFont = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.DARK_GRAY);

        float relativeWidth[] = {7, 2};
        PdfPTable table = new PdfPTable(relativeWidth);
        table.setWidthPercentage(100);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell dateCell = new PdfPCell();
        dateCell.setBorder(Rectangle.NO_BORDER);
        dateCell.setPaddingRight(15);
        dateCell.setVerticalAlignment(Element.ALIGN_CENTER);
        dateCell.setPaddingTop(7);
        if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
        Paragraph dateParagraph = new Paragraph(CvUtils.getFromFontSelector(date, dateFont));
        dateCell.addElement(dateParagraph);

        PdfPCell emptyCell = new PdfPCell();
        emptyCell.setBorder(Rectangle.NO_BORDER);

        PdfPCell titleCell = new PdfPCell();
        titleCell.setBorder(Rectangle.NO_BORDER);
        titleCell.setVerticalAlignment(Element.ALIGN_LEFT);
        Paragraph titleParagraph = new Paragraph(CvUtils.getFromFontSelector(companyName + ResumeUtils.getTitleSeparator(context) + position, titleFont));
        titleCell.addElement(titleParagraph);

        PdfPCell descriptionCell = new PdfPCell();
        descriptionCell.setBorder(Rectangle.NO_BORDER);
        descriptionCell.setVerticalAlignment(Element.ALIGN_LEFT);
        Paragraph descriptionParagraph = new Paragraph(CvUtils.getFromFontSelector(description, descriptionFont));
        descriptionCell.addElement(descriptionParagraph);
        descriptionCell.setPaddingBottom(15);

        table.addCell(dateCell);
        table.addCell(titleCell);
        table.addCell(emptyCell);
        table.addCell(descriptionCell);
        return table;

    }


    private PdfPTable aboutMeContent(String description) throws IOException, BadElementException {

        Font descriptionFont = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.DARK_GRAY);

        float relativeWidth[] = {7, 2};
        PdfPTable table = new PdfPTable(relativeWidth);
        table.setWidthPercentage(100);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell dateCell = new PdfPCell();
        dateCell.setBorder(Rectangle.NO_BORDER);

        PdfPCell descriptionCell = new PdfPCell();
        descriptionCell.setBorder(Rectangle.NO_BORDER);
        descriptionCell.setVerticalAlignment(Element.ALIGN_LEFT);
        Paragraph descriptionParagraph = new Paragraph(CvUtils.getFromFontSelector(description, descriptionFont));
        descriptionCell.addElement(descriptionParagraph);
        descriptionCell.setPaddingBottom(15);

        table.addCell(dateCell);
        table.addCell(descriptionCell);
        return table;

    }


    private Image getBitmapImageContentTitle(int drawableId) throws IOException, BadElementException {

        Bitmap bitmap = BitmapFactory.decodeResource(context.getResources(), drawableId);
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap = tintBitmap(bitmap, Color.parseColor(baseColorString));
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        byte[] twitterByteArray = stream.toByteArray();
        Image image = Image.getInstance(twitterByteArray);
        image.setSpacingBefore(5);
        image.setWidthPercentage(40);

        return image;

    }

    /**
     * Dotted line saperator main bold task
     */
    private PdfPTable lineSeparator() {

        PdfPTable pdfPTable = new PdfPTable(1);
        pdfPTable.setWidthPercentage(100);
        pdfPTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);
        PdfPCell pdfPCell = new PdfPCell();
        pdfPCell.setPaddingLeft(-5);
        pdfPCell.setBorder(Rectangle.NO_BORDER);

        LineSeparator lineSeparator = new LineSeparator();
        lineSeparator.setLineColor(BaseColor.DARK_GRAY);
        lineSeparator.setLineWidth(2);
        lineSeparator.setAlignment(Element.ALIGN_RIGHT);
        pdfPCell.addElement(lineSeparator);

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


    /** The photo sits in a fixed-height header cell; iText drops an image that does not fit, so size it to the cell. */
    private static Image fitPhoto(Image image) {
        image.scaleToFit(115, 115);
        return image;
    }
}
