package com.mobotechnology.cvmaker.app_utils;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;

import androidx.annotation.RequiresApi;
import androidx.core.content.FileProvider;

import com.mobotechnology.cvmaker.BuildConfig;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.listener.OnResumeSaved;

import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;

//import android.support.annotation.RequiresApi;
//import android.support.v4.content.FileProvider;

/**
 * Created by bipin on 1/16/17.
 */

public class FileUtils {


    public static boolean externalMemoryAvailable() {
        return android.os.Environment.getExternalStorageState().equals(
                android.os.Environment.MEDIA_MOUNTED);
    }


    /**
     * Get available internal Memory Size
     */
    public static String getAvailableInternalMemorySize() {
        File path = Environment.getDataDirectory();
        StatFs stat = new StatFs(path.getPath());
        long blockSize = stat.getBlockSize();
        long availableBlocks = stat.getAvailableBlocks();
        return formatSize(availableBlocks * blockSize);
    }


    /**
     * Get total internal memory size
     */
    public static String getTotalInternalMemorySize() {
        File path = Environment.getDataDirectory();
        StatFs stat = new StatFs(path.getPath());
        long blockSize = stat.getBlockSize();
        long totalBlocks = stat.getBlockCount();
        return formatSize(totalBlocks * blockSize);
    }


    /**
     * Get available external memory size
     */
    public static String getAvailableExternalMemorySize() {
        if (externalMemoryAvailable()) {
            File path = Environment.getExternalStorageDirectory();
            StatFs stat = new StatFs(path.getPath());
            long blockSize = stat.getBlockSize();
            long availableBlocks = stat.getAvailableBlocks();
            return formatSize(availableBlocks * blockSize);
        } else {
            return "ERROR: getAvailableExternalMemorySize";
        }
    }


    /**
     * Get total external memory size
     */
    public static String getTotalExternalMemorySize() {
        if (externalMemoryAvailable()) {
            File path = Environment.getExternalStorageDirectory();
            StatFs stat = new StatFs(path.getPath());
            long blockSize = stat.getBlockSize();
            long totalBlocks = stat.getBlockCount();
            return formatSize(totalBlocks * blockSize);
        } else {
            return "ERROR: getTotalExternalMemorySize";
        }
    }


    /**
     * Return data format
     */
    private static String formatSize(long size) {
        String suffix = null;

        if (size >= 1024) {
            suffix = "KB";
            size /= 1024;
            if (size >= 1024) {
                suffix = "MB";
                size /= 1024;
            }
        }

        StringBuilder resultBuffer = new StringBuilder(Long.toString(size));

        int commaOffset = resultBuffer.length() - 3;
        while (commaOffset > 0) {
            resultBuffer.insert(commaOffset, ',');
            commaOffset -= 3;
        }

        if (suffix != null) resultBuffer.append(suffix);
        return resultBuffer.toString();
    }


    /**
     * Requires JELLY_BEAN
     */
    @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN)
    public static void getRamSize(Context context) {

        ActivityManager actManager = (ActivityManager) context.getSystemService(context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo memInfo = new ActivityManager.MemoryInfo();
        actManager.getMemoryInfo(memInfo);
        long totalMemory = memInfo.totalMem;

    }


    /**
     * API 9
     */
    public static void getInternalAndExternalStorage(Context context) {

        long freeBytesInternal = new File(context.getFilesDir().getAbsoluteFile().toString()).getFreeSpace();
        long freeBytesExternal = new File(context.getExternalFilesDir(null).toString()).getFreeSpace();

    }


    /**
     * Handling for Android version 7.0
     */
    public static Uri getFileUri(File filePath, Context context) {
        Uri path;
        if (Build.VERSION.SDK_INT <= 23) {

            path = Uri.fromFile(filePath);

        } else {

            path = FileProvider.getUriForFile(context,
                    BuildConfig.APPLICATION_ID + ".provider",
                    filePath);

        }
        return path;
    }


    /**
     * @param context activity context
     * @return boolean value
     */
    public static boolean canDisplayPdf(Context context) {
        PackageManager packageManager = context.getPackageManager();
        Intent testIntent = new Intent(Intent.ACTION_VIEW);
        testIntent.setType("application/pdf");
        if (packageManager.queryIntentActivities(testIntent, PackageManager.MATCH_DEFAULT_ONLY).size() > 0) {
            return true;
        } else {
            return false;
        }
    }

    public static boolean isExternalStorageReadOnly() {
        String extStorageState = Environment.getExternalStorageState();
        if (Environment.MEDIA_MOUNTED_READ_ONLY.equals(extStorageState)) {
            return true;
        }
        return false;
    }

    public static boolean isExternalStorageAvailable() {
        String extStorageState = Environment.getExternalStorageState();
        if (Environment.MEDIA_MOUNTED.equals(extStorageState)) {
            return true;
        }
        return false;
    }

    // Copy the source file to target file.
    // In case the dst file does not exist, it is created
    public static File copyFileToCache(File from, File to) {

        try {
            InputStream in = new FileInputStream(from);
            OutputStream out = new FileOutputStream(to);

            // Copy the bits from instream to outstream
            byte[] buf = new byte[1024];
            int len;

            while ((len = in.read(buf)) > 0) {
                out.write(buf, 0, len);
            }

            in.close();
            out.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return to;
    }

    public static void deleteTempFilesFromCache(Context context) {
        if (Build.VERSION.SDK_INT > 28) {
            try {
                File dir = context.getFilesDir();
                File[] dd = dir.listFiles();
                if (dd != null) {
                    for (int i = 0; i < dd.length; i++) {
                        String filePath = dd[i].getPath();
                        if (filePath.contains(AppConstants.CACHE_FILE_NAME + ".pdf") || filePath.contains(AppConstants.FILE_LETTER_CODE + ".pdf")) {

                        } else if (filePath.contains(".pdf")) {
                            boolean val = dd[i].delete();
                            if (val) {
                                Log.d("", "");
                            }
                        }
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

    }

    public static void saveFilesToExternalStorageTemporary(Activity context, String enteredFileName, String fileType) {

        if (Build.VERSION.SDK_INT > 28) {

            File cacheFileSrc = new File(context.getFilesDir() + "/" + fileType + ".pdf");
            copyFileToCache(cacheFileSrc, new File(context.getFilesDir() + "/", enteredFileName + ".pdf"));

            if (cacheFileSrc.exists()) {
                Log.d("", "");
            } else {
                Log.d("", "");
            }

//            try {
            /** Note: This will save the file every time when user tries to email, share the resume.
             *  So better approach will  be save in cache and delete the cache file in onStop() activity
             * */
//                FileUtilsQ.savePDFFile(context, cacheFileSrc, enteredFileName);
//            } catch (IOException e) {
//                e.printStackTrace();
//            }

        } else {

            try {

                String path = Environment.getExternalStorageDirectory().getAbsolutePath() + "/" + AppConstants.RESUME_BUILDER_FOLDER;

                File dir = new File(path);
                if (!dir.exists())
                    dir.mkdirs();

//            File destinationPath = new File(dir, AppConstants.FILE_CODE_EXTERNAL + ".pdf");
                File destinationPath = new File(dir, enteredFileName + ".pdf");
//            File cacheFileSrc = new File(context.getFilesDir() + "/" + enteredFileName + ".pdf");
                File cacheFileSrc = new File(context.getFilesDir() + "/" + fileType + ".pdf");
                byte bytes[] = fileToBytes(cacheFileSrc);

                try {
                    FileOutputStream fos = new FileOutputStream(destinationPath);
                    assert bytes != null;
                    fos.write(bytes);
                    fos.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }

            } catch (Exception ex) {
                ex.printStackTrace();
            }

        }


    }

    private static void deleteCacheFilesDirFiles(Context context) {

        File dirFiles = context.getFilesDir();
        for (String fileName : dirFiles.list()) {
            AppUtils.showLog("PUKUUU", fileName);
        }

    }

    public static String getSelectedFileName(Context context) {

        String user_name = AppUtils.getDataFromPreferences(context, AppConstants.USER_NAME);
        String selected_template_name = AppUtils.getDataFromPreferences(context, AppConstants.SELECTED_TEMPLATE_NAME);

        return user_name + " - " + selected_template_name;
    }

    public static String getSelectedFileNameOnly(Context context) {

        return AppUtils.getDataFromPreferences(context, AppConstants.SELECTED_TEMPLATE_NAME);

    }

    /**
     * Note: cacheFileName depends upon MyLetter.pdf or MyResume.pdf
     */
    public static void saveFilesToExternalStorage(Activity context, String fileName, String cacheFileName) {

        OnResumeSaved onResumeSaved;
        onResumeSaved = (OnResumeSaved) context;


        if (Build.VERSION.SDK_INT > 28) {

            // MediaStore insert + copy run off the main thread (this was an ANR in Play vitals)
            File cacheFileSrc = new File(context.getFilesDir() + "/" + cacheFileName + ".pdf");
            final Context app = context.getApplicationContext();
            Io.run(context, () -> FileUtilsQ.savePDFFile(app, cacheFileSrc, fileName), uri -> {
                if (uri != null) {
                    onResumeSaved.onFileSavedToExternalStorageSuccess(true);
                } else {
                    onResumeSaved.onFileSavedToExternalStorageFailed(new IOException(""));
                }
            });


        } else if (AppUtils.checkIfAlreadyHaveStoragePermission(context)) {

            String path = Environment.getExternalStorageDirectory().getAbsolutePath() + "/" + AppConstants.RESUME_BUILDER_FOLDER;

            File dir = new File(path);
            if (!dir.exists())
                dir.mkdirs();

            String file_name = "";
            if (!fileName.isEmpty()) {
                file_name = fileName;
            } else {
                file_name = getSelectedFileName(context);
            }

            File destinationPath = new File(dir, file_name + ".pdf");
            File cacheFileSrc = new File(context.getFilesDir() + "/" + cacheFileName + ".pdf");
            byte bytes[] = fileToBytes(cacheFileSrc);

            try {
                FileOutputStream fos = new FileOutputStream(destinationPath);
                assert bytes != null;
                fos.write(bytes);
                fos.close();
                onResumeSaved.onFileSavedToExternalStorageSuccess(true);
            } catch (IOException e) {
                e.printStackTrace();
                onResumeSaved.onFileSavedToExternalStorageFailed(e);
            }

        } else {

            AppUtils.requestForStoragePermission(context);

        }


    }

    /**
     * May be we can use later
     */
    public static boolean saveProfileBitmapImage(Activity context, Bitmap bitmap) {

        /** permission should be check initially */
        if (AppUtils.checkIfAlreadyHaveStoragePermission(context)) {

            //get path to external storage (SD card)
            String path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES) + "";
            File imageFile = new File(path);

            //create storage directories, if they don't exist
            if (!imageFile.exists())
                imageFile.mkdirs();

            try {
                String filePath = imageFile.toString() + "/profile.jpg";
                FileOutputStream fileOutputStream = new FileOutputStream(filePath);

                BufferedOutputStream bos = new BufferedOutputStream(fileOutputStream);

                //choose another format if PNG doesn't suit you
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, bos);

                bos.flush();
                bos.close();

            } catch (FileNotFoundException e) {
                Log.w("TAG", "Error saving image file: " + e.getMessage());
                AppUtils.showToast(context, e.getMessage());
                return false;
            } catch (IOException e) {
                Log.w("TAG", "Error saving image file: " + e.getMessage());
                AppUtils.showToast(context, e.getMessage());
                return false;
            } catch (Exception ex) {
                ex.printStackTrace();
                AppUtils.showToast(context, ex.getMessage());
            }

            return true;

        } else {

            AppUtils.requestForStoragePermission(context);
            return false;

        }

    }

    /**
     * May be we can use later
     */
    public static Bitmap getProfileBitmapImage() {

        /** need to check if file exist */
        File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "/profile.jpg");
        return BitmapFactory.decodeFile(file.getAbsolutePath());

    }


    private static byte[] fileToBytes(File file) {
        FileInputStream input = null;
        if (file.exists()) try {
            input = new FileInputStream(file);
            int len = (int) file.length();
            byte[] data = new byte[len];
            int count, total = 0;
            while ((count = input.read(data, total, len - total)) > 0) total += count;
            return data;
        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            if (input != null) try {
                input.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        return null;
    }

    public static boolean isTempFileIsExists(Context context) {

        File tempFile = new File(context.getFilesDir() + "/" + AppConstants.CACHE_FILE_NAME + ".pdf");
        if (tempFile.exists()) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * Get string from JSON file
     **/
    public static String loadJSONStringFromAssetFile(Context context, String fileName) {
        String json = "";
        try {
            InputStream is = context.getAssets().open(fileName);

            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, "UTF-8");

        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
        return json;

    }

    /**
     * @param encodedString
     * @return bitmap (from given string)
     */
    /** Decodes an image no larger than about maxSide pixels on its longest side; null if it cannot be read. */
    public static Bitmap decodeSampled(android.content.ContentResolver resolver, android.net.Uri uri, int maxSide) {
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            try (java.io.InputStream in = resolver.openInputStream(uri)) {
                BitmapFactory.decodeStream(in, null, o);
            }
            o.inSampleSize = 1;
            while (Math.max(o.outWidth, o.outHeight) / (o.inSampleSize * 2) >= maxSide) o.inSampleSize *= 2;
            o.inJustDecodeBounds = false;
            try (java.io.InputStream in = resolver.openInputStream(uri)) {
                return BitmapFactory.decodeStream(in, null, o);
            }
        } catch (Exception | OutOfMemoryError e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Bitmap stringToBitMap(String encodedString) {
        if (encodedString == null || encodedString.trim().isEmpty()) {
            return null;
        }
        try {
            byte[] encodeByte = Base64.decode(encodedString, Base64.DEFAULT); // TODO OUT OF MEMORY ERROR :may cause save encodedString to too lengthy
            // Photos picked in the app are 500px, but synced/old data can be a full camera photo, which hung
            // resume generation on a real phone: decode at most ~1000px (every use draws it at 500px or less).
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(encodeByte, 0, encodeByte.length, o);
            o.inSampleSize = 1;
            while (Math.max(o.outWidth, o.outHeight) / (o.inSampleSize * 2) >= 1000) o.inSampleSize *= 2;
            o.inJustDecodeBounds = false;
            return BitmapFactory.decodeByteArray(encodeByte, 0, encodeByte.length, o);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String bitMapToString(Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled()) {
            return "";
        }
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos);
            byte[] b = baos.toByteArray();
            return Base64.encodeToString(b, Base64.DEFAULT);
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        } finally {
            try {
                baos.close();
            } catch (IOException ignored) {}
        }
    }

    public static String getFileNameFromURI(Context context, Uri contentURI) {
        String result;
        Cursor cursor = context.getContentResolver().query(contentURI, null, null, null, null);
        if (cursor == null) {
            result = contentURI.getPath();
        } else {
            cursor.moveToFirst();
            int idx = cursor.getColumnIndex(MediaStore.Images.ImageColumns.DISPLAY_NAME);
            result = cursor.getString(idx);
            cursor.close();
        }
        return result;
    }

    public static String getExportedFileListSize() {

        ArrayList<String> stringArrayList = new ArrayList<>();
        try {
            String folderPath = Environment.getExternalStorageDirectory() + "/"
                    + AppConstants.RESUME_BUILDER_FOLDER;

            Log.d("Files", "Path: " + folderPath);
            File f = new File(folderPath);
            if (!f.exists())
                f.mkdirs();
            File file[] = f.listFiles();
            Log.d("Files", "Size: " + file.length);
            for (File aFile : file) {
                String name = aFile.getName();
                stringArrayList.add(name);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return stringArrayList.size() + "";

    }

}
