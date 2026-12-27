/*
 * Projet : GarageManager
 * Fichier : RepairCompletedReceiver.java
 * Description : BroadcastReceiver affichant une notification "Véhicule prêt" quand une intervention est terminée.
 * Responsable(s) :
 * - Braitit Houssam
 */
package com.emsi.garagemanager;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

public class RepairCompletedReceiver extends BroadcastReceiver {

    // Action personnalisée envoyée quand une intervention passe à "Terminée"
    public static final String ACTION_REPAIR_COMPLETED =
            "com.emsi.garagemanager.ACTION_REPAIR_COMPLETED";
    public static final String EXTRA_VEHICLE_LABEL = "vehicle_label";
    public static final String EXTRA_CLIENT_NAME = "client_name";

    private static final String CHANNEL_ID = "repair_completed";

    // Envoie le broadcast ; setPackage le limite à notre application
    public static void sendRepairCompleted(Context context, Repair repair) {
        Intent intent = new Intent(ACTION_REPAIR_COMPLETED);
        intent.setPackage(context.getPackageName());
        intent.putExtra(EXTRA_VEHICLE_LABEL, repair.getVehicleLabel());
        intent.putExtra(EXTRA_CLIENT_NAME, repair.getClientName());
        context.sendBroadcast(intent);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!ACTION_REPAIR_COMPLETED.equals(intent.getAction())) {
            return;
        }

        // Android 13+ : sans la permission, on n'affiche rien (l'application continue)
        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        String vehicleLabel = intent.getStringExtra(EXTRA_VEHICLE_LABEL);
        String clientName = intent.getStringExtra(EXTRA_CLIENT_NAME);

        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // Un canal de notification est obligatoire à partir d'Android 8 (API 26)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notif_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            manager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_garage)
                .setContentTitle(context.getString(R.string.notif_vehicle_ready_title))
                .setContentText(context.getString(
                        R.string.notif_vehicle_ready_text, vehicleLabel, clientName));

        // Identifiant différent à chaque fois pour ne pas remplacer la notification précédente
        int notificationId = (int) System.currentTimeMillis();
        manager.notify(notificationId, builder.build());
    }
}
