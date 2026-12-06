/*
 * Projet : GarageManager
 * Fichier : Client.java
 * Description : Modèle représentant un client du garage et ses véhicules.
 * Responsable(s) :
 * - Benbouselham Mohamed Amine
 */
package com.emsi.garagemanager;

import androidx.annotation.NonNull;
import java.util.ArrayList;
import java.util.List;

public class Client {

    private String name;
    private String phone;
    private List<Vehicle> vehicles;

    public Client(String name, String phone, List<Vehicle> vehicles) {
        this.name = name;
        this.phone = phone;
        this.vehicles = vehicles != null ? vehicles : new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public List<Vehicle> getVehicles() {
        return vehicles;
    }

    public void setVehicles(List<Vehicle> vehicles) {
        this.vehicles = vehicles != null ? vehicles : new ArrayList<>();
    }

    @NonNull
    @Override
    public String toString() {
        return name + " - " + phone;
    }
}
