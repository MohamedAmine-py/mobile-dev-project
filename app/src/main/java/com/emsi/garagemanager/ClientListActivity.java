/*
 * Projet : GarageManager
 * Fichier : ClientListActivity.java
 * Description : Écran affichant la liste filtrable des clients avec ajout via base SQLite.
 * Responsable(s) :
 * - Benbouselham Mohamed Amine
 */
package com.emsi.garagemanager;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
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

public class ClientListActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private final ArrayList<Client> displayedClients = new ArrayList<>();
    private ArrayAdapter<Client> adapter;
    private EditText etSearchClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_client_list);
        setTitle(R.string.title_client_list);

        // Affiche la flèche de retour dans l'ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        if (!Session.checkAccess(this, Employee.ROLE_ADMIN, Employee.ROLE_ASSISTANT)) {
            return;
        }

        etSearchClient = findViewById(R.id.etSearchClient);
        ListView lvClients = findViewById(R.id.lvClients);
        TextView tvEmptyClients = findViewById(R.id.tvEmptyClients);
        Button btnAddClient = findViewById(R.id.btnAddClient);

        lvClients.setEmptyView(tvEmptyClients);

        adapter = new ArrayAdapter<>(
                this,
                R.layout.list_item_card,
                R.id.tvItemText,
                displayedClients
        );
        lvClients.setAdapter(adapter);

        etSearchClient.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterClients(s != null ? s.toString() : "");
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        lvClients.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Client selectedClient = displayedClients.get(position);
                Intent intent = new Intent(ClientListActivity.this, ClientDetailActivity.class);
                intent.putExtra("client_id", selectedClient.getId());
                startActivity(intent);
            }
        });

        btnAddClient.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddClientDialog();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        String currentQuery = etSearchClient.getText() != null
                ? etSearchClient.getText().toString()
                : "";
        filterClients(currentQuery);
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
        if (dbHelper != null) {
            dbHelper.close();
        }
    }

    private void filterClients(String query) {
        displayedClients.clear();
        displayedClients.addAll(dbHelper.searchClients(query));
        adapter.notifyDataSetChanged();
    }

    private void showAddClientDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_client, null);
        final EditText etName = dialogView.findViewById(R.id.etDialogClientName);
        final EditText etPhone = dialogView.findViewById(R.id.etDialogClientPhone);

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_add_client_title)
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

                        Client newClient = new Client(name, phone);
                        dbHelper.insertClient(newClient);

                        String currentQuery = etSearchClient.getText() != null
                                ? etSearchClient.getText().toString()
                                : "";
                        filterClients(currentQuery);

                        Toast.makeText(
                                ClientListActivity.this,
                                R.string.msg_client_added,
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
