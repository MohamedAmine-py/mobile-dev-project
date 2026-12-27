/*
 * Projet : GarageManager
 * Fichier : StockMovement.java
 * Description : Modèle représentant un mouvement de stock (entrée, vente, sortie...).
 * Responsable(s) :
 * - Braitit Houssam
 */
package com.emsi.garagemanager;

public class StockMovement {

    // Types de mouvements (enregistrés tels quels dans la base)
    public static final String TYPE_IN = "Entrée";
    public static final String TYPE_SALE = "Vente";
    public static final String TYPE_OUT = "Sortie";
    public static final String TYPE_ADJUSTMENT = "Ajustement";
    public static final String TYPE_RETURN = "Retour";

    private long partId;
    private String partName;
    private String type;
    private int quantity;
    private String dateTime;
    private long employeeId;
    private String employeeName;
    private String reason;
    private long repairId;

    public long getPartId() {
        return partId;
    }

    public void setPartId(long partId) {
        this.partId = partId;
    }

    public String getPartName() {
        return partName;
    }

    public void setPartName(String partName) {
        this.partName = partName;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getDateTime() {
        return dateTime;
    }

    public void setDateTime(String dateTime) {
        this.dateTime = dateTime;
    }

    public long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(long employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public long getRepairId() {
        return repairId;
    }

    public void setRepairId(long repairId) {
        this.repairId = repairId;
    }

    public StockMovement() {
    }

    // quantity : positive pour une entrée, négative pour une sortie
    // repairId : 0 si le mouvement n'est pas lié à une intervention
    public StockMovement(long partId, String type, int quantity, String reason, long repairId) {
        this.partId = partId;
        this.type = type;
        this.quantity = quantity;
        this.reason = reason;
        this.repairId = repairId;
    }
}
