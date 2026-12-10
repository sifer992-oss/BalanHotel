package com.example.balanshotel;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class RoomDetailsActivity extends AppCompatActivity {

    private static final int REQ_EDIT = 10;

    private DatabaseHelper db;
    private long roomId;
    private Room room;
    private TextView tvInfo;
    private ImageView imgIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_details);

        db     = new DatabaseHelper(this);
        // ← primim datele prin Intent
        roomId = getIntent().getLongExtra("room_id", -1);

        tvInfo  = findViewById(R.id.tvInfo);
        imgIcon = findViewById(R.id.imgIcon);

        findViewById(R.id.btnEdit).setOnClickListener(v -> {
            Intent i = new Intent(this, RoomFormActivity.class);
            i.putExtra("room_id", roomId);              // ← transmitem înapoi la Form
            startActivityForResult(i, REQ_EDIT);
        });

        findViewById(R.id.btnDelete).setOnClickListener(v -> confirmDelete());
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        loadRoom();
    }

    private void loadRoom() {
        room = db.getRoomById(roomId);
        if (room == null) { finish(); return; }

        int res;
        switch (room.type) {
            case "Double": res = android.R.drawable.ic_menu_camera; break;
            case "Suite":  res = android.R.drawable.ic_menu_gallery; break;
            default:       res = android.R.drawable.ic_menu_view;
        }
        imgIcon.setImageResource(res);

        // Aici e CALCULUL specific domeniului: preț cu TVA 20%
        double withVat = room.price * 1.2;

        tvInfo.setText(
                "Camera: " + room.number + "\n" +
                        "Tip:    " + room.type + "\n" +
                        "Preț:   " + room.price + " MDL/noapte\n" +
                        "Dotări: " + (room.facilities.isEmpty() ? "—" : room.facilities) + "\n" +
                        "Stare:  " + (room.occupied ? "OCUPATĂ" : "LIBERĂ") + "\n" +
                        "Fumat:  " + (room.smoking ? "permis" : "interzis") + "\n\n" +
                        "Preț cu TVA (20%): " + String.format("%.2f", withVat) + " MDL");
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Ștergere")
                .setMessage("Ștergeți camera " + room.number + "?")
                .setPositiveButton("Da", (d, w) -> {
                    db.deleteRoom(roomId);
                    setResult(RESULT_OK);
                    finish();
                })
                .setNegativeButton("Nu", null)
                .show();
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_EDIT && res == RESULT_OK) {
            loadRoom();
            setResult(RESULT_OK);   // propagă spre Main
        }
    }
}