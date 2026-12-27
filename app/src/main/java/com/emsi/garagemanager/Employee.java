/*
 * Projet : GarageManager
 * Fichier : Employee.java
 * Description : Modèle représentant un employé du garage et son compte.
 * Responsable(s) :
 * - Braitit Houssam
 */
package com.emsi.garagemanager;

public class Employee {

    // Rôles de l'application (enregistrés tels quels dans la base)
    public static final String ROLE_ADMIN = "Administrateur";
    public static final String ROLE_MECHANIC = "Mécanicien";
    public static final String ROLE_SELLER = "Vendeur";
    public static final String ROLE_ASSISTANT = "Assistant";

    private long id;
    private String lastName;
    private String firstName;
    private String phone;
    private String email;
    private String address;
    private String role;
    private String hireDate;
    private double salary;
    private boolean active;
    private String username;
    private String passwordHash;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getHireDate() {
        return hireDate;
    }

    public void setHireDate(String hireDate) {
        this.hireDate = hireDate;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }
}
