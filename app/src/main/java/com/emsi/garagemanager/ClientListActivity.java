/*
 * Projet : GarageManager
 * Fichier : ClientListActivity.java
 * Description : Écran affichant la liste filtrable des clients du garage.
 * Responsable(s) :
 * - Benbouselham Mohamed Amine
 */
package com.emsi.garagemanager;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Locale;

public class ClientListActivity extends AppCompatActivity {

    private final ArrayList<String> displayedNames = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_client_list);
        setTitle(R.string.title_client_list);

        EditText etSearchClient = findViewById(R.id.etSearchClient);
        ListView lvClients = findViewById(R.id.lvClients);
        TextView tvEmptyClients = findViewById(R.id.tvEmptyClients);

        lvClients.setEmptyView(tvEmptyClients);

        adapter = new ArrayAdapter<>(
                this,
                R.layout.list_item_card,
                R.id.tvItemText,
                displayedNames
        );
        lvClients.setAdapter(adapter);

        filterClients("");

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
                String selectedName = displayedNames.get(position);
                int clientIndex = findClientIndexByName(selectedName);
                if (clientIndex >= 0) {
                    Intent intent = new Intent(ClientListActivity.this, ClientDetailActivity.class);
                    intent.putExtra("client_index", clientIndex);
                    startActivity(intent);
                }
            }
        });
    }

    private void filterClients(String query) {
        String normalizedQuery = query.trim().toLowerCase(Locale.getDefault());
        displayedNames.clear();
        for (Client client : DataStore.clients) {
            if (normalizedQuery.isEmpty()
                    || client.getName().toLowerCase(Locale.getDefault()).contains(normalizedQuery)) {
                displayedNames.add(client.getName());
            }
        }
        adapter.notifyDataSetChanged();
    }

    private int findClientIndexByName(String name) {
        for (int i = 0; i < DataStore.clients.size(); i++) {
            if (DataStore.clients.get(i).getName().equals(name)) {
                return i;
            }
        }
        return -1;
    }
}
