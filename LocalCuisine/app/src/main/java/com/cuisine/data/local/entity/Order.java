/*
 * Projet      : Cuisine – Catalogue de plats faits maison & Commandes
 * Fichier     : Order.java
 * Description : Modele d'une commande (lignes, total, mode, creneau, statut)
 * Responsable(s) :
 *  - Abdechchafik Mohamed
 *  - El Haddadi Hiba
 *  - Serrar Sara
 */
package com.cuisine.data.local.entity;

import java.util.ArrayList;

public class Order {

    public int id;
    public ArrayList<CartItem> items;
    public double total;
    public String mode;      // libelle affichable : Retrait / Livraison
    public String address;
    public String slot;      // date + heure + creneau
    public String status;

    public Order(int id, ArrayList<CartItem> items, double total, String mode,
                 String address, String slot, String status) {
        this.id = id;
        this.items = items;
        this.total = total;
        this.mode = mode;
        this.address = address;
        this.slot = slot;
        this.status = status;
    }
}
