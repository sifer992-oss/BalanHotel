package com.example.balanshotel;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int REQ_FORM = 1;
    private static final int REQ_DETAILS = 2;

    private DatabaseHelper db;
    private final List<Room> rooms = new ArrayList<>();
    private ArrayAdapter<Room> adapter;
    private ListView listView;
    private TextView tvStats;
    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db        = new DatabaseHelper(this);
        listView  = findViewById(R.id.listView);
        tvStats   = findViewById(R.id.tvStats);
        etSearch  = findViewById(R.id.etSearch);
        Button btnSearch = findViewById(R.id.btnSearch);
        Button btnReset  = findViewById(R.id.btnReset);
        Button btnAddRoom = findViewById(R.id.btnAddRoom);

        btnAddRoom.setOnClickListener(v -> openForm(-1));

        // Noul adaptor customizat care pune datele pe coloane
        adapter = new ArrayAdapter<Room>(this, R.layout.item_room, rooms) {
            @Override
            public View getView(int position, View convertView, android.view.ViewGroup parent) {
                if (convertView == null) {
                    convertView = getLayoutInflater().inflate(R.layout.item_room, parent, false);
                }

                Room r = getItem(position);
                if (r != null) {
                    TextView tvNum = convertView.findViewById(R.id.tvRowNumber);
                    TextView tvType = convertView.findViewById(R.id.tvRowType);
                    TextView tvPrice = convertView.findViewById(R.id.tvRowPrice);
                    TextView tvStatus = convertView.findViewById(R.id.tvRowStatus);

                    tvNum.setText(r.number);
                    tvType.setText(r.type);
                    tvPrice.setText(r.price + " MDL");

                    // Schimbăm textul și culoarea în funcție de stare
                    if (r.occupied) {
                        tvStatus.setText("Ocupată");
                        tvStatus.setTextColor(android.graphics.Color.RED);
                    } else {
                        tvStatus.setText("Liberă");
                        tvStatus.setTextColor(android.graphics.Color.parseColor("#2E7D32")); // Verde închis
                    }
                }
                return convertView;
            }
        };
        listView.setAdapter(adapter);

        // Click scurt → deschide DETALII
        listView.setOnItemClickListener((p, v, pos, id) -> {
            Room r = adapter.getItem(pos);
            Intent i = new Intent(this, RoomDetailsActivity.class);
            i.putExtra("room_id", r.id);
            startActivityForResult(i, REQ_DETAILS);
        });

        // Long click → meniu contextual
        listView.setOnItemLongClickListener((p, v, pos, id) -> {
            Room r = adapter.getItem(pos);
            new AlertDialog.Builder(this)
                    .setTitle("Camera " + r.number)
                    .setItems(new String[]{"Editează", "Șterge"}, (d, which) -> {
                        if (which == 0) openForm(r.id);
                        else confirmDelete(r);
                    })
                    .show();
            return true;
        });

        btnSearch.setOnClickListener(v -> filter());
        btnReset.setOnClickListener(v -> {
            etSearch.setText("");
            loadRooms();
        });

        loadRooms();
    }

    // MENIU
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add("Adaugă cameră");
        menu.add("Despre");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getTitle().equals("Adaugă cameră")) { openForm(-1); return true; }
        if (item.getTitle().equals("Despre")) {
            new AlertDialog.Builder(this)
                    .setTitle("Despre")
                    .setMessage("Aplicație Hotel – proiect individual")
                    .setPositiveButton("OK", null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void openForm(long roomId) {
        Intent i = new Intent(this, RoomFormActivity.class);
        if (roomId != -1) i.putExtra("room_id", roomId);
        startActivityForResult(i, REQ_FORM);
    }

    private void confirmDelete(Room r) {
        new AlertDialog.Builder(this)
                .setTitle("Ștergere")
                .setMessage("Ștergeți camera " + r.number + "?")
                .setPositiveButton("Da", (d, w) -> {
                    db.deleteRoom(r.id);
                    loadRooms();
                })
                .setNegativeButton("Nu", null)
                .show();
    }

    // ÎNCĂRCARE + STATISTICI (indicator specific)
    private void loadRooms() {
        rooms.clear();
        rooms.addAll(db.getAllRooms());
        adapter.notifyDataSetChanged();
        updateStats();
    }

    private void updateStats() {
        int total = rooms.size();
        int libere = 0, ocupate = 0;
        double venitCurent = 0;

        for (Room r : rooms) {
            if (r.occupied) {
                ocupate++;
                venitCurent += r.price;
            } else {
                libere++;
            }
        }

        // \n face trecerea la rândul următor ca să rămână compact
        String text = "Total: " + total + "  |  Libere: " + libere + "  |  Ocupate: " + ocupate
                + "\nVenit camere ocupate: " + venitCurent + " MDL";

        tvStats.setText(text);
    }

    // FILTRARE
    private void filter() {
        String q = etSearch.getText().toString().trim().toLowerCase();
        if (q.isEmpty()) {
            loadRooms();
            return;
        }

        List<Room> filtered = new ArrayList<>();
        for (Room r : rooms) {
            if (r.number.toLowerCase().contains(q) ||
                    r.type.toLowerCase().contains(q)) {
                filtered.add(r);
            }
        }

        adapter.clear();
        adapter.addAll(filtered);
        adapter.notifyDataSetChanged();

        // Aici afișăm rezultatele căutării compact, sus
        tvStats.setText("Rezultate căutare: " + filtered.size() + " din " + rooms.size());
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (res == RESULT_OK) loadRooms();
    }
}