/*
 * Projet      : Cuisine – Catalogue de plats faits maison & Commandes
 * Fichier     : FakeData.java
 * Description : Donnees fictives en memoire (TP1) : plats, panier, favoris, commandes
 * Responsable(s) :
 *  - Abdechchafik Mohamed
 *  - El Haddadi Hiba
 *  - Serrar Sara
 */
package com.cuisine.util;

import com.cuisine.data.local.entity.CartItem;
import com.cuisine.data.local.entity.Dish;
import com.cuisine.data.local.entity.Order;

import java.util.ArrayList;

public final class FakeData {

    private FakeData() {}

    public static final String[] CATEGORIES = {"Plats principaux", "Entrées", "Desserts"};
    public static final String[] STATUSES =
            {"En attente", "Acceptée", "En préparation", "Prête", "Terminée"};

    public static final ArrayList<Dish> DISHES = new ArrayList<>();
    public static final ArrayList<CartItem> CART = new ArrayList<>();
    public static final ArrayList<Integer> FAVORITES = new ArrayList<>();
    public static final ArrayList<Order> ORDERS = new ArrayList<>();

    private static int nextDishId = 1;
    private static int nextOrderId = 1;

    static {
        addDish("Tajine de poulet aux olives", "Fatima", CATEGORIES[0], 65, 1.2, 4.8f,
                "Poulet fermier mijoté aux olives et citrons confits.", "Aucun");
        addDish("Couscous du vendredi", "Hassan", CATEGORIES[0], 80, 3.5, 4.6f,
                "Couscous aux sept légumes et viande d'agneau.", "Gluten");
        addDish("Pastilla au poulet", "Khadija", CATEGORIES[0], 90, 6.0, 4.7f,
                "Feuilletée sucrée-salée, poulet, amandes et cannelle.", "Gluten, œuf, amandes");
        addDish("Salade marocaine", "Samira", CATEGORIES[1], 25, 2.0, 4.2f,
                "Tomates, concombres, oignons et coriandre fraîche.", "Aucun");
        addDish("Harira maison", "Youssef", CATEGORIES[1], 20, 8.4, 4.5f,
                "Soupe traditionnelle aux lentilles et pois chiches.", "Gluten, céleri");
        addDish("Chebakia", "Latifa", CATEGORIES[2], 35, 4.3, 4.9f,
                "Pâtisserie au sésame et au miel.", "Gluten, sésame, miel");
        addDish("Msemen au miel", "Nadia", CATEGORIES[2], 15, 12.0, 4.4f,
                "Crêpes feuilletées servies avec du miel.", "Gluten");
        addDish("Zaalouk", "Hamid", CATEGORIES[1], 22, 15.5, 4.1f,
                "Salade d'aubergines cuites à la tomate.", "Aucun");
    }

    public static Dish addDish(String name, String cook, String category, double price,
                               double distanceKm, float rating, String description,
                               String allergens) {
        Dish d = new Dish(nextDishId++, name, cook, category, price, distanceKm, rating,
                description, allergens);
        DISHES.add(d);
        return d;
    }

    public static Dish findDish(int id) {
        for (Dish d : DISHES) {
            if (d.id == id) return d;
        }
        return null;
    }

    public static void addToCart(Dish dish, int qty) {
        for (CartItem ci : CART) {
            if (ci.dish.id == dish.id) {
                ci.quantity += qty;
                return;
            }
        }
        CART.add(new CartItem(dish, qty));
    }

    public static double cartTotal() {
        double t = 0;
        for (CartItem ci : CART) t += ci.lineTotal();
        return t;
    }

    public static boolean isFavorite(int dishId) {
        return FAVORITES.contains(dishId);
    }

    public static void setFavorite(int dishId, boolean fav) {
        Integer boxed = dishId;
        if (fav && !FAVORITES.contains(boxed)) FAVORITES.add(boxed);
        if (!fav) FAVORITES.remove(boxed);
    }

    public static Order createOrder(String mode, String address, String slot) {
        ArrayList<CartItem> copy = new ArrayList<>();
        for (CartItem ci : CART) copy.add(new CartItem(ci.dish, ci.quantity));
        Order o = new Order(nextOrderId++, copy, cartTotal(), mode, address, slot, STATUSES[0]);
        ORDERS.add(0, o);
        CART.clear();
        return o;
    }
}
