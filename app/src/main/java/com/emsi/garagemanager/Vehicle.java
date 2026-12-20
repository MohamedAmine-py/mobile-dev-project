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

    private long id;
    private long clientId;
    private String brand;
    private String model;
    private String plate;

    public Vehicle(long id, long clientId, String brand, String model, String plate) {
        this.id = id;
        this.clientId = clientId;
        this.brand = brand;
        this.model = model;
        this.plate = plate;
    }

    public Vehicle(long clientId, String brand, String model, String plate) {
        this(0L, clientId, brand, model, plate);
    }

    public Vehicle(String brand, String model, String plate) {
        this(0L, 0L, brand, model, plate);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getClientId() {
        return clientId;
    }

    public void setClientId(long clientId) {
        this.clientId = clientId;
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
