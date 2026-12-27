/*
 * Projet : GarageManager
 * Fichier : StockActivity.java
 * Description : Écran du stock : résumé, recherche, filtre par catégorie et tri des pièces.
 * Responsable(s) :
 * - Braitit Houssam
 */
package com.emsi.garagemanager;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Arrays;

public class StockActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private InfoAdapter adapter;
    private EditText etSearch;
    private Spinner spinnerFilter1;
    private Spinner spinnerFilter2;
    private View header;
    private ArrayList<Part> parts = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_filter_list);
        setTitle(R.string.title_stock);

        // Affiche la flèche de retour dans l'ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        if (!Session.checkAccess(this, Employee.ROLE_ADMIN, Employee.ROLE_MECHANIC, Employee.ROLE_SELLER)) {
            return;
        }

        etSearch = findViewById(R.id.etSearch);
        spinnerFilter1 = findViewById(R.id.spinnerFilter1);
        spinnerFilter2 = findViewById(R.id.spinnerFilter2);
        ListView lvItems = findViewById(R.id.lvItems);

        // L'en-tête (résumé) défile avec la liste
        header = LayoutInflater.from(this).inflate(R.layout.header_list, lvItems, false);
        lvItems.addHeaderView(header, null, false);
        adapter = new InfoAdapter(this);
        lvItems.setAdapter(adapter);

        etSearch.setHint(R.string.hint_search_part);
        ArrayList<String> sorts = new ArrayList<>(
                Arrays.asList(getResources().getStringArray(R.array.stock_sorts)));
        setSpinnerItems(spinnerFilter2, sorts);
        loadCategories();

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                refreshList();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        AdapterView.OnItemSelectedListener filterListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                refreshList();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };
        spinnerFilter1.setOnItemSelectedListener(filterListener);
        spinnerFilter2.setOnItemSelectedListener(filterListener);

        lvItems.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // position - 1 : la première ligne est l'en-tête
                Intent intent = new Intent(StockActivity.this, PartDetailActivity.class);
                intent.putExtra("part_id", parts.get(position - 1).getId());
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Une catégorie a pu être ajoutée ou supprimée
        loadCategories();
        refreshList();
    }

    // Recharge les catégories en gardant celle qui était choisie
    private void loadCategories() {
        Object selected = spinnerFilter1.getSelectedItem();
        ArrayList<String> categories = dbHelper.getPartCategories();
        categories.add(0, getString(R.string.filter_all_categories));
        setSpinnerItems(spinnerFilter1, categories);
        spinnerFilter1.setSelection(Math.max(0, categories.indexOf(selected)));
    }

    private void refreshList() {
        // La position 0 correspond à "Toutes les catégories"
        String category = spinnerFilter1.getSelectedItemPosition() > 0
                ? spinnerFilter1.getSelectedItem().toString() : "";
        parts = dbHelper.getParts(etSearch.getText().toString(), category,
                spinnerFilter2.getSelectedItemPosition());

        adapter.clear();
        for (Part part : parts) {
            String badge = getString(R.string.badge_stock, part.getQuantity());
            int background = R.drawable.bg_status_done;
            if (part.isOutOfStock()) {
                badge = getString(R.string.badge_out);
                background = R.drawable.bg_status_danger;
            } else if (part.isLowStock()) {
                badge = getString(R.string.badge_low, part.getQuantity());
                background = R.drawable.bg_status_in_progress;
            }
            adapter.add(new InfoAdapter.Row(part.getName(), getString(R.string.part_line,
                    part.getSku(), part.getCategory(), part.getSellPrice()), badge, background));
        }
        showSummary();
    }

    private void showSummary() {
        double[] totals = dbHelper.getStockTotals();
        String info = getString(R.string.stock_info, (int) totals[0], (int) totals[1],
                (int) totals[3], (int) totals[4]);
        if (Session.isAdmin(this)) {
            info += "\n" + getString(R.string.stock_value, totals[2]);
        }
        ArrayList<StockMovement> movements = dbHelper.getAllMovements();
        if (!movements.isEmpty()) {
            StockMovement last = movements.get(0);
            info += "\n" + getString(R.string.stock_last_movement, getString(
                    R.string.movement_title, last.getType(), last.getPartName()));
        }

        TextView tvTitle = header.findViewById(R.id.tvHeaderTitle);
        TextView tvInfo = header.findViewById(R.id.tvHeaderInfo);
        TextView tvEmpty = header.findViewById(R.id.tvHeaderEmpty);
        tvTitle.setText(R.string.stock_summary);
        tvInfo.setText(info);
        tvEmpty.setText(R.string.empty_parts);
        tvEmpty.setVisibility(parts.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void setSpinnerItems(Spinner spinner, ArrayList<String> items) {
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, items);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(spinnerAdapter);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_stock, menu);
        // Seul l'administrateur peut ajouter une pièce
        menu.findItem(R.id.action_add_part).setVisible(Session.isAdmin(this));
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_add_part) {
            startActivity(new Intent(this, PartFormActivity.class));
            return true;
        } else if (id == R.id.action_stock_history) {
            startActivity(new Intent(this, StockHistoryActivity.class));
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
