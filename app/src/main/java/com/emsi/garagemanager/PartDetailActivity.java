/*
 * Projet : GarageManager
 * Fichier : PartDetailActivity.java
 * Description : Détails d'une pièce, son historique et l'ajout d'un mouvement de stock.
 * Responsable(s) :
 * - Braitit Houssam
 */
package com.emsi.garagemanager;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class PartDetailActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private long partId;
    private Part part;
    private View header;
    private InfoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simple_list);
        setTitle(R.string.title_part_detail);

        // Affiche la flèche de retour dans l'ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        if (!Session.checkAccess(this, Employee.ROLE_ADMIN, Employee.ROLE_MECHANIC, Employee.ROLE_SELLER)) {
            return;
        }

        partId = getIntent().getLongExtra("part_id", 0);
        ListView lvItems = findViewById(R.id.lvItems);
        header = LayoutInflater.from(this).inflate(R.layout.header_part, lvItems, false);
        lvItems.addHeaderView(header, null, false);
        adapter = new InfoAdapter(this);
        lvItems.setAdapter(adapter);

        Button btnNewMovement = header.findViewById(R.id.btnNewMovement);
        // Un mécanicien prend les pièces depuis une intervention
        if (!Session.hasRole(this, Employee.ROLE_ADMIN, Employee.ROLE_SELLER)) {
            btnNewMovement.setVisibility(View.GONE);
        }
        btnNewMovement.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showMovementDialog();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        showData();
    }

    private void showData() {
        part = dbHelper.getPartById(partId);
        if (part == null) {
            Toast.makeText(this, R.string.error_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        TextView tvName = header.findViewById(R.id.tvPartName);
        TextView tvInfo = header.findViewById(R.id.tvPartInfo);
        tvName.setText(part.getName());
        String info = getString(R.string.part_info, part.getSku(), part.getCategory(),
                part.getBrand(), part.getDescription(), part.getQuantity(), part.getMinQuantity(),
                part.getSellPrice(), part.getSupplier(), part.getLocation(), part.getCreatedAt());
        // Le prix d'achat est réservé à l'administrateur
        if (Session.isAdmin(this)) {
            info += "\n" + getString(R.string.part_buy_price, part.getBuyPrice());
        }
        tvInfo.setText(info);

        adapter.clear();
        for (StockMovement movement : dbHelper.getMovementsByPart(partId)) {
            adapter.addMovement(movement);
        }
        header.findViewById(R.id.tvHeaderEmpty)
                .setVisibility(adapter.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showMovementDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_movement, null);
        final Spinner spinnerType = view.findViewById(R.id.spinnerMovementType);
        final EditText etQuantity = view.findViewById(R.id.etMovementQuantity);
        final EditText etReason = view.findViewById(R.id.etMovementReason);

        // Un vendeur peut seulement enregistrer une vente
        String[] types = Session.isAdmin(this)
                ? getResources().getStringArray(R.array.movement_types)
                : new String[]{StockMovement.TYPE_SALE};
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, types);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(typeAdapter);

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.btn_new_movement)
                .setView(view)
                .setPositiveButton(R.string.btn_save, null)
                .setNegativeButton(R.string.dialog_cancel, null)
                .create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                // Le dialogue reste ouvert si la saisie est incorrecte
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (saveMovement(spinnerType.getSelectedItem().toString(), etQuantity, etReason)) {
                                    dialog.dismiss();
                                }
                            }
                        });
            }
        });
        dialog.show();
    }

    // Retourne true si le mouvement est enregistré
    private boolean saveMovement(String type, EditText etQuantity, EditText etReason) {
        String quantityText = etQuantity.getText().toString();
        String reason = etReason.getText().toString().trim();
        boolean isAdjustment = StockMovement.TYPE_ADJUSTMENT.equals(type);

        int quantity = quantityText.isEmpty() ? -1 : Integer.parseInt(quantityText);
        if (quantity < 0 || (quantity == 0 && !isAdjustment)) {
            etQuantity.setError(getString(R.string.error_quantity));
            etQuantity.requestFocus();
            return false;
        }
        if (reason.isEmpty()) {
            etReason.setError(getString(R.string.error_required));
            etReason.requestFocus();
            return false;
        }

        int change = quantity;
        if (isAdjustment) {
            // Ajustement : on enregistre la différence avec le stock actuel
            change = quantity - part.getQuantity();
            if (change == 0) {
                etQuantity.setError(getString(R.string.error_same_quantity));
                etQuantity.requestFocus();
                return false;
            }
        } else if (StockMovement.TYPE_SALE.equals(type) || StockMovement.TYPE_OUT.equals(type)) {
            change = -quantity;
        }

        StockMovement movement = new StockMovement(partId, type, change, reason, 0);
        movement.setEmployeeId(Session.getEmployeeId(this));
        movement.setEmployeeName(Session.getName(this));
        if (!dbHelper.addMovement(movement)) {
            etQuantity.setError(getString(R.string.error_not_enough_stock));
            etQuantity.requestFocus();
            return false;
        }

        Toast.makeText(this, R.string.msg_movement_added, Toast.LENGTH_SHORT).show();
        showData();
        if (change < 0) {
            StockAlert.showIfLow(this, part);
        }
        return true;
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_part_title)
                .setMessage(R.string.delete_part_message)
                .setPositiveButton(R.string.dialog_confirm, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dbHelper.deletePart(partId);
                        Toast.makeText(PartDetailActivity.this, R.string.msg_deleted,
                                Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Modifier et supprimer : administrateur seulement
        if (Session.isAdmin(this)) {
            getMenuInflater().inflate(R.menu.menu_edit_delete, menu);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_edit) {
            Intent intent = new Intent(this, PartFormActivity.class);
            intent.putExtra("part_id", partId);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_delete) {
            confirmDelete();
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
