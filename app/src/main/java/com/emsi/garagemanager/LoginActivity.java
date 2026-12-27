/*
 * Projet : GarageManager
 * Fichier : LoginActivity.java
 * Description : Écran de connexion de l'utilisateur avec validation des identifiants.
 * Responsable(s) :
 * - Benbouselham Mohamed Amine
 */
package com.emsi.garagemanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    // Compte administrateur ; les autres comptes sont créés dans Employés
    static final String VALID_USERNAME = "admin";
    private static final String VALID_PASSWORD = "1234";

    private EditText etUsername;
    private EditText etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        setTitle(R.string.title_login);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptLogin();
            }
        });
    }

    private void attemptLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        boolean hasError = false;
        if (username.isEmpty()) {
            etUsername.setError(getString(R.string.error_empty_username));
            etUsername.requestFocus();
            hasError = true;
        }
        if (password.isEmpty()) {
            etPassword.setError(getString(R.string.error_empty_password));
            if (!hasError) {
                etPassword.requestFocus();
            }
            hasError = true;
        }
        if (hasError) {
            return;
        }

        if (VALID_USERNAME.equals(username) && VALID_PASSWORD.equals(password)) {
            openHome(0, username, Employee.ROLE_ADMIN);
            return;
        }

        // Sinon, on cherche un compte d'employé actif
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        Employee employee = dbHelper.login(username, password);
        dbHelper.close();
        if (employee != null) {
            openHome(employee.getId(), employee.getFullName(), employee.getRole());
        } else {
            Toast.makeText(this, R.string.error_invalid_credentials, Toast.LENGTH_SHORT).show();
        }
    }

    private void openHome(long employeeId, String name, String role) {
        Session.open(this, employeeId, name, role);
        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
        intent.putExtra("username", name);
        startActivity(intent);
        finish();
    }
}
