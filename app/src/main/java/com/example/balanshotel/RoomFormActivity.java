package com.example.balanshotel;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

public class RoomFormActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private long roomId = -1;        // -1 = adăugare nouă

    private TextView tvTitle;
    private EditText etNumber, etPrice;
    private Spinner spType;
    private CheckBox cbWifi, cbTv, cbAc;
    private RadioGroup rgStatus;
    private Switch swSmoking;
    private ImageView imgIcon;

    // Preț sugerat pe tip — operație specifică domeniului
    private final String[] types            = {"Single", "Double", "Suite"};
    private final double[] suggestedPrices  = {150, 250, 450};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_form);

        db = new DatabaseHelper(this);

        tvTitle   = findViewById(R.id.tvTitle);
        etNumber  = findViewById(R.id.etNumber);
        etPrice   = findViewById(R.id.etPrice);
        spType    = findViewById(R.id.spType);
        cbWifi    = findViewById(R.id.cbWifi);
        cbTv      = findViewById(R.id.cbTv);
        cbAc      = findViewById(R.id.cbAc);
        rgStatus  = findViewById(R.id.rgStatus);
        swSmoking = findViewById(R.id.swSmoking);
        imgIcon   = findViewById(R.id.imgIcon);

        // Spinner
        ArrayAdapter<String> spA = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, types);
        spA.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spType.setAdapter(spA);

        spType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> p, android.view.View v, int pos, long id) {
                updateIcon(pos);
                // auto-completare preț DOAR în modul adăugare
                if (roomId == -1) etPrice.setText(String.valueOf(suggestedPrices[pos]));
            }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });

        // Modul: editare sau adăugare?
        roomId = getIntent().getLongExtra("room_id", -1);
        if (roomId != -1) {
            tvTitle.setText("Editare cameră");
            Room r = db.getRoomById(roomId);
            if (r != null) fillForm(r);
        } else {
            tvTitle.setText("Adăugare cameră");
        }

        findViewById(R.id.btnSave).setOnClickListener(v -> save());
        findViewById(R.id.btnCancel).setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }

    private void updateIcon(int pos) {
        int res;
        switch (pos) {
            case 1: res = android.R.drawable.ic_menu_camera; break;
            case 2: res = android.R.drawable.ic_menu_gallery; break;
            default: res = android.R.drawable.ic_menu_view;
        }
        imgIcon.setImageResource(res);
    }

    private void fillForm(Room r) {
        etNumber.setText(r.number);
        etPrice.setText(String.valueOf(r.price));
        for (int i = 0; i < types.length; i++)
            if (types[i].equals(r.type)) { spType.setSelection(i); break; }

        String f = r.facilities == null ? "" : r.facilities;
        cbWifi.setChecked(f.contains("WiFi"));
        cbTv.setChecked(f.contains("TV"));
        cbAc.setChecked(f.contains("AC"));
        rgStatus.check(r.occupied ? R.id.rbBusy : R.id.rbFree);
        swSmoking.setChecked(r.smoking);
    }

    private void save() {
        String num      = etNumber.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();

        // VALIDARE
        if (TextUtils.isEmpty(num))   { etNumber.setError("Introduceți numărul"); return; }
        if (TextUtils.isEmpty(priceStr)) { etPrice.setError("Introduceți prețul"); return; }

        double price;
        try { price = Double.parseDouble(priceStr); }
        catch (NumberFormatException e) { etPrice.setError("Preț invalid"); return; }

        if (price <= 0) { etPrice.setError("Prețul trebuie > 0"); return; }

        // Construim obiectul
        Room r = new Room();
        r.id    = roomId;
        r.number = num;
        r.type   = types[spType.getSelectedItemPosition()];
        r.price  = price;

        StringBuilder sb = new StringBuilder();
        if (cbWifi.isChecked()) sb.append("WiFi,");
        if (cbTv.isChecked())   sb.append("TV,");
        if (cbAc.isChecked())   sb.append("AC,");
        String facilities = sb.toString();
        if (facilities.endsWith(","))
            facilities = facilities.substring(0, facilities.length() - 1);
        r.facilities = facilities;

        r.occupied = rgStatus.getCheckedRadioButtonId() == R.id.rbBusy;
        r.smoking  = swSmoking.isChecked();

        // INSERT sau UPDATE
        if (roomId == -1) db.insertRoom(r);
        else               db.updateRoom(r);

        setResult(RESULT_OK);      // ← anunțăm apelantul că a reușit
        finish();
    }
}