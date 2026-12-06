/*
 * Projet : GarageManager
 * Fichier : RepairListActivity.java
 * Description : Écran d'affichage de la liste des réparations.
 * Responsable(s) :
 * - Benbouselham Mohamed Amine
 */
package com.emsi.garagemanager;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class RepairListActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_repair_list);
        setTitle(R.string.title_repair_list);
    }
}
