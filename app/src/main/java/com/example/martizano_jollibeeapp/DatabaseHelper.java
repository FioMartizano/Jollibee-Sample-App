package com.example.martizano_jollibeeapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "JollibeeApp.db";
    private static final int DATABASE_VERSION = 5;

    // Table names
    private static final String TABLE_USERS = "users";
    private static final String TABLE_PURCHASES = "purchases";

    private static final String COL_ID = "id";
    private static final String COL_USERNAME = "username";
    private static final String COL_PASSWORD = "password";
    private static final String COL_CUSTOMER_NAME = "customer_name";
    private static final String COL_DATETIME = "datetime";
    private static final String COL_TOTAL = "total_amount";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Users table
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "fname TEXT, " +
                "lname TEXT, " +
                COL_USERNAME + " TEXT UNIQUE, " +
                COL_PASSWORD + " TEXT)";
        db.execSQL(createUsersTable);
        Log.d("DatabaseHelper", "Users table created successfully.");

        // Purchases table
        String createPurchasesTable = "CREATE TABLE " + TABLE_PURCHASES + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USERNAME + " TEXT, " +
                COL_CUSTOMER_NAME + " TEXT, " +
                COL_DATETIME + " TEXT, " +
                COL_TOTAL + " REAL)";
        db.execSQL(createPurchasesTable);
        Log.d("DatabaseHelper", "Purchases table created successfully.");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.d("DatabaseHelper", "Upgrading DB from " + oldVersion + " to " + newVersion + " - recreating tables");
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PURCHASES);
        onCreate(db);
    }

    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w("DatabaseHelper", "Downgrading DB from " + oldVersion + " to " + newVersion + " - recreating tables"); //debnug??
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PURCHASES);
        onCreate(db);
    }

    public boolean tableExists(String tableName) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name=?", new String[]{tableName});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    public boolean insertUser(String fname, String lname, String username, String password) {
        if (!tableExists(TABLE_USERS)) {
            Log.e("DatabaseHelper", "Users table does not exist");
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();
        //debug
        try {
            Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE " + COL_USERNAME + " = ?", new String[]{username});
            boolean exists = cursor.getCount() > 0;
            cursor.close();
            if (exists) {
                Log.w("DatabaseHelper", "Username already exists: " + username);
                return false;
            }

            ContentValues values = new ContentValues();
            values.put("fname", fname);
            values.put("lname", lname);
            values.put(COL_USERNAME, username);
            values.put(COL_PASSWORD, password);
            long result = db.insert(TABLE_USERS, null, values);
            if (result != -1) {
                Log.d("DatabaseHelper", "User inserted successfully: " + username + ", ID: " + result);
                return true;
            } else {
                Log.e("DatabaseHelper", "User insert failed for: " + username);
                return false;
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error in insertUser: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    public boolean insertPurchase(String username, String customerName, String datetime, double totalAmount) {
        if (!tableExists(TABLE_PURCHASES)) {
            Log.e("DatabaseHelper", "Purchases table does not exist - cannot insert purchase");
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (username == null || username.trim().isEmpty()) username = "unknown_user";
            if (customerName == null || customerName.trim().isEmpty()) customerName = "Unknown Customer";
            if (datetime == null || datetime.trim().isEmpty()) datetime = java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());
            if (Double.isNaN(totalAmount) || Double.isInfinite(totalAmount)) totalAmount = 0.0;

            ContentValues values = new ContentValues();
            values.put(COL_USERNAME, username);
            values.put(COL_CUSTOMER_NAME, customerName);
            values.put(COL_DATETIME, datetime);
            values.put(COL_TOTAL, totalAmount);

            long result = db.insert(TABLE_PURCHASES, null, values);
            //debug
            if (result != -1) {
                Log.d("DatabaseHelper", "Purchase inserted successfully, row ID: " + result);
                return true;
            } else {
                Log.e("DatabaseHelper", "Purchase insert failed");
                return false;
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error in insertPurchase: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    public String getFullName(String username) {
        if (!tableExists(TABLE_USERS)) {
            Log.e("DatabaseHelper", "Users table does not exist");
            return username;
        }

        SQLiteDatabase db = this.getReadableDatabase();
        try {
            Cursor cursor = db.rawQuery("SELECT fname, lname FROM " + TABLE_USERS + " WHERE username = ?", new String[]{username});
            if (cursor.moveToFirst()) {
                String fullName = cursor.getString(0) + " " + cursor.getString(1);
                cursor.close();
                return fullName;
            }
            cursor.close();
            return username;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error in getFullName: " + e.getMessage());
            return username;
        } finally {
            db.close();
        }
    }

    public boolean checkUser(String username, String password) {
        if (!tableExists(TABLE_USERS)) {
            Log.e("DatabaseHelper", "Users table does not exist - cannot check user");
            return false;
        }

        SQLiteDatabase db = this.getReadableDatabase();
        try {
            Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE " + COL_USERNAME + " = ? AND " + COL_PASSWORD + " = ?", new String[]{username, password});
            boolean exists = cursor.getCount() > 0;
            cursor.close();
            return exists;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error in checkUser: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }
}
