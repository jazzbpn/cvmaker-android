package com.mobotechnology.cvmaker.database;

import android.content.Context;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.mobotechnology.cvmaker.app_utils.AppUtils;

/** Created by Bipin on 12/04/2017. */
public class MySQLiteHelper extends SQLiteOpenHelper {

    private static final String TAG = MySQLiteHelper.class.getSimpleName();

    public static final String DATABASE_NAME = "resume_database";
    public static final int DATABASE_VERSION = 19;


    /** Users Data table */
    public static final String TABLE_USERS_DATA = "table_users_data";
    public static final String USER_ID = "user_id";
    public static final String FULL_NAME = "FULL_NAME";
    public static final String TEMPLATE_NAME = "SELECTED_TEMPLATE_NAME";
    public static final String JSON_DATA = "JSON_DATA";

    private static final String CREATE_USERS_DATA_TABLE = "CREATE TABLE " + TABLE_USERS_DATA + "(" +
            USER_ID + " VARCHAR(255) UNIQUE ," +
            FULL_NAME + " VARCHAR(255) , " +
            TEMPLATE_NAME + " VARCHAR(255), " +
            JSON_DATA + " VARCHAR(999999999)" +
            ")";

    /**
     * Templates Bitmap Table
     */
    public static final String TABLE_BITMAP_DATA = "table_bitmap_data";
    public static final String IMAGE_ID = "image_id";
    public static final String IMAGE = "image";

    private static final String CREATE_BITMAP_DATA_TABLE = "CREATE TABLE " + TABLE_BITMAP_DATA + "(" +
            IMAGE_ID + " VARCHAR(255) UNIQUE ," +
            IMAGE + " BLOB " +
            ")";

    /**
     * Generated Template save and update after user click send button
     */
    public static final String TABLE_BITMAP_DATA2 = "table_bitmap_data2";
    public static final String PAGES_SIZE = "pages_size";

    private static final String CREATE_BITMAP_DATA_TABLE2 = "CREATE TABLE " + TABLE_BITMAP_DATA2 + "(" +
            IMAGE_ID + " VARCHAR(255) UNIQUE ," +
            PAGES_SIZE + " VARCHAR(255)," +
            IMAGE + " BLOB " +
            ")";


    private static final String DROP_USER_TABLE = "DROP TABLE IF EXISTS " + TABLE_USERS_DATA;
    private static final String DROP_BITMAP_TABLE = "DROP TABLE IF EXISTS " + TABLE_BITMAP_DATA;
    private static final String DROP_BITMAP_TABLE2 = "DROP TABLE IF EXISTS " + TABLE_BITMAP_DATA2;


    public MySQLiteHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        AppUtils.showLog(TAG, "onCreate");
        try {

            sqLiteDatabase.execSQL(CREATE_USERS_DATA_TABLE);
            AppUtils.showLog(TAG, "Table User Data Created: " + CREATE_USERS_DATA_TABLE);

            sqLiteDatabase.execSQL(CREATE_BITMAP_DATA_TABLE);
            AppUtils.showLog(TAG, "Table Bitmap Data Created: " + CREATE_BITMAP_DATA_TABLE);

            sqLiteDatabase.execSQL(CREATE_BITMAP_DATA_TABLE2);
            AppUtils.showLog(TAG, "Table Bitmap Data Created: " + CREATE_BITMAP_DATA_TABLE2);


        } catch (SQLException e) {
            e.printStackTrace();
            AppUtils.showLog(TAG, "SQLiteDB " + e);
        } finally {
            AppUtils.showLog("", "");
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {

        AppUtils.showLog(TAG, "onUpgrade");
        sqLiteDatabase.execSQL(DROP_USER_TABLE);
        sqLiteDatabase.execSQL(DROP_BITMAP_TABLE);
        sqLiteDatabase.execSQL(DROP_BITMAP_TABLE2);
        onCreate(sqLiteDatabase);

    }
}
