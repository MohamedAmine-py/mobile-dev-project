/*
 * Projet : GarageManager
 * Fichier : RepairDetailActivity.java
 * Description : Écran affichant tous les détails d'une intervention avec actions de complétion et suppression.
 * Responsable(s) :
 * - Benbouselham Mohamed Amine
 */
package com.emsi.garagemanager;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class RepairDetailActivity extends AppCompatActivity {

    private int repairIndex = -1;
    private Repair repair;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_repair_detail);
        setTitle(R.string.title_repair_detail);

        repairIndex = getIntent().getIntExtra("repair_index", -1);
        if (repairIndex < 0 || repairIndex >= DataStore.repairs.size()) {
            Toast.makeText(this, R.string.error_repair_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        repair = DataStore.repairs.get(repairIndex);

        TextView tvVehicle = findViewById(R.id.tvDetailVehicle);
        TextView tvClient = findViewById(R.id.tvDetailClient);
        TextView tvService = findViewById(R.id.tvDetailService);
        TextView tvParts = findViewById(R.id.tvDetailParts);
        TextView tvDateTime = findViewById(R.id.tvDetailDateTime);
        TextView tvDescription = findViewById(R.id.tvDetailDescription);
        TextView tvStatus = findViewById(R.id.tvDetailStatus);
        Button btnMarkCompleted = findViewById(R.id.btnMarkCompleted);
        Button btnDeleteRepair = findViewById(R.id.btnDeleteRepair);
        Button btnBack = findViewById(R.id.btnBack);

        tvVehicle.setText(repair.getVehicleLabel());
        tvClient.setText(repair.getClientName());
        tvService.setText(repair.getServiceType());
        tvParts.setText(repair.getParts());
        tvDateTime.setText(repair.getDate() + " - " + repair.getTime());
        tvDescription.setText(repair.getDescription());
        tvStatus.setText(repair.getStatus());

        boolean isCompleted = DataStore.STATUS_COMPLETED.equals(repair.getStatus());
        int statusColorRes = isCompleted ? R.color.status_done : R.color.status_in_progress;
        tvStatus.setTextColor(ContextCompat.getColor(this, statusColorRes));

        if (isCompleted) {
            btnMarkCompleted.setEnabled(false);
            btnMarkCompleted.setAlpha(0.5f);
        }

        btnMarkCompleted.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                repair.setStatus(DataStore.STATUS_COMPLETED);
                Toast.makeText(
                        RepairDetailActivity.this,
                        R.string.msg_repair_completed,
                        Toast.LENGTH_SHORT
                ).show();
                finish();
            }
        });

        btnDeleteRepair.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmDelete();
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_repair_title)
                .setMessage(R.string.delete_repair_message)
                .setPositiveButton(R.string.dialog_confirm, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (repairIndex >= 0 && repairIndex < DataStore.repairs.size()) {
                            DataStore.repairs.remove(repairIndex);
                        } else {
                            DataStore.repairs.remove(repair);
                        }
                        Toast.makeText(
                                RepairDetailActivity.this,
                                R.string.msg_repair_deleted,
                                Toast.LENGTH_SHORT
                        ).show();
                        finish();
                    }
                })
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }
}
