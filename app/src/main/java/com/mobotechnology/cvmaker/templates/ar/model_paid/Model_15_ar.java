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
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.draw.DottedLineSeparator;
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
 * Created by bpn on 12/03/17.
 */
public class Model_15_ar {

    private static final String TAG = Model_15_ar.class.getSimpleName();

    private float font_size_name = FontConstants.FONT_SIZE_NAME - 4;
    private float font_size_description = FontConstants.FONT_SIZE_DESCRIPTION + 2;
    private float font_size_title = FontConstants.FONT_SIZE_TITLE;
    private float font_size_sub_title = FontConstants.FONT_SIZE_SUB_TITLE - 1;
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
    BaseColor backgroundColor = new BaseColor(252, 252, 252);

    public Model_15_ar(UserDetailsModel userDetailsModel, FileOutputStream fileOutputStream, Context context, String baseColorString) {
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
            baseColorString = "#087399";
            baseColor = new BaseColor(8, 115, 153);
        } else {
            baseColor = new BaseColor(Color.parseColor(baseColorString));
        }

        Document doc = null;
        try {

            settingUpFontSizeAccToPrefs();
            selectedFontName = UnicodeUtils.getFontName(context);


            Font nameFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_name, Font.BOLD, baseColor);
            Font nameFontColored = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_name, Font.BOLD, BaseColor.DARK_GRAY);
            Font professionFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title + 1, Font.BOLD, BaseColor.DARK_GRAY);
            Font professionFontColored = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title + 1, Font.BOLD, backgroundColor);
            Font descriptionContentFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.BLACK);

            float relativeWidth[] = {5,2};

            /** TODO Main Table */
            PdfPTable mainTable = new PdfPTable(relativeWidth);
            mainTable.setWidthPercentage(100);
            mainTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

            /** Header Cell in Main table*/
            PdfPCell headerCell = new PdfPCell(new Phrase());
            headerCell.setBorder(Rectangle.NO_BORDER);
            headerCell.setColspan(2);
            headerCell.setBackgroundColor(backgroundColor);
            headerCell.setFixedHeight(150);

            /** TODO Header Table in Header Cell*/
            float relativeWidthHeader[] = {(float) 1.7, 3, (float) 1.5};
            PdfPTable tableHeader = new PdfPTable(relativeWidthHeader);
            tableHeader.setWidthPercentage(100);
            headerCell.addElement(tableHeader);
            tableHeader.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

            /** Image Header Cell in Header Table*/
            PdfPCell imageHeaderCell = new PdfPCell(new Phrase());
            imageHeaderCell.setBorder(Rectangle.NO_BORDER);
            imageHeaderCell.setBackgroundColor(backgroundColor);
            imageHeaderCell.addElement(getProfileImageTable());
            imageHeaderCell.setPadding(10);

            /**Title Header Cell in Header Table*/
            PdfPCell titleHeaderCell = new PdfPCell(new Phrase());
            titleHeaderCell.setBorder(Rectangle.NO_BORDER);
            titleHeaderCell.setBackgroundColor(backgroundColor);
            titleHeaderCell.addElement(getNameAndProfession(nameFont, nameFontColored, professionFont, professionFontColored));
            titleHeaderCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

            /** Description Header Cell in Header table*/
            PdfPCell descriptionHeaderCell = new PdfPCell(new Phrase());
            descriptionHeaderCell.setBackgroundColor(backgroundColor);
            descriptionHeaderCell.setBorder(Rectangle.NO_BORDER);
            descriptionHeaderCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            descriptionHeaderCell.setPaddingLeft(5);

            try {
                contactMeTask(descriptionHeaderCell);
            } catch (IOException e) {
                e.printStackTrace();
            }


            /** Footer Cell*/
            PdfPCell footerCell = new PdfPCell(new Phrase());
            footerCell.setBorder(Rectangle.NO_BORDER);
            footerCell.setColspan(2);
            footerCell.setBackgroundColor(backgroundColor);
            footerCell.setPaddingRight(20);

            try {
                footerCell.addElement(socialMediaTask());
            } catch (IOException e) {
                e.printStackTrace();
            }


            tableHeader.addCell(imageHeaderCell);
            tableHeader.addCell(titleHeaderCell);
            tableHeader.addCell(descriptionHeaderCell);
            mainTable.addCell(headerCell);

            try {

                workExperienceTask(mainTable);
                educationInfoTask(mainTable);
                projectWorkTask(mainTable);
                additionalInfoTask(mainTable);

            } catch (IOException e) {
                e.printStackTrace();
            }

            /** Spacing */
            PdfPCell pdfPCell = new PdfPCell();
            pdfPCell.setBorder(Rectangle.NO_BORDER);
            pdfPCell.setPadding(2);
            pdfPCell.setBackgroundColor(backgroundColor);
            pdfPCell.addElement(new Paragraph("\n"));
            pdfPCell.setBackgroundColor(backgroundColor);

            PdfPCell pdfPCellRight = new PdfPCell();
            pdfPCellRight.setBorder(Rectangle.NO_BORDER);
            pdfPCellRight.setPadding(2);
            pdfPCellRight.addElement(new Paragraph("\n"));
            pdfPCellRight.setBackgroundColor(backgroundColor);

            mainTable.addCell(pdfPCell);
            mainTable.addCell(pdfPCellRight);

            mainTable.addCell(footerCell);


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

        } catch (DocumentException
//                | IOException
                e) {
            e.printStackTrace();
            AppUtils.showToastFromBackgroundThread(e, context);
            AppUtils.reportFirebaseCrash(e);
        } finally {
            if (doc != null) doc.close();
        }
    }


    private void workExperienceTask(PdfPTable mainTable) throws IOException, BadElementException {

        /**
         * TODO WORK EXPERIENCE Row START
         * */

        if (userDetailsModel.getWorkExperienceModelArrayList().size() > 0) {

//            if (!userDetailsModel.getWorkExperienceModelArrayList().get(0).getCompanyName().isEmpty() &&
//                    !userDetailsModel.getWorkExperienceModelArrayList().get(0).getJobTitle().isEmpty()) {
            mainTable.addCell(contentWithImageAndTitle(R.drawable.experience_circle_128,
                    ResumeSettingsPreferences.getExperience(context)));
            mainTable.addCell(horizontalLineSeperator());

            for (int i = 0; i < userDetailsModel.getWorkExperienceModelArrayList().size(); i++) {

                String companyName = userDetailsModel.getWorkExperienceModelArrayList().get(i).getCompanyName();
                String jobTitle = userDetailsModel.getWorkExperienceModelArrayList().get(i).getJobTitle();
                String date = userDetailsModel.getWorkExperienceModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                        userDetailsModel.getWorkExperienceModelArrayList().get(i).getEndDate();
                String summary = userDetailsModel.getWorkExperienceModelArrayList().get(i).getSummary();

                mainTable.addCell(contentWithDateAndTitle(date, companyName));
                mainTable.addCell(contentWithDescriptionAndPosition(jobTitle, summary));

            }

//            }

        }


    }


    /**
     * Education Info Task *
     */
    private void educationInfoTask(PdfPTable mainTable) throws IOException, BadElementException {

        if (userDetailsModel.getEducationModelArrayList().size() > 0) {

//            if (!userDetailsModel.getEducationModelArrayList().get(0).getCollegeName().isEmpty() &&
//                    !userDetailsModel.getEducationModelArrayList().get(0).getDegreeName().isEmpty()) {
            mainTable.addCell(contentWithImageAndTitle(R.drawable.education_hat_circle,
                    ResumeSettingsPreferences.getEducation(context)));
            mainTable.addCell(horizontalLineSeperator());

            for (int i = 0; i < userDetailsModel.getEducationModelArrayList().size(); i++) {

                String companyName = userDetailsModel.getEducationModelArrayList().get(i).getCollegeName();
                String jobTitle = userDetailsModel.getEducationModelArrayList().get(i).getDegreeName();
                String date = userDetailsModel.getEducationModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                        userDetailsModel.getEducationModelArrayList().get(i).getEndDate();
                String summary = userDetailsModel.getEducationModelArrayList().get(i).getSummary();

                mainTable.addCell(contentWithDateAndTitle(date, companyName));
                mainTable.addCell(contentWithDescriptionAndPosition(jobTitle, summary));

            }

//            }

        }

    }


    /**
     * Education Info Task *
     */
    private void projectWorkTask(PdfPTable mainTable) throws IOException, BadElementException {

        if (userDetailsModel.getProjectModelArrayList().size() > 0) {

//            if (!userDetailsModel.getProjectModelArrayList().get(0).getCompanyName().isEmpty() &&
//                    !userDetailsModel.getProjectModelArrayList().get(0).getProjectTitle().isEmpty()) {
            mainTable.addCell(contentWithImageAndTitle(R.drawable.summary_circle_128,
                    ResumeSettingsPreferences.getProjects(context)));
            mainTable.addCell(horizontalLineSeperator());

            for (int i = 0; i < userDetailsModel.getProjectModelArrayList().size(); i++) {

                String companyName = userDetailsModel.getProjectModelArrayList().get(i).getCompanyName();
                String jobTitle = userDetailsModel.getProjectModelArrayList().get(i).getProjectTitle();
                String date = userDetailsModel.getProjectModelArrayList().get(i).getStartDate() + ResumeUtils.getDateSeparator(context) +
                        userDetailsModel.getProjectModelArrayList().get(i).getEndDate();
                String summary = userDetailsModel.getProjectModelArrayList().get(i).getSummary();

                mainTable.addCell(contentWithDateAndTitle(date, companyName));
                mainTable.addCell(contentWithDescriptionAndPosition(jobTitle, summary));

            }

//            }

        }

    }


    /**
     * Content with description and position
     */
    private PdfPCell contentWithDescriptionAndPosition(String position, String description) throws IOException, BadElementException {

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

        Paragraph titleParagraph = new Paragraph(CvUtils.getFromFontSelector(position, titleFont));
        titleCell.addElement(titleParagraph);

        PdfPCell descriptionCell = new PdfPCell();
        descriptionCell.setBorder(Rectangle.NO_BORDER);
        descriptionCell.setVerticalAlignment(Element.ALIGN_LEFT);
        Paragraph descriptionParagraph = new Paragraph(CvUtils.getFromFontSelector(description, descriptionFont));
        descriptionCell.addElement(descriptionParagraph);
        descriptionCell.setPaddingBottom(5);

        table.addCell(titleCell);
        table.addCell(descriptionCell);

        PdfPCell pdfPCell = new PdfPCell();
        pdfPCell.setBorder(Rectangle.NO_BORDER);
        pdfPCell.addElement(table);
        pdfPCell.setPaddingRight(10);
        pdfPCell.setPaddingLeft(20);
        pdfPCell.setBackgroundColor(backgroundColor);


        return pdfPCell;

    }


    /**
     * Date and Title Section
     */
    private PdfPCell contentWithDateAndTitle(String date, String companyName) throws IOException, BadElementException {

        Font dateFont = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description - 2, Font.NORMAL, BaseColor.DARK_GRAY);

        Font titleFont = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_sub_title, Font.BOLD, BaseColor.DARK_GRAY);

        float relativeWidth[] = {1};
        PdfPTable table = new PdfPTable(relativeWidth);
        table.setWidthPercentage(100);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell titleCell = new PdfPCell();
        titleCell.setBorder(Rectangle.NO_BORDER);
        Paragraph titleParagraph = new Paragraph(CvUtils.getFromFontSelector(companyName, titleFont));
//        titleParagraph.setAlignment(Element.ALIGN_RIGHT);
        titleCell.addElement(titleParagraph);
        titleCell.setPaddingRight(30);

        PdfPCell dateCell = new PdfPCell();
        dateCell.setBorder(Rectangle.NO_BORDER);
        dateCell.setPaddingTop(7);
        dateCell.setPaddingRight(30);

        if (date.equals(ResumeUtils.getDateSeparator(context))) date = "";
        Paragraph dateParagraph = new Paragraph(CvUtils.getFromFontSelector(date, dateFont));
//        dateParagraph.setAlignment(Element.ALIGN_RIGHT);
        dateCell.addElement(dateParagraph);
        dateCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        dateCell.setPaddingTop(-2);

        table.addCell(titleCell);
        table.addCell(dateCell);

        PdfPCell pdfPCell = new PdfPCell();
        pdfPCell.setBorder(Rectangle.NO_BORDER);
        pdfPCell.addElement(table);
        pdfPCell.setBackgroundColor(backgroundColor);
        pdfPCell.setPaddingLeft(10);

        return pdfPCell;

    }


    /**
     * Image with price section
     */
    private PdfPCell contentWithImageAndTitle(int drawableId, String title) throws IOException, BadElementException {

        Font font = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_title, Font.BOLD, baseColor);

        float relativeWidth[] = {7, 2};
        PdfPTable table = new PdfPTable(relativeWidth);
        table.setWidthPercentage(100);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell iconCell = new PdfPCell();
        iconCell.setBorder(Rectangle.NO_BORDER);
        iconCell.setHorizontalAlignment(Rectangle.RIGHT);
        iconCell.addElement(getBitmapImageContentTitle(drawableId));
        iconCell.setPaddingTop(5);
        iconCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

        PdfPCell textCell = new PdfPCell();
        textCell.setBorder(Rectangle.NO_BORDER);
        Paragraph paragraph = new Paragraph(CvUtils.getFromFontSelector(title, font));
        paragraph.setAlignment(Element.ALIGN_LEFT);
        paragraph.setSpacingAfter(2);
        textCell.addElement(paragraph);
        textCell.setPaddingLeft(10);
        textCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

        table.addCell(iconCell);
        table.addCell(textCell);

        PdfPCell pdfPCell = new PdfPCell(table);
        pdfPCell.setBorder(Rectangle.NO_BORDER);
        pdfPCell.setBackgroundColor(backgroundColor);
        pdfPCell.setPaddingTop(8);

        return pdfPCell;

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
        image.setAlignment(Image.RIGHT);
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
     * Profile Image Cell
     */
    private PdfPTable getProfileImageTable() {

        PdfPTable pdfPTable = new PdfPTable(1);
        pdfPTable.setWidthPercentage(100);
        pdfPTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell pdfPCell = new PdfPCell();
        pdfPCell.setBorder(Rectangle.NO_BORDER);
        pdfPCell.setPadding(12);
        try {
            pdfPCell.addElement(getProfileBitmapImage());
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
            return fitPhoto(CvUtils.getImageFromUri(context, profileUri, 500, 500, 250));
        } else {
            /** IF EMPTY URI*/
            return fitPhoto(CvUtils.getDefaultImageIfEmptyUri(context, 500, 500, 250));
        }

    }


    /**
     * Get full name
     */
    @NonNull
    private PdfPTable getFullName(Font nameFont, Font nameFontColored) {

        PdfPTable pdfPTable = new PdfPTable(1);
        pdfPTable.setWidthPercentage(100);
        pdfPTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell pdfPCell = new PdfPCell();
        pdfPCell.setBorder(Rectangle.NO_BORDER);

        String firstName = userDetailsModel.getAboutModel().getName().toUpperCase();
        String lastName = " " + userDetailsModel.getAboutModel().getLastName().toUpperCase();


        /** TODO Full Name*/
//        Paragraph firstNameParagraph = new Paragraph();
//        Paragraph lastNameParagraph = new Paragraph();
        Phrase phrase = new Phrase();
        phrase.add(CvUtils.getFromFontSelector(firstName + " ", nameFont));
        phrase.add(CvUtils.getFromFontSelector(lastName, nameFontColored));
        phrase.setMultipliedLeading(1.3f);
//        paragraph.setAlignment(Element.ALIGN_LEFT);
        pdfPCell.addElement(phrase);
        pdfPTable.addCell(pdfPCell);
        return pdfPTable;

    }


    /**
     * Get profession
     */
    @NonNull
    private PdfPTable getProfessionName(Font professionFont, Font professionFontColored) {

        PdfPTable pdfPTable = new PdfPTable(1);
        pdfPTable.setWidthPercentage(100);
        pdfPTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell pdfPCell = new PdfPCell();
        pdfPCell.setBorder(Rectangle.NO_BORDER);
        pdfPCell.setPaddingTop(10);

        String profession = userDetailsModel.getAboutModel().getProfession().toUpperCase() + " " + "   ";
//        String fProf = "", lProf = "";

//        try {
//            fProf = profession.substring(0, profession.indexOf(" ")).trim();
//            lProf = profession.substring(profession.indexOf(" "), profession.length()).trim();
//        } catch (Exception ex) {
//            ex.printStackTrace();
//        }

        /** TODO Full Name*/
//        Paragraph fParagraph = new Paragraph(CvUtils.getFromFontSelector(fProf + " ", professionFont));
//        Paragraph lParagraph = new Paragraph(CvUtils.getFromFontSelector(lProf, professionFontColored));
        Paragraph paragraph = new Paragraph();
        paragraph.add(CvUtils.getFromFontSelector(profession, professionFont));
//        if (!lProf.isEmpty())
//            paragraph.add(lParagraph);
        paragraph.setAlignment(Element.ALIGN_LEFT);
        pdfPCell.addElement(paragraph);

        pdfPTable.addCell(pdfPCell);
        return pdfPTable;
    }


    /**
     * Get name and profession
     */
    private PdfPTable getNameAndProfession(Font nameFont, Font nameFontColored, Font professionFont, Font professionFontColored) {


        PdfPTable pdfPTable = new PdfPTable(1);
        pdfPTable.setWidthPercentage(100);
        pdfPTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell pdfPCell = new PdfPCell();
        pdfPCell.setBorder(Rectangle.NO_BORDER);

        pdfPCell.addElement(getFullName(nameFont, nameFontColored));
        pdfPCell.setPaddingRight(-10);
        pdfPCell.addElement(getProfessionName(professionFont, professionFontColored));
        pdfPTable.addCell(pdfPCell);
        return pdfPTable;

    }


    /**
     * Line separator main bold task
     */
    private PdfPCell horizontalLineSeperator() {

        DottedLineSeparator lineSeparator = new DottedLineSeparator();
        lineSeparator.setOffset(-10);
        lineSeparator.setGap(2f);
        lineSeparator.setLineColor(baseColor);
        lineSeparator.setLineWidth(1);
        lineSeparator.setAlignment(Element.ALIGN_CENTER);
        lineSeparator.setPercentage(100);
        PdfPCell pdfPCell = new PdfPCell();
        pdfPCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        pdfPCell.setBorder(Rectangle.NO_BORDER);
        pdfPCell.addElement(lineSeparator);
        pdfPCell.setPaddingRight(10);
        pdfPCell.setPaddingLeft(20);
        pdfPCell.setPaddingTop(10);
        pdfPCell.setBackgroundColor(backgroundColor);

        return pdfPCell;

    }


    /**
     * Contact Me Starts
     */
    private void contactMeTask(PdfPCell titleCell) throws IOException, BadElementException {

        titleCell.setPaddingTop(10);
        String address = userDetailsModel.getAboutModel().getStreetAddress() + "\n" +
                userDetailsModel.getAboutModel().getCity() + "," +
                userDetailsModel.getAboutModel().getCountry();

        float relativeWidthSocialProfile[] = {5,1};
        PdfPTable pdfPTable = new PdfPTable(relativeWidthSocialProfile);
        pdfPTable.setWidthPercentage(100);
        pdfPTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        /** Single Cell*/
        PdfPCell singleCell = new PdfPCell();
        singleCell.setBorder(Rectangle.NO_BORDER);
        singleCell.setColspan(2);
        singleCell.setPaddingTop(10);
        singleCell.setVerticalAlignment(Element.ALIGN_MIDDLE);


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

        pdfPTable.addCell(singleCell);
        titleCell.addElement(pdfPTable);
        titleCell.addElement(new Paragraph("\n\n"));

    }


    /**
     * Contact me cell with Image and Text
     */
    private PdfPTable cellContactMeWithImageAndText(int drawableId, String text) throws IOException, BadElementException {


        Font font = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description - 1, Font.NORMAL, BaseColor.DARK_GRAY);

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


    /**
     * Get bitmap Image
     */
    private Image getBitmapImageContactMe(int drawableId) throws IOException, BadElementException {

        Bitmap bitmap = BitmapFactory.decodeResource(context.getResources(), drawableId);

        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap = tintBitmap(bitmap, Color.parseColor(baseColorString));
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        byte[] twitterByteArray = stream.toByteArray();
        Image image = Image.getInstance(twitterByteArray);
        image.setSpacingBefore(8);
        image.setWidthPercentage(55);

        return image;

    }


    private void additionalInfoTask(PdfPTable mainTable) {

        if (!CheckUtils.ifOtherInfoNotEmpty(userDetailsModel.getOtherModel())) return;

        try {
            mainTable.addCell(contentWithImageAndTitle(R.drawable.attachment_circle_128,
                    ResumeSettingsPreferences.getOtherInfo(context)));
            mainTable.addCell(horizontalLineSeperator());

        } catch (IOException | BadElementException e) {
            e.printStackTrace();
        }

        PdfPCell blankCell = new PdfPCell();
        blankCell.setBorder(Rectangle.NO_BORDER);

        PdfPCell contentCell = new PdfPCell();
        contentCell.setBorder(Rectangle.NO_BORDER);


        Font titleFontLeftMedium = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_sub_title, Font.BOLD, BaseColor.DARK_GRAY);

        Font titleFontLeftSmall = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.DARK_GRAY);
        /**
         * Header highlighted cell
         * */
        PdfPTable pdfPTable = new PdfPTable(1);
        pdfPTable.setWidthPercentage(100);
        pdfPTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell headerCell = new PdfPCell();
        headerCell.setBorder(Rectangle.NO_BORDER);
        headerCell.setPaddingRight(0);

        PdfPCell infoCell = new PdfPCell();
        infoCell.setBorder(Rectangle.NO_BORDER);
        infoCell.setPaddingRight(10);
        infoCell.setPaddingBottom(-10);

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
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getSkills(context), titleFontLeftMedium));
            leftCell.addElement(skillsParagraph);
            Paragraph skillsList = new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getSkills(),
                    titleFontLeftSmall));
            leftCell.addElement(skillsList);
            leftCell.addElement(CvUtils.createSpacing(-10));
            leftCell.addElement(new Paragraph("\n"));
        }

        /** LANGUAGES*/
        if (!userDetailsModel.getOtherModel().getLanguage().trim().isEmpty()) {
            rightCell.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getLanguage(context), titleFontLeftMedium)));
            rightCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getLanguage(),
                    titleFontLeftSmall)));
            rightCell.addElement(CvUtils.createSpacing(-10));
            rightCell.addElement(new Paragraph("\n"));
        }


        /** INTEREST */
        if (!userDetailsModel.getOtherModel().getInterest().trim().isEmpty()) {
            leftCell.addElement(new Paragraph(
                   CvUtils.getFromFontSelector( ResumeSettingsPreferences.getInterest(context), titleFontLeftMedium)));
            leftCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getInterest(),
                    titleFontLeftSmall)));
            leftCell.addElement(CvUtils.createSpacing(-10));
            leftCell.addElement(new Paragraph("\n"));
        }


        /** OTHERS */
        if (!userDetailsModel.getOtherModel().getOther().isEmpty()) {
            rightCell.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getOthers(context), titleFontLeftMedium)));
            rightCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getOther(),
                    titleFontLeftSmall)));
            rightCell.addElement(CvUtils.createSpacing(-10));
            rightCell.addElement(new Paragraph("\n"));
        }

        /** References */
        if (!userDetailsModel.getOtherModel().getReferences().isEmpty()) {
            leftCell.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getReference(context), titleFontLeftMedium)));
            leftCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getReferences(),
                    titleFontLeftSmall)));
            leftCell.addElement(CvUtils.createSpacing(-10));
            leftCell.addElement(new Paragraph("\n"));
        }

        /** Awards */
        if (!userDetailsModel.getOtherModel().getAwards().isEmpty()) {
            rightCell.addElement(new Paragraph(
                    CvUtils.getFromFontSelector(ResumeSettingsPreferences.getAwards(context), titleFontLeftMedium)));
            rightCell.addElement(new Paragraph(CvUtils.getFromFontSelector(userDetailsModel.getOtherModel().getAwards(),
                    titleFontLeftSmall)));
            rightCell.addElement(CvUtils.createSpacing(-10));
            rightCell.addElement(new Paragraph("\n"));
        }

        additionalInfo.addCell(leftCell);
        additionalInfo.addCell(rightCell);
        infoCell.addElement(additionalInfo);

        pdfPTable.addCell(headerCell);
        pdfPTable.addCell(infoCell);
        contentCell.addElement(pdfPTable);


        mainTable.addCell(blankCell);
        mainTable.addCell(contentCell);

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
        firstCell.setPaddingRight(10);
        firstCell.setPaddingBottom(10);


        PdfPCell secondCell = new PdfPCell();
        secondCell.setBorder(Rectangle.NO_BORDER);
        secondCell.setPaddingBottom(10);


        PdfPCell thirdCell = new PdfPCell();
        thirdCell.setBorder(Rectangle.NO_BORDER);
        thirdCell.setPaddingBottom(10);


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
     * SocialMedial with image and text table
     */
    private PdfPTable cellSocialMediaWithImageAndText(int drawableId, String text) throws IOException, BadElementException {


        Font font = FontFactory.getFont(
                selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description - 1, Font.NORMAL, BaseColor.DARK_GRAY);

        float relativeWidth[] = {6,1};
        PdfPTable table = new PdfPTable(relativeWidth);
        table.setWidthPercentage(100);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        PdfPCell iconCell = new PdfPCell();
        iconCell.setBorder(Rectangle.NO_BORDER);
        iconCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        iconCell.addElement(getBitmapImageIcon(drawableId, Color.parseColor(baseColorString)));
        iconCell.setPadding(1);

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
        image.scaleToFit(90, 90);
        return image;
    }
}
