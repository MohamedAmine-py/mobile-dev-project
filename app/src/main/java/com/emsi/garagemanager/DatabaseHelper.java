/*
 * Projet : GarageManager
 * Fichier : DatabaseHelper.java
 * Description : Gestionnaire de base de données SQLite pour la persistance des clients, véhicules et interventions.
 * Responsable(s) :
 * - Benbouselham Mohamed Amine
 */
package com.emsi.garagemanager;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String STATUS_IN_PROGRESS = "En cours";
    public static final String STATUS_COMPLETED = "Terminée";
    private static final String DATE_PATTERN = "dd/MM/yyyy";

    private static final String DATABASE_NAME = "garagemanager.db";
    private static final int DATABASE_VERSION = 1;

    // Table clients
    private static final String TABLE_CLIENTS = "clients";
    private static final String COL_CLIENT_ID = "id";
    private static final String COL_CLIENT_NAME = "name";
    private static final String COL_CLIENT_PHONE = "phone";

    // Table vehicles
    private static final String TABLE_VEHICLES = "vehicles";
    private static final String COL_VEHICLE_ID = "id";
    private static final String COL_VEHICLE_CLIENT_ID = "client_id";
    private static final String COL_VEHICLE_BRAND = "brand";
    private static final String COL_VEHICLE_MODEL = "model";
    private static final String COL_VEHICLE_PLATE = "plate";

    // Table repairs
    private static final String TABLE_REPAIRS = "repairs";
    private static final String COL_REPAIR_ID = "id";
    private static final String COL_REPAIR_CLIENT_ID = "client_id";
    private static final String COL_REPAIR_VEHICLE_LABEL = "vehicle_label";
    private static final String COL_REPAIR_CLIENT_NAME = "client_name";
    private static final String COL_REPAIR_SERVICE_TYPE = "service_type";
    private static final String COL_REPAIR_PARTS = "parts";
    private static final String COL_REPAIR_DATE = "date";
    private static final String COL_REPAIR_TIME = "time";
    private static final String COL_REPAIR_DESCRIPTION = "description";
    private static final String COL_REPAIR_STATUS = "status";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createClientsTable = "CREATE TABLE " + TABLE_CLIENTS + " ("
                + COL_CLIENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_CLIENT_NAME + " TEXT NOT NULL, "
                + COL_CLIENT_PHONE + " TEXT NOT NULL)";

        String createVehiclesTable = "CREATE TABLE " + TABLE_VEHICLES + " ("
                + COL_VEHICLE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_VEHICLE_CLIENT_ID + " INTEGER NOT NULL, "
                + COL_VEHICLE_BRAND + " TEXT NOT NULL, "
                + COL_VEHICLE_MODEL + " TEXT NOT NULL, "
                + COL_VEHICLE_PLATE + " TEXT NOT NULL, "
                + "FOREIGN KEY(" + COL_VEHICLE_CLIENT_ID + ") REFERENCES "
                + TABLE_CLIENTS + "(" + COL_CLIENT_ID + ") ON DELETE CASCADE)";

        String createRepairsTable = "CREATE TABLE " + TABLE_REPAIRS + " ("
                + COL_REPAIR_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_REPAIR_CLIENT_ID + " INTEGER NOT NULL, "
                + COL_REPAIR_VEHICLE_LABEL + " TEXT NOT NULL, "
                + COL_REPAIR_CLIENT_NAME + " TEXT NOT NULL, "
                + COL_REPAIR_SERVICE_TYPE + " TEXT NOT NULL, "
                + COL_REPAIR_PARTS + " TEXT NOT NULL, "
                + COL_REPAIR_DATE + " TEXT NOT NULL, "
                + COL_REPAIR_TIME + " TEXT NOT NULL, "
                + COL_REPAIR_DESCRIPTION + " TEXT NOT NULL, "
                + COL_REPAIR_STATUS + " TEXT NOT NULL, "
                + "FOREIGN KEY(" + COL_REPAIR_CLIENT_ID + ") REFERENCES "
                + TABLE_CLIENTS + "(" + COL_CLIENT_ID + ") ON DELETE CASCADE)";

        db.execSQL(createClientsTable);
        db.execSQL(createVehiclesTable);
        db.execSQL(createRepairsTable);

        seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REPAIRS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_VEHICLES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CLIENTS);
        onCreate(db);
    }

    private void seedInitialData(SQLiteDatabase db) {
        long c1 = insertClientInternal(db, "Youssef El Amrani", "06 12 34 56 78");
        long c2 = insertClientInternal(db, "Salma Bennani", "06 23 45 67 89");
        long c3 = insertClientInternal(db, "Karim Tazi", "06 34 56 78 90");
        long c4 = insertClientInternal(db, "Nadia Chraibi", "06 45 67 89 01");
        long c5 = insertClientInternal(db, "Omar Berrada", "06 56 78 90 12");

        insertVehicleInternal(db, c1, "Dacia", "Duster", "12345-A-6");
        insertVehicleInternal(db, c1, "Renault", "Clio 5", "45678-B-1");
        insertVehicleInternal(db, c2, "Peugeot", "208", "98765-D-26");
        insertVehicleInternal(db, c3, "Volkswagen", "Golf 8", "11223-E-1");
        insertVehicleInternal(db, c3, "Hyundai", "Tucson", "33445-H-7");
        insertVehicleInternal(db, c4, "Toyota", "Corolla", "55667-A-15");
        insertVehicleInternal(db, c5, "Citroën", "C3", "77889-B-20");
        insertVehicleInternal(db, c5, "Ford", "Focus", "99001-D-1");

        String today = getTodayDate();
        String yesterday = getOffsetDate(-1);
        String twoDaysAgo = getOffsetDate(-2);

        insertRepairInternal(db, c1, "Dacia Duster (12345-A-6)", "Youssef El Amrani",
                "Vidange", "Huile 5W30, filtre à huile, filtre à air",
                today, "09:00", "Vidange périodique et contrôle des niveaux.", STATUS_IN_PROGRESS);
        insertRepairInternal(db, c2, "Peugeot 208 (98765-D-26)", "Salma Bennani",
                "Freins", "Plaquettes avant, disques ventilés",
                today, "10:30", "Usure avancée des plaquettes avant, purge liquide.", STATUS_IN_PROGRESS);
        insertRepairInternal(db, c3, "Volkswagen Golf 8 (11223-E-1)", "Karim Tazi",
                "Diagnostic", "Bougies d'allumage",
                today, "14:00", "Voyant moteur allumé, lecture valise OBD.", STATUS_COMPLETED);
        insertRepairInternal(db, c4, "Toyota Corolla (55667-A-15)", "Nadia Chraibi",
                "Changement batterie", "Batterie 12V 60Ah",
                yesterday, "11:15", "Démarrage difficile à froid, test alternateur OK.", STATUS_COMPLETED);
        insertRepairInternal(db, c5, "Citroën C3 (77889-B-20)", "Omar Berrada",
                "Climatisation", "Gaz réfrigérant R134a, filtre habitacle",
                yesterday, "15:45", "Recharge climatisation et vérification étanchéité.", STATUS_IN_PROGRESS);
        insertRepairInternal(db, c1, "Renault Clio 5 (45678-B-1)", "Youssef El Amrani",
                "Pneus", "2 pneus avant 195/55 R16",
                twoDaysAgo, "16:30", "Montage, équilibrage et parallélisme train avant.", STATUS_COMPLETED);
    }

    private long insertClientInternal(SQLiteDatabase db, String name, String phone) {
        ContentValues values = new ContentValues();
        values.put(COL_CLIENT_NAME, name);
        values.put(COL_CLIENT_PHONE, phone);
        return db.insert(TABLE_CLIENTS, null, values);
    }

    private long insertVehicleInternal(SQLiteDatabase db, long clientId,
                                       String brand, String model, String plate) {
        ContentValues values = new ContentValues();
        values.put(COL_VEHICLE_CLIENT_ID, clientId);
        values.put(COL_VEHICLE_BRAND, brand);
        values.put(COL_VEHICLE_MODEL, model);
        values.put(COL_VEHICLE_PLATE, plate);
        return db.insert(TABLE_VEHICLES, null, values);
    }

    private long insertRepairInternal(SQLiteDatabase db, long clientId, String vehicleLabel,
                                      String clientName, String serviceType, String parts,
                                      String date, String time, String description, String status) {
        ContentValues values = new ContentValues();
        values.put(COL_REPAIR_CLIENT_ID, clientId);
        values.put(COL_REPAIR_VEHICLE_LABEL, vehicleLabel);
        values.put(COL_REPAIR_CLIENT_NAME, clientName);
        values.put(COL_REPAIR_SERVICE_TYPE, serviceType);
        values.put(COL_REPAIR_PARTS, parts);
        values.put(COL_REPAIR_DATE, date);
        values.put(COL_REPAIR_TIME, time);
        values.put(COL_REPAIR_DESCRIPTION, description);
        values.put(COL_REPAIR_STATUS, status);
        return db.insert(TABLE_REPAIRS, null, values);
    }

    // --- CRUD Clients ---

    public long insertClient(Client client) {
        SQLiteDatabase db = getWritableDatabase();
        long id = insertClientInternal(db, client.getName(), client.getPhone());
        client.setId(id);
        return id;
    }

    public ArrayList<Client> getAllClients() {
        return searchClients("");
    }

    public ArrayList<Client> searchClients(String query) {
        ArrayList<Client> clients = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String trimmed = query != null ? query.trim() : "";

        Cursor cursor;
        if (trimmed.isEmpty()) {
            cursor = db.query(
                    TABLE_CLIENTS,
                    null,
                    null,
                    null,
                    null,
                    null,
                    COL_CLIENT_NAME + " COLLATE NOCASE ASC"
            );
        } else {
            cursor = db.query(
                    TABLE_CLIENTS,
                    null,
                    COL_CLIENT_NAME + " LIKE ?",
                    new String[]{"%" + trimmed + "%"},
                    null,
                    null,
                    COL_CLIENT_NAME + " COLLATE NOCASE ASC"
            );
        }

        try {
            while (cursor.moveToNext()) {
                Client client = readClientFromCursor(cursor);
                client.setVehicles(getVehiclesByClientId(client.getId()));
                clients.add(client);
            }
        } finally {
            cursor.close();
        }
        return clients;
    }

    public Client getClientById(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_CLIENTS,
                null,
                COL_CLIENT_ID + " = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );
        try {
            if (cursor.moveToFirst()) {
                Client client = readClientFromCursor(cursor);
                client.setVehicles(getVehiclesByClientId(client.getId()));
                return client;
            }
        } finally {
            cursor.close();
        }
        return null;
    }

    public int updateClient(Client client) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(COL_CLIENT_NAME, client.getName());
            values.put(COL_CLIENT_PHONE, client.getPhone());
            int rows = db.update(
                    TABLE_CLIENTS,
                    values,
                    COL_CLIENT_ID + " = ?",
                    new String[]{String.valueOf(client.getId())}
            );

            // Maintenir la cohérence du nom du client dans les réparations associées
            ContentValues repairValues = new ContentValues();
            repairValues.put(COL_REPAIR_CLIENT_NAME, client.getName());
            db.update(
                    TABLE_REPAIRS,
                    repairValues,
                    COL_REPAIR_CLIENT_ID + " = ?",
                    new String[]{String.valueOf(client.getId())}
            );

            db.setTransactionSuccessful();
            return rows;
        } finally {
            db.endTransaction();
        }
    }

    public int deleteClient(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            String[] args = new String[]{String.valueOf(id)};
            db.delete(TABLE_VEHICLES, COL_VEHICLE_CLIENT_ID + " = ?", args);
            db.delete(TABLE_REPAIRS, COL_REPAIR_CLIENT_ID + " = ?", args);
            int rows = db.delete(TABLE_CLIENTS, COL_CLIENT_ID + " = ?", args);
            db.setTransactionSuccessful();
            return rows;
        } finally {
            db.endTransaction();
        }
    }

    private Client readClientFromCursor(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_CLIENT_ID));
        String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_CLIENT_NAME));
        String phone = cursor.getString(cursor.getColumnIndexOrThrow(COL_CLIENT_PHONE));
        return new Client(id, name, phone, new ArrayList<Vehicle>());
    }

    // --- CRUD Vehicles ---

    public long insertVehicle(Vehicle vehicle) {
        SQLiteDatabase db = getWritableDatabase();
        long id = insertVehicleInternal(
                db,
                vehicle.getClientId(),
                vehicle.getBrand(),
                vehicle.getModel(),
                vehicle.getPlate()
        );
        vehicle.setId(id);
        return id;
    }

    public ArrayList<Vehicle> getAllVehicles() {
        ArrayList<Vehicle> vehicles = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_VEHICLES,
                null,
                null,
                null,
                null,
                null,
                COL_VEHICLE_ID + " ASC"
        );
        try {
            while (cursor.moveToNext()) {
                vehicles.add(readVehicleFromCursor(cursor));
            }
        } finally {
            cursor.close();
        }
        return vehicles;
    }

    public ArrayList<Vehicle> getVehiclesByClientId(long clientId) {
        ArrayList<Vehicle> vehicles = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_VEHICLES,
                null,
                COL_VEHICLE_CLIENT_ID + " = ?",
                new String[]{String.valueOf(clientId)},
                null,
                null,
                COL_VEHICLE_ID + " ASC"
        );
        try {
            while (cursor.moveToNext()) {
                vehicles.add(readVehicleFromCursor(cursor));
            }
        } finally {
            cursor.close();
        }
        return vehicles;
    }

    public Vehicle getVehicleById(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_VEHICLES,
                null,
                COL_VEHICLE_ID + " = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );
        try {
            if (cursor.moveToFirst()) {
                return readVehicleFromCursor(cursor);
            }
        } finally {
            cursor.close();
        }
        return null;
    }

    public int updateVehicle(Vehicle vehicle) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_VEHICLE_CLIENT_ID, vehicle.getClientId());
        values.put(COL_VEHICLE_BRAND, vehicle.getBrand());
        values.put(COL_VEHICLE_MODEL, vehicle.getModel());
        values.put(COL_VEHICLE_PLATE, vehicle.getPlate());
        return db.update(
                TABLE_VEHICLES,
                values,
                COL_VEHICLE_ID + " = ?",
                new String[]{String.valueOf(vehicle.getId())}
        );
    }

    public int deleteVehicle(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(
                TABLE_VEHICLES,
                COL_VEHICLE_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
    }

    private Vehicle readVehicleFromCursor(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_VEHICLE_ID));
        long clientId = cursor.getLong(cursor.getColumnIndexOrThrow(COL_VEHICLE_CLIENT_ID));
        String brand = cursor.getString(cursor.getColumnIndexOrThrow(COL_VEHICLE_BRAND));
        String model = cursor.getString(cursor.getColumnIndexOrThrow(COL_VEHICLE_MODEL));
        String plate = cursor.getString(cursor.getColumnIndexOrThrow(COL_VEHICLE_PLATE));
        return new Vehicle(id, clientId, brand, model, plate);
    }

    // --- CRUD Repairs ---

    public long insertRepair(Repair repair) {
        SQLiteDatabase db = getWritableDatabase();
        long id = insertRepairInternal(
                db,
                repair.getClientId(),
                repair.getVehicleLabel(),
                repair.getClientName(),
                repair.getServiceType(),
                repair.getParts(),
                repair.getDate(),
                repair.getTime(),
                repair.getDescription(),
                repair.getStatus()
        );
        repair.setId(id);
        return id;
    }

    public ArrayList<Repair> getAllRepairs() {
        return getRepairsByStatus(null);
    }

    public ArrayList<Repair> getRepairsByStatus(String status) {
        ArrayList<Repair> repairs = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor;
        if (status == null || status.trim().isEmpty()) {
            cursor = db.query(
                    TABLE_REPAIRS,
                    null,
                    null,
                    null,
                    null,
                    null,
                    COL_REPAIR_ID + " DESC"
            );
        } else {
            cursor = db.query(
                    TABLE_REPAIRS,
                    null,
                    COL_REPAIR_STATUS + " = ?",
                    new String[]{status},
                    null,
                    null,
                    COL_REPAIR_ID + " DESC"
            );
        }

        try {
            while (cursor.moveToNext()) {
                repairs.add(readRepairFromCursor(cursor));
            }
        } finally {
            cursor.close();
        }
        return repairs;
    }

    public Repair getRepairById(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_REPAIRS,
                null,
                COL_REPAIR_ID + " = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );
        try {
            if (cursor.moveToFirst()) {
                return readRepairFromCursor(cursor);
            }
        } finally {
            cursor.close();
        }
        return null;
    }

    public int updateRepair(Repair repair) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_REPAIR_CLIENT_ID, repair.getClientId());
        values.put(COL_REPAIR_VEHICLE_LABEL, repair.getVehicleLabel());
        values.put(COL_REPAIR_CLIENT_NAME, repair.getClientName());
        values.put(COL_REPAIR_SERVICE_TYPE, repair.getServiceType());
        values.put(COL_REPAIR_PARTS, repair.getParts());
        values.put(COL_REPAIR_DATE, repair.getDate());
        values.put(COL_REPAIR_TIME, repair.getTime());
        values.put(COL_REPAIR_DESCRIPTION, repair.getDescription());
        values.put(COL_REPAIR_STATUS, repair.getStatus());
        return db.update(
                TABLE_REPAIRS,
                values,
                COL_REPAIR_ID + " = ?",
                new String[]{String.valueOf(repair.getId())}
        );
    }

    public int updateRepairStatus(long repairId, String status) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_REPAIR_STATUS, status);
        return db.update(
                TABLE_REPAIRS,
                values,
                COL_REPAIR_ID + " = ?",
                new String[]{String.valueOf(repairId)}
        );
    }

    public int deleteRepair(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(
                TABLE_REPAIRS,
                COL_REPAIR_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
    }

    private Repair readRepairFromCursor(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_REPAIR_ID));
        long clientId = cursor.getLong(cursor.getColumnIndexOrThrow(COL_REPAIR_CLIENT_ID));
        String vehicleLabel = cursor.getString(cursor.getColumnIndexOrThrow(COL_REPAIR_VEHICLE_LABEL));
        String clientName = cursor.getString(cursor.getColumnIndexOrThrow(COL_REPAIR_CLIENT_NAME));
        String serviceType = cursor.getString(cursor.getColumnIndexOrThrow(COL_REPAIR_SERVICE_TYPE));
        String parts = cursor.getString(cursor.getColumnIndexOrThrow(COL_REPAIR_PARTS));
        String date = cursor.getString(cursor.getColumnIndexOrThrow(COL_REPAIR_DATE));
        String time = cursor.getString(cursor.getColumnIndexOrThrow(COL_REPAIR_TIME));
        String description = cursor.getString(cursor.getColumnIndexOrThrow(COL_REPAIR_DESCRIPTION));
        String status = cursor.getString(cursor.getColumnIndexOrThrow(COL_REPAIR_STATUS));
        return new Repair(id, clientId, vehicleLabel, clientName, serviceType,
                parts, date, time, description, status);
    }

    // --- Compteurs pour le tableau de bord ---

    public int countRepairsByDate(String date) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_REPAIRS + " WHERE " + COL_REPAIR_DATE + " = ?",
                new String[]{date}
        );
        try {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        } finally {
            cursor.close();
        }
        return 0;
    }

    public int countRepairsByStatus(String status) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_REPAIRS + " WHERE " + COL_REPAIR_STATUS + " = ?",
                new String[]{status}
        );
        try {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        } finally {
            cursor.close();
        }
        return 0;
    }

    // --- Statistiques (lecture seule) ---

    public int countAllRepairs() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_REPAIRS, null);
        try {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        } finally {
            cursor.close();
        }
        return 0;
    }

    // Retourne le nombre d'interventions pour chaque type de service (ex. "Vidange" -> 3)
    public HashMap<String, Integer> countRepairsByService() {
        HashMap<String, Integer> counts = new HashMap<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_REPAIR_SERVICE_TYPE + ", COUNT(*) FROM " + TABLE_REPAIRS
                        + " GROUP BY " + COL_REPAIR_SERVICE_TYPE,
                null
        );
        try {
            while (cursor.moveToNext()) {
                counts.put(cursor.getString(0), cursor.getInt(1));
            }
        } finally {
            cursor.close();
        }
        return counts;
    }

    public static String getTodayDate() {
        return new SimpleDateFormat(DATE_PATTERN, Locale.getDefault()).format(new Date());
    }

    private static String getOffsetDate(int daysOffset) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, daysOffset);
        return new SimpleDateFormat(DATE_PATTERN, Locale.getDefault()).format(calendar.getTime());
    }
}
