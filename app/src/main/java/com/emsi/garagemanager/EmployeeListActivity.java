/*
 * Projet : GarageManager
 * Fichier : EmployeeListActivity.java
 * Description : Écran des employés : résumé, recherche et filtres par poste et statut.
 * Responsable(s) :
 * - Braitit Houssam
 */
package com.emsi.garagemanager;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Arrays;

public class EmployeeListActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private InfoAdapter adapter;
    private EditText etSearch;
    private Spinner spinnerFilter1;
    private Spinner spinnerFilter2;
    private View header;
    private ArrayList<Employee> employees = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_filter_list);
        setTitle(R.string.title_employees);

        // Affiche la flèche de retour dans l'ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        if (!Session.checkAccess(this, Employee.ROLE_ADMIN)) {
            return;
        }

        etSearch = findViewById(R.id.etSearch);
        spinnerFilter1 = findViewById(R.id.spinnerFilter1);
        spinnerFilter2 = findViewById(R.id.spinnerFilter2);
        ListView lvItems = findViewById(R.id.lvItems);

        // L'en-tête (résumé) défile avec la liste
        header = LayoutInflater.from(this).inflate(R.layout.header_list, lvItems, false);
        lvItems.addHeaderView(header, null, false);
        adapter = new InfoAdapter(this);
        lvItems.setAdapter(adapter);

        etSearch.setHint(R.string.hint_search_employee);
        ArrayList<String> roles = new ArrayList<>(
                Arrays.asList(getResources().getStringArray(R.array.employee_roles)));
        roles.add(0, getString(R.string.filter_all_roles));
        setSpinnerItems(spinnerFilter1, roles);
        setSpinnerItems(spinnerFilter2, new ArrayList<>(
                Arrays.asList(getResources().getStringArray(R.array.employee_statuses))));

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                refreshList();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        AdapterView.OnItemSelectedListener filterListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                refreshList();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };
        spinnerFilter1.setOnItemSelectedListener(filterListener);
        spinnerFilter2.setOnItemSelectedListener(filterListener);

        lvItems.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // position - 1 : la première ligne est l'en-tête
                Intent intent = new Intent(EmployeeListActivity.this, EmployeeDetailActivity.class);
                intent.putExtra("employee_id", employees.get(position - 1).getId());
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    private void refreshList() {
        // La position 0 correspond à "Tous"
        String role = spinnerFilter1.getSelectedItemPosition() > 0
                ? spinnerFilter1.getSelectedItem().toString() : "";
        int[] activeValues = {-1, 1, 0};
        employees = dbHelper.getEmployees(etSearch.getText().toString(), role,
                activeValues[spinnerFilter2.getSelectedItemPosition()]);

        adapter.clear();
        for (Employee employee : employees) {
            adapter.add(new InfoAdapter.Row(
                    employee.getFullName(),
                    getString(R.string.employee_line, employee.getRole(), employee.getPhone()),
                    getString(employee.isActive()
                            ? R.string.employee_active : R.string.employee_inactive),
                    employee.isActive()
                            ? R.drawable.bg_status_done : R.drawable.bg_status_danger));
        }
        showSummary();
    }

    private void showSummary() {
        TextView tvTitle = header.findViewById(R.id.tvHeaderTitle);
        TextView tvInfo = header.findViewById(R.id.tvHeaderInfo);
        TextView tvEmpty = header.findViewById(R.id.tvHeaderEmpty);
        tvTitle.setText(R.string.employees_summary);
        tvInfo.setText(getString(R.string.employees_info,
                dbHelper.getEmployees("", "", -1).size(),
                dbHelper.getEmployees("", Employee.ROLE_MECHANIC, -1).size(),
                dbHelper.getEmployees("", Employee.ROLE_SELLER, -1).size(),
                dbHelper.getEmployees("", Employee.ROLE_ASSISTANT, -1).size(),
                dbHelper.getEmployees("", "", 1).size(),
                dbHelper.getEmployees("", "", 0).size()));
        tvEmpty.setText(R.string.empty_employees);
        tvEmpty.setVisibility(employees.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void setSpinnerItems(Spinner spinner, ArrayList<String> items) {
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, items);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(spinnerAdapter);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_employee_list, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_add_employee) {
            startActivity(new Intent(this, EmployeeFormActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dbHelper.close();
    }
}
