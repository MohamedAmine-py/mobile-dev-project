/*
 * Projet : GarageManager
 * Fichier : ClientDetailActivity.java
 * Description : Écran affichant les détails d'un client et la liste de ses véhicules.
 * Responsable(s) :
 * - Benbouselham Mohamed Amine
 */
package com.emsi.garagemanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ClientDetailActivity extends AppCompatActivity {

    private int clientIndex = -1;
    private int selectedVehicleIndex = -1;
    private Client client;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_client_detail);
        setTitle(R.string.title_client_detail);

        clientIndex = getIntent().getIntExtra("client_index", -1);
        if (clientIndex < 0 || clientIndex >= DataStore.clients.size()) {
            Toast.makeText(this, R.string.error_client_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        client = DataStore.clients.get(clientIndex);

        TextView tvClientName = findViewById(R.id.tvClientName);
        TextView tvClientPhone = findViewById(R.id.tvClientPhone);
        final TextView tvSelectedVehicle = findViewById(R.id.tvSelectedVehicle);
        ListView lvVehicles = findViewById(R.id.lvVehicles);
        Button btnNewRepair = findViewById(R.id.btnNewRepair);

        tvClientName.setText(client.getName());
        tvClientPhone.setText(client.getPhone());

        ArrayAdapter<Vehicle> vehicleAdapter = new ArrayAdapter<>(
                this,
                R.layout.list_item_card,
                R.id.tvItemText,
                client.getVehicles()
        );
        lvVehicles.setAdapter(vehicleAdapter);

        lvVehicles.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                selectedVehicleIndex = position;
                Vehicle vehicle = client.getVehicles().get(position);
                tvSelectedVehicle.setText(
                        getString(R.string.label_selected_vehicle, vehicle.toString())
                );
            }
        });

        btnNewRepair.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (client.getVehicles().isEmpty()) {
                    Toast.makeText(
                            ClientDetailActivity.this,
                            R.string.error_no_vehicles,
                            Toast.LENGTH_SHORT
                    ).show();
                    return;
                }
                Intent intent = new Intent(ClientDetailActivity.this, AddRepairActivity.class);
                intent.putExtra("client_index", clientIndex);
                if (selectedVehicleIndex >= 0) {
                    intent.putExtra("vehicle_index", selectedVehicleIndex);
                }
                startActivity(intent);
            }
        });
    }
}
