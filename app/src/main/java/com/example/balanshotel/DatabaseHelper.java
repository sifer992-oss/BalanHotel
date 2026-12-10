package com.example.balanshotel;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    public DatabaseHelper(Context context) {
        super(context, "hotel.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Un singur tabel – suficient pentru proiect
        db.execSQL("CREATE TABLE rooms (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "number TEXT NOT NULL," +
                "type TEXT NOT NULL," +
                "price REAL NOT NULL," +
                "facilities TEXT," +
                "occupied INTEGER DEFAULT 0," +
                "smoking INTEGER DEFAULT 0)");

        // 3 camere demo
        db.execSQL("INSERT INTO rooms VALUES (NULL,'101','Single',150,'WiFi,TV',0,0)");
        db.execSQL("INSERT INTO rooms VALUES (NULL,'102','Double',250,'WiFi,TV,AC',0,0)");
        db.execSQL("INSERT INTO rooms VALUES (NULL,'201','Suite',450,'WiFi,TV,AC',1,1)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS rooms");
        onCreate(db);
    }

    // ---------- CITIRE ----------
    public List<Room> getAllRooms() {
        List<Room> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query("rooms", null, null, null, null, null, "number ASC");
        while (c.moveToNext()) list.add(cursorToRoom(c));
        c.close();
        return list;
    }

    public Room getRoomById(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query("rooms", null, "id=?",
                new String[]{String.valueOf(id)}, null, null, null);
        Room r = null;
        if (c.moveToFirst()) r = cursorToRoom(c);
        c.close();
        return r;
    }

    private Room cursorToRoom(Cursor c) {
        Room r = new Room();
        r.id         = c.getLong(0);
        r.number     = c.getString(1);
        r.type       = c.getString(2);
        r.price      = c.getDouble(3);
        r.facilities = c.getString(4);
        r.occupied   = c.getInt(5) == 1;
        r.smoking    = c.getInt(6) == 1;
        return r;
    }

    // ---------- SCRIERE ----------
    public long insertRoom(Room r) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("number", r.number);
        cv.put("type", r.type);
        cv.put("price", r.price);
        cv.put("facilities", r.facilities);
        cv.put("occupied", r.occupied ? 1 : 0);
        cv.put("smoking", r.smoking ? 1 : 0);
        return db.insert("rooms", null, cv);
    }

    public int updateRoom(Room r) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("number", r.number);
        cv.put("type", r.type);
        cv.put("price", r.price);
        cv.put("facilities", r.facilities);
        cv.put("occupied", r.occupied ? 1 : 0);
        cv.put("smoking", r.smoking ? 1 : 0);
        return db.update("rooms", cv, "id=?", new String[]{String.valueOf(r.id)});
    }

    public int deleteRoom(long id) {
        return getWritableDatabase()
                .delete("rooms", "id=?", new String[]{String.valueOf(id)});
    }
}