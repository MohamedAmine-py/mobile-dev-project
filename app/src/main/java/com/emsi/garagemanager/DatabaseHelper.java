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
    private static final int DATABASE_VERSION = 2;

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
    private static final String COL_REPAIR_MECHANIC_ID = "mechanic_id";

    // Tables ajoutées dans la version 2
    private static final String TABLE_EMPLOYEES = "employees";
    private static final String TABLE_PARTS = "parts";
    private static final String TABLE_MOVEMENTS = "stock_movements";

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
        createVersion2(db);

        seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // On ajoute seulement les nouveautés : les anciennes données sont conservées
        if (oldVersion < 2) {
            createVersion2(db);
        }
    }

    // Version 2 : employés, pièces, mouvements de stock et mécanicien d'une intervention
    private void createVersion2(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_EMPLOYEES + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "last_name TEXT NOT NULL, "
                + "first_name TEXT NOT NULL, "
                + "phone TEXT NOT NULL, "
                + "email TEXT NOT NULL, "
                + "address TEXT NOT NULL, "
                + "role TEXT NOT NULL, "
                + "hire_date TEXT NOT NULL, "
                + "salary REAL NOT NULL, "
                + "active INTEGER NOT NULL, "
                + "username TEXT UNIQUE, "
                + "password TEXT)");

        // CHECK : la base refuse elle-même une quantité négative
        db.execSQL("CREATE TABLE " + TABLE_PARTS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "sku TEXT NOT NULL COLLATE NOCASE UNIQUE, "
                + "category TEXT NOT NULL, "
                + "brand TEXT NOT NULL, "
                + "description TEXT NOT NULL, "
                + "quantity INTEGER NOT NULL CHECK(quantity >= 0), "
                + "min_quantity INTEGER NOT NULL, "
                + "buy_price REAL NOT NULL, "
                + "sell_price REAL NOT NULL, "
                + "supplier TEXT NOT NULL, "
                + "location TEXT NOT NULL, "
                + "created_at TEXT NOT NULL)");

        // SET NULL + noms copiés : l'historique reste lisible après une suppression
        db.execSQL("CREATE TABLE " + TABLE_MOVEMENTS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "part_id INTEGER REFERENCES " + TABLE_PARTS + "(id) ON DELETE SET NULL, "
                + "part_name TEXT NOT NULL, "
                + "type TEXT NOT NULL, "
                + "quantity INTEGER NOT NULL, "
                + "date_time TEXT NOT NULL, "
                + "employee_id INTEGER REFERENCES " + TABLE_EMPLOYEES + "(id) ON DELETE SET NULL, "
                + "employee_name TEXT NOT NULL, "
                + "reason TEXT NOT NULL, "
                + "repair_id INTEGER REFERENCES " + TABLE_REPAIRS + "(id) ON DELETE SET NULL)");

        db.execSQL("ALTER TABLE " + TABLE_REPAIRS + " ADD COLUMN " + COL_REPAIR_MECHANIC_ID
                + " INTEGER REFERENCES " + TABLE_EMPLOYEES + "(id) ON DELETE SET NULL");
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
        Repair repair = new Repair(id, clientId, vehicleLabel, clientName, serviceType,
                parts, date, time, description, status);
        // getLong retourne 0 si aucun mécanicien n'est affecté (NULL)
        repair.setMechanicId(cursor.getLong(cursor.getColumnIndexOrThrow(COL_REPAIR_MECHANIC_ID)));
        return repair;
    }

    // mechanicId = 0 pour retirer le mécanicien
    public void setRepairMechanic(long repairId, long mechanicId) {
        ContentValues values = new ContentValues();
        values.put(COL_REPAIR_MECHANIC_ID, idOrNull(mechanicId));
        getWritableDatabase().update(TABLE_REPAIRS, values, "id = ?",
                new String[]{String.valueOf(repairId)});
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

    // --- Pièces du stock ---

    // Recherche par nom ou référence ; category vide = toutes
    // sort : 0 = nom, 1 = quantité, 2 = prix de vente
    public ArrayList<Part> getParts(String search, String category, int sort) {
        String[] orders = {"name COLLATE NOCASE", "quantity", "sell_price"};
        String like = "%" + search.trim() + "%";
        ArrayList<Part> parts = new ArrayList<>();
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_PARTS
                        + " WHERE (name LIKE ? OR sku LIKE ?) AND (? = '' OR category = ?)"
                        + " ORDER BY " + orders[sort],
                new String[]{like, like, category, category});
        try {
            while (cursor.moveToNext()) {
                parts.add(readPart(cursor));
            }
        } finally {
            cursor.close();
        }
        return parts;
    }

    public Part getPartById(long id) {
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_PARTS + " WHERE id = ?",
                new String[]{String.valueOf(id)});
        try {
            return cursor.moveToFirst() ? readPart(cursor) : null;
        } finally {
            cursor.close();
        }
    }

    public ArrayList<String> getPartCategories() {
        ArrayList<String> categories = new ArrayList<>();
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT DISTINCT category FROM " + TABLE_PARTS + " ORDER BY category", null);
        try {
            while (cursor.moveToNext()) {
                categories.add(cursor.getString(0));
            }
        } finally {
            cursor.close();
        }
        return categories;
    }

    // Vrai si une autre pièce utilise déjà cette référence
    public boolean skuExists(String sku, long exceptId) {
        return count("SELECT COUNT(*) FROM " + TABLE_PARTS + " WHERE sku = ? AND id <> ?",
                sku, String.valueOf(exceptId)) > 0;
    }

    // Ajoute la pièce avec un stock à 0, puis une entrée "stock initial" si besoin
    public void insertPart(Part part, StockMovement initialStock) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = partValues(part);
            values.put("quantity", 0);
            values.put("created_at", getTodayDate());
            part.setId(db.insertOrThrow(TABLE_PARTS, null, values));
            if (initialStock.getQuantity() > 0) {
                initialStock.setPartId(part.getId());
                addMovement(initialStock);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    // Ne modifie pas la quantité : elle change seulement avec un mouvement
    public void updatePart(Part part) {
        getWritableDatabase().update(TABLE_PARTS, partValues(part), "id = ?",
                new String[]{String.valueOf(part.getId())});
    }

    public void deletePart(long id) {
        getWritableDatabase().delete(TABLE_PARTS, "id = ?", new String[]{String.valueOf(id)});
    }

    // Retourne : références, quantité totale, valeur (prix d'achat), ruptures, stocks faibles
    public double[] getStockTotals() {
        double[] totals = new double[5];
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COUNT(*), SUM(quantity), SUM(quantity * buy_price), "
                        + "SUM(quantity = 0), SUM(quantity > 0 AND quantity <= min_quantity) FROM "
                        + TABLE_PARTS, null);
        try {
            if (cursor.moveToFirst()) {
                for (int i = 0; i < totals.length; i++) {
                    totals[i] = cursor.getDouble(i);
                }
            }
        } finally {
            cursor.close();
        }
        return totals;
    }

    private ContentValues partValues(Part part) {
        ContentValues values = new ContentValues();
        values.put("name", part.getName());
        values.put("sku", part.getSku());
        values.put("category", part.getCategory());
        values.put("brand", part.getBrand());
        values.put("description", part.getDescription());
        values.put("min_quantity", part.getMinQuantity());
        values.put("buy_price", part.getBuyPrice());
        values.put("sell_price", part.getSellPrice());
        values.put("supplier", part.getSupplier());
        values.put("location", part.getLocation());
        return values;
    }

    private Part readPart(Cursor cursor) {
        Part part = new Part();
        part.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
        part.setName(text(cursor, "name"));
        part.setSku(text(cursor, "sku"));
        part.setCategory(text(cursor, "category"));
        part.setBrand(text(cursor, "brand"));
        part.setDescription(text(cursor, "description"));
        part.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow("quantity")));
        part.setMinQuantity(cursor.getInt(cursor.getColumnIndexOrThrow("min_quantity")));
        part.setBuyPrice(cursor.getDouble(cursor.getColumnIndexOrThrow("buy_price")));
        part.setSellPrice(cursor.getDouble(cursor.getColumnIndexOrThrow("sell_price")));
        part.setSupplier(text(cursor, "supplier"));
        part.setLocation(text(cursor, "location"));
        part.setCreatedAt(text(cursor, "created_at"));
        return part;
    }

    // --- Mouvements de stock ---

    // Seule méthode qui change une quantité. Transaction : la quantité et l'historique
    // sont enregistrés ensemble, ou pas du tout. Retourne false si le stock est insuffisant.
    public boolean addMovement(StockMovement movement) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            Part part = getPartById(movement.getPartId());
            if (part == null || part.getQuantity() + movement.getQuantity() < 0) {
                return false;
            }
            // Un retour ne peut pas dépasser la quantité utilisée dans l'intervention
            if (movement.getRepairId() > 0 && movement.getQuantity()
                    > getUsedQuantity(movement.getRepairId(), part.getId())) {
                return false;
            }

            ContentValues partValues = new ContentValues();
            partValues.put("quantity", part.getQuantity() + movement.getQuantity());
            db.update(TABLE_PARTS, partValues, "id = ?",
                    new String[]{String.valueOf(part.getId())});

            ContentValues values = new ContentValues();
            values.put("part_id", part.getId());
            values.put("part_name", part.getName());
            values.put("type", movement.getType());
            values.put("quantity", movement.getQuantity());
            values.put("date_time", new SimpleDateFormat(
                    DATE_PATTERN + " HH:mm", Locale.getDefault()).format(new Date()));
            values.put("employee_id", idOrNull(movement.getEmployeeId()));
            values.put("employee_name", movement.getEmployeeName());
            values.put("reason", movement.getReason());
            values.put("repair_id", idOrNull(movement.getRepairId()));
            db.insertOrThrow(TABLE_MOVEMENTS, null, values);

            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    public ArrayList<StockMovement> getAllMovements() {
        return readMovements("id > ?", 0);
    }

    public ArrayList<StockMovement> getMovementsByPart(long partId) {
        return readMovements("part_id = ?", partId);
    }

    public ArrayList<StockMovement> getMovementsByEmployee(long employeeId) {
        return readMovements("employee_id = ?", employeeId);
    }

    private ArrayList<StockMovement> readMovements(String where, long value) {
        ArrayList<StockMovement> movements = new ArrayList<>();
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_MOVEMENTS + " WHERE " + where + " ORDER BY id DESC",
                new String[]{String.valueOf(value)});
        try {
            while (cursor.moveToNext()) {
                StockMovement movement = new StockMovement();
                movement.setPartName(text(cursor, "part_name"));
                movement.setType(text(cursor, "type"));
                movement.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow("quantity")));
                movement.setDateTime(text(cursor, "date_time"));
                movement.setEmployeeName(text(cursor, "employee_name"));
                movement.setReason(text(cursor, "reason"));
                movements.add(movement);
            }
        } finally {
            cursor.close();
        }
        return movements;
    }

    // Quantité d'une pièce utilisée dans une intervention (sorties moins retours)
    public int getUsedQuantity(long repairId, long partId) {
        return -count("SELECT COALESCE(SUM(quantity), 0) FROM " + TABLE_MOVEMENTS
                        + " WHERE repair_id = ? AND part_id = ?",
                String.valueOf(repairId), String.valueOf(partId));
    }

    // Pièces utilisées dans une intervention ; quantity contient ici la quantité utilisée.
    // id = 0 si la pièce a été supprimée du stock depuis.
    public ArrayList<Part> getUsedParts(long repairId) {
        ArrayList<Part> parts = new ArrayList<>();
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT part_id, part_name, -SUM(quantity) FROM " + TABLE_MOVEMENTS
                        + " WHERE repair_id = ? GROUP BY COALESCE(part_id, part_name)"
                        + " HAVING SUM(quantity) < 0",
                new String[]{String.valueOf(repairId)});
        try {
            while (cursor.moveToNext()) {
                Part part = new Part();
                part.setId(cursor.getLong(0));
                part.setName(cursor.getString(1));
                part.setQuantity(cursor.getInt(2));
                parts.add(part);
            }
        } finally {
            cursor.close();
        }
        return parts;
    }

    // --- Employés ---

    // role vide = tous ; active : 1 = actifs, 0 = inactifs, -1 = tous
    public ArrayList<Employee> getEmployees(String search, String role, int active) {
        String like = "%" + search.trim() + "%";
        String activeText = String.valueOf(active);
        ArrayList<Employee> employees = new ArrayList<>();
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_EMPLOYEES
                        + " WHERE (first_name || ' ' || last_name) LIKE ?"
                        + " AND (? = '' OR role = ?)"
                        + " AND (? = '-1' OR active = CAST(? AS INTEGER))"
                        + " ORDER BY last_name COLLATE NOCASE, first_name COLLATE NOCASE",
                new String[]{like, role, role, activeText, activeText});
        try {
            while (cursor.moveToNext()) {
                employees.add(readEmployee(cursor));
            }
        } finally {
            cursor.close();
        }
        return employees;
    }

    public Employee getEmployeeById(long id) {
        return findEmployee("id = ?", String.valueOf(id));
    }

    // Retourne l'employé si le compte est actif et le mot de passe correct, sinon null
    public Employee login(String username, String password) {
        Employee employee = findEmployee("username = ?", username);
        if (employee != null && employee.isActive()
                && PasswordUtil.check(password, employee.getPasswordHash())) {
            return employee;
        }
        return null;
    }

    public boolean usernameExists(String username, long exceptId) {
        return count("SELECT COUNT(*) FROM " + TABLE_EMPLOYEES
                + " WHERE username = ? AND id <> ?", username, String.valueOf(exceptId)) > 0;
    }

    // Ajoute l'employé si son id vaut 0, sinon le modifie
    public void saveEmployee(Employee employee) {
        ContentValues values = new ContentValues();
        values.put("last_name", employee.getLastName());
        values.put("first_name", employee.getFirstName());
        values.put("phone", employee.getPhone());
        values.put("email", employee.getEmail());
        values.put("address", employee.getAddress());
        values.put("role", employee.getRole());
        values.put("hire_date", employee.getHireDate());
        values.put("salary", employee.getSalary());
        values.put("active", employee.isActive() ? 1 : 0);
        values.put("username", employee.getUsername());
        values.put("password", employee.getPasswordHash());

        SQLiteDatabase db = getWritableDatabase();
        if (employee.getId() == 0) {
            employee.setId(db.insertOrThrow(TABLE_EMPLOYEES, null, values));
        } else {
            db.update(TABLE_EMPLOYEES, values, "id = ?",
                    new String[]{String.valueOf(employee.getId())});
        }
    }

    public void deleteEmployee(long id) {
        getWritableDatabase().delete(TABLE_EMPLOYEES, "id = ?", new String[]{String.valueOf(id)});
    }

    private Employee findEmployee(String where, String value) {
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_EMPLOYEES + " WHERE " + where, new String[]{value});
        try {
            return cursor.moveToFirst() ? readEmployee(cursor) : null;
        } finally {
            cursor.close();
        }
    }

    private Employee readEmployee(Cursor cursor) {
        Employee employee = new Employee();
        employee.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
        employee.setLastName(text(cursor, "last_name"));
        employee.setFirstName(text(cursor, "first_name"));
        employee.setPhone(text(cursor, "phone"));
        employee.setEmail(text(cursor, "email"));
        employee.setAddress(text(cursor, "address"));
        employee.setRole(text(cursor, "role"));
        employee.setHireDate(text(cursor, "hire_date"));
        employee.setSalary(cursor.getDouble(cursor.getColumnIndexOrThrow("salary")));
        employee.setActive(cursor.getInt(cursor.getColumnIndexOrThrow("active")) == 1);
        employee.setUsername(text(cursor, "username"));
        employee.setPasswordHash(text(cursor, "password"));
        return employee;
    }

    // --- Petites méthodes utilitaires ---

    private String text(Cursor cursor, String column) {
        return cursor.getString(cursor.getColumnIndexOrThrow(column));
    }

    private int count(String sql, String... args) {
        Cursor cursor = getReadableDatabase().rawQuery(sql, args);
        try {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        } finally {
            cursor.close();
        }
    }

    // Une clé étrangère vide doit être NULL et non 0
    private Long idOrNull(long id) {
        return id > 0 ? id : null;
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
