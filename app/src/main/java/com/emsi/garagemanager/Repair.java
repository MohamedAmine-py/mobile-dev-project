/*
 * Projet : GarageManager
 * Fichier : Repair.java
 * Description : Modèle représentant une intervention ou réparation mécanique.
 * Responsable(s) :
 * - Benbouselham Mohamed Amine
 */
package com.emsi.garagemanager;

import androidx.annotation.NonNull;

public class Repair {

    private long id;
    private long clientId;
    private String vehicleLabel;
    private String clientName;
    private String serviceType;
    private String parts;
    private String date;
    private String time;
    private String description;
    private String status;
    private long mechanicId; // 0 = aucun mécanicien affecté

    public Repair(long id, long clientId, String vehicleLabel, String clientName,
                  String serviceType, String parts, String date, String time,
                  String description, String status) {
        this.id = id;
        this.clientId = clientId;
        this.vehicleLabel = vehicleLabel;
        this.clientName = clientName;
        this.serviceType = serviceType;
        this.parts = parts;
        this.date = date;
        this.time = time;
        this.description = description;
        this.status = status;
    }

    public Repair(long clientId, String vehicleLabel, String clientName,
                  String serviceType, String parts, String date, String time,
                  String description, String status) {
        this(0L, clientId, vehicleLabel, clientName, serviceType, parts, date, time, description, status);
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

    public String getVehicleLabel() {
        return vehicleLabel;
    }

    public void setVehicleLabel(String vehicleLabel) {
        this.vehicleLabel = vehicleLabel;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public String getServiceType() {
        return serviceType;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public String getParts() {
        return parts;
    }

    public void setParts(String parts) {
        this.parts = parts;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getMechanicId() {
        return mechanicId;
    }

    public void setMechanicId(long mechanicId) {
        this.mechanicId = mechanicId;
    }

    @NonNull
    @Override
    public String toString() {
        return vehicleLabel + " - " + serviceType + " (" + status + ")";
    }
}
