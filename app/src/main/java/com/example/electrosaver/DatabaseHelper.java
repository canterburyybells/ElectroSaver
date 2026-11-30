package com.example.electrosaver;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "electrosaver.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE_BILLS = "bills";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_BILLS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month TEXT, " +
                "units INTEGER, " +
                "total_charges REAL, " +
                "rebate_percent REAL, " +
                "final_cost REAL)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }

    public long insertBill(String month, int units, double totalCharges, double rebatePercent, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("month", month);
        cv.put("units", units);
        cv.put("total_charges", totalCharges);
        cv.put("rebate_percent", rebatePercent);
        cv.put("final_cost", finalCost);
        return db.insert(TABLE_BILLS, null, cv);
    }

    public long addBill(String month, int units, double totalCharges, double rebatePercent, double finalCost) {
        return insertBill(month, units, totalCharges, rebatePercent, finalCost);
    }

    public List<BillRecord> getAllBills() {
        List<BillRecord> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BILLS + " ORDER BY id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new BillRecord(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getInt(2),
                        cursor.getDouble(3),
                        cursor.getDouble(4),
                        cursor.getDouble(5)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public BillRecord getBillById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BILLS + " WHERE id = ?", new String[]{String.valueOf(id)});
        BillRecord record = null;
        if (cursor.moveToFirst()) {
            record = new BillRecord(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getInt(2),
                    cursor.getDouble(3),
                    cursor.getDouble(4),
                    cursor.getDouble(5)
            );
        }
        cursor.close();
        return record;
    }

    public void updateBill(int id, String month, int units, double totalCharges, double rebatePercent, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("month", month);
        cv.put("units", units);
        cv.put("total_charges", totalCharges);
        cv.put("rebate_percent", rebatePercent);
        cv.put("final_cost", finalCost);
        db.update(TABLE_BILLS, cv, "id = ?", new String[]{String.valueOf(id)});
    }

    public void deleteBill(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_BILLS, "id = ?", new String[]{String.valueOf(id)});
    }
}