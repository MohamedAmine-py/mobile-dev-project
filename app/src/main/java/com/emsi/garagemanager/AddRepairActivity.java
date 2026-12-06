/*
 * Projet : GarageManager
 * Fichier : AddRepairActivity.java
 * Description : Écran d'ajout d'une nouvelle réparation.
 * Responsable(s) :
 * - Benbouselham Mohamed Amine
 */
package com.emsi.garagemanager;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class AddRepairActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_repair);
        setTitle(R.string.title_add_repair);
    }
}
