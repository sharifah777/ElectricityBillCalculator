package com.example.electricitybillcalculator;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database information
    private static final String DATABASE_NAME = "ElectricityBill.db";
    private static final int DATABASE_VERSION = 1;

    // Table and column names
    private static final String TABLE_BILLS = "bills";

    private static final String COLUMN_ID = "id";
    private static final String COLUMN_MONTH = "month";
    private static final String COLUMN_UNITS = "units";
    private static final String COLUMN_TOTAL = "total_charges";
    private static final String COLUMN_REBATE_PERCENT = "rebate_percentage";
    private static final String COLUMN_REBATE_AMOUNT = "rebate_amount";
    private static final String COLUMN_FINAL = "final_cost";

    // Constructor
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Create database table
    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_BILLS + " (" + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COLUMN_MONTH + " TEXT, " +
                COLUMN_UNITS + " INTEGER, " + COLUMN_TOTAL + " REAL, " + COLUMN_REBATE_PERCENT + " REAL, " + COLUMN_REBATE_AMOUNT + " REAL, " + COLUMN_FINAL + " REAL)";

        db.execSQL(createTable);
    }

    // Upgrade database
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }

    // Add bill into SQLite database
    public boolean addBill(Bill bill) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COLUMN_MONTH, bill.getMonth());
        values.put(COLUMN_UNITS, bill.getUnits());
        values.put(COLUMN_TOTAL, bill.getTotalCharges());
        values.put(COLUMN_REBATE_PERCENT, bill.getRebatePercentage());
        values.put(COLUMN_REBATE_AMOUNT, bill.getRebateAmount());
        values.put(COLUMN_FINAL, bill.getFinalCost());

        long result = db.insert(TABLE_BILLS, null, values);

        db.close();

        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    // Retrieve all bills from database
    public ArrayList<Bill> getAllBills() {

        ArrayList<Bill> billList = new ArrayList<Bill>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BILLS + " ORDER BY " + COLUMN_ID + " DESC", null
        );

        if (cursor.moveToFirst()) {

            do {

                Bill bill = new Bill();

                bill.setId(cursor.getInt(0));
                bill.setMonth(cursor.getString(1));
                bill.setUnits(cursor.getInt(2));
                bill.setTotalCharges(cursor.getDouble(3));
                bill.setRebatePercentage(cursor.getDouble(4));
                bill.setRebateAmount(cursor.getDouble(5));
                bill.setFinalCost(cursor.getDouble(6));

                billList.add(bill);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return billList;
    }

    // Retrieve one bill using its ID
    public Bill getBill(int id) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BILLS + " WHERE " + COLUMN_ID + " = ?", new String[]{String.valueOf(id)}
        );

        Bill bill = null;

        if (cursor.moveToFirst()) {

            bill = new Bill();

            bill.setId(cursor.getInt(0));
            bill.setMonth(cursor.getString(1));
            bill.setUnits(cursor.getInt(2));
            bill.setTotalCharges(cursor.getDouble(3));
            bill.setRebatePercentage(cursor.getDouble(4));
            bill.setRebateAmount(cursor.getDouble(5));
            bill.setFinalCost(cursor.getDouble(6));
        }

        cursor.close();
        db.close();

        return bill;
    }

    // Update existing bill
    public boolean updateBill(Bill bill) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COLUMN_MONTH, bill.getMonth());
        values.put(COLUMN_UNITS, bill.getUnits());
        values.put(COLUMN_TOTAL, bill.getTotalCharges());
        values.put(COLUMN_REBATE_PERCENT, bill.getRebatePercentage());
        values.put(COLUMN_REBATE_AMOUNT, bill.getRebateAmount());
        values.put(COLUMN_FINAL, bill.getFinalCost());

        int result = db.update(TABLE_BILLS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(bill.getId())}
        );

        db.close();

        return result > 0;
    }

    // Delete bill from database
    public boolean deleteBill(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(TABLE_BILLS, COLUMN_ID + " = ?", new String[]{String.valueOf(id)}
        );

        db.close();

        return result > 0;
    }
}
