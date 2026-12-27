/*
 * Projet : GarageManager
 * Fichier : Session.java
 * Description : Utilisateur connecté (SharedPreferences) et vérification de ses droits.
 * Responsable(s) :
 * - Braitit Houssam
 */
package com.emsi.garagemanager;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.Toast;

public class Session {

    private static final String FILE = "session";

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    // employeeId vaut 0 pour l'administrateur
    public static void open(Context context, long employeeId, String name, String role) {
        prefs(context).edit()
                .putLong("employee_id", employeeId)
                .putString("name", name)
                .putString("role", role)
                .apply();
    }

    public static void close(Context context) {
        prefs(context).edit().clear().apply();
    }

    public static long getEmployeeId(Context context) {
        return prefs(context).getLong("employee_id", 0);
    }

    public static String getName(Context context) {
        return prefs(context).getString("name", "");
    }

    // Vrai si l'utilisateur connecté possède un des rôles donnés
    public static boolean hasRole(Context context, String... roles) {
        String current = prefs(context).getString("role", "");
        for (String role : roles) {
            if (role.equals(current)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isAdmin(Context context) {
        return hasRole(context, Employee.ROLE_ADMIN);
    }

    // À appeler dans onCreate : ferme l'écran si le rôle n'est pas autorisé
    public static boolean checkAccess(Activity activity, String... roles) {
        if (hasRole(activity, roles)) {
            return true;
        }
        if (prefs(activity).getString("role", "").isEmpty()) {
            // Personne n'est connecté : retour à la connexion
            activity.startActivity(new Intent(activity, LoginActivity.class));
        } else {
            Toast.makeText(activity, R.string.error_access_denied, Toast.LENGTH_SHORT).show();
        }
        activity.finish();
        return false;
    }
}
