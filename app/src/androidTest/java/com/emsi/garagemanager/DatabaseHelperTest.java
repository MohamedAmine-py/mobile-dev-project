/*
 * Projet : GarageManager
 * Fichier : DatabaseHelperTest.java
 * Description : Tests de la migration, du stock et des comptes (sur une base de test séparée).
 * Responsable(s) :
 * - Braitit Houssam
 */
package com.emsi.garagemanager;

import static org.junit.Assert.*;

import android.content.Context;
import android.content.ContextWrapper;
import android.database.sqlite.SQLiteDatabase;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import java.io.File;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class DatabaseHelperTest {

    private Context context;
    private DatabaseHelper db;

    // Ajoute "test_" au nom de la base pour ne jamais toucher aux vraies données
    private static class TestContext extends ContextWrapper {
        TestContext(Context base) {
            super(base);
        }

        @Override
        public File getDatabasePath(String name) {
            return new File(getBaseContext().getCacheDir(), "test_" + new File(name).getName());
        }
    }

    @Before
    public void setUp() {
        context = new TestContext(InstrumentationRegistry.getInstrumentation().getTargetContext());
        SQLiteDatabase.deleteDatabase(context.getDatabasePath("garagemanager.db"));
        db = new DatabaseHelper(context);
    }

    @After
    public void tearDown() {
        db.close();
        SQLiteDatabase.deleteDatabase(context.getDatabasePath("garagemanager.db"));
    }

    private Part newPart(String sku, int quantity) {
        Part part = new Part();
        part.setName("Filtre");
        part.setSku(sku);
        part.setCategory("Moteur");
        part.setBrand("");
        part.setDescription("");
        part.setMinQuantity(2);
        part.setBuyPrice(10);
        part.setSellPrice(15);
        part.setSupplier("");
        part.setLocation("");
        db.insertPart(part, movement(0, quantity, 0));
        return part;
    }

    private StockMovement movement(long partId, int quantity, long repairId) {
        StockMovement movement = new StockMovement(partId, StockMovement.TYPE_IN, quantity, "test", repairId);
        movement.setEmployeeName("admin");
        return movement;
    }

    private int quantity(Part part) {
        return db.getPartById(part.getId()).getQuantity();
    }

    @Test
    public void migrationKeepsOldData() {
        // Base de la version 1, comme celle des anciens téléphones
        File file = context.getDatabasePath("garagemanager.db");
        SQLiteDatabase old = SQLiteDatabase.openOrCreateDatabase(file, null);
        old.execSQL("CREATE TABLE clients (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, phone TEXT NOT NULL)");
        old.execSQL("CREATE TABLE vehicles (id INTEGER PRIMARY KEY AUTOINCREMENT, client_id INTEGER NOT NULL, brand TEXT NOT NULL, model TEXT NOT NULL, plate TEXT NOT NULL, FOREIGN KEY(client_id) REFERENCES clients(id) ON DELETE CASCADE)");
        old.execSQL("CREATE TABLE repairs (id INTEGER PRIMARY KEY AUTOINCREMENT, client_id INTEGER NOT NULL, vehicle_label TEXT NOT NULL, client_name TEXT NOT NULL, service_type TEXT NOT NULL, parts TEXT NOT NULL, date TEXT NOT NULL, time TEXT NOT NULL, description TEXT NOT NULL, status TEXT NOT NULL, FOREIGN KEY(client_id) REFERENCES clients(id) ON DELETE CASCADE)");
        old.execSQL("INSERT INTO clients VALUES (7, 'Ancien Client', '0600')");
        old.execSQL("INSERT INTO vehicles VALUES (8, 7, 'Dacia', 'Logan', '1-A-1')");
        old.execSQL("INSERT INTO repairs VALUES (9, 7, 'Dacia Logan', 'Ancien Client', 'Freins', 'x', '01/01/2026', '10:00', 'd', 'En cours')");
        old.setVersion(1);
        old.close();

        assertEquals(1, db.getAllClients().size());
        assertEquals("Logan", db.getVehicleById(8).getModel());
        assertEquals("Freins", db.getRepairById(9).getServiceType());
        assertEquals(0, db.getRepairById(9).getMechanicId());
        assertEquals(3, quantity(newPart("A1", 3)));
    }

    @Test
    public void stockNeverNegativeAndHistoryKept() {
        Part part = newPart("A1", 5);
        assertFalse(db.addMovement(movement(part.getId(), -6, 0)));
        assertEquals(5, quantity(part));
        assertEquals(1, db.getAllMovements().size());

        assertTrue(db.addMovement(movement(part.getId(), -5, 0)));
        assertEquals(0, quantity(part));
        assertTrue(db.getPartById(part.getId()).isOutOfStock());
        assertTrue(db.skuExists("a1", 0));

        db.deletePart(part.getId());
        assertEquals(2, db.getAllMovements().size());
    }

    @Test
    public void updatePartDoesNotChangeQuantity() {
        Part part = newPart("A1", 5);
        part.setQuantity(99);
        db.updatePart(part);
        assertEquals(5, quantity(part));
        double[] totals = db.getStockTotals();
        assertEquals(50, totals[2], 0.001);
    }

    @Test
    public void repairUseAndReturn() {
        Part part = newPart("A1", 5);
        long repairId = db.getAllRepairs().get(0).getId();
        assertTrue(db.addMovement(movement(part.getId(), -3, repairId)));
        assertEquals(3, db.getUsedParts(repairId).get(0).getQuantity());

        // On ne peut pas rendre plus que la quantité utilisée
        assertFalse(db.addMovement(movement(part.getId(), 4, repairId)));
        assertTrue(db.addMovement(movement(part.getId(), 3, repairId)));
        assertTrue(db.getUsedParts(repairId).isEmpty());
        assertEquals(5, quantity(part));

        // Modifier puis supprimer l'intervention ne change pas le stock
        db.updateRepair(db.getRepairById(repairId));
        db.deleteRepair(repairId);
        assertEquals(5, quantity(part));
        assertEquals(3, db.getAllMovements().size());
    }

    @Test
    public void employeeLoginAndDelete() {
        Employee employee = new Employee();
        employee.setLastName("Alami");
        employee.setFirstName("Ali");
        employee.setPhone("0600");
        employee.setEmail("");
        employee.setAddress("");
        employee.setRole(Employee.ROLE_MECHANIC);
        employee.setHireDate("01/01/2026");
        employee.setActive(true);
        employee.setUsername("ali");
        employee.setPasswordHash(PasswordUtil.hash("secret"));
        db.saveEmployee(employee);

        assertNotNull(db.login("ali", "secret"));
        assertNull(db.login("ali", "faux"));
        assertFalse(employee.getPasswordHash().contains("secret"));
        assertEquals(1, db.getEmployees("ali al", Employee.ROLE_MECHANIC, 1).size());
        assertEquals(0, db.getEmployees("", Employee.ROLE_SELLER, -1).size());

        long repairId = db.getAllRepairs().get(0).getId();
        db.setRepairMechanic(repairId, employee.getId());
        assertEquals(employee.getId(), db.getRepairById(repairId).getMechanicId());

        employee.setActive(false);
        db.saveEmployee(employee);
        assertNull(db.login("ali", "secret"));
        assertEquals(1, db.getEmployees("", "", 0).size());

        db.deleteEmployee(employee.getId());
        assertEquals(0, db.getRepairById(repairId).getMechanicId());
    }
}
