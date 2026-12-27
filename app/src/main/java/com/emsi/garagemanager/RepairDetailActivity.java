/*
 * Projet : GarageManager
 * Fichier : RepairDetailActivity.java
 * Description : Écran affichant tous les détails d'une intervention avec actions de complétion et suppression.
 * Responsable(s) :
 * - Benbouselham Mohamed Amine
 */
package com.emsi.garagemanager;

import android.content.DialogInterface;
import android.content.IntentFilter;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class RepairDetailActivity extends AppCompatActivity {

    private static final String TAG = "RepairDetailActivity";

    // Page A4 en points (1 point = 1/72 de pouce)
    private static final int PAGE_WIDTH = 595;
    private static final int PAGE_HEIGHT = 842;
    private static final int PAGE_MARGIN = 40;
    private static final int LINE_HEIGHT = 24;

    private DatabaseHelper dbHelper;
    private long repairId = -1L;
    private Repair repair;
    private final RepairCompletedReceiver repairCompletedReceiver = new RepairCompletedReceiver();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_repair_detail);
        setTitle(R.string.title_repair_detail);

        dbHelper = new DatabaseHelper(this);

        repairId = getIntent().getLongExtra("repair_id", -1L);
        if (repairId <= 0) {
            Toast.makeText(this, R.string.error_repair_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        repair = dbHelper.getRepairById(repairId);
        if (repair == null) {
            Toast.makeText(this, R.string.error_repair_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView tvVehicle = findViewById(R.id.tvDetailVehicle);
        TextView tvClient = findViewById(R.id.tvDetailClient);
        TextView tvService = findViewById(R.id.tvDetailService);
        TextView tvParts = findViewById(R.id.tvDetailParts);
        TextView tvDateTime = findViewById(R.id.tvDetailDateTime);
        TextView tvDescription = findViewById(R.id.tvDetailDescription);
        TextView tvStatus = findViewById(R.id.tvDetailStatus);
        Button btnMarkCompleted = findViewById(R.id.btnMarkCompleted);
        Button btnExportPdf = findViewById(R.id.btnExportPdf);
        Button btnDeleteRepair = findViewById(R.id.btnDeleteRepair);
        Button btnBack = findViewById(R.id.btnBack);

        tvVehicle.setText(repair.getVehicleLabel());
        tvClient.setText(repair.getClientName());
        tvService.setText(repair.getServiceType());
        tvParts.setText(repair.getParts());
        tvDateTime.setText(repair.getDate() + " - " + repair.getTime());
        tvDescription.setText(repair.getDescription());
        tvStatus.setText(repair.getStatus());

        boolean isCompleted = DatabaseHelper.STATUS_COMPLETED.equals(repair.getStatus());
        int statusColorRes = isCompleted ? R.color.status_done : R.color.status_in_progress;
        tvStatus.setTextColor(ContextCompat.getColor(this, statusColorRes));

        if (isCompleted) {
            btnMarkCompleted.setEnabled(false);
            btnMarkCompleted.setAlpha(0.5f);
        }

        btnMarkCompleted.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dbHelper.updateRepairStatus(repairId, DatabaseHelper.STATUS_COMPLETED);
                // Prévient le receiver, qui affiche la notification "Véhicule prêt"
                RepairCompletedReceiver.sendRepairCompleted(RepairDetailActivity.this, repair);
                Toast.makeText(
                        RepairDetailActivity.this,
                        R.string.msg_repair_completed,
                        Toast.LENGTH_SHORT
                ).show();
                finish();
            }
        });

        btnExportPdf.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                exportPdf();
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

    // Le receiver est actif seulement quand l'écran est visible
    @Override
    protected void onStart() {
        super.onStart();
        ContextCompat.registerReceiver(
                this,
                repairCompletedReceiver,
                new IntentFilter(RepairCompletedReceiver.ACTION_REPAIR_COMPLETED),
                ContextCompat.RECEIVER_NOT_EXPORTED
        );
    }

    @Override
    protected void onStop() {
        super.onStop();
        unregisterReceiver(repairCompletedReceiver);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }

    // Crée le PDF puis l'enregistre dans le dossier privé de l'application (aucune permission)
    private void exportPdf() {
        PdfDocument document = new PdfDocument();
        try {
            PdfDocument.PageInfo pageInfo =
                    new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create();
            PdfDocument.Page page = document.startPage(pageInfo);
            drawPdfContent(page.getCanvas());
            document.finishPage(page);

            File folder = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
            File file = new File(folder, "repair_" + repairId + ".pdf");
            // Le flux est fermé automatiquement à la fin du try
            try (FileOutputStream output = new FileOutputStream(file)) {
                document.writeTo(output);
            }
            Toast.makeText(
                    this,
                    getString(R.string.msg_pdf_exported, file.getAbsolutePath()),
                    Toast.LENGTH_LONG
            ).show();
        } catch (IOException e) {
            Log.e(TAG, "Erreur lors de la création du PDF", e);
            Toast.makeText(this, R.string.error_pdf_export, Toast.LENGTH_SHORT).show();
        } finally {
            // Toujours fermer le document pour libérer la mémoire
            document.close();
        }
    }

    // Dessine le titre puis une information par ligne
    private void drawPdfContent(Canvas canvas) {
        Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setColor(ContextCompat.getColor(this, R.color.primary));
        titlePaint.setTextSize(24);
        titlePaint.setFakeBoldText(true);
        canvas.drawText(getString(R.string.app_name), PAGE_MARGIN, 60, titlePaint);

        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(ContextCompat.getColor(this, R.color.text_primary));
        textPaint.setTextSize(14);

        int y = 110;
        y = drawLine(canvas, textPaint, y, R.string.label_repair_client, repair.getClientName());
        y = drawLine(canvas, textPaint, y, R.string.label_repair_vehicle, repair.getVehicleLabel());
        y = drawLine(canvas, textPaint, y, R.string.label_repair_service, repair.getServiceType());
        y = drawLine(canvas, textPaint, y, R.string.label_repair_parts, repair.getParts());
        y = drawLine(canvas, textPaint, y, R.string.label_date, repair.getDate());
        y = drawLine(canvas, textPaint, y, R.string.label_time, repair.getTime());
        y = drawLine(canvas, textPaint, y, R.string.label_repair_status, repair.getStatus());
        drawLine(canvas, textPaint, y, R.string.label_description, repair.getDescription());
    }

    // Écrit "Libellé : valeur" et retourne la position y de la ligne suivante.
    // drawText ne va pas à la ligne tout seul : on découpe donc le texte trop long.
    private int drawLine(Canvas canvas, Paint paint, int y, int labelRes, String value) {
        String text = getString(R.string.pdf_line, getString(labelRes), value);
        int maxWidth = PAGE_WIDTH - 2 * PAGE_MARGIN;

        for (String line : text.split("\n")) {
            String rest = line;
            while (!rest.isEmpty()) {
                // Nombre de caractères qui tiennent dans la largeur de la page
                int count = paint.breakText(rest, true, maxWidth, null);
                if (count < rest.length()) {
                    // On coupe de préférence au dernier espace, pour ne pas couper un mot
                    int lastSpace = rest.lastIndexOf(' ', count);
                    if (lastSpace > 0) {
                        count = lastSpace;
                    }
                }
                canvas.drawText(rest.substring(0, count), PAGE_MARGIN, y, paint);
                y += LINE_HEIGHT;
                rest = rest.substring(count).trim();
            }
        }
        return y;
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_repair_title)
                .setMessage(R.string.delete_repair_message)
                .setPositiveButton(R.string.dialog_confirm, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dbHelper.deleteRepair(repairId);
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
