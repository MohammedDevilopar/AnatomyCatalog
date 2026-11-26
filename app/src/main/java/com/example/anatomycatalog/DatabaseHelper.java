package com.example.anatomycatalog;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "AnatomyCatalog.db";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "id";
    public static final String COL_USERNAME = "username";
    public static final String COL_EMAIL = "email";
    public static final String COL_PASSWORD = "password";

    public static final String TABLE_NOTES = "anatomy_notes";
    public static final String COL_NOTE_ID = "id";
    public static final String COL_ORGAN_NAME = "organ_name";
    public static final String COL_NOTE_TEXT = "note_text";

    public static final String COL_NOTE_TITLE = "title";
    public static final String COL_NOTE_CONTENT = "content";
    public static final String COL_USER_NOTE_REF = "user_username";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USERNAME + " TEXT, " +
                COL_EMAIL + " TEXT, " +
                COL_PASSWORD + " TEXT)";
        db.execSQL(createUsersTable);

        String createNotesTable = "CREATE TABLE " + TABLE_NOTES + " (" +
                COL_NOTE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_ORGAN_NAME + " TEXT, " +
                COL_NOTE_TEXT + " TEXT, " +
                COL_USER_NOTE_REF + " TEXT)";
        db.execSQL(createNotesTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTES);
        onCreate(db);
    }

    public boolean insertUser(String username, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put(COL_USERNAME, username);
        contentValues.put(COL_EMAIL, email);
        contentValues.put(COL_PASSWORD, password);

        long result = db.insert(TABLE_USERS, null, contentValues);

        return result != -1;
    }

    public boolean checkUserLogin(String emailOrUsername, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT * FROM " + TABLE_USERS + " WHERE (" +
                COL_EMAIL + "=? OR " + COL_USERNAME + "=?) AND " + COL_PASSWORD + "=?";

        android.database.Cursor cursor = db.rawQuery(query, new String[]{emailOrUsername, emailOrUsername, password});

        int count = cursor.getCount();
        cursor.close();

        return count > 0;
    }

        public boolean updatePassword(String user, String newPass) {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues contentValues = new ContentValues();

            contentValues.put(COL_PASSWORD, newPass);

            int result = db.update(TABLE_USERS, contentValues,
                    COL_EMAIL + "=? OR " + COL_USERNAME + "=?",
                    new String[]{user, user});

            return result > 0;
        }

        public boolean insertNote(String organName, String noteText, String username) {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues contentValues = new ContentValues();

            contentValues.put(COL_ORGAN_NAME, organName);
            contentValues.put(COL_NOTE_TEXT, noteText);
            contentValues.put(COL_USER_NOTE_REF, username);
            long result = db.insert(TABLE_NOTES, null, contentValues);
            return result != -1;
        }
    public android.database.Cursor getNotesByOrgan(String organName, String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NOTES + " WHERE " + COL_ORGAN_NAME + "=? AND " + COL_USER_NOTE_REF + "=?", new String[]{organName, username});
    }

    public boolean deleteNote(int noteId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_NOTES, COL_NOTE_ID + "=?", new String[]{String.valueOf(noteId)});
        return result > 0;
    }

    public boolean updateNote(int noteId, String newText) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NOTE_TEXT, newText);
        int result = db.update(TABLE_NOTES, values, COL_NOTE_ID + "=?", new String[]{String.valueOf(noteId)});
        return result > 0;
    }
}