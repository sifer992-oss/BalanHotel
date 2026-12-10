package com.example.balanshotel;

public class Room {
    public long id;
    public String number;      // numărul camerei (ex: "101")
    public String type;        // Single / Double / Suite
    public double price;       // preț pe noapte
    public String facilities;  // "WiFi,TV,AC"
    public boolean occupied;   // ocupată sau nu
    public boolean smoking;    // fumat permis

    @Override
    public String toString() {
        return number + "  |  " + type + "  |  " + price + " MDL  |  "
                + (occupied ? "Ocupată" : "Liberă");
    }
}