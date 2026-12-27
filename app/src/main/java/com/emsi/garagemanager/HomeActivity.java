/*
 * Projet : GarageManager
 * Fichier : HomeActivity.java
 * Description : Écran d'accueil principal affichant le tableau de bord et le menu d'options.
 * Responsable(s) :
 * - Benbouselham Mohamed Amine
 */
package com.emsi.garagemanager;

import android.Manifest;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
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
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class HomeActivity extends AppCompatActivity {

    private static final String TAG = "HomeActivity";
    private static final int REQUEST_NOTIFICATIONS = 1;

    private DatabaseHelper dbHelper;
    private TextView tvCountToday;
    private TextView tvCountInProgress;
    private TextView tvCountCompleted;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        setTitle(R.string.title_home);

        dbHelper = new DatabaseHelper(this);
        if (!Session.checkAccess(this, Employee.ROLE_ADMIN, Employee.ROLE_MECHANIC,
                Employee.ROLE_SELLER, Employee.ROLE_ASSISTANT)) {
            return;
        }

        TextView tvWelcome = findViewById(R.id.tvWelcome);
        tvCountToday = findViewById(R.id.tvCountToday);
        tvCountInProgress = findViewById(R.id.tvCountInProgress);
        tvCountCompleted = findViewById(R.id.tvCountCompleted);
        Button btnClients = findViewById(R.id.btnClients);
        Button btnRepairs = findViewById(R.id.btnRepairs);
        Button btnStatistics = findViewById(R.id.btnStatistics);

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

        Button btnStock = findViewById(R.id.btnStock);
        Button btnEmployees = findViewById(R.id.btnEmployees);
        btnStock.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HomeActivity.this, StockActivity.class));
            }
        });
        btnEmployees.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HomeActivity.this, EmployeeListActivity.class));
            }
        });

        // Chaque rôle voit seulement ses écrans (chaque écran vérifie aussi l'accès)
        showFor(btnClients, Employee.ROLE_ADMIN, Employee.ROLE_ASSISTANT);
        showFor(btnRepairs, Employee.ROLE_ADMIN, Employee.ROLE_ASSISTANT, Employee.ROLE_MECHANIC);
        showFor(btnStock, Employee.ROLE_ADMIN, Employee.ROLE_SELLER, Employee.ROLE_MECHANIC);
        showFor(btnEmployees, Employee.ROLE_ADMIN);
        showFor(btnStatistics, Employee.ROLE_ADMIN);

        // Demande une seule fois à l'ouverture de l'écran (pas après une rotation)
        if (savedInstanceState == null) {
            requestNotificationPermission();
        }

        btnRepairs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HomeActivity.this, RepairListActivity.class));
            }
        });

        btnStatistics.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HomeActivity.this, StatisticsActivity.class));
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
        if (dbHelper != null) {
            dbHelper.close();
        }
    }

    // Android 13+ : l'utilisateur doit autoriser les notifications.
    // S'il refuse, l'application fonctionne normalement, sans notification.
    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    REQUEST_NOTIFICATIONS
            );
        }
    }

    private void showFor(Button button, String... roles) {
        button.setVisibility(Session.hasRole(this, roles) ? View.VISIBLE : View.GONE);
    }

    private void updateCounters() {
        String today = DatabaseHelper.getTodayDate();
        int todayCount = dbHelper.countRepairsByDate(today);
        int inProgressCount = dbHelper.countRepairsByStatus(DatabaseHelper.STATUS_IN_PROGRESS);
        int completedCount = dbHelper.countRepairsByStatus(DatabaseHelper.STATUS_COMPLETED);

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
                        Session.close(HomeActivity.this);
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
