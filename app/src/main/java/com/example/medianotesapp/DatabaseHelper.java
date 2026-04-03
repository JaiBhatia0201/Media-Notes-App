package com.example.medianotesapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Personalized Database and Table Names for Roll No 5
    private static final String DATABASE_NAME = "NotesDB_5.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_NAME = "notes_5";

    // Standard Columns
    private static final String COL_ID = "id";
    private static final String COL_TITLE = "title";
    private static final String COL_DESC = "description";
    private static final String COL_IMAGE_PATH = "image_path";
    private static final String COL_DATE = "date";

    // Roll No 5 Personalized Extra Field (5 % 4 = 1 -> priority)
    private static final String COL_PRIORITY = "priority";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // SQL query to build your exact table
        String createTableQuery = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TITLE + " TEXT, " +
                COL_DESC + " TEXT, " +
                COL_IMAGE_PATH + " TEXT, " +
                COL_DATE + " TEXT, " +
                COL_PRIORITY + " TEXT)";
        db.execSQL(createTableQuery);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // Method to insert a new media note
    public boolean insertNote(String title, String description, String imagePath, String date, String priority) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put(COL_TITLE, title);
        contentValues.put(COL_DESC, description);
        contentValues.put(COL_IMAGE_PATH, imagePath);
        contentValues.put(COL_DATE, date);
        contentValues.put(COL_PRIORITY, priority);

        long result = db.insert(TABLE_NAME, null, contentValues);
        return result != -1;
    }

    // Method to retrieve all notes later for the RecyclerView
    public Cursor getAllNotes() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME + " ORDER BY " + COL_ID + " DESC", null);
    }
}
