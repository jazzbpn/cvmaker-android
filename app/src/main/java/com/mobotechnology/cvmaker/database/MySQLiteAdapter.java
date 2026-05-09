package com.mobotechnology.cvmaker.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.templates.model_utils.PDFImageModel;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

/**
 * Created by Dell on 10/30/2015.
 */
public class MySQLiteAdapter {

    private MySQLiteHelper helper;
    private static SQLiteDatabase database;
    private static final String TAG = MySQLiteAdapter.class.getSimpleName();

    public MySQLiteAdapter(Context context) {
        helper = new MySQLiteHelper(context);
        database = helper.getWritableDatabase();
    }


    /**
     * Insert  into USER_DATA_TABLE
     */
    public static long insertIntoUserDataTable(String userJsonData, String fullName, String templateName) {

        // First check if already have same data then upgrade first delete and insert UPDATE
        AppUtils.showLog(TAG, "insertIntoUserDataTable" + userJsonData);
        long id = -1;

        if (checkIfUserDataExists(fullName + "_" + AppUtils.getCvModelNumber(templateName))) {

            deleteUserDataFromUsersTable(fullName + "_" + AppUtils.getCvModelNumber(templateName));

            ContentValues contentValues = new ContentValues();
            contentValues.put(MySQLiteHelper.USER_ID, "1");
            contentValues.put(MySQLiteHelper.FULL_NAME, fullName + "_" + AppUtils.getCvModelNumber(templateName));
            contentValues.put(MySQLiteHelper.TEMPLATE_NAME, templateName);
            contentValues.put(MySQLiteHelper.JSON_DATA, userJsonData);

            id = database.insert(MySQLiteHelper.TABLE_USERS_DATA, null, contentValues);
        } else {

            ContentValues contentValues = new ContentValues();
            contentValues.put(MySQLiteHelper.USER_ID, "1");
            contentValues.put(MySQLiteHelper.FULL_NAME, fullName + "_" + AppUtils.getCvModelNumber(templateName));
            contentValues.put(MySQLiteHelper.TEMPLATE_NAME, templateName);
            contentValues.put(MySQLiteHelper.JSON_DATA, userJsonData);

            id = database.replace(MySQLiteHelper.TABLE_USERS_DATA, null, contentValues);

        }

        AppUtils.showLog(TAG, "insertIntoUserDataTable: " + id);
        return id;

    }

    public static long insertIntoUserDataTable(String userJsonData, String templateName) {

        // First check if already have same data then upgrade first delete and insert UPDATE
        AppUtils.showLog(TAG, "insertIntoUserDataTable" + userJsonData);
        long id = -1;

        if (checkIfUserDataExists()) {

            deleteUserDataFromUsersTable();

            ContentValues contentValues = new ContentValues();
            contentValues.put(MySQLiteHelper.USER_ID, "1");
            contentValues.put(MySQLiteHelper.TEMPLATE_NAME, templateName);
            contentValues.put(MySQLiteHelper.JSON_DATA, userJsonData);

            id = database.insert(MySQLiteHelper.TABLE_USERS_DATA, null, contentValues);
        } else {

            ContentValues contentValues = new ContentValues();
            contentValues.put(MySQLiteHelper.USER_ID, "1");
            contentValues.put(MySQLiteHelper.TEMPLATE_NAME, templateName);
            contentValues.put(MySQLiteHelper.JSON_DATA, userJsonData);

            id = database.replace(MySQLiteHelper.TABLE_USERS_DATA, null, contentValues);

        }

        AppUtils.showLog(TAG, "insertIntoUserDataTable: " + id);
        return id;

    }

    /**
     * Get all AboutModel from About Table
     */
    public static String getUserDataFromTable(String fullName) {
        AppUtils.showLog(TAG, "getAboutModel");

        String userJsonData = "";
        String whereClause = MySQLiteHelper.FULL_NAME + " = ? "; // TODO
        String[] selectionArgs = {fullName.substring(0, fullName.lastIndexOf("."))};


        String[] columns = {
                MySQLiteHelper.FULL_NAME,
                MySQLiteHelper.TEMPLATE_NAME,
                MySQLiteHelper.JSON_DATA,

        };

        Cursor cursor = database.query(MySQLiteHelper.TABLE_USERS_DATA, columns, whereClause, selectionArgs, null, null, null);

        if (cursor.moveToFirst()) {

            userJsonData = cursor.getString(2);

        }

        AppUtils.showLog("SAVED_USER_DATA: ", userJsonData);
        return userJsonData;
    }

    /**
     * Get all AboutModel from About Table
     */
    public static String getUserDataFromTable() {
        AppUtils.showLog(TAG, "getAboutModel");

        String userJsonData = "";
        String whereClause = MySQLiteHelper.USER_ID + " = ? "; // TODO
        String[] selectionArgs = {"1"};


        String[] columns = {
                MySQLiteHelper.FULL_NAME,
                MySQLiteHelper.TEMPLATE_NAME,
                MySQLiteHelper.JSON_DATA,

        };

        Cursor cursor = database.query(MySQLiteHelper.TABLE_USERS_DATA, columns, whereClause, selectionArgs, null, null, null);

        if (cursor.moveToFirst()) {

            userJsonData = cursor.getString(2);

        }

        AppUtils.showLog("SAVED_USER_DATA: ", userJsonData);
        return userJsonData;
    }

    /**
     * Get all AboutModel from About Table
     * FULL_NAME = DEMO_TEMPLATE_2
     */
    public static boolean checkIfUserDataExists(String fullName) { // we should check the username comparing with where clause mistake here
        AppUtils.showLog(TAG, "checkIfUserDataExists");

        String whereClause = MySQLiteHelper.FULL_NAME + " = ? "; // TODO
        String[] selectionArgs = {fullName};
        String[] columns = {
                MySQLiteHelper.FULL_NAME,

        };

        Cursor cursor = database.query(MySQLiteHelper.TABLE_USERS_DATA, columns, whereClause, selectionArgs, null, null, null);

        if (cursor.moveToFirst()) {

            return true;

        }

        return false;
    }

    public static boolean checkIfUserDataExists() { // we should check the username comparing with where clause mistake here
        AppUtils.showLog(TAG, "checkIfUserDataExists");

        String whereClause = MySQLiteHelper.USER_ID + " = ? "; // TODO
        String[] selectionArgs = {"1"};
        String[] columns = {
                MySQLiteHelper.USER_ID,

        };

        Cursor cursor = database.query(MySQLiteHelper.TABLE_USERS_DATA, columns, whereClause, selectionArgs, null, null, null);

        if (cursor.moveToFirst()) {

            return true;

        }

        return false;
    }

    /**
     * Deleting data from UserData Table
     */
    public static long deleteUserDataFromUsersTable(String fullName) {


        long id = database.delete(MySQLiteHelper.TABLE_USERS_DATA,
                MySQLiteHelper.FULL_NAME + "=" + "'" + fullName + "'", null);
        AppUtils.showLog(TAG, "Is deleted: " + id);

        return id;
    }

    public static long deleteUserDataFromUsersTable() {


        long id = database.delete(MySQLiteHelper.TABLE_USERS_DATA,
                MySQLiteHelper.USER_ID + "=" + "'" + 1 + "'", null);
        AppUtils.showLog(TAG, "Is deleted: " + id);

        return id;
    }


    /**
     * Template Bitmap save and get.
     */
    public static void insertImageToTable(String imageId, Bitmap bitmap) {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, bos);
        byte[] bArray = bos.toByteArray();

        ContentValues values = new ContentValues();
        values.put(MySQLiteHelper.IMAGE_ID, imageId);
        values.put(MySQLiteHelper.IMAGE, bArray);
        database.insert(MySQLiteHelper.TABLE_BITMAP_DATA, null, values);
        AppUtils.showLog("", "");

    }

    public static Bitmap checkAndGetBitmapExists(String id) { // we should check the username comparing with where clause mistake here
        AppUtils.showLog(TAG, "checkIfUserDataExists");

        String whereClause = MySQLiteHelper.IMAGE_ID + " = ? "; // TODO
        String[] selectionArgs = {id};
        String[] columns = {
                MySQLiteHelper.IMAGE,

        };

        Cursor cursor = database.query(MySQLiteHelper.TABLE_BITMAP_DATA, columns, whereClause, selectionArgs, null, null, null);

        if (cursor.moveToFirst()) {

            ByteArrayInputStream inputStream = new ByteArrayInputStream(cursor.getBlob(0));
            return BitmapFactory.decodeStream(inputStream);

        }

        return null;
    }

    public static int getSavedBitmapsCount() { // we should check the username comparing with where clause mistake here
        Cursor cursor = database.query(MySQLiteHelper.TABLE_BITMAP_DATA, null, null, null, null, null, null);
        AppUtils.showLog("", "" + cursor.getCount());
        return cursor.getCount();
    }

    /**
     * Generated Template image save and get.
     */
    public static void insertImageToTable2(Bitmap bitmap, String pageSize) {
        AppUtils.showLog("TIMER: ", System.currentTimeMillis() + "");
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, bos);
        byte[] bArray = bos.toByteArray();

        ContentValues values = new ContentValues();
        String imageId = "1";
        values.put(MySQLiteHelper.IMAGE_ID, imageId);
        values.put(MySQLiteHelper.PAGES_SIZE, pageSize);
        values.put(MySQLiteHelper.IMAGE, bArray);
        long val = database.update(MySQLiteHelper.TABLE_BITMAP_DATA2, values, null, null);
        if (val <= 0) {
            database.insert(MySQLiteHelper.TABLE_BITMAP_DATA2, null, values);
        }
        AppUtils.showLog("", "");
        AppUtils.showLog("TIMER: ", System.currentTimeMillis() + "");
    }

    public static PDFImageModel checkAndGetBitmapExists2() { // we should check the username comparing with where clause mistake here
        AppUtils.showLog(TAG, "checkIfUserDataExists");

        String id = "1";
        String whereClause = MySQLiteHelper.IMAGE_ID + " = ? "; // TODO
        String[] selectionArgs = {id};
        String[] columns = {
                MySQLiteHelper.IMAGE,
                MySQLiteHelper.PAGES_SIZE,
        };

        Cursor cursor = database.query(MySQLiteHelper.TABLE_BITMAP_DATA2, columns, whereClause, selectionArgs, null, null, null);

        if (cursor.moveToFirst()) {

            ByteArrayInputStream inputStream = new ByteArrayInputStream(cursor.getBlob(0));
            Bitmap bmp = BitmapFactory.decodeStream(inputStream);
            String pageSize = cursor.getString(1);
            return new PDFImageModel(bmp, Integer.parseInt(pageSize));

        }

        return null;
    }
}
