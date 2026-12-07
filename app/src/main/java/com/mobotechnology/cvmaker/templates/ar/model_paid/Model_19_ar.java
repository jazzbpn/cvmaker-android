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
public class Model_19_ar {

    private float font_size_name = FontConstants.FONT_SIZE_NAME - 6;
    private float font_size_description = FontConstants.FONT_SIZE_DESCRIPTION + 2;
    private float font_size_title = FontConstants.FONT_SIZE_TITLE;
    private float font_size_sub_title = FontConstants.FONT_SIZE_SUB_TITLE;
    private float font_size_profession = FontConstants.FONT_SIZE_PROFESSION + 2;

    private UserDetailsModel userDetailsModel;
    private FileOutputStream fileOutputStream;
    private Context context;
    private String baseColorString = "";
    private BaseColor baseColor;

    private BaseColor leftSideColor = new BaseColor(240, 240, 240);
    private String selectedFontName = "";


    public Model_19_ar(UserDetailsModel userDetailsModel, FileOutputStream fileOutputStream, Context context, String baseColorString) {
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
            baseColorString = "#418c7d";
            baseColor = new BaseColor(65, 140, 125);
        } else {
            baseColor = new BaseColor(Color.parseColor(baseColorString));
        }

        Document doc = null;
        try {

            settingUpFontSizeAccToPrefs();
            selectedFontName = UnicodeUtils.getFontName(context);


            Font nameFont = FontFactory.getFont(selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_name, Font.BOLD, BaseColor.WHITE);
            Font professionFont = FontFactory.getFont(selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_profession, Font.NORMAL, BaseColor.WHITE);
            Font titleFontLeftMedium = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title + 1, Font.BOLD, BaseColor.WHITE);
            Font titleFontLeftSmall = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.WHITE);
            Font descriptionContentFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.BLACK);

            float relativeWidth[] = {4,7};
            PdfPTable table = new PdfPTable(relativeWidth);
            table.setWidthPercentage(100);
            table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

            /** TODO Title Cell*/
            PdfPCell titleCell = new PdfPCell(new Phrase());
            titleCell.setBorder(Rectangle.NO_BORDER);
            titleCell.setBackgroundColor(baseColor);

            /** TODO Description Cell*/
            PdfPCell descriptionCell = new PdfPCell(new Phrase());
            descriptionCell.setPaddingBottom(30);
            descriptionCell.setPaddingTop(50);
            descriptionCell.setPaddingLeft(30);
            descriptionCell.setPaddingRight(20);
            descriptionCell.setBackgroundColor(leftSideColor);
            descriptionCell.setBorder(Rectangle.NO_BORDER);

            /** HeaderCell task*/
            headerCellTask(titleCell, nameFont, professionFont);

            /** Contact me task*/
            contactMeTask(titleCell);

            /** TODO MySummary*/
            /** TODO MySummary*/
            if (!userDetailsModel.getAboutModel().getAboutYourself().isEmpty()) {
                descriptionCell.addElement(contentWithImageAndTitle(R.drawable.summary_white,
                        ResumeSettingsPreferences.getSummary(context)));
                descriptionCell.addElement(contentWithDescriptionCell(userDetailsModel.getAboutModel().getAboutYourself()));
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

                descriptionCell.addElement(contentWithImageAndTitle(R.drawable.education_white,
                        ResumeSettingsPreferences.getEducation(context)));
                for (int i = 0; i < userDetailsModel.getEducationModelArrayList().size(); i++) {
                    String collegeName = userDetailsModel.getEducationModelArrayList().get(i).getCollegeName();
                    String degreeName = userDetailsModel.getEducationModelArrayList().get(i).getDegreeName();
                    String date = userDetailsModel.getEducationModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                            userDetailsModel.getEducationModelArrayList().get(i).getEndDate();
                    String collegeSummary = userDetailsModel.getEducationModelArrayList().get(i).getSummary();

                    descriptionCell.addElement(contentWithDateTitleAndDescription(
                            date, collegeName, degreeName, collegeSummary
                    ));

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

                descriptionCell.addElement(contentWithImageAndTitle(R.drawable.work_white,
                        ResumeSettingsPreferences.getExperience(context)));
                for (int i = 0; i < userDetailsModel.getWorkExperienceModelArrayList().size(); i++) {
                    String companyName = userDetailsModel.getWorkExperienceModelArrayList().get(i).getCompanyName();
                    String jobTitle = userDetailsModel.getWorkExperienceModelArrayList().get(i).getJobTitle();
                    String date = userDetailsModel.getWorkExperienceModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                            userDetailsModel.getWorkExperienceModelArrayList().get(i).getEndDate();
                    String summary = userDetailsModel.getWorkExperienceModelArrayList().get(i).getSummary();

                    descriptionCell.addElement(contentWithDateTitleAndDescription(
                            date, companyName, jobTitle, summary
                    ));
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
                descriptionCell.addElement(contentWithImageAndTitle(R.drawable.project_white,
                        ResumeSettingsPreferences.getProjects(context)));
                for (int i = 0; i < userDetailsModel.getProjectModelArrayList().size(); i++) {
                    String companyName = userDetailsModel.getProjectModelArrayList().get(i).getCompanyName();
                    String projectTitle = userDetailsModel.getProjectModelArrayList().get(i).getProjectTitle();
                    String date = userDetailsModel.getProjectModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                            userDetailsModel.getProjectModelArrayList().get(i).getEndDate();
                    String summary = userDetailsModel.getProjectModelArrayList().get(i).getSummary();

                    descriptionCell.addElement(contentWithDateTitleAndDescription(
                            date, companyName, projectTitle, summary
                    ));
                }
                descriptionCell.addElement(new Paragraph("\n"));

//                }

            }


            /**
             * TODO PROJECT Row END
             * */


            /** Additional Information Task * */
            additionalInfoTask(titleFontLeftMedium, titleFontLeftSmall, titleCell);


            table.addCell(descriptionCell);
            table.addCell(titleCell);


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

        } catch (DocumentException | IOException e) {
            e.printStackTrace();
            AppUtils.showToastFromBackgroundThread(e, context);
            AppUtils.reportFirebaseCrash(e);
        } finally {
            if (doc != null)
                doc.close();

        }
    }

    private void headerCellTask(PdfPCell titleCell, Font nameFont, Font professionFont) {

        /** Profile Bitmap*/
        try {
            PdfPTable pdfPTable = new PdfPTable(1);
            pdfPTable.setWidthPercentage(100);
            pdfPTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

            PdfPCell iconCell = new PdfPCell();
            iconCell.setBorder(Rectangle.NO_BORDER);
            iconCell.setBackgroundColor(baseColor);
            iconCell.setPaddingLeft(50);
            iconCell.setPaddingRight(50);
            iconCell.setPaddingTop(25);
            iconCell.addElement(getProfileBitmapImage());

            PdfPCell textCell = new PdfPCell();
            textCell.setBorder(Rectangle.NO_BORDER);
            textCell.setBackgroundColor(baseColor);
            textCell.setPaddingTop(5);
            textCell.setPaddingLeft(10);
            textCell.setPaddingRight(10);
            textCell.setPaddingBottom(30);
            nameAndProfessionTask(nameFont, textCell, professionFont);

            pdfPTable.addCell(iconCell);
            pdfPTable.addCell(textCell);
            titleCell.addElement(pdfPTable);
        } catch (IOException | BadElementException e) {
            e.printStackTrace();
        }

    }

    private void nameAndProfessionTask(Font titleFontLeft, PdfPCell titleCell, Font professionFont) {
        String fullName = userDetailsModel.getAboutModel().getName() + " " +
                userDetailsModel.getAboutModel().getLastName();

        /** TODO Full Name*/
        Paragraph firstNameParagraph = new Paragraph(CvUtils.getFromFontSelector(fullName, titleFontLeft));
        firstNameParagraph.setAlignment(Element.ALIGN_CENTER);
        titleCell.addElement(firstNameParagraph);

        /** Profession Paragraph */
        Paragraph professionParagraph = new Paragraph(
                CvUtils.getFromFontSelector(userDetailsModel.getAboutModel().getProfession().toUpperCase(), professionFont));
        professionParagraph.setAlignment(Element.ALIGN_CENTER);
        professionParagraph.setPaddingTop(20);
        titleCell.addElement(professionParagraph);
    }


    private void additionalInfoTask(Font titleFontLeftMedium, Font titleFontLeftSmall, PdfPCell titleCell) {


        try {
            PdfPTable pdfPTable = new PdfPTable(1);
            pdfPTable.setWidthPercentage(100);
            pdfPTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

            PdfPCell pdfPCell = new PdfPCell();
            pdfPCell.setBorder(Rectangle.NO_BORDER);
            pdfPCell.setPaddingLeft(20);
            pdfPCell.setPaddingRight(20);
            pdfPCell.setPaddingBottom(25); // todo: Just for signature spacing issue

            /** Awards */
            if (!userDetailsModel.getOtherModel().getAwards().isEmpty()) {
                pdfPCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getAwards(context), titleFontLeftMedium)));
                pdfPCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getAwards(),
                        titleFontLeftSmall)));
                pdfPCell.addElement(CvUtils.createSpacing(-14));
                pdfPCell.addElement(new Paragraph("\n"));
            }


            /** SKILLS*/
            if (!userDetailsModel.getOtherModel().getSkills().isEmpty()) {
                pdfPCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getSkills(context), titleFontLeftMedium)));
                pdfPCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getSkills(),
                        titleFontLeftSmall)));
                pdfPCell.addElement(CvUtils.createSpacing(-14));
                pdfPCell.addElement(new Paragraph("\n"));
            }


            /** LANGUAGES*/
            if (!userDetailsModel.getOtherModel().getLanguage().trim().isEmpty()) {
                pdfPCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getLanguage(context), titleFontLeftMedium)));
                pdfPCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getLanguage(),
                        titleFontLeftSmall)));
                pdfPCell.addElement(CvUtils.createSpacing(-14));
                pdfPCell.addElement(new Paragraph("\n"));
            }


            /** INTEREST */
            if (!userDetailsModel.getOtherModel().getInterest().trim().isEmpty()) {
                pdfPCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getInterest(context), titleFontLeftMedium)));
                pdfPCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getInterest(),
                        titleFontLeftSmall)));
                pdfPCell.addElement(CvUtils.createSpacing(-14));
                pdfPCell.addElement(new Paragraph("\n"));
            }


            /** OTHERS */
            if (!userDetailsModel.getOtherModel().getOther().isEmpty()) {
                pdfPCell.addElement(new Paragraph(
                        CvUtils.getFromFontSelector(ResumeSettingsPreferences.getOthers(context), titleFontLeftMedium)));
                pdfPCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getOther(),
                        titleFontLeftSmall)));
                pdfPCell.addElement(CvUtils.createSpacing(-14));
                pdfPCell.addElement(new Paragraph("\n"));
            }

            /** REFERENCES */
            if (!userDetailsModel.getOtherModel().getReferences().isEmpty()) {
                pdfPCell.addElement(new Paragraph(
                       CvUtils.getFromFontSelector( ResumeSettingsPreferences.getReference(context), titleFontLeftMedium)));
                pdfPCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getReferences(),
                        titleFontLeftSmall)));
                pdfPCell.addElement(CvUtils.createSpacing(-14));
                pdfPCell.addElement(new Paragraph("\n\n"));
            }

            pdfPTable.addCell(pdfPCell);
            titleCell.addElement(pdfPTable);

        } catch (Exception e) {
            e.printStackTrace();
        }


    }


    private void contactMeTask(PdfPCell titleCell) throws IOException, BadElementException {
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
        singleCell.setPaddingLeft(20);
        singleCell.setPaddingRight(20);
        singleCell.setPaddingTop(20);


        String address = userDetailsModel.getAboutModel().getStreetAddress() + "\n" +
                userDetailsModel.getAboutModel().getCity() + "," +
                userDetailsModel.getAboutModel().getCountry();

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

        if (!userDetailsModel.getOtherModel().getPersonalWebsite().isEmpty()) {
            singleCell.addElement(cellContactMeWithImageAndText(R.drawable.website_white,
                    userDetailsModel.getOtherModel().getPersonalWebsite()));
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
            image.setAlignment(Element.ALIGN_CENTER);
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
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title + 1, Font.BOLD, baseColor);

        float relativeWidth[] = {7,1};
        PdfPTable table = new PdfPTable(relativeWidth);
        table.setWidthPercentage(100);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell iconCell = new PdfPCell();
        iconCell.setBorder(Rectangle.NO_BORDER);
        iconCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        iconCell.addElement(getBitmapImageContentTitle(drawableId));
        iconCell.setPaddingBottom(12);

        PdfPCell textCell = new PdfPCell();
        textCell.setBorder(Rectangle.NO_BORDER);
        textCell.setVerticalAlignment(Element.ALIGN_LEFT);
        Paragraph paragraph = new Paragraph(CvUtils.getFromFontSelector(title, font));
        textCell.addElement(paragraph);
        textCell.setPaddingBottom(17);
        textCell.setPaddingRight(-5);

        table.addCell(iconCell);
        table.addCell(textCell);
        return table;

    }


    private PdfPTable contentWithDateTitleAndDescription(String date, String companyName, String position, String description) throws IOException, BadElementException {

        Font dateFont = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description - 2, Font.NORMAL, BaseColor.LIGHT_GRAY);

        Font titleFont = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title - 1, Font.BOLD, BaseColor.DARK_GRAY);

        Font descriptionFont = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.DARK_GRAY);

        Font positionFont = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_sub_title, Font.NORMAL, BaseColor.LIGHT_GRAY);

        float relativeWidth[] = {1};
        PdfPTable table = new PdfPTable(relativeWidth);
        table.setWidthPercentage(100);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell titleCell = new PdfPCell();
        titleCell.setBorder(Rectangle.NO_BORDER);

        float relativeWidth2[] = {1,2};
        PdfPTable pdfPTable = new PdfPTable(relativeWidth2);
        pdfPTable.setWidthPercentage(100);
        pdfPTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        /** Title position adn Date Placements */
        PdfPCell titleAndPositionCell = new PdfPCell();
        titleAndPositionCell.setBorder(Rectangle.NO_BORDER);
        titleAndPositionCell.setVerticalAlignment(Element.ALIGN_LEFT);
        Paragraph titleParagraph = new Paragraph(CvUtils.getFromFontSelector(companyName, titleFont));
        Paragraph positionParagraph = new Paragraph(CvUtils.getFromFontSelector(position, positionFont));
        titleAndPositionCell.addElement(titleParagraph);
        titleAndPositionCell.addElement(positionParagraph);
        titleAndPositionCell.setPaddingRight(0);

        PdfPCell dateCell = new PdfPCell();
        dateCell.setBorder(Rectangle.NO_BORDER);
        dateCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
        Paragraph dateParagraph = new Paragraph(CvUtils.getFromFontSelector(date, dateFont));
        dateParagraph.setAlignment(Element.ALIGN_RIGHT);
        dateCell.addElement(dateParagraph);

        pdfPTable.addCell(titleAndPositionCell);
        pdfPTable.addCell(dateCell);


        titleCell.addElement(pdfPTable);
        PdfPCell descriptionCell = new PdfPCell();
        descriptionCell.setBorder(Rectangle.NO_BORDER);
        descriptionCell.setVerticalAlignment(Element.ALIGN_LEFT);
        Paragraph descriptionParagraph = new Paragraph(CvUtils.getFromFontSelector(description, descriptionFont));
        descriptionCell.addElement(descriptionParagraph);
        descriptionCell.setPaddingBottom(15);

        table.addCell(titleCell);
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
        image.setWidthPercentage(55);

        return image;

    }

    private PdfPTable contentWithDescriptionCell(String description) throws IOException, BadElementException {

        Font descriptionFont = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.DARK_GRAY);

        float relativeWidth[] = {1};
        PdfPTable table = new PdfPTable(relativeWidth);
        table.setWidthPercentage(100);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell descriptionCell = new PdfPCell();
        descriptionCell.setBorder(Rectangle.NO_BORDER);
        descriptionCell.setVerticalAlignment(Element.ALIGN_LEFT);
        Paragraph descriptionParagraph = new Paragraph(CvUtils.getFromFontSelector(description, descriptionFont));
        descriptionCell.addElement(descriptionParagraph);
        descriptionCell.setPaddingBottom(15);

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
