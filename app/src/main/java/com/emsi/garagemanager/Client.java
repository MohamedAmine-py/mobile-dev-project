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

    private long id;
    private String name;
    private String phone;
    private List<Vehicle> vehicles;

    public Client(long id, String name, String phone, List<Vehicle> vehicles) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.vehicles = vehicles != null ? vehicles : new ArrayList<>();
    }

    public Client(String name, String phone, List<Vehicle> vehicles) {
        this(0L, name, phone, vehicles);
    }

    public Client(String name, String phone) {
        this(0L, name, phone, new ArrayList<Vehicle>());
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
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
