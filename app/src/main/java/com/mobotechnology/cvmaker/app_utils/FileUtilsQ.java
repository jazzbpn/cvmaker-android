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
            if (uri != null && isUriExist == null) resolver.delete(uri, null, null);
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

        Long id = getIdFromDisplayName(context, displayName);
        return id == null ? null : Uri.parse(extUri.toString() + "/" + id);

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
            try (Cursor cursor = cr.query(extUri, projection, selectionMimeType, selectionArgsPdf, sortOrder)) {
                if (cursor == null) return uriList;
                int idColumn = cursor.getColumnIndexOrThrow(projection[0]);
                int nameColumn = cursor.getColumnIndexOrThrow(projection[1]);
                while (cursor.moveToNext()) {
                    Uri fileUri = Uri.parse(extUri.toString() + "/" + cursor.getLong(idColumn));
                    uriList.add(new FileModel(cursor.getString(nameColumn), fileUri));
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return uriList;
    }

    public static Long getIdFromDisplayName(Context context, String displayName) {
        String[] projection;
        projection = new String[]{MediaStore.Downloads._ID};

        try (Cursor cursor = context.getContentResolver().query(extUri, projection,
                MediaStore.Downloads.DISPLAY_NAME + " LIKE ?", new String[]{displayName}, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getLong(cursor.getColumnIndexOrThrow(projection[0]));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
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

        // Fixed buffer: in.available() is often 0 for content streams, and a 0-byte buffer made this loop forever.
        File mFile = new File(context.getCacheDir().getPath() + "/a.pdf");
        try (InputStream in = context.getContentResolver().openInputStream(uri);
             FileOutputStream os = new FileOutputStream(mFile)) {
            if (in == null) return null;
            final byte[] buffer = new byte[8 * 1024];
            int read;
            while ((read = in.read(buffer)) != -1) {
                os.write(buffer, 0, read);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            mFile.delete();
            return null;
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


