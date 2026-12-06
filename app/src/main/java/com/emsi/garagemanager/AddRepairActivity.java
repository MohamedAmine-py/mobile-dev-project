/*
 * Projet : GarageManager
 * Fichier : AddRepairActivity.java
 * Description : Écran d'ajout d'une nouvelle intervention mécanique pour un client.
 * Responsable(s) :
 * - Benbouselham Mohamed Amine
 */
package com.emsi.garagemanager;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class AddRepairActivity extends AppCompatActivity {

    private Client client;
    private Spinner spinnerVehicle;
    private RadioGroup rgServiceType;
    private CheckBox cbOilFilter;
    private CheckBox cbBrakePads;
    private CheckBox cbBattery;
    private CheckBox cbBelt;
    private EditText etDate;
    private EditText etTime;
    private EditText etDescription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_repair);
        setTitle(R.string.title_add_repair);

        int clientIndex = getIntent().getIntExtra("client_index", -1);
        if (clientIndex < 0 || clientIndex >= DataStore.clients.size()) {
            Toast.makeText(this, R.string.error_client_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        client = DataStore.clients.get(clientIndex);

        TextView tvAddRepairClient = findViewById(R.id.tvAddRepairClient);
        spinnerVehicle = findViewById(R.id.spinnerVehicle);
        rgServiceType = findViewById(R.id.rgServiceType);
        cbOilFilter = findViewById(R.id.cbOilFilter);
        cbBrakePads = findViewById(R.id.cbBrakePads);
        cbBattery = findViewById(R.id.cbBattery);
        cbBelt = findViewById(R.id.cbBelt);
        etDate = findViewById(R.id.etDate);
        etTime = findViewById(R.id.etTime);
        etDescription = findViewById(R.id.etDescription);
        Button btnSaveRepair = findViewById(R.id.btnSaveRepair);

        tvAddRepairClient.setText(getString(R.string.label_client_selected, client.getName()));

        ArrayAdapter<Vehicle> vehicleAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                client.getVehicles()
        );
        vehicleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerVehicle.setAdapter(vehicleAdapter);

        int vehicleIndex = getIntent().getIntExtra("vehicle_index", -1);
        if (vehicleIndex >= 0 && vehicleIndex < client.getVehicles().size()) {
            spinnerVehicle.setSelection(vehicleIndex);
        }

        etDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });

        etTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showTimePicker();
            }
        });

        btnSaveRepair.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveRepair();
            }
        });
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        String formattedDate = String.format(
                                Locale.getDefault(),
                                "%02d/%02d/%04d",
                                dayOfMonth,
                                month + 1,
                                year
                        );
                        etDate.setText(formattedDate);
                        etDate.setError(null);
                    }
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        TimePickerDialog dialog = new TimePickerDialog(
                this,
                new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                        String formattedTime = String.format(
                                Locale.getDefault(),
                                "%02d:%02d",
                                hourOfDay,
                                minute
                        );
                        etTime.setText(formattedTime);
                    }
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
        );
        dialog.show();
    }

    private void saveRepair() {
        int selectedServiceId = rgServiceType.getCheckedRadioButtonId();
        if (selectedServiceId == -1) {
            Toast.makeText(this, R.string.error_select_service, Toast.LENGTH_SHORT).show();
            return;
        }

        String date = etDate.getText().toString().trim();
        if (date.isEmpty()) {
            etDate.setError(getString(R.string.error_select_date));
            Toast.makeText(this, R.string.error_select_date, Toast.LENGTH_SHORT).show();
            return;
        }

        Vehicle selectedVehicle = (Vehicle) spinnerVehicle.getSelectedItem();
        if (selectedVehicle == null) {
            Toast.makeText(this, R.string.error_no_vehicles, Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton selectedServiceButton = findViewById(selectedServiceId);
        String serviceType = selectedServiceButton.getText().toString();
        String parts = collectSelectedParts();

        String time = etTime.getText().toString().trim();
        if (time.isEmpty()) {
            time = getString(R.string.not_specified);
        }

        String description = etDescription.getText().toString().trim();
        if (description.isEmpty()) {
            description = getString(R.string.no_description);
        }

        Repair newRepair = new Repair(
                selectedVehicle.toString(),
                client.getName(),
                serviceType,
                parts,
                date,
                time,
                description,
                DataStore.STATUS_IN_PROGRESS
        );
        DataStore.repairs.add(newRepair);

        Toast.makeText(this, R.string.msg_repair_added, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(AddRepairActivity.this, RepairListActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    private String collectSelectedParts() {
        ArrayList<String> selectedParts = new ArrayList<>();
        CheckBox[] checkBoxes = {cbOilFilter, cbBrakePads, cbBattery, cbBelt};
        for (CheckBox cb : checkBoxes) {
            if (cb.isChecked()) {
                selectedParts.add(cb.getText().toString());
            }
        }
        if (selectedParts.isEmpty()) {
            return getString(R.string.no_parts);
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < selectedParts.size(); i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(selectedParts.get(i));
        }
        return builder.toString();
    }
}
