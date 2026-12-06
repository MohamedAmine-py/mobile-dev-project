/*
 * Projet : GarageManager
 * Fichier : Vehicle.java
 * Description : Modèle représentant un véhicule appartenant à un client.
 * Responsable(s) :
 * - Benbouselham Mohamed Amine
 */
package com.emsi.garagemanager;

import androidx.annotation.NonNull;

public class Vehicle {

    private String brand;
    private String model;
    private String plate;

    public Vehicle(String brand, String model, String plate) {
        this.brand = brand;
        this.model = model;
        this.plate = plate;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getPlate() {
        return plate;
    }

    public void setPlate(String plate) {
        this.plate = plate;
    }

    @NonNull
    @Override
    public String toString() {
        return brand + " " + model + " (" + plate + ")";
    }
}
