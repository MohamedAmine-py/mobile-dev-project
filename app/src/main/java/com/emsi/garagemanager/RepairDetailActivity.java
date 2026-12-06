/*
 * Projet : GarageManager
 * Fichier : RepairDetailActivity.java
 * Description : Écran d'affichage des détails d'une réparation.
 * Responsable(s) :
 * - Benbouselham Mohamed Amine
 */
package com.emsi.garagemanager;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class RepairDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_repair_detail);
        setTitle(R.string.title_repair_detail);
    }
}
