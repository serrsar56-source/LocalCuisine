/*
 * Projet      : Cuisine – Catalogue de plats faits maison & Commandes
 * Fichier     : Constants.java
 * Description : Cles des extras Intent et constantes communes
 * Responsable(s) :
 *  - Abdechchafik Mohamed
 *  - El Haddadi Hiba
 *  - Serrar Sara
 */
package com.cuisine.util;

public final class Constants {

    private Constants() {}

    public static final String EXTRA_USER_NAME = "userName";
    public static final String EXTRA_DISH_ID = "dishId";
    public static final String EXTRA_QTY = "qty";
    public static final String EXTRA_TOTAL = "total";
    public static final String EXTRA_MODE = "mode";
    public static final String EXTRA_ORDER_ID = "orderId";
    public static final String EXTRA_LAT = "lat";
    public static final String EXTRA_LON = "lon";
    public static final String EXTRA_RADIUS = "radius";
    public static final String EXTRA_MESSAGE = "message";

    public static final String MODE_PICKUP = "pickup";
    public static final String MODE_DELIVERY = "delivery";

    // Position fictive (Casablanca) en attendant la geolocalisation reelle
    public static final double DEFAULT_LAT = 33.5731;
    public static final double DEFAULT_LON = -7.5898;
    public static final int DEFAULT_RADIUS_KM = 5;
}
