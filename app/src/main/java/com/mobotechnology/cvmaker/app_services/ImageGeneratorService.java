package com.mobotechnology.cvmaker.app_services;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.pdf.PdfRenderer;
import android.os.AsyncTask;
import android.os.ParcelFileDescriptor;

import com.mobotechnology.cvmaker.templates.model_utils.ImageGeneratorCallback;
import com.mobotechnology.cvmaker.templates.model_utils.PDFImageModel;

import java.io.File;
import java.util.ArrayList;


public class ImageGeneratorService extends AsyncTask<String, Integer, PDFImageModel> {

    @SuppressLint("StaticFieldLeak")
    private Context context;
    private File file;
    private ImageGeneratorCallback callback;

    public ImageGeneratorService(Context context, File file, ImageGeneratorCallback callback) {

        this.context = context;
        this.file = file;
        this.callback = callback;

    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
    }


    @Override
    protected PDFImageModel doInBackground(String... strings) {
        return createImage(context, file);
    }

    @Override
    protected void onPostExecute(PDFImageModel model) {
        super.onPostExecute(model);
        if (model.isNotNull()) {
            callback.onImageGenerated(model);
        } else {
            callback.onFailed();
        }

    }


    /**
     * Method for creating a pdf file from text, saving it then opening it for display
     */
    public PDFImageModel createImage(Context context, File file) {


        /** Check if page split or not acc to prefs. By default, the page setting will be split case. */
        ArrayList<Bitmap> bitmaps = new ArrayList<>();

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            try {
                PdfRenderer renderer = new PdfRenderer(ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY));

                Bitmap bitmap;
                final int pageCount = renderer.getPageCount();
                for (int i = 0; i < pageCount; i++) {
                    PdfRenderer.Page page = renderer.openPage(i);

                    int width = context.getResources().getDisplayMetrics().densityDpi / 72 * page.getWidth();
                    int height = context.getResources().getDisplayMetrics().densityDpi / 72 * page.getHeight();
                    bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);

                    // Paint bitmap before rendering
                    Canvas canvas = new Canvas(bitmap);
                    canvas.drawColor(Color.WHITE);
                    canvas.drawBitmap(bitmap, 0, 0, null);

                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                    bitmaps.add(bitmap);

                    // close the page
                    page.close();

                }

                // close the renderer
                renderer.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        return new PDFImageModel(combineImages(context, bitmaps), bitmaps.size());

    }

    public static Bitmap combineImages(Context context, ArrayList<Bitmap> bitmaps) { // can add a 3rd parameter 'String loc' if you want to save the new image - left some code to do that at the bottom
        int width, height = 0;
        width = bitmaps.get(0).getWidth();
        for (int i = 0; i < bitmaps.size(); i++) {
            height += bitmaps.get(i).getHeight();
        }
        Bitmap newBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565); // TODO this line has out of memory error
        int mb = newBitmap.getByteCount();
        Canvas canvas = new Canvas(newBitmap);

        float top = 0f;
        for (int i = 0; i < bitmaps.size(); i++) {
            canvas.drawBitmap(bitmaps.get(i), 0f, top, null);
            top += bitmaps.get(i).getHeight() + 8;
        }
        Bitmap bitmap = Bitmap.createScaledBitmap(newBitmap, newBitmap.getWidth() / 4, newBitmap.getHeight() / 4, true); /** Passing filter = false will result in a blocky, pixellated image. Passing filter = true will give you smoother edges. */
        int mb1 = bitmap.getByteCount();
//        Bitmap compressedBitmap = compressImage(context, bitmap);
//        int mb2 = compressedBitmap.getByteCount();


        return bitmap;
    }

//    private static Bitmap compressImage(Context context, Bitmap bitmap) {
//        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
//        bitmap.compress(Bitmap.CompressFormat.JPEG, 70, byteArrayOutputStream);//Compression quality, here 100 means no compression, the storage of compressed data to baos
//        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(byteArrayOutputStream.toByteArray());//The storage of compressed data in the baos to ByteArrayInputStream
//        Bitmap dd = BitmapFactory.decodeStream(byteArrayInputStream);
//        return dd;
//    }

}




