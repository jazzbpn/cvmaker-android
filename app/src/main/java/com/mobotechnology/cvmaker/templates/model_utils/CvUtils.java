package com.mobotechnology.cvmaker.templates.model_utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.pdf.PdfRenderer;
import android.os.ParcelFileDescriptor;

import androidx.annotation.NonNull;

import com.itextpdf.text.BadElementException;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Image;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.FontSelector;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.FileUtils;
import com.mobotechnology.cvmaker.app_utils.SkuUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.view_utils.GistRoundedImageView;
import com.mobotechnology.cvmaker.module.settings.settings_fonts.utils.SettingConstants;
import com.mobotechnology.cvmaker.user_data.model.UserDetailsModel;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Created by bipin on 2/7/17.
 */

public class CvUtils {

    /**
     * Get default if empty URI
     */
    @NonNull
    public static Image getDefaultImageIfEmptyUri(Context context, int height, int width, int radius) throws BadElementException, IOException {
        Bitmap bitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.ic_default_profile);
//        Bitmap bitmap = BitmapFactory.decodeResource(context.getResources(), R.mipmap.test_image_111); // TODO TEST ONLY
        bitmap = Bitmap.createScaledBitmap(bitmap, height, width, false);
        bitmap = tintBitmap(bitmap, Color.parseColor("#f2f2f2"));
        bitmap = GistRoundedImageView.getCroppedBitmap(bitmap, radius);
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        byte[] byteArray = stream.toByteArray();
        Image image = Image.getInstance(byteArray);
        image.setAlignment(Element.ALIGN_CENTER);
        return image;
    }


    /**
     * Get default if empty URI
     */
    @NonNull
    public static Image getDefaultImageIfEmptyUri(Context context, int radius) throws BadElementException, IOException {
        Bitmap bitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.ic_default_profile); // TODO OUT OF MEMORY ERROR
//        Bitmap bitmap = BitmapFactory.decodeResource(context.getResources(), R.mipmap.test_image_111);// TODO TEST ONLY
        bitmap = GistRoundedImageView.getCroppedBitmap(bitmap, radius);
        bitmap = tintBitmap(bitmap, Color.parseColor("#f2f2f2"));
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        byte[] byteArray = stream.toByteArray();
        Image image = Image.getInstance(byteArray);
        image.setAlignment(Element.ALIGN_CENTER);
        return image;
    }

    /**
     * Get Image from URI
     */
    @NonNull
    public static Image getImageFromUri(Context context, String profileUri, int height, int width, int radius) throws IOException, BadElementException {
//        InputStream is = context.getContentResolver().openInputStream(Uri.parse(profileUri));
//        Bitmap bitmap = BitmapFactory.decodeStream(is);
        profileUri = AppUtils.getDataFromPreferences(context, AppConstants.PROFILE_PIC_BITMAP);
        // Synced/legacy values ("-1", a URL, truncated base64) or OOM decode to null: use the default avatar
        Bitmap bitmap = FileUtils.stringToBitMap(profileUri);
        if (bitmap == null) {
            bitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.ic_default_profile);
            bitmap = tintBitmap(bitmap, Color.parseColor("#f2f2f2"));
        }
//        Bitmap bitmap = FileUtils.getProfileBitmapImage();
//        bitmap = centerCrop(bitmap, 500, 500);
        bitmap = Bitmap.createScaledBitmap(bitmap, width, height, false); // TODO OUT OF MEMORY ERROR
        bitmap = GistRoundedImageView.getCroppedBitmap(bitmap, radius);
//        assert is != null;
//        is.close();
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        byte[] byteArray = stream.toByteArray();
        Image image = Image.getInstance(byteArray);
        image.setAlignment(Element.ALIGN_CENTER);
        return image;
    }


    public static BaseColor convertRGBToBaseColor(int red, int green, int blue) {

        return new BaseColor(red, green, blue);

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

    public static Bitmap centerCrop(final Bitmap src, final int w, final int h) {
        return crop(src, w, h, 0.5f, 0.5f);
    }

    public static Bitmap crop(final Bitmap src, final int w, final int h,
                              final float horizontalCenterPercent, final float verticalCenterPercent) {
        if (horizontalCenterPercent < 0 || horizontalCenterPercent > 1 || verticalCenterPercent < 0
                || verticalCenterPercent > 1) {
            throw new IllegalArgumentException(
                    "horizontalCenterPercent and verticalCenterPercent must be between 0.0f and "
                            + "1.0f, inclusive.");
        }
        final int srcWidth = src.getWidth();
        final int srcHeight = src.getHeight();
        // exit early if no resize/crop needed
        if (w == srcWidth && h == srcHeight) {
            return src;
        }
        final Matrix m = new Matrix();
        final float scale = Math.max(
                (float) w / srcWidth,
                (float) h / srcHeight);
        m.setScale(scale, scale);
        final int srcCroppedW, srcCroppedH;
        int srcX, srcY;
        srcCroppedW = Math.round(w / scale);
        srcCroppedH = Math.round(h / scale);
        srcX = (int) (srcWidth * horizontalCenterPercent - srcCroppedW / 2);
        srcY = (int) (srcHeight * verticalCenterPercent - srcCroppedH / 2);
        // Nudge srcX and srcY to be within the bounds of src
        srcX = Math.max(Math.min(srcX, srcWidth - srcCroppedW), 0);
        srcY = Math.max(Math.min(srcY, srcHeight - srcCroppedH), 0);
        final Bitmap cropped = Bitmap.createBitmap(src, srcX, srcY, srcCroppedW, srcCroppedH, m,
                true /* filter */);
//        if (DEBUG) LogUtils.i(PhotoManager.TAG,
//                "IN centerCrop, srcW/H=%s/%s desiredW/H=%s/%s srcX/Y=%s/%s" +
//                        " innerW/H=%s/%s scale=%s resultW/H=%s/%s",
//                srcWidth, srcHeight, w, h, srcX, srcY, srcCroppedW, srcCroppedH, scale,
//                cropped.getWidth(), cropped.getHeight());
//        if (DEBUG && (w != cropped.getWidth() || h != cropped.getHeight())) {
//            LogUtils.e(PhotoManager.TAG, new Error(), "last center crop violated assumptions.");
//        }
        return cropped;
    }

    public static Phrase getFromFontSelector(String value, Font defFont) {
        /**
         * https://www.google.com/get/noto/help/cjk/
         * https://www.google.com/get/noto/
         */

        FontSelector selector = getSelector(defFont);
        Phrase ph = selector.process(value);
        ph.setMultipliedLeading(1.5f);
        return ph;

    }

    public static Phrase getFromFontSelector2(String value, Font defFont) {
        /**
         * https://www.google.com/get/noto/help/cjk/
         * https://www.google.com/get/noto/
         */

        FontSelector selector = getSelector(defFont);
        Phrase ph = selector.process(value);
        ph.setMultipliedLeading(1.3f);
        return ph;

    }

    static FontSelector getSelector(Font defFont) {
        FontSelector selector = new FontSelector();
        selector.addFont(defFont);

        /**
         * CJK file size is 17 MB so future by downloading
         * */
//        selector.addFont(FontFactory.getFont("/assets/lang/cjk.otf", BaseFont.IDENTITY_H, defFont.getSize(), defFont.getStyle(), defFont.getColor()));

//        selector.addFont(FontFactory.getFont("/assets/lang/Devanagari.ttf", BaseFont.IDENTITY_H, defFont.getSize(), defFont.getStyle(), defFont.getColor()));
        selector.addFont(FontFactory.getFont("/assets/lang/Russian.ttf", BaseFont.IDENTITY_H, defFont.getSize(), defFont.getStyle(), defFont.getColor()));
//        selector.addFont(FontFactory.getFont("/assets/lang/Tamil.ttf", BaseFont.IDENTITY_H, defFont.getSize(), defFont.getStyle(), defFont.getColor()));
//        selector.addFont(FontFactory.getFont("/assets/lang/Bengali.ttf", BaseFont.IDENTITY_H, defFont.getSize(), defFont.getStyle(), defFont.getColor()));
//        selector.addFont(FontFactory.getFont("/assets/lang/NotoSerifThai-Regular.ttf", BaseFont.IDENTITY_H, defFont.getSize(), defFont.getStyle(), defFont.getColor()));

        /** Listing fonts implementation ||  We can make this font color dynamic acc to needs */
        Font symbolFont2 = new Font(Font.FontFamily.ZAPFDINGBATS, defFont.getSize(), defFont.getStyle());
        selector.addFont(symbolFont2);


        /**
         *  ARABIC and URDU characters are not rendering correctly.
         *  */
//        selector.addFont(FontFactory.getFont("/assets/lang/Arabic.ttf", BaseFont.IDENTITY_H, defFont.getSize(), defFont.getStyle(), defFont.getColor()));
//        selector.addFont(FontFactory.getFont("/assets/lang/Urdu.ttf", BaseFont.IDENTITY_H, defFont.getSize(), defFont.getStyle(), defFont.getColor()));

        return selector;

    }

    public static String getCreatedAt(Context context, UserDetailsModel userDetailsModel) {

        if (!SkuUtils.checkIfAlreadySubscribed(context)) {
//            if (AppUtils.isWaterMarkEnabled(context)) {
//                return context.getResources().getString(R.string.created_at) + " " + AppConstants.WEB_URL;
//            } else {
//                if (!userDetailsModel.getAboutModel().getEmail().trim().isEmpty()) {
//                    return context.getResources().getString(R.string.email) + ": " + userDetailsModel.getOtherModel().getPersonalWebsite();
//                }
//            }
            if (!userDetailsModel.getOtherModel().getPersonalWebsite().trim().isEmpty()) {
                return userDetailsModel.getOtherModel().getPersonalWebsite();
            }
        } else {
            if (!userDetailsModel.getOtherModel().getPersonalWebsite().trim().isEmpty()) {
                return userDetailsModel.getOtherModel().getPersonalWebsite();
            }
        }
        return "";
    }

    public static Paragraph createSpacing(float spacing) {
        Paragraph paragraph = new Paragraph(" ");
        paragraph.setExtraParagraphSpace(spacing);
        return paragraph;
    }


    public static PDFImageModel pdfToBitmap(Context context, File pdfFile) {
        return renderPdf(context, pdfFile, 3);
    }

    /** Upper bound for the combined preview bitmap (RGB_565, 2 bytes per pixel). */
    private static final long MAX_PREVIEW_BYTES = 24L * 1024 * 1024;
    private static final int PAGE_GAP_PX = 4;

    /**
     * Renders every page of {@code pdfFile} into one tall preview bitmap at 1/{@code divisor} of the
     * screen density. Pages are drawn straight at the final size (the old code rendered each page at
     * full density first, about 50 MB per page, and crashed with OutOfMemoryError), and the total is
     * capped at MAX_PREVIEW_BYTES. Returns null for a missing, empty or unreadable PDF.
     */
    public static PDFImageModel renderPdf(Context context, File pdfFile, int divisor) {
        if (pdfFile == null || !pdfFile.exists() || pdfFile.length() == 0) return null;
        ParcelFileDescriptor fd = null;
        PdfRenderer renderer = null;
        try {
            fd = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY);
            renderer = new PdfRenderer(fd);
            final int pageCount = renderer.getPageCount();
            if (pageCount == 0) return null;

            int maxWidthPt = 0;
            long totalHeightPt = 0;
            int[] heightsPt = new int[pageCount];
            int[] widthsPt = new int[pageCount];
            for (int i = 0; i < pageCount; i++) {
                PdfRenderer.Page page = renderer.openPage(i);
                widthsPt[i] = page.getWidth();
                heightsPt[i] = page.getHeight();
                page.close();
                maxWidthPt = Math.max(maxWidthPt, widthsPt[i]);
                totalHeightPt += heightsPt[i];
            }

            float scale = context.getResources().getDisplayMetrics().densityDpi / 72f / divisor;
            long bytes = (long) (maxWidthPt * scale) * (long) (totalHeightPt * scale + PAGE_GAP_PX * pageCount) * 2;
            if (bytes > MAX_PREVIEW_BYTES) scale *= (float) Math.sqrt((double) MAX_PREVIEW_BYTES / bytes);

            int outWidth = Math.max(1, Math.round(maxWidthPt * scale));
            int outHeight = 0;
            for (int h : heightsPt) outHeight += Math.max(1, Math.round(h * scale)) + PAGE_GAP_PX;
            Bitmap out = Bitmap.createBitmap(outWidth, outHeight, Bitmap.Config.RGB_565);
            Canvas canvas = new Canvas(out);
            canvas.drawColor(Color.WHITE);

            int top = 0;
            for (int i = 0; i < pageCount; i++) {
                int w = Math.max(1, Math.round(widthsPt[i] * scale));
                int h = Math.max(1, Math.round(heightsPt[i] * scale));
                Bitmap pageBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); // render() needs ARGB_8888
                pageBitmap.eraseColor(Color.WHITE);
                PdfRenderer.Page page = renderer.openPage(i);
                page.render(pageBitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                page.close();
                canvas.drawBitmap(pageBitmap, 0f, top, null);
                pageBitmap.recycle();
                top += h + PAGE_GAP_PX;
            }
            return new PDFImageModel(out, pageCount);
        } catch (Exception | OutOfMemoryError ex) {
            ex.printStackTrace();
            return null;
        } finally {
            try {
                if (renderer != null) renderer.close();
                if (fd != null) fd.close();
            } catch (Exception ignored) {
            }
        }
    }


    public static float getPageMargin(Context context) {
        String val = AppUtils.getDataFromPreferences(context, SettingConstants.SEEK_BAR_PAGE_MARGIN);
        if (val != null && !val.trim().isEmpty()) {
            return Float.parseFloat(val);
        }
        return 0;
    }

    public static float getPageMarginLetter(Context context) {
        String val = AppUtils.getDataFromPreferences(context, SettingConstants.SEEK_BAR_PAGE_MARGIN_LETTER);
        if (val != null && !val.trim().isEmpty()) {
            return Float.parseFloat(val);
        }
        return 0;
    }

}

