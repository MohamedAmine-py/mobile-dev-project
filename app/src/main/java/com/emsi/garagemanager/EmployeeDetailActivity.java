/*
 * Projet : GarageManager
 * Fichier : EmployeeDetailActivity.java
 * Description : Profil d'un employé avec ses interventions et ses opérations de stock.
 * Responsable(s) :
 * - Braitit Houssam
 */
package com.emsi.garagemanager;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class EmployeeDetailActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private long employeeId;
    private Employee employee;
    private View header;
    private InfoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simple_list);
        setTitle(R.string.title_employee_detail);

        // Affiche la flèche de retour dans l'ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        if (!Session.checkAccess(this, Employee.ROLE_ADMIN)) {
            return;
        }

        employeeId = getIntent().getLongExtra("employee_id", 0);
        ListView lvItems = findViewById(R.id.lvItems);
        header = LayoutInflater.from(this).inflate(R.layout.header_employee, lvItems, false);
        lvItems.addHeaderView(header, null, false);
        adapter = new InfoAdapter(this);
        lvItems.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        showData();
    }

    private void showData() {
        employee = dbHelper.getEmployeeById(employeeId);
        if (employee == null) {
            Toast.makeText(this, R.string.error_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        adapter.clear();
        // Interventions affectées (mécanicien)
        int total = 0;
        int completed = 0;
        for (Repair repair : dbHelper.getAllRepairs()) {
            if (repair.getMechanicId() == employeeId) {
                boolean done = DatabaseHelper.STATUS_COMPLETED.equals(repair.getStatus());
                total++;
                completed += done ? 1 : 0;
                adapter.add(new InfoAdapter.Row(repair.getVehicleLabel(),
                        getString(R.string.employee_line, repair.getServiceType(), repair.getDate()),
                        repair.getStatus(),
                        done ? R.drawable.bg_status_done : R.drawable.bg_status_in_progress));
            }
        }
        // Opérations de stock (ventes, sorties...)
        int sold = 0;
        for (StockMovement movement : dbHelper.getMovementsByEmployee(employeeId)) {
            if (StockMovement.TYPE_SALE.equals(movement.getType())) {
                sold -= movement.getQuantity();
            }
            adapter.addMovement(movement);
        }

        String account = employee.getUsername() == null ? "-" : employee.getUsername();
        String info = getString(R.string.employee_info, employee.getRole(), employee.getPhone(),
                employee.getEmail(), employee.getAddress(), employee.getHireDate(),
                employee.getSalary(), getString(employee.isActive()
                        ? R.string.employee_active : R.string.employee_inactive), account);
        if (Employee.ROLE_MECHANIC.equals(employee.getRole())) {
            info += "\n" + getString(R.string.employee_repairs_count, total, completed);
        } else if (Employee.ROLE_SELLER.equals(employee.getRole())) {
            info += "\n" + getString(R.string.employee_sales_count, sold);
        }
        TextView tvName = header.findViewById(R.id.tvEmployeeName);
        TextView tvInfo = header.findViewById(R.id.tvEmployeeInfo);
        tvName.setText(employee.getFullName());
        tvInfo.setText(info);
        header.findViewById(R.id.tvHeaderEmpty)
                .setVisibility(adapter.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_employee_title)
                .setMessage(R.string.delete_employee_message)
                .setPositiveButton(R.string.dialog_confirm, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dbHelper.deleteEmployee(employeeId);
                        Toast.makeText(EmployeeDetailActivity.this, R.string.msg_deleted,
                                Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Modifier et supprimer : administrateur seulement
        if (Session.isAdmin(this)) {
            getMenuInflater().inflate(R.menu.menu_edit_delete, menu);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_edit) {
            Intent intent = new Intent(this, EmployeeFormActivity.class);
            intent.putExtra("employee_id", employeeId);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_delete) {
            confirmDelete();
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
