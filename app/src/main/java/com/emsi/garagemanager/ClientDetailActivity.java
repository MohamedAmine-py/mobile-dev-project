/*
 * Projet : GarageManager
 * Fichier : ClientDetailActivity.java
 * Description : Écran d'affichage des détails d'un client.
 * Responsable(s) :
 * - Benbouselham Mohamed Amine
 */
package com.emsi.garagemanager;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class ClientDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_client_detail);
        setTitle(R.string.title_client_detail);
    }
}
