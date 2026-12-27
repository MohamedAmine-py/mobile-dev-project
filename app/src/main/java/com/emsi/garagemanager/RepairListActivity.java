/*
 * Projet : GarageManager
 * Fichier : RepairListActivity.java
 * Description : Écran affichant la liste filtrable des interventions avec menu contextuel et options.
 * Responsable(s) :
 * - Benbouselham Mohamed Amine
 */
package com.emsi.garagemanager;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import java.util.ArrayList;

public class RepairListActivity extends AppCompatActivity {

    private static final int FILTER_ALL = 0;
    private static final int FILTER_IN_PROGRESS = 1;
    private static final int FILTER_COMPLETED = 2;

    private DatabaseHelper dbHelper;
    private final ArrayList<Repair> filteredRepairs = new ArrayList<>();
    private RepairAdapter adapter;
    private int currentFilter = FILTER_ALL;
    private final RepairCompletedReceiver repairCompletedReceiver = new RepairCompletedReceiver();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_repair_list);
        setTitle(R.string.title_repair_list);

        // Affiche la flèche de retour dans l'ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        if (!Session.checkAccess(this, Employee.ROLE_ADMIN, Employee.ROLE_ASSISTANT,
                Employee.ROLE_MECHANIC)) {
            return;
        }

        Spinner spinnerStatusFilter = findViewById(R.id.spinnerStatusFilter);
        ListView lvRepairs = findViewById(R.id.lvRepairs);
        TextView tvEmptyRepairs = findViewById(R.id.tvEmptyRepairs);

        lvRepairs.setEmptyView(tvEmptyRepairs);

        String[] filterOptions = {
                getString(R.string.filter_all),
                getString(R.string.filter_in_progress),
                getString(R.string.filter_completed)
        };
        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                filterOptions
        );
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatusFilter.setAdapter(filterAdapter);

        adapter = new RepairAdapter(filteredRepairs);
        lvRepairs.setAdapter(adapter);

        spinnerStatusFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentFilter = position;
                refreshRepairList();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        lvRepairs.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                openRepairDetail(filteredRepairs.get(position));
            }
        });

        lvRepairs.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                showRepairPopupMenu(view, filteredRepairs.get(position));
                return true;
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
    protected void onResume() {
        super.onResume();
        refreshRepairList();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }

    private void refreshRepairList() {
        filteredRepairs.clear();
        if (currentFilter == FILTER_IN_PROGRESS) {
            filteredRepairs.addAll(dbHelper.getRepairsByStatus(DatabaseHelper.STATUS_IN_PROGRESS));
        } else if (currentFilter == FILTER_COMPLETED) {
            filteredRepairs.addAll(dbHelper.getRepairsByStatus(DatabaseHelper.STATUS_COMPLETED));
        } else {
            filteredRepairs.addAll(dbHelper.getAllRepairs());
        }
        // Un mécanicien voit seulement les interventions qui lui sont affectées
        if (Session.hasRole(this, Employee.ROLE_MECHANIC)) {
            long mechanicId = Session.getEmployeeId(this);
            for (int i = filteredRepairs.size() - 1; i >= 0; i--) {
                if (filteredRepairs.get(i).getMechanicId() != mechanicId) {
                    filteredRepairs.remove(i);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void openRepairDetail(Repair repair) {
        if (repair == null || repair.getId() <= 0) {
            Toast.makeText(this, R.string.error_repair_not_found, Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(RepairListActivity.this, RepairDetailActivity.class);
        intent.putExtra("repair_id", repair.getId());
        intent.putExtra("vehicle", repair.getVehicleLabel());
        intent.putExtra("type", repair.getServiceType());
        intent.putExtra("date", repair.getDate());
        intent.putExtra("status", repair.getStatus());
        startActivity(intent);
    }

    private void showRepairPopupMenu(View anchor, final Repair repair) {
        PopupMenu popupMenu = new PopupMenu(this, anchor);
        popupMenu.getMenuInflater().inflate(R.menu.menu_repair_popup, popupMenu.getMenu());
        if (DatabaseHelper.STATUS_COMPLETED.equals(repair.getStatus())) {
            popupMenu.getMenu().findItem(R.id.popup_complete).setEnabled(false);
        }
        // Seul l'administrateur peut supprimer une intervention
        popupMenu.getMenu().findItem(R.id.popup_delete).setVisible(Session.isAdmin(this));
        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.popup_edit) {
                    openRepairDetail(repair);
                    return true;
                } else if (id == R.id.popup_complete) {
                    dbHelper.updateRepairStatus(repair.getId(), DatabaseHelper.STATUS_COMPLETED);
                    // Prévient le receiver, qui affiche la notification "Véhicule prêt"
                    RepairCompletedReceiver.sendRepairCompleted(RepairListActivity.this, repair);
                    refreshRepairList();
                    Toast.makeText(
                            RepairListActivity.this,
                            R.string.msg_repair_completed,
                            Toast.LENGTH_SHORT
                    ).show();
                    return true;
                } else if (id == R.id.popup_delete) {
                    confirmDeleteRepair(repair);
                    return true;
                }
                return false;
            }
        });
        popupMenu.show();
    }

    private void confirmDeleteRepair(final Repair repair) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_repair_title)
                .setMessage(R.string.delete_repair_message)
                .setPositiveButton(R.string.dialog_confirm, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dbHelper.deleteRepair(repair.getId());
                        refreshRepairList();
                        Toast.makeText(
                                RepairListActivity.this,
                                R.string.msg_repair_deleted,
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_repair_list, menu);
        menu.findItem(R.id.action_new_repair).setVisible(
                Session.hasRole(this, Employee.ROLE_ADMIN, Employee.ROLE_ASSISTANT));
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            // Flèche de retour : ferme l'écran et revient au précédent
            finish();
            return true;
        } else if (id == R.id.action_new_repair) {
            startActivity(new Intent(RepairListActivity.this, ClientListActivity.class));
            return true;
        } else if (id == R.id.action_home) {
            Intent intent = new Intent(RepairListActivity.this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private class RepairAdapter extends ArrayAdapter<Repair> {

        RepairAdapter(ArrayList<Repair> items) {
            super(RepairListActivity.this, R.layout.list_item_repair, items);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            View rowView = convertView;
            if (rowView == null) {
                rowView = LayoutInflater.from(getContext())
                        .inflate(R.layout.list_item_repair, parent, false);
            }

            final Repair repair = getItem(position);
            if (repair == null) {
                return rowView;
            }

            TextView tvVehicle = rowView.findViewById(R.id.tvRepairVehicle);
            TextView tvService = rowView.findViewById(R.id.tvRepairService);
            TextView tvDate = rowView.findViewById(R.id.tvRepairDate);
            TextView tvStatus = rowView.findViewById(R.id.tvRepairStatus);
            final ImageView ivMenu = rowView.findViewById(R.id.ivRepairMenu);

            tvVehicle.setText(repair.getVehicleLabel());
            tvService.setText(repair.getServiceType());
            tvDate.setText(repair.getDate());
            tvStatus.setText(repair.getStatus());

            // Badge vert si l'intervention est terminée, orange sinon
            tvStatus.setBackgroundResource(
                    DatabaseHelper.STATUS_COMPLETED.equals(repair.getStatus())
                            ? R.drawable.bg_status_done
                            : R.drawable.bg_status_in_progress);

            ivMenu.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showRepairPopupMenu(ivMenu, repair);
                }
            });

            return rowView;
        }
    }
}
