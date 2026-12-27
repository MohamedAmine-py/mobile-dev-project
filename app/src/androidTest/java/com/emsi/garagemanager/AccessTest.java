/*
 * Projet : GarageManager
 * Fichier : AccessTest.java
 * Description : Vérifie que chaque écran se ferme si le rôle connecté n'est pas autorisé.
 * Responsable(s) :
 * - Braitit Houssam
 */
package com.emsi.garagemanager;

import static org.junit.Assert.assertEquals;

import android.app.Activity;
import android.content.Context;
import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class AccessTest {

    private final Context context =
            InstrumentationRegistry.getInstrumentation().getTargetContext();

    @After
    public void tearDown() {
        Session.close(context);
    }

    private void check(String role, Class<? extends Activity> screen, boolean allowed) {
        Session.open(context, 1, "Test", role);
        try (ActivityScenario<? extends Activity> scenario = ActivityScenario.launch(screen)) {
            assertEquals(role + " -> " + screen.getSimpleName(),
                    allowed, scenario.getState() != Lifecycle.State.DESTROYED);
        }
    }

    // Ordre : clients, interventions, stock, ajout pièce, employés, ajout employé, statistiques
    private void checkAll(String role, boolean... allowed) {
        check(role, ClientListActivity.class, allowed[0]);
        check(role, RepairListActivity.class, allowed[1]);
        check(role, StockActivity.class, allowed[2]);
        check(role, PartFormActivity.class, allowed[3]);
        check(role, EmployeeListActivity.class, allowed[4]);
        check(role, EmployeeFormActivity.class, allowed[5]);
        check(role, StatisticsActivity.class, allowed[6]);
    }

    @Test
    public void admin() {
        checkAll(Employee.ROLE_ADMIN, true, true, true, true, true, true, true);
    }

    @Test
    public void mechanic() {
        checkAll(Employee.ROLE_MECHANIC, false, true, true, false, false, false, false);
    }

    @Test
    public void seller() {
        checkAll(Employee.ROLE_SELLER, false, false, true, false, false, false, false);
    }

    @Test
    public void assistant() {
        checkAll(Employee.ROLE_ASSISTANT, true, true, false, false, false, false, false);
    }
}
