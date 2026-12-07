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
public class Model_9_ar {

    private float font_size_name = FontConstants.FONT_SIZE_NAME + 5;
    private float font_size_description = FontConstants.FONT_SIZE_DESCRIPTION + 2;
    private float font_size_title = FontConstants.FONT_SIZE_TITLE + 5;
    private float font_size_sub_title = FontConstants.FONT_SIZE_SUB_TITLE;
    private float font_size_profession = FontConstants.FONT_SIZE_PROFESSION + 5;

    private UserDetailsModel userDetailsModel;
    private FileOutputStream fileOutputStream;
    private Context context;
    private String baseColorString = "";
    private BaseColor baseColor;

    private String selectedFontName = "";


    public Model_9_ar(UserDetailsModel userDetailsModel, FileOutputStream fileOutputStream, Context context, String baseColorString) {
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
            baseColorString = "#ff2d2d";
            baseColor = new BaseColor(255, 45, 45);
        } else {
            baseColor = new BaseColor(Color.parseColor(baseColorString));
        }

        Document doc = null;
        try {

            settingUpFontSizeAccToPrefs();
            selectedFontName = UnicodeUtils.getFontName(context);


            float relativeWidth[] = {7, 4};
            PdfPTable table = new PdfPTable(relativeWidth);
            table.setWidthPercentage(100);
            table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

            Font titleFontLeft = FontFactory.getFont(selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_name, Font.BOLD, BaseColor.WHITE);
            Font titleFontLeftMedium = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title, Font.BOLD, BaseColor.WHITE);
            Font titleFontProfession = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_profession, Font.BOLD, BaseColor.WHITE);
            Font titleFontLeftSmall = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_sub_title, Font.NORMAL, BaseColor.WHITE);
            Font descriptionContentFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.BLACK);


            /** TODO Title Cell*/
            PdfPCell titleCell = new PdfPCell(new Phrase());
            titleCell.setBorder(Rectangle.NO_BORDER);
            titleCell.setPadding(30);
            titleCell.setBackgroundColor(baseColor);

            /** TODO Description Cell*/
            PdfPCell descriptionCell = new PdfPCell(new Phrase());
            descriptionCell.setPaddingBottom(30);
            descriptionCell.setPaddingTop(50);
            descriptionCell.setPaddingRight(30);
            descriptionCell.setPaddingLeft(20);
            descriptionCell.setBorder(Rectangle.NO_BORDER);


            /** Name and Profession Task*/
            nameAndProfessionTask(titleFontLeft, titleFontProfession, titleCell);

            /** Profile Bitmap*/
            titleCell.addElement(getProfileBitmapImage());

            /** Contact me task*/
            contactMeTask(titleFontLeftMedium, titleCell);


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


            table.addCell(titleCell);
            table.addCell(descriptionCell);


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

        } catch (DocumentException | IOException e) {
            e.printStackTrace();
            AppUtils.showToastFromBackgroundThread(e, context);
            AppUtils.reportFirebaseCrash(e);
        } finally {
            if (doc != null)
                doc.close();

        }
    }


    private void additionalInfoTask(Font titleFontLeftMedium, Font titleFontLeftSmall, PdfPCell titleCell) {
        /** Awards */
        if (!userDetailsModel.getOtherModel().getAwards().isEmpty()) {
            titleCell.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getAwards(context), titleFontLeftMedium)));
            titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getAwards(),
                    titleFontLeftSmall)));
            titleCell.addElement(new Paragraph("\n\n"));
        }


        /** SKILLS*/
        if (!userDetailsModel.getOtherModel().getSkills().isEmpty()) {
            titleCell.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getSkills(context), titleFontLeftMedium)));
            titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getSkills(),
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

        /** REFERENCES*/
        if (!userDetailsModel.getOtherModel().getReferences().isEmpty()) {
            titleCell.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getReference(context), titleFontLeftMedium)));
            titleCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getReferences(),
                    titleFontLeftSmall)));
            titleCell.addElement(new Paragraph("\n\n"));
        }
    }


    private void contactMeTask(Font titleFontLeftMedium, PdfPCell titleCell) throws IOException, BadElementException {
        /**
         * Contact Me Starts
         * */

        Paragraph contactMeParagraph = new Paragraph(
                CvUtils.getFromFontSelector(
                        ResumeSettingsPreferences.getContactMe(context), titleFontLeftMedium));
        contactMeParagraph.setSpacingAfter(10);
        contactMeParagraph.setSpacingBefore(10);
        titleCell.addElement(contactMeParagraph);

        String address = userDetailsModel.getAboutModel().getStreetAddress() + "\n" +
                userDetailsModel.getAboutModel().getCity() + "," +
                userDetailsModel.getAboutModel().getCountry();

        float relativeWidthSocialProfile[] = {5, 1};
        PdfPTable socialProfileTable = new PdfPTable(relativeWidthSocialProfile);
        socialProfileTable.setWidthPercentage(100);
        socialProfileTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        /** Single Cell*/
        PdfPCell singleCell = new PdfPCell();
        singleCell.setBorder(Rectangle.NO_BORDER);
        singleCell.setColspan(2);
        singleCell.setPaddingRight(-5);
        singleCell.setPaddingLeft(-10);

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

        socialProfileTable.addCell(singleCell);
        titleCell.addElement(socialProfileTable);
        titleCell.addElement(new Paragraph("\n\n"));

    }


    private void nameAndProfessionTask(Font titleFontLeft, Font titleFontProfession, PdfPCell titleCell) {
        String firstName = userDetailsModel.getAboutModel().getName();
        String lastName = " " + userDetailsModel.getAboutModel().getLastName();

        /** TODO Full Name*/
        Phrase fPhrase = CvUtils.getFromFontSelector(firstName, titleFontLeft);
        Phrase lPhrase = CvUtils.getFromFontSelector(lastName, titleFontLeft);
        Paragraph firstNameParagraph = new Paragraph(fPhrase);
        Paragraph spacing = new Paragraph("\n");
        Paragraph lastNameParagraph = new Paragraph(lPhrase);
//        firstNameParagraph.setAlignment(Element.ALIGN_CENTER);
//        lastNameParagraph.setAlignment(Element.ALIGN_CENTER);
        titleCell.addElement(firstNameParagraph);
        titleCell.addElement(spacing);
        lastNameParagraph.setSpacingBefore(-15);
        titleCell.addElement(lastNameParagraph);

        /** Profession Paragraph */
        Phrase ph = CvUtils.getFromFontSelector(userDetailsModel.getAboutModel().getProfession(), titleFontProfession);
        Paragraph professionParagraph = new Paragraph(ph);
        professionParagraph.setAlignment(Element.ALIGN_LEFT);
        professionParagraph.setSpacingBefore(10);
        professionParagraph.setSpacingAfter(15);
        titleCell.addElement(professionParagraph);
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
            image.setSpacingBefore(10);
            image.setSpacingAfter(10);
            image.setAlignment(Element.ALIGN_CENTER);
            return image;
        } else {
            /** IF EMPTY URI*/
            Image image = CvUtils.getDefaultImageIfEmptyUri(context, 500, 500, 250);
            image.setSpacingBefore(10);
            image.setSpacingAfter(10);
            return image;
        }

    }


    private PdfPTable cellContactMeWithImageAndText(int drawableId, String text) throws IOException, BadElementException {


        Font font = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.WHITE);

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
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title, Font.BOLD, baseColor);

        float relativeWidth[] = {7, 2};
        PdfPTable table = new PdfPTable(relativeWidth);
        table.setWidthPercentage(100);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell iconCell = new PdfPCell();
        iconCell.setBorder(Rectangle.NO_BORDER);
        iconCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        iconCell.setPaddingLeft(15);
        iconCell.addElement(getBitmapImageContentTitle(drawableId));
        iconCell.setPaddingBottom(5);

        PdfPCell textCell = new PdfPCell();
        textCell.setBorder(Rectangle.NO_BORDER);
        textCell.setVerticalAlignment(Element.ALIGN_LEFT);
        Phrase ph = CvUtils.getFromFontSelector(title, font);
        Paragraph paragraph = new Paragraph(ph);
        textCell.addElement(paragraph);
        textCell.setPaddingBottom(15);
        textCell.setPaddingTop(-5);

        table.addCell(iconCell);
        table.addCell(textCell);
        return table;

    }


    private PdfPTable contentWithDateTitleAndDescription(String date, String companyName, String position, String description) throws IOException, BadElementException {

        Font dateFont = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description - 4, Font.BOLD, BaseColor.DARK_GRAY);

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
        dateCell.setVerticalAlignment(Element.ALIGN_LEFT);
        dateCell.setPaddingTop(7);
        if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
        Paragraph dateParagraph = new Paragraph(CvUtils.getFromFontSelector(date, dateFont));
        dateCell.addElement(dateParagraph);

        PdfPCell titleCell = new PdfPCell();
        titleCell.setBorder(Rectangle.NO_BORDER);
        titleCell.setVerticalAlignment(Element.ALIGN_LEFT);
        Paragraph titleParagraph = new Paragraph(CvUtils.getFromFontSelector(companyName + ResumeUtils.getTitleSeparator(context) + position, titleFont));
        titleCell.addElement(titleParagraph);

        PdfPCell emptyCell = new PdfPCell();
        emptyCell.setBorder(Rectangle.NO_BORDER);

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


    private PdfPTable contentWithDescriptionCell(String description) throws IOException, BadElementException {

        Font dateFont = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description - 4, Font.BOLD, BaseColor.DARK_GRAY);

        Font descriptionFont = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.DARK_GRAY);

        float relativeWidth[] = {7, 2};
        PdfPTable table = new PdfPTable(relativeWidth);
        table.setWidthPercentage(100);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell blankCell = new PdfPCell();
        blankCell.setBorder(Rectangle.NO_BORDER);
        blankCell.setVerticalAlignment(Element.ALIGN_LEFT);
        blankCell.setPaddingTop(7);
        Paragraph dateParagraph = new Paragraph("", dateFont);
        blankCell.addElement(dateParagraph);

        PdfPCell descriptionCell = new PdfPCell();
        descriptionCell.setBorder(Rectangle.NO_BORDER);
        descriptionCell.setVerticalAlignment(Element.ALIGN_LEFT);
        Paragraph descriptionParagraph = new Paragraph(CvUtils.getFromFontSelector(description, descriptionFont));
        descriptionCell.addElement(descriptionParagraph);
        descriptionCell.setPaddingBottom(15);

        table.addCell(blankCell);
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
//        image.setSpacingBefore(5);
        image.setWidthPercentage(40);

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
