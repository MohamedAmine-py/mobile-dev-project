/*
 * Projet : GarageManager
 * Fichier : EmployeeFormActivity.java
 * Description : Formulaire d'ajout ou de modification d'un employé et de son compte.
 * Responsable(s) :
 * - Braitit Houssam
 */
package com.emsi.garagemanager;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Patterns;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;
import java.util.Locale;

public class EmployeeFormActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private Employee employee;
    private EditText etLastName;
    private EditText etFirstName;
    private EditText etPhone;
    private EditText etEmail;
    private EditText etAddress;
    private EditText etHireDate;
    private EditText etSalary;
    private EditText etUsername;
    private EditText etPassword;
    private Spinner spinnerRole;
    private CheckBox cbActive;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_form);

        // Affiche la flèche de retour dans l'ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        if (!Session.checkAccess(this, Employee.ROLE_ADMIN)) {
            return;
        }

        etLastName = findViewById(R.id.etLastName);
        etFirstName = findViewById(R.id.etFirstName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etAddress = findViewById(R.id.etAddress);
        etHireDate = findViewById(R.id.etHireDate);
        etSalary = findViewById(R.id.etSalary);
        etUsername = findViewById(R.id.etEmployeeUsername);
        etPassword = findViewById(R.id.etEmployeePassword);
        spinnerRole = findViewById(R.id.spinnerRole);
        cbActive = findViewById(R.id.cbActive);

        ArrayAdapter<CharSequence> roleAdapter = ArrayAdapter.createFromResource(
                this, R.array.employee_roles, android.R.layout.simple_spinner_item);
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(roleAdapter);

        // Sans "employee_id", on ajoute un nouvel employé
        employee = dbHelper.getEmployeeById(getIntent().getLongExtra("employee_id", 0));
        if (employee == null) {
            employee = new Employee();
            setTitle(R.string.title_add_employee);
        } else {
            setTitle(R.string.title_edit_employee);
            // Après une rotation, Android restaure lui-même la saisie
            if (savedInstanceState == null) {
                fillForm();
                spinnerRole.setSelection(roleAdapter.getPosition(employee.getRole()));
            }
        }

        etHireDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });
        findViewById(R.id.btnSaveEmployee).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveEmployee();
            }
        });
    }

    private void fillForm() {
        etLastName.setText(employee.getLastName());
        etFirstName.setText(employee.getFirstName());
        etPhone.setText(employee.getPhone());
        etEmail.setText(employee.getEmail());
        etAddress.setText(employee.getAddress());
        etHireDate.setText(employee.getHireDate());
        etSalary.setText(String.format(Locale.US, "%.2f", employee.getSalary()));
        etUsername.setText(employee.getUsername());
        cbActive.setChecked(employee.isActive());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int day) {
                etHireDate.setText(String.format(Locale.getDefault(),
                        "%02d/%02d/%04d", day, month + 1, year));
                etHireDate.setError(null);
            }
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveEmployee() {
        if (isEmpty(etLastName) || isEmpty(etFirstName) || isEmpty(etPhone)) {
            return;
        }
        String email = text(etEmail);
        if (!email.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError(etEmail, R.string.error_invalid_email);
            return;
        }
        if (text(etHireDate).isEmpty()) {
            etHireDate.setError(getString(R.string.error_required));
            Toast.makeText(this, R.string.error_select_date, Toast.LENGTH_SHORT).show();
            return;
        }
        double salary = number(etSalary);
        if (salary < 0 || !readAccount()) {
            return;
        }

        employee.setLastName(text(etLastName));
        employee.setFirstName(text(etFirstName));
        employee.setPhone(text(etPhone));
        employee.setEmail(email);
        employee.setAddress(text(etAddress));
        employee.setRole(spinnerRole.getSelectedItem().toString());
        employee.setHireDate(text(etHireDate));
        employee.setSalary(salary);
        employee.setActive(cbActive.isChecked());
        dbHelper.saveEmployee(employee);
        Toast.makeText(this, R.string.msg_saved, Toast.LENGTH_SHORT).show();
        finish();
    }

    // Vérifie l'identifiant et le mot de passe ; retourne false s'il y a une erreur
    private boolean readAccount() {
        String username = text(etUsername);
        String password = text(etPassword);
        if (username.isEmpty()) {
            if (!password.isEmpty()) {
                showError(etUsername, R.string.error_password_without_username);
                return false;
            }
            // Pas de compte de connexion
            employee.setUsername(null);
            employee.setPasswordHash(null);
            return true;
        }
        if (username.equalsIgnoreCase(LoginActivity.VALID_USERNAME)
                || dbHelper.usernameExists(username, employee.getId())) {
            showError(etUsername, R.string.error_username_exists);
            return false;
        }
        // Mot de passe vide accepté seulement si l'employé en a déjà un
        boolean keepOld = password.isEmpty() && employee.getPasswordHash() != null;
        if (!keepOld) {
            if (password.length() < 4) {
                showError(etPassword, R.string.error_password_short);
                return false;
            }
            employee.setPasswordHash(PasswordUtil.hash(password));
        }
        employee.setUsername(username);
        return true;
    }

    // Affiche une erreur si le champ est vide
    private boolean isEmpty(EditText field) {
        if (text(field).isEmpty()) {
            return showError(field, R.string.error_required);
        }
        return false;
    }

    private boolean showError(EditText field, int messageRes) {
        field.setError(getString(messageRes));
        field.requestFocus();
        return true;
    }

    private String text(EditText field) {
        return field.getText().toString().trim();
    }

    // Un champ vide vaut 0 ; retourne -1 si le nombre est invalide
    private double number(EditText field) {
        if (text(field).isEmpty()) {
            return 0;
        }
        try {
            return Double.parseDouble(text(field));
        } catch (NumberFormatException e) {
            showError(field, R.string.error_invalid_number);
            return -1;
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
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
