/*
 * Projet : GarageManager
 * Fichier : StatisticsActivity.java
 * Description : Écran affichant les statistiques des interventions (totaux, pourcentage et types de service).
 * Responsable(s) :
 * - Braitit Houssam
 */
package com.emsi.garagemanager;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import java.util.HashMap;

public class StatisticsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);
        setTitle(R.string.title_statistics);

        // Affiche la flèche de retour dans l'ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        if (!Session.checkAccess(this, Employee.ROLE_ADMIN)) {
            return;
        }
        showStatistics();
    }

    // Flèche de retour : ferme l'écran et revient au précédent
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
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

    private void showStatistics() {
        int total = dbHelper.countAllRepairs();
        if (total == 0) {
            // Aucune donnée : on affiche le message à la place des statistiques
            findViewById(R.id.layoutStats).setVisibility(View.GONE);
            findViewById(R.id.tvEmptyStats).setVisibility(View.VISIBLE);
            return;
        }

        int completed = dbHelper.countRepairsByStatus(DatabaseHelper.STATUS_COMPLETED);
        int inProgress = dbHelper.countRepairsByStatus(DatabaseHelper.STATUS_IN_PROGRESS);
        showLine(R.id.tvStatTotal, R.string.stat_total, total);
        showLine(R.id.tvStatCompleted, R.string.stat_completed, completed);
        showLine(R.id.tvStatInProgress, R.string.stat_in_progress, inProgress);

        // Pourcentage d'interventions terminées (total > 0, donc pas de division par zéro)
        int percent = completed * 100 / total;
        TextView tvPercent = findViewById(R.id.tvStatPercent);
        tvPercent.setText(getString(R.string.stat_completion, percent));
        ProgressBar pbCompleted = findViewById(R.id.pbCompleted);
        pbCompleted.setProgress(percent);

        HashMap<String, Integer> counts = dbHelper.countRepairsByService();
        int oilChange = getCount(counts, R.string.service_oil_change);
        int brakes = getCount(counts, R.string.service_brakes);
        int tires = getCount(counts, R.string.service_tires);
        int diagnostic = getCount(counts, R.string.service_diagnostic);
        // Services dont le nom ne correspond à aucun des quatre types (ex. données de départ)
        int other = total - oilChange - brakes - tires - diagnostic;

        showLine(R.id.tvStatOilChange, R.string.service_oil_change, oilChange);
        showLine(R.id.tvStatBrakes, R.string.service_brakes, brakes);
        showLine(R.id.tvStatTires, R.string.service_tires, tires);
        showLine(R.id.tvStatDiagnostic, R.string.service_diagnostic, diagnostic);
        showLine(R.id.tvStatOther, R.string.service_other, other);
    }

    // Retourne 0 si aucun enregistrement n'existe pour ce service
    private int getCount(HashMap<String, Integer> counts, int serviceRes) {
        Integer count = counts.get(getString(serviceRes));
        return count == null ? 0 : count;
    }

    // Affiche "Libellé : nombre" dans le TextView donné
    private void showLine(int textViewId, int labelRes, int count) {
        TextView textView = findViewById(textViewId);
        textView.setText(getString(R.string.stat_line, getString(labelRes), count));
    }
}
