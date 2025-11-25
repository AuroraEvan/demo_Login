package com.example.demo_login;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "UserAuth.db";
    // ⭐ CẬP NHẬT VERSION lên 3 vì bạn tạo 3 bảng mới
    private static final int DATABASE_VERSION = 3;

    // ----------------------------------------------------------------------
    // 1. KHAI BÁO HẰNG SỐ BẢNG VÀ CỘT
    // ----------------------------------------------------------------------
    public static final String TABLE_USERS = "Users";
    public static final String COL_ID = "ID";
    public static final String COL_EMAIL = "Email";
    public static final String COL_PASSWORD = "Password";
    public static final String COL_VERIFY_CODE = "CodeVerify";

    public static final String TABLE_TRANSACTIONS = "TransactionTable"; // Bảng giao dịch
    public static final String TABLE_BUDGET = "BudgetLimit"; // Bảng hạn mức

    // ----------------------------------------------------------------------
    // 2. CÂU LỆNH CREATE TABLE
    // ----------------------------------------------------------------------
    private static final String CREATE_TABLE_USERS =
            "CREATE TABLE " + TABLE_USERS + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_EMAIL + " TEXT UNIQUE, " +
                    COL_PASSWORD + " TEXT, " +
                    COL_VERIFY_CODE + " TEXT" +
                    ")";

    private static final String CREATE_TABLE_TRANSACTIONS =
            "CREATE TABLE " + TABLE_TRANSACTIONS + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "userId INTEGER," +
                    "amount REAL," +
                    "date TEXT," + // YYYY-MM-DD
                    "category TEXT," +
                    "note TEXT," +
                    "type TEXT)"; // 'income' hoặc 'expense'

    private static final String CREATE_TABLE_BUDGET =
            "CREATE TABLE " + TABLE_BUDGET + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "userId INTEGER," +
                    "category TEXT," +
                    "maxAmount REAL," +
                    "month INTEGER," +
                    "year INTEGER)";

    // ----------------------------------------------------------------------
    //                           CONSTRUCTOR & ONCREATE
    // ----------------------------------------------------------------------

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // ⭐ TẠO TẤT CẢ CÁC BẢNG CHỈ MỘT LẦN ⭐
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_TRANSACTIONS);
        db.execSQL(CREATE_TABLE_BUDGET);

        Log.d("DB_AUTH", "Tất cả các bảng đã được tạo thành công.");
    }


    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // ⭐ SỬ DỤNG HẰNG SỐ VÀ DROP TẤT CẢ CÁC BẢNG MỚI ⭐
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BUDGET);

        onCreate(db);
        Log.d("DB_AUTH", "CSDL đã nâng cấp và tạo lại tất cả các bảng.");
    }

    // ----------------------------------------------------------------------
    //                   CÁC PHƯƠNG THỨC GHI/CẬP NHẬT DỮ LIỆU
    // ----------------------------------------------------------------------

    // Hàm updatePassword (Giữ nguyên)
    public boolean updatePassword(String email, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PASSWORD, newPassword);

        String[] whereArgs = {email};
        int rowsAffected = db.update(TABLE_USERS, values, COL_EMAIL + " = ?", whereArgs);
        db.close();
        return rowsAffected > 0;
    }

    // Hàm addUser (Giữ nguyên)
    public long addUser(String email, String password, String codePass) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_EMAIL, email);
        values.put(COL_PASSWORD, password);
        values.put(COL_VERIFY_CODE, codePass);

        long result = db.insert(TABLE_USERS, null, values);
        db.close();
        return result;
    }

    // Hàm setVerifyCode (Giữ nguyên)
    public boolean setVerifyCode(String email, String code) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_VERIFY_CODE, code);

        String[] whereArgs = {email};
        int rowsAffected = db.update(TABLE_USERS, values, COL_EMAIL + " = ?", whereArgs);
        db.close();
        return rowsAffected > 0;
    }

    // Hàm clearVerifyCode (Giữ nguyên)
    public boolean clearVerifyCode(String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_VERIFY_CODE, "");

        int rowsAffected = db.update(TABLE_USERS, values, COL_EMAIL + " = ?", new String[]{email});
        db.close();
        return rowsAffected > 0;
    }

    // Hàm setBudget (Sử dụng hằng số TABLE_BUDGET)
    public boolean setBudget(int userId, String category, double maxAmount, int month, int year) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("userId", userId);
        cv.put("category", category);
        cv.put("maxAmount", maxAmount);
        cv.put("month", month);
        cv.put("year", year);

        long result = db.insert(TABLE_BUDGET, null, cv); // ⭐ Dùng hằng số TABLE_BUDGET
        db.close();
        return result != -1;
    }

    // ----------------------------------------------------------------------
    //                   CÁC PHƯƠNG THỨC ĐỌC DỮ LIỆU (QUERY)
    // ----------------------------------------------------------------------

    // Hàm checkUserExists (Giữ nguyên)
    public boolean checkUserExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE " + COL_EMAIL + " = ?", new String[]{email});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    // Hàm checkCredentials (Giữ nguyên)
    public boolean checkCredentials(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] selectionArgs = {email, password};
        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{COL_ID},
                COL_EMAIL + " = ? AND " + COL_PASSWORD + " = ?",
                selectionArgs,
                null, null, null
        );
        boolean success = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return success;
    }

    // Hàm getVerifyCode (Giữ nguyên)
    public String getVerifyCode(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String code = null;

        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{COL_VERIFY_CODE},
                COL_EMAIL + " = ?",
                new String[]{email},
                null, null, null
        );

        if (cursor.moveToFirst()) {
            code = cursor.getString(cursor.getColumnIndexOrThrow(COL_VERIFY_CODE));
        }

        cursor.close();
        db.close();
        return code;
    }

    // Hàm getMonthlyIncome (Sử dụng hằng số TABLE_TRANSACTIONS)
    public double getMonthlyIncome(int userId, int month, int year) {
        SQLiteDatabase db = this.getReadableDatabase();
        @SuppressLint({"Recycle", "DefaultLocale"}) Cursor cursor = db.rawQuery(
                "SELECT SUM(amount) FROM " + TABLE_TRANSACTIONS + " WHERE userId=? AND type='income' " +
                        "AND strftime('%m', date)=? AND strftime('%Y', date)=?",
                new String[]{
                        String.valueOf(userId),
                        String.format("%02d", month),
                        String.valueOf(year)
                });

        if (cursor.moveToFirst()) {
            double income = cursor.getDouble(0);
            cursor.close();
            return income;
        }
        return 0;
    }

    // Hàm getMonthlyExpense (Sử dụng hằng số TABLE_TRANSACTIONS)
    public double getMonthlyExpense(int userId, int month, int year) {
        SQLiteDatabase db = this.getReadableDatabase();
        @SuppressLint({"Recycle", "DefaultLocale"}) Cursor cursor = db.rawQuery(
                "SELECT SUM(amount) FROM " + TABLE_TRANSACTIONS + " WHERE userId=? AND type='expense' " +
                        "AND strftime('%m', date)=? AND strftime('%Y', date)=?",
                new String[]{
                        String.valueOf(userId),
                        String.format("%02d", month),
                        String.valueOf(year)
                });

        if (cursor.moveToFirst()) {
            double expense = cursor.getDouble(0);
            cursor.close();
            return expense;
        }
        return 0;
    }

    // Hàm getMonthlyTransactions (Sử dụng hằng số TABLE_TRANSACTIONS)
    @SuppressLint("DefaultLocale")
    public Cursor getMonthlyTransactions(int userId, int month, int year) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + TABLE_TRANSACTIONS + " WHERE userId=? " +
                        "AND strftime('%m', date)=? AND strftime('%Y', date)=? " +
                        "ORDER BY date DESC",
                new String[]{
                        String.valueOf(userId),
                        String.format("%02d", month),
                        String.valueOf(year)
                });
    }
}