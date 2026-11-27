/*
 * Projet      : Cuisine – Catalogue de plats faits maison & Commandes
 * Fichier     : Dish.java
 * Description : Modele d'un plat (classe simple, deviendra une entite Room au TP suivant)
 * Responsable(s) :
 *  - Abdechchafik Mohamed
 *  - El Haddadi Hiba
 *  - Serrar Sara
 */
package com.cuisine.data.local.entity;

public class Dish {

    public int id;
    public String name;
    public String cook;
    public String category;
    public String description;
    public String allergens;
    public double price;
    public double distanceKm;
    public float rating;

    public Dish(int id, String name, String cook, String category, double price,
                double distanceKm, float rating, String description, String allergens) {
        this.id = id;
        this.name = name;
        this.cook = cook;
        this.category = category;
        this.price = price;
        this.distanceKm = distanceKm;
        this.rating = rating;
        this.description = description;
        this.allergens = allergens;
    }
}
