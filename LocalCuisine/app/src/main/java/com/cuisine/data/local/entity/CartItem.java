/*
 * Projet      : Cuisine – Catalogue de plats faits maison & Commandes
 * Fichier     : CartItem.java
 * Description : Ligne du panier (plat + quantite)
 * Responsable(s) :
 *  - Abdechchafik Mohamed
 *  - El Haddadi Hiba
 *  - Serrar Sara
 */
package com.cuisine.data.local.entity;

public class CartItem {

    public Dish dish;
    public int quantity;

    public CartItem(Dish dish, int quantity) {
        this.dish = dish;
        this.quantity = quantity;
    }

    public double lineTotal() {
        return dish.price * quantity;
    }
}
