package com.mobotechnology.cvmaker.templates.model_utils;

import android.content.Context;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.LanguageUtils;
import com.mobotechnology.cvmaker.app_utils.SkuUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.database.MySQLiteAdapter;
import com.mobotechnology.cvmaker.module.form.about.model.AboutModel;
import com.mobotechnology.cvmaker.module.settings.settings_fonts.utils.SettingConstants;
import com.mobotechnology.cvmaker.singleton.UserJsonObject;
import com.mobotechnology.cvmaker.templates.constants.FontConstants;

/**
 * Created by bpn on 12/29/17.
 */

public class CoverLetter {

    private static float font_size_description = FontConstants.FONT_SIZE_DESCRIPTION;

    public static void taskForCoverLetter(Context context, Document doc, Font descriptionContentFont, float tableheight) throws DocumentException {

        try {

            /** @read Need to set the description-font-size reducing the value by 2,
             * reason the desc-font-size =  FONT_SIZE_DESCRIPTION + 2
             * */
            if (!SkuUtils.checkIfTemplateIsAlreadyFree(context)) {
                float descFontSize = descriptionContentFont.getSize();
                descriptionContentFont.setSize(descFontSize - 2);
            }

            if (Boolean.parseBoolean(AppUtils.getDataFromPreferences(context, AppConstants.COVER_LETTER_SECTION_ENABLED))) {

                PdfPTable coverLetterTable = new PdfPTable(1);
                coverLetterTable.setWidthPercentage(100);
                if (LanguageUtils.isRightToLeft(context))
                    coverLetterTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

                Paragraph header = new Paragraph(CvUtils.getFromFontSelector(AppUtils.getDataFromPreferences(context, AppConstants.COVER_LETTER_HEADER), descriptionContentFont));
                Paragraph body = new Paragraph(CvUtils.getFromFontSelector(AppUtils.getDataFromPreferences(context, AppConstants.COVER_LETTER_BODY), descriptionContentFont));
                Paragraph footer = new Paragraph(CvUtils.getFromFontSelector(AppUtils.getDataFromPreferences(context, AppConstants.COVER_LETTER_FOOTER), descriptionContentFont));

                PdfPCell coverLetterCell = new PdfPCell();
                coverLetterCell.setBorderWidthTop(Rectangle.NO_BORDER);
                coverLetterCell.setBorderWidthLeft(Rectangle.NO_BORDER);
                coverLetterCell.setBorderWidthRight(Rectangle.NO_BORDER);
                coverLetterCell.setBorderWidthBottom(Rectangle.NO_BORDER);
                coverLetterCell.setPadding(60);
                /** Reference
                 * https://stackoverflow.com/questions/23117200/itext-create-document-with-unequal-page-sizes
                 * **/
                coverLetterCell.setMinimumHeight(tableheight);

                coverLetterCell.addElement(header);
                coverLetterCell.addElement(new Paragraph("\n"));
                coverLetterCell.addElement(body);
                coverLetterCell.addElement(new Paragraph("\n"));

                /** User Signature task */
                UserSignatureCoverLetter.taskForSignatureInLetter(context, descriptionContentFont, coverLetterCell, footer);

                coverLetterTable.addCell(coverLetterCell);
                doc.add(coverLetterTable);

                doc.newPage();

            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }


    }

    private static String getAboutModelStringFromDatabase() {


        AboutModel aboutModel = UserJsonObject.getUserDetailDetainModelJson(
                MySQLiteAdapter.getUserDataFromTable(), AppConstants.ABOUT_MODEL).getAboutModel();
        String aboutMe = aboutModel.getName() + " " + aboutModel.getLastName() + "\n" +
                aboutModel.getStreetAddress() + ", " + aboutModel.getCity() + ", " + aboutModel.getCountry() + "\n" +
                aboutModel.getPhone() + "\n" +
                aboutModel.getEmail();

        return aboutMe;

    }

    private static void settingUpFontSizeAccToPrefs(Context context) {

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

    }
}
