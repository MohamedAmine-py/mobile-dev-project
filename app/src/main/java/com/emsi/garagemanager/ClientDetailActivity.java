/*
 * Projet : GarageManager
 * Fichier : ClientDetailActivity.java
 * Description : Écran affichant les détails d'un client, ses véhicules et les actions CRUD.
 * Responsable(s) :
 * - Benbouselham Mohamed Amine
 */
package com.emsi.garagemanager;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class ClientDetailActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private long clientId = -1L;
    private long selectedVehicleId = -1L;
    private Client client;

    private TextView tvClientName;
    private TextView tvClientPhone;
    private TextView tvSelectedVehicle;
    private final ArrayList<Vehicle> vehicles = new ArrayList<>();
    private ArrayAdapter<Vehicle> vehicleAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_client_detail);
        setTitle(R.string.title_client_detail);

        dbHelper = new DatabaseHelper(this);

        clientId = getIntent().getLongExtra("client_id", -1L);
        if (clientId <= 0) {
            Toast.makeText(this, R.string.error_client_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvClientName = findViewById(R.id.tvClientName);
        tvClientPhone = findViewById(R.id.tvClientPhone);
        tvSelectedVehicle = findViewById(R.id.tvSelectedVehicle);
        ListView lvVehicles = findViewById(R.id.lvVehicles);
        TextView tvEmptyVehicles = findViewById(R.id.tvEmptyVehicles);
        Button btnAddVehicle = findViewById(R.id.btnAddVehicle);
        Button btnNewRepair = findViewById(R.id.btnNewRepair);

        lvVehicles.setEmptyView(tvEmptyVehicles);

        vehicleAdapter = new ArrayAdapter<>(
                this,
                R.layout.list_item_card,
                R.id.tvItemText,
                vehicles
        );
        lvVehicles.setAdapter(vehicleAdapter);

        if (!loadClientData()) {
            return;
        }

        lvVehicles.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Vehicle vehicle = vehicles.get(position);
                selectedVehicleId = vehicle.getId();
                tvSelectedVehicle.setText(
                        getString(R.string.label_selected_vehicle, vehicle.toString())
                );
            }
        });

        btnAddVehicle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddVehicleDialog();
            }
        });

        btnNewRepair.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (vehicles.isEmpty()) {
                    Toast.makeText(
                            ClientDetailActivity.this,
                            R.string.error_no_vehicles,
                            Toast.LENGTH_SHORT
                    ).show();
                    return;
                }
                Intent intent = new Intent(ClientDetailActivity.this, AddRepairActivity.class);
                intent.putExtra("client_id", clientId);
                if (selectedVehicleId > 0) {
                    intent.putExtra("vehicle_id", selectedVehicleId);
                }
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadClientData();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }

    private boolean loadClientData() {
        client = dbHelper.getClientById(clientId);
        if (client == null) {
            Toast.makeText(this, R.string.error_client_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return false;
        }
        tvClientName.setText(client.getName());
        tvClientPhone.setText(client.getPhone());

        vehicles.clear();
        vehicles.addAll(client.getVehicles());
        vehicleAdapter.notifyDataSetChanged();
        return true;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_client_detail, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_edit_client) {
            showEditClientDialog();
            return true;
        } else if (id == R.id.action_delete_client) {
            confirmDeleteClient();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showEditClientDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_client, null);
        final EditText etName = dialogView.findViewById(R.id.etDialogClientName);
        final EditText etPhone = dialogView.findViewById(R.id.etDialogClientPhone);

        etName.setText(client.getName());
        etPhone.setText(client.getPhone());

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_edit_client_title)
                .setView(dialogView)
                .setPositiveButton(R.string.btn_save, null)
                .setNegativeButton(R.string.dialog_cancel, null)
                .create();

        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                Button saveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
                saveButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String name = etName.getText().toString().trim();
                        String phone = etPhone.getText().toString().trim();

                        boolean hasError = false;
                        if (name.isEmpty()) {
                            etName.setError(getString(R.string.error_empty_client_name));
                            etName.requestFocus();
                            hasError = true;
                        }
                        if (phone.isEmpty()) {
                            etPhone.setError(getString(R.string.error_empty_client_phone));
                            if (!hasError) {
                                etPhone.requestFocus();
                            }
                            hasError = true;
                        }
                        if (hasError) {
                            return;
                        }

                        client.setName(name);
                        client.setPhone(phone);
                        dbHelper.updateClient(client);
                        loadClientData();

                        Toast.makeText(
                                ClientDetailActivity.this,
                                R.string.msg_client_updated,
                                Toast.LENGTH_SHORT
                        ).show();
                        dialog.dismiss();
                    }
                });
            }
        });

        dialog.show();
    }

    private void confirmDeleteClient() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_client_title)
                .setMessage(R.string.delete_client_message)
                .setPositiveButton(R.string.dialog_confirm, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dbHelper.deleteClient(clientId);
                        Toast.makeText(
                                ClientDetailActivity.this,
                                R.string.msg_client_deleted,
                                Toast.LENGTH_SHORT
                        ).show();
                        finish();
                    }
                })
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }

    private void showAddVehicleDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_vehicle, null);
        final EditText etBrand = dialogView.findViewById(R.id.etDialogVehicleBrand);
        final EditText etModel = dialogView.findViewById(R.id.etDialogVehicleModel);
        final EditText etPlate = dialogView.findViewById(R.id.etDialogVehiclePlate);

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_add_vehicle_title)
                .setView(dialogView)
                .setPositiveButton(R.string.btn_save, null)
                .setNegativeButton(R.string.dialog_cancel, null)
                .create();

        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                Button saveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
                saveButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String brand = etBrand.getText().toString().trim();
                        String model = etModel.getText().toString().trim();
                        String plate = etPlate.getText().toString().trim();

                        boolean hasError = false;
                        if (brand.isEmpty()) {
                            etBrand.setError(getString(R.string.error_empty_brand));
                            etBrand.requestFocus();
                            hasError = true;
                        }
                        if (model.isEmpty()) {
                            etModel.setError(getString(R.string.error_empty_model));
                            if (!hasError) {
                                etModel.requestFocus();
                            }
                            hasError = true;
                        }
                        if (plate.isEmpty()) {
                            etPlate.setError(getString(R.string.error_empty_plate));
                            if (!hasError) {
                                etPlate.requestFocus();
                            }
                            hasError = true;
                        }
                        if (hasError) {
                            return;
                        }

                        Vehicle newVehicle = new Vehicle(clientId, brand, model, plate);
                        dbHelper.insertVehicle(newVehicle);
                        loadClientData();

                        Toast.makeText(
                                ClientDetailActivity.this,
                                R.string.msg_vehicle_added,
                                Toast.LENGTH_SHORT
                        ).show();
                        dialog.dismiss();
                    }
                });
            }
        });

        dialog.show();
    }
}
