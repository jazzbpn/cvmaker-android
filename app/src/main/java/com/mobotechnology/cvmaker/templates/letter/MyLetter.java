package com.mobotechnology.cvmaker.templates.letter;

import android.content.Context;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.LanguageUtils;
import com.mobotechnology.cvmaker.module.settings.settings_fonts.utils.SettingConstants;
import com.mobotechnology.cvmaker.templates.constants.FontConstants;
import com.mobotechnology.cvmaker.templates.constants.PageConstants;
import com.mobotechnology.cvmaker.templates.model_utils.CvUtils;
import com.mobotechnology.cvmaker.templates.model_utils.ResumeConstants;
import com.mobotechnology.cvmaker.templates.model_utils.UnicodeUtils;
import com.mobotechnology.cvmaker.templates.model_utils.UserSignatureCoverLetter;

import java.io.FileOutputStream;

/**
 * Created by bpn on 11/24/16.
 */
public class MyLetter {

    private float font_size_description = FontConstants.FONT_SIZE_DESCRIPTION;

    private Context context;
    private FileOutputStream fileOutputStream;
    private String header;
    private String content;
    private String footerVar;
    private String baseColorString = "";
    private BaseColor fontColor = BaseColor.DARK_GRAY;

    public MyLetter(Context context, FileOutputStream fileOutputStream, String header, String content, String footer, String baseColorString) {
        this.header = header;
        this.content = content;
        this.footerVar = footer;
        this.fileOutputStream = fileOutputStream;
        this.context = context;
        this.baseColorString = baseColorString;
        generatePdfTask();
    }

    // TODO VALIDATION REMAINING

    /**
     * Generate Model_2 PDF task
     */
    private void generatePdfTask() {

        Document doc = null;
        try {

            settingUpFontSizeAccToPrefs();
            String selectedFontName = UnicodeUtils.getFontName(context);

            Font descriptionContentFont = FontFactory.getFont(
                    selectedFontName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, font_size_description, Font.NORMAL, BaseColor.BLACK);

            float pageMargin = CvUtils.getPageMarginLetter(context);
            doc = new Document(new Rectangle(PageSize.A4.getWidth(), PageSize.A4.getHeight()), pageMargin, pageMargin, pageMargin, pageMargin);
            doc.addKeywords(ResumeConstants.META1);
            doc.addCreator(ResumeConstants.META2);
            PdfWriter.getInstance(doc, fileOutputStream);
//            ResumeUtils.settingUpPageMarginAccToPrefs(doc, context);
            doc.open();

            PdfPTable coverLetterTable = new PdfPTable(1);
            coverLetterTable.setWidthPercentage(100);
            coverLetterTable.setTotalWidth(PageConstants.templateWidth);
            if (LanguageUtils.isRightToLeft(context))
                coverLetterTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

//            table.setLockedWidth(true);
            coverLetterTable.setSplitRows(true);
            coverLetterTable.setSplitLate(false);

            Paragraph headerPar = new Paragraph(CvUtils.getFromFontSelector(header, descriptionContentFont));
            Paragraph contentPar = new Paragraph(CvUtils.getFromFontSelector(content, descriptionContentFont));
            Paragraph footerPar = new Paragraph(CvUtils.getFromFontSelector(footerVar, descriptionContentFont));

            PdfPCell coverLetterCell = new PdfPCell();
            coverLetterCell.setBorderWidthTop(Rectangle.NO_BORDER);
            coverLetterCell.setBorderWidthLeft(Rectangle.NO_BORDER);
            coverLetterCell.setBorderWidthRight(Rectangle.NO_BORDER);
            coverLetterCell.setBorderWidthBottom(Rectangle.NO_BORDER);
            coverLetterCell.setPadding(60);

            /** Reference
             * https://stackoverflow.com/questions/23117200/itext-create-document-with-unequal-page-sizes
             * **/

            // TODO isFromHiringManager or isToHiringManager

//            if (AppUtils.isMultiPageLetterEnabled(context)) {
//                coverLetterCell.setFixedHeight(PageSize.A4.getHeight());
//            } else {
//                coverLetterCell.setMinimumHeight(coverLetterCell.getCalculatedHeight());
//            }
//            coverLetterCell.setFixedHeight(PageSize.A4.getHeight());
            coverLetterCell.addElement(headerPar);
            coverLetterCell.addElement(new Paragraph("\n"));
            coverLetterCell.addElement(contentPar);

            /** User Signature task */
            UserSignatureCoverLetter.taskForSignatureInLetter(context, descriptionContentFont, coverLetterCell, footerPar);
            coverLetterTable.addCell(coverLetterCell);
            doc.add(coverLetterTable);

        } catch (Exception e) {
            e.printStackTrace();
            AppUtils.showToastFromBackgroundThread(e, context);
            AppUtils.reportFirebaseCrash(e);
        } finally {
            if (doc != null)
                doc.close();
        }
    }

    private void settingUpFontSizeAccToPrefs() {

        String fontSize = AppUtils.getDataFromPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE);
        if (!fontSize.isEmpty()) {

            double fontSizeDoubleValue = Double.parseDouble(fontSize);
            float fontSizeFloat = (float) fontSizeDoubleValue;
            font_size_description = font_size_description + fontSizeFloat;

        }

        String fontSizeDesc = AppUtils.getDataFromPreferences(context, SettingConstants.SEEK_BAR_FONT_SIZE_DESC);
        if (!fontSizeDesc.isEmpty()) {

            double fontSizeDoubleValue = Double.parseDouble(fontSizeDesc);
            float fontSizeFloat = (float) fontSizeDoubleValue;
            font_size_description = font_size_description + fontSizeFloat;

        }

        font_size_description = Math.max(FontConstants.MIN_FONT_SIZE, font_size_description);
    }


}
