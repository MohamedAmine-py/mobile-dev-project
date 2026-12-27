/*
 * Projet : GarageManager
 * Fichier : StockHistoryActivity.java
 * Description : Historique des mouvements de stock (un vendeur voit seulement ses opérations).
 * Responsable(s) :
 * - Braitit Houssam
 */
package com.emsi.garagemanager;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ListView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class StockHistoryActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simple_list);
        setTitle(R.string.title_stock_history);

        // Affiche la flèche de retour dans l'ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        if (!Session.checkAccess(this, Employee.ROLE_ADMIN, Employee.ROLE_MECHANIC,
                Employee.ROLE_SELLER)) {
            return;
        }

        // L'administrateur voit tout, les autres voient leurs propres opérations
        ArrayList<StockMovement> movements = Session.isAdmin(this)
                ? dbHelper.getAllMovements()
                : dbHelper.getMovementsByEmployee(Session.getEmployeeId(this));

        InfoAdapter adapter = new InfoAdapter(this);
        for (StockMovement movement : movements) {
            adapter.addMovement(movement);
        }
        ListView lvItems = findViewById(R.id.lvItems);
        lvItems.setEmptyView(findViewById(R.id.tvEmptyList));
        lvItems.setAdapter(adapter);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dbHelper.close();
    }
}
