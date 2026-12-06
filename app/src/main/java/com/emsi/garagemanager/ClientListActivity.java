/*
 * Projet : GarageManager
 * Fichier : ClientListActivity.java
 * Description : Écran d'affichage de la liste des clients.
 * Responsable(s) :
 * - Benbouselham Mohamed Amine
 */
package com.emsi.garagemanager;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class ClientListActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_client_list);
        setTitle(R.string.title_client_list);
    }
}
