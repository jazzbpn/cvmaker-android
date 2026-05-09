package com.mobotechnology.cvmaker.app_utils;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.ParcelFileDescriptor;
import android.provider.MediaStore;
import android.webkit.MimeTypeMap;

import androidx.annotation.RequiresApi;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;

@RequiresApi(api = Build.VERSION_CODES.Q)
public class FileUtilsQ {

    private static Uri extUri = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL);
    private static String relativeLocation = Environment.DIRECTORY_DOWNLOADS + File.separator + "ResumeBuilder";

    public static Uri savePDFFile(final Context context, File file,
                                  final String displayName) throws IOException {

        // Note: Once app is removed all the files listed remains in the local storage
        // 1. When app is re-download and we cannot see the last created files by our app
        // 2. So, If we want to save the file there will be the name conflict within the previous saved files.
        // 3. So, for now using System.currentTimeMillis.. save the case.
        final ContentValues contentValues = new ContentValues();
        contentValues.put(MediaStore.Downloads.DISPLAY_NAME, displayName + ".pdf");
        contentValues.put(MediaStore.Downloads.MIME_TYPE, "files/pdf");
        contentValues.put(MediaStore.Downloads.RELATIVE_PATH, relativeLocation);
        contentValues.put(MediaStore.Downloads.BUCKET_ID, System.currentTimeMillis() + "");
        final ContentResolver resolver = context.getContentResolver();
        OutputStream stream = null;
        Uri uri = null;

        Uri isUriExist = getUriFromDisplayName(context, displayName + ".pdf");

        try {
            if (isUriExist == null) {
                uri = resolver.insert(extUri, contentValues);
            } else {
                uri = isUriExist;
            }
            if (uri != null) {
                ParcelFileDescriptor pfd;
                try {
                    pfd = context.getContentResolver().openFileDescriptor(uri, "w");
                    assert pfd != null;
                    FileOutputStream out = new FileOutputStream(pfd.getFileDescriptor());

                    byte[] buf = new byte[4 * 1024];
                    int len;
                    FileInputStream in = new FileInputStream(file);
                    while ((len = in.read(buf)) > 0) {
                        out.write(buf, 0, len);
                    }
                    out.close();
                    in.close();
                    pfd.close();
                } catch (Exception e) {
                    e.printStackTrace();
                    return null;
                }
                contentValues.clear();
                contentValues.put(MediaStore.Downloads.IS_PENDING, 0);
                context.getContentResolver().update(uri, contentValues, null, null);
                stream = resolver.openOutputStream(uri);
                if (stream == null) {
                    throw new IOException("Failed to get output stream.");
                }

            }
            return uri;


        } catch (IOException e) {
            // Don't leave an orphan entry in the MediaStore
            resolver.delete(uri, null, null);
            return null;
        } finally {
            if (stream != null) {
                stream.close();
            }
        }

    }


    public static Uri getUriFromDisplayName(Context context, String displayName) {

        String[] projection;
        projection = new String[]{MediaStore.Downloads._ID};

        // TODO This will break if we have no matching item in the MediaStore.
        Cursor cursor = context.getContentResolver().query(extUri, projection,
                MediaStore.Downloads.DISPLAY_NAME + " LIKE ?", new String[]{displayName}, null);
        if (cursor != null) {
            cursor.moveToFirst();

            if (cursor.getCount() > 0) {
                int columnIndex = cursor.getColumnIndex(projection[0]);
                long fileId = cursor.getLong(columnIndex);

                cursor.close();
                return Uri.parse(extUri.toString() + "/" + fileId);
            }
        }

        return null;

    }

    public static boolean deleteFileUsingDisplayName(Context context, String displayName) {

        Uri uri = getUriFromDisplayName(context, displayName);
        if (uri != null) {
            final ContentResolver resolver = context.getContentResolver();
            String[] selectionArgsPdf = new String[]{displayName};

            try {
                resolver.delete(uri, MediaStore.Downloads.DISPLAY_NAME + "=?", selectionArgsPdf);
                return true;
            } catch (Exception ex) {
                ex.printStackTrace();
                // show some alert message
            }
        }
        return false;

    }


    public static ArrayList<FileModel> getExternalPDFFileList(Context context) {
        ArrayList<FileModel> uriList = new ArrayList<>();
        try {
            ContentResolver cr = context.getContentResolver();

            String[] projection = {MediaStore.Downloads._ID, MediaStore.Downloads.DISPLAY_NAME};
//            String selection = MediaStore.Downloads.MEDIA_TYPE + "="
//                    + MediaStore.Downloads.MEDIA_TYPE;
            String[] selectionArgs = null;
            String selectionMimeType = MediaStore.Downloads.MIME_TYPE + "=?";
            String mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension("pdf");
            String[] selectionArgsPdf = new String[]{mimeType};

            String sortOrder = android.provider.MediaStore.Downloads.DATE_TAKEN + " DESC";
            Cursor cursor = cr.query(extUri, projection, selectionMimeType, selectionArgsPdf, sortOrder);

            assert cursor != null;
            for (cursor.moveToFirst(); !cursor.isAfterLast(); cursor.moveToNext()) {
                int columnIndex = cursor.getColumnIndex(projection[0]);
                long fileId = cursor.getLong(columnIndex);
                Uri fileUri = Uri.parse(extUri.toString() + "/" + fileId);
                String displayName = cursor.getString(cursor.getColumnIndex(projection[1]));
                uriList.add(new FileModel(displayName, fileUri));
            }
            cursor.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return uriList;
    }

    public static Long getIdFromDisplayName(Context context, String displayName) {
        String[] projection;
        projection = new String[]{MediaStore.Downloads._ID};

        // TODO This will break if we have no matching item in the MediaStore.
        Cursor cursor = context.getContentResolver().query(extUri, projection,
                MediaStore.Downloads.DISPLAY_NAME + " LIKE ?", new String[]{displayName}, null);
        assert cursor != null;
        cursor.moveToFirst();

        if (cursor.getCount() > 0) {
            int columnIndex = cursor.getColumnIndex(projection[0]);
            long fileId = cursor.getLong(columnIndex);

            cursor.close();
            return fileId;
        }
        return null;
    }

    public static String getFilenameFromUri(Context context, Uri uri) {

        Cursor cursor = null;
        final String[] projection = {
                MediaStore.MediaColumns.DISPLAY_NAME
        };

        try {
            cursor = context.getContentResolver().query(uri, projection, null, null,
                    null);
            if (cursor != null && cursor.moveToFirst()) {
                final int index = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME);
                return cursor.getString(index);
            }
        } finally {
            if (cursor != null)
                cursor.close();
        }
        return null;
    }

    public static File createFileFromContentUri(Context context, Uri uri) {

        File mFile = null;

        try {
            InputStream in = context.getContentResolver().openInputStream(uri);
            int bufferSize = Math.min(in.available(), 1024 * 4);
            final byte[] buffers = new byte[bufferSize];
            mFile = new File(context.getCacheDir().getPath() + "/a.pdf");
            FileOutputStream os = new FileOutputStream(mFile);

            int read = 0;
            while ((read = in.read(buffers)) != -1) {
                os.write(buffers, 0, read);
            }
            in.close();
            os.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return mFile;
    }

    //@Note: If file is already listed by the uninstalled app cannot be modified so, show popup mentioning file already exists in the folder
    public static FileModel renameFile(Context context, String newDisplayName, String displayName) {

        try {
            Long id = getIdFromDisplayName(context, displayName);
            if (id != null) {
                ContentResolver resolver = context.getContentResolver();
                Uri mUri = ContentUris.withAppendedId(extUri, id);
                ContentValues contentValues = new ContentValues();

                contentValues.put(MediaStore.Downloads.IS_PENDING, 1);
                resolver.update(mUri, contentValues, null, null);

                contentValues.clear();
                contentValues.put(MediaStore.Downloads.DISPLAY_NAME, newDisplayName);
                contentValues.put(MediaStore.Downloads.IS_PENDING, 0);
                resolver.update(mUri, contentValues, null, null);
                return new FileModel(newDisplayName, mUri);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return null;
    }

}


