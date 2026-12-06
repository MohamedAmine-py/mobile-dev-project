/*
 * Projet : GarageManager
 * Fichier : HomeActivity.java
 * Description : Écran d'accueil principal affichant le tableau de bord et le menu d'options.
 * Responsable(s) :
 * - Benbouselham Mohamed Amine
 */
package com.emsi.garagemanager;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    private static final String TAG = "HomeActivity";

    private TextView tvCountToday;
    private TextView tvCountInProgress;
    private TextView tvCountCompleted;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        setTitle(R.string.title_home);

        TextView tvWelcome = findViewById(R.id.tvWelcome);
        tvCountToday = findViewById(R.id.tvCountToday);
        tvCountInProgress = findViewById(R.id.tvCountInProgress);
        tvCountCompleted = findViewById(R.id.tvCountCompleted);
        Button btnClients = findViewById(R.id.btnClients);
        Button btnRepairs = findViewById(R.id.btnRepairs);

        String username = getIntent().getStringExtra("username");
        if (username == null || username.trim().isEmpty()) {
            username = getString(R.string.default_username);
        }
        tvWelcome.setText(getString(R.string.welcome_user, username));

        btnClients.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HomeActivity.this, ClientListActivity.class));
            }
        });

        btnRepairs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HomeActivity.this, RepairListActivity.class));
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart appelé");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume appelé");
        updateCounters();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause appelé");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop appelé");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy appelé");
    }

    private void updateCounters() {
        int todayCount = 0;
        int inProgressCount = 0;
        int completedCount = 0;
        String today = DataStore.getTodayDate();

        for (Repair repair : DataStore.repairs) {
            if (today.equals(repair.getDate())) {
                todayCount++;
            }
            if (DataStore.STATUS_IN_PROGRESS.equals(repair.getStatus())) {
                inProgressCount++;
            } else if (DataStore.STATUS_COMPLETED.equals(repair.getStatus())) {
                completedCount++;
            }
        }

        tvCountToday.setText(String.valueOf(todayCount));
        tvCountInProgress.setText(String.valueOf(inProgressCount));
        tvCountCompleted.setText(String.valueOf(completedCount));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_about) {
            showAboutDialog();
            return true;
        } else if (id == R.id.action_logout) {
            showLogoutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.about_title)
                .setMessage(R.string.about_message)
                .setPositiveButton(R.string.dialog_ok, null)
                .show();
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.logout_title)
                .setMessage(R.string.logout_message)
                .setPositiveButton(R.string.dialog_confirm, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }
                })
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }
}
