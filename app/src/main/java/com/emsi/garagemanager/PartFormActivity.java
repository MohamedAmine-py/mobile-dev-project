/*
 * Projet : GarageManager
 * Fichier : PartFormActivity.java
 * Description : Formulaire d'ajout ou de modification d'une pièce.
 * Responsable(s) :
 * - Braitit Houssam
 */
package com.emsi.garagemanager;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class PartFormActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private Part part;
    private EditText etName;
    private EditText etSku;
    private EditText etCategory;
    private EditText etBrand;
    private EditText etDescription;
    private EditText etQuantity;
    private EditText etMin;
    private EditText etBuyPrice;
    private EditText etSellPrice;
    private EditText etSupplier;
    private EditText etLocation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_part_form);

        // Affiche la flèche de retour dans l'ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        if (!Session.checkAccess(this, Employee.ROLE_ADMIN)) {
            return;
        }

        etName = findViewById(R.id.etPartName);
        etSku = findViewById(R.id.etPartSku);
        etCategory = findViewById(R.id.etPartCategory);
        etBrand = findViewById(R.id.etPartBrand);
        etDescription = findViewById(R.id.etPartDescription);
        etQuantity = findViewById(R.id.etPartQuantity);
        etMin = findViewById(R.id.etPartMin);
        etBuyPrice = findViewById(R.id.etPartBuyPrice);
        etSellPrice = findViewById(R.id.etPartSellPrice);
        etSupplier = findViewById(R.id.etPartSupplier);
        etLocation = findViewById(R.id.etPartLocation);

        // Sans "part_id", on ajoute une nouvelle pièce
        part = dbHelper.getPartById(getIntent().getLongExtra("part_id", 0));
        if (part == null) {
            part = new Part();
            setTitle(R.string.title_add_part);
        } else {
            setTitle(R.string.title_edit_part);
            // La quantité change seulement avec un mouvement de stock
            etQuantity.setVisibility(View.GONE);
            findViewById(R.id.etPartQuantityLabel).setVisibility(View.GONE);
            // Après une rotation, Android restaure lui-même la saisie
            if (savedInstanceState == null) {
                fillForm();
            }
        }

        findViewById(R.id.btnSavePart).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                savePart();
            }
        });
    }

    private void fillForm() {
        etName.setText(part.getName());
        etSku.setText(part.getSku());
        etCategory.setText(part.getCategory());
        etBrand.setText(part.getBrand());
        etDescription.setText(part.getDescription());
        etMin.setText(String.valueOf(part.getMinQuantity()));
        etBuyPrice.setText(String.format(Locale.US, "%.2f", part.getBuyPrice()));
        etSellPrice.setText(String.format(Locale.US, "%.2f", part.getSellPrice()));
        etSupplier.setText(part.getSupplier());
        etLocation.setText(part.getLocation());
    }

    private void savePart() {
        if (isEmpty(etName) || isEmpty(etSku) || isEmpty(etCategory)) {
            return;
        }
        if (dbHelper.skuExists(text(etSku), part.getId())) {
            showError(etSku, R.string.error_sku_exists);
            return;
        }
        double quantity = number(etQuantity);
        double min = number(etMin);
        double buyPrice = number(etBuyPrice);
        double sellPrice = number(etSellPrice);
        if (quantity < 0 || min < 0 || buyPrice < 0 || sellPrice < 0) {
            return;
        }

        part.setName(text(etName));
        part.setSku(text(etSku));
        part.setCategory(text(etCategory));
        part.setBrand(text(etBrand));
        part.setDescription(text(etDescription));
        part.setMinQuantity((int) min);
        part.setBuyPrice(buyPrice);
        part.setSellPrice(sellPrice);
        part.setSupplier(text(etSupplier));
        part.setLocation(text(etLocation));

        if (part.getId() == 0) {
            StockMovement initialStock = new StockMovement(0, StockMovement.TYPE_IN,
                    (int) quantity, getString(R.string.reason_initial_stock), 0);
            initialStock.setEmployeeId(Session.getEmployeeId(this));
            initialStock.setEmployeeName(Session.getName(this));
            dbHelper.insertPart(part, initialStock);
        } else {
            dbHelper.updatePart(part);
        }
        Toast.makeText(this, R.string.msg_saved, Toast.LENGTH_SHORT).show();
        finish();
    }

    // Affiche une erreur si le champ est vide
    private boolean isEmpty(EditText field) {
        if (text(field).isEmpty()) {
            return showError(field, R.string.error_required);
        }
        return false;
    }

    private boolean showError(EditText field, int messageRes) {
        field.setError(getString(messageRes));
        field.requestFocus();
        return true;
    }

    private String text(EditText field) {
        return field.getText().toString().trim();
    }

    // Un champ vide vaut 0 ; retourne -1 si le nombre est invalide
    private double number(EditText field) {
        if (text(field).isEmpty()) {
            return 0;
        }
        try {
            return Double.parseDouble(text(field));
        } catch (NumberFormatException e) {
            showError(field, R.string.error_invalid_number);
            return -1;
        }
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
