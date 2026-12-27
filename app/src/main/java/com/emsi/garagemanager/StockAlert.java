/*
 * Projet : GarageManager
 * Fichier : StockAlert.java
 * Description : Alerte affichée quand une pièce atteint son seuil minimal.
 * Responsable(s) :
 * - Braitit Houssam
 */
package com.emsi.garagemanager;

import android.app.Activity;
import androidx.appcompat.app.AlertDialog;

public class StockAlert {

    public static void showIfLow(Activity activity, Part part) {
        if (part == null || !part.isLowStock()) {
            return;
        }
        new AlertDialog.Builder(activity)
                .setTitle(R.string.stock_alert_title)
                .setMessage(activity.getString(R.string.stock_alert_message,
                        part.getQuantity(), part.getName(), part.getMinQuantity()))
                .setPositiveButton(R.string.dialog_ok, null)
                .show();
    }
}
