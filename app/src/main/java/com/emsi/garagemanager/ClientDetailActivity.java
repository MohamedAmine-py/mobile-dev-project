/*
 * Projet : GarageManager
 * Fichier : ClientDetailActivity.java
 * Description : Écran affichant les détails d'un client, ses véhicules et les actions CRUD.
 * Responsable(s) :
 * - Benbouselham Mohamed Amine
 */
package com.emsi.garagemanager;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.TreeSet;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class ClientDetailActivity extends AppCompatActivity {

    private static final String TAG = "ClientDetailActivity";
    private static final String BRANDS_URL =
            "https://vpic.nhtsa.dot.gov/api/vehicles/GetMakesForVehicleType/car?format=json";
    private static final int TIMEOUT_MS = 8000;

    // Marques téléchargées : static pour ne les charger qu'une fois par lancement de l'application
    private static ArrayList<String> cachedBrands = null;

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

        // Affiche la flèche de retour dans l'ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        if (!Session.checkAccess(this, Employee.ROLE_ADMIN, Employee.ROLE_ASSISTANT)) {
            return;
        }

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
        Button btnCallClient = findViewById(R.id.btnCallClient);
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

        btnCallClient.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                callClient();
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

    // Intent implicite : ouvre le composeur avec le numéro du client déjà rempli.
    // ACTION_DIAL ne lance pas l'appel, donc aucune permission n'est nécessaire.
    private void callClient() {
        Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + client.getPhone()));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            // Cas d'un appareil sans application de téléphone (ex. certaines tablettes)
            Toast.makeText(this, R.string.error_no_dialer, Toast.LENGTH_SHORT).show();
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
        // Seul l'administrateur peut supprimer un client
        menu.findItem(R.id.action_delete_client).setVisible(Session.isAdmin(this));
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            // Flèche de retour : ferme l'écran et revient au précédent
            finish();
            return true;
        } else if (id == R.id.action_edit_client) {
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
        final AutoCompleteTextView etBrand = dialogView.findViewById(R.id.etDialogVehicleBrand);
        final EditText etModel = dialogView.findViewById(R.id.etDialogVehicleModel);
        final EditText etPlate = dialogView.findViewById(R.id.etDialogVehiclePlate);
        ProgressBar pbBrands = dialogView.findViewById(R.id.pbBrands);

        // Adapter vide au départ, rempli quand les marques sont chargées
        ArrayAdapter<String> brandAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                new ArrayList<String>()
        );
        etBrand.setAdapter(brandAdapter);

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
        loadBrands(dialog, brandAdapter, pbBrands);
    }

    // Remplit la liste des marques : mémoire, sinon API, sinon liste locale
    private void loadBrands(final AlertDialog dialog, final ArrayAdapter<String> brandAdapter,
                            final ProgressBar pbBrands) {
        if (cachedBrands != null) {
            brandAdapter.addAll(cachedBrands);
            return;
        }
        if (!isNetworkAvailable()) {
            useLocalBrands(brandAdapter, R.string.msg_brands_no_network);
            return;
        }

        pbBrands.setVisibility(View.VISIBLE);

        // Le réseau est interdit sur le thread principal : on utilise un thread secondaire
        new Thread(new Runnable() {
            @Override
            public void run() {
                ArrayList<String> result = null;
                try {
                    result = downloadBrands();
                } catch (IOException | JSONException e) {
                    // Délai dépassé, erreur HTTP ou JSON invalide : result reste null
                    Log.e(TAG, "Erreur de chargement des marques", e);
                }

                final ArrayList<String> brands = result;
                // L'interface ne peut être modifiée que sur le thread principal
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (brands != null) {
                            cachedBrands = brands;
                        }
                        // Le dialogue a pu être fermé pendant le chargement
                        if (!dialog.isShowing()) {
                            return;
                        }
                        pbBrands.setVisibility(View.GONE);
                        if (brands != null) {
                            brandAdapter.addAll(brands);
                        } else {
                            useLocalBrands(brandAdapter, R.string.msg_brands_load_error);
                        }
                    }
                });
            }
        }).start();
    }

    // Affiche l'erreur et utilise la liste locale de strings.xml
    private void useLocalBrands(ArrayAdapter<String> brandAdapter, int messageRes) {
        Toast.makeText(this, messageRes, Toast.LENGTH_LONG).show();
        brandAdapter.addAll(getResources().getStringArray(R.array.default_brands));
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager manager =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkCapabilities capabilities =
                manager.getNetworkCapabilities(manager.getActiveNetwork());
        return capabilities != null
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    // Appelle l'API et retourne les marques (à exécuter dans un thread secondaire)
    private ArrayList<String> downloadBrands() throws IOException, JSONException {
        HttpURLConnection connection = (HttpURLConnection) new URL(BRANDS_URL).openConnection();
        try {
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                throw new IOException("Code HTTP : " + connection.getResponseCode());
            }

            // Lecture de la réponse ligne par ligne
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder json = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                json.append(line);
            }

            // TreeSet supprime les doublons et trie par ordre alphabétique
            TreeSet<String> brands = new TreeSet<>();
            JSONArray results = new JSONObject(json.toString()).getJSONArray("Results");
            for (int i = 0; i < results.length(); i++) {
                brands.add(results.getJSONObject(i).getString("MakeName").trim());
            }
            return new ArrayList<>(brands);
        } finally {
            connection.disconnect();
        }
    }
}
