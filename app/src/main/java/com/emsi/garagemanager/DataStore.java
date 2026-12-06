/*
 * Projet : GarageManager
 * Fichier : DataStore.java
 * Description : Source de données simulées en mémoire pour les clients et les interventions.
 * Responsable(s) :
 * - Benbouselham Mohamed Amine
 */
package com.emsi.garagemanager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DataStore {

    public static final String STATUS_IN_PROGRESS = "En cours";
    public static final String STATUS_COMPLETED = "Terminée";
    private static final String DATE_PATTERN = "dd/MM/yyyy";

    public static ArrayList<Client> clients = new ArrayList<>();
    public static ArrayList<Repair> repairs = new ArrayList<>();

    static {
        // 5 clients avec 1 à 2 véhicules chacun
        clients.add(new Client(
                "Youssef El Amrani",
                "06 12 34 56 78",
                new ArrayList<>(Arrays.asList(
                        new Vehicle("Dacia", "Duster", "12345-A-6"),
                        new Vehicle("Renault", "Clio 5", "45678-B-1")
                ))
        ));
        clients.add(new Client(
                "Salma Bennani",
                "06 23 45 67 89",
                new ArrayList<>(Arrays.asList(
                        new Vehicle("Peugeot", "208", "98765-D-26")
                ))
        ));
        clients.add(new Client(
                "Karim Tazi",
                "06 34 56 78 90",
                new ArrayList<>(Arrays.asList(
                        new Vehicle("Volkswagen", "Golf 8", "11223-E-1"),
                        new Vehicle("Hyundai", "Tucson", "33445-H-7")
                ))
        ));
        clients.add(new Client(
                "Nadia Chraibi",
                "06 45 67 89 01",
                new ArrayList<>(Arrays.asList(
                        new Vehicle("Toyota", "Corolla", "55667-A-15")
                ))
        ));
        clients.add(new Client(
                "Omar Berrada",
                "06 56 78 90 12",
                new ArrayList<>(Arrays.asList(
                        new Vehicle("Citroën", "C3", "77889-B-20"),
                        new Vehicle("Ford", "Focus", "99001-D-1")
                ))
        ));

        String today = getTodayDate();
        String yesterday = getOffsetDate(-1);
        String twoDaysAgo = getOffsetDate(-2);

        // 6 réparations avec statuts mixtes ("En cours" / "Terminée")
        repairs.add(new Repair(
                "Dacia Duster (12345-A-6)",
                "Youssef El Amrani",
                "Vidange complète",
                "Huile 5W30, filtre à huile, filtre à air",
                today,
                "09:00",
                "Vidange périodique et contrôle des niveaux.",
                STATUS_IN_PROGRESS
        ));
        repairs.add(new Repair(
                "Peugeot 208 (98765-D-26)",
                "Salma Bennani",
                "Remplacement freins",
                "Plaquettes avant, disques ventilés",
                today,
                "10:30",
                "Usure avancée des plaquettes avant, purge liquide.",
                STATUS_IN_PROGRESS
        ));
        repairs.add(new Repair(
                "Volkswagen Golf 8 (11223-E-1)",
                "Karim Tazi",
                "Diagnostic électronique",
                "Bougies d'allumage",
                today,
                "14:00",
                "Voyant moteur allumé, lecture valise OBD.",
                STATUS_COMPLETED
        ));
        repairs.add(new Repair(
                "Toyota Corolla (55667-A-15)",
                "Nadia Chraibi",
                "Changement batterie",
                "Batterie 12V 60Ah",
                yesterday,
                "11:15",
                "Démarrage difficile à froid, test alternateur OK.",
                STATUS_COMPLETED
        ));
        repairs.add(new Repair(
                "Citroën C3 (77889-B-20)",
                "Omar Berrada",
                "Climatisation",
                "Gaz réfrigérant R134a, filtre habitacle",
                yesterday,
                "15:45",
                "Recharge climatisation et vérification étanchéité.",
                STATUS_IN_PROGRESS
        ));
        repairs.add(new Repair(
                "Renault Clio 5 (45678-B-1)",
                "Youssef El Amrani",
                "Géométrie et pneus",
                "2 pneus avant 195/55 R16",
                twoDaysAgo,
                "16:30",
                "Montage, équilibrage et parallélisme train avant.",
                STATUS_COMPLETED
        ));
    }

    public static String getTodayDate() {
        return new SimpleDateFormat(DATE_PATTERN, Locale.getDefault()).format(new Date());
    }

    private static String getOffsetDate(int daysOffset) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, daysOffset);
        return new SimpleDateFormat(DATE_PATTERN, Locale.getDefault()).format(calendar.getTime());
    }
}
