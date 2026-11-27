/*
 * Projet      : Cuisine – Catalogue de plats faits maison & Commandes
 * Fichier     : SessionManager.java
 * Description : Memorisation locale de la session (SharedPreferences)
 * Responsable(s) :
 *  - Abdechchafik Mohamed
 *  - El Haddadi Hiba
 *  - Serrar Sara
 */
package com.cuisine.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREFS = "cuisine_session";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_COOK = "isCook";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void login(String email, boolean isCook) {
        prefs.edit().putString(KEY_EMAIL, email).putBoolean(KEY_COOK, isCook).apply();
    }

    public void logout() {
        prefs.edit().clear().apply();
    }

    public boolean isLoggedIn() {
        return prefs.getString(KEY_EMAIL, null) != null;
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    public boolean isCook() {
        return prefs.getBoolean(KEY_COOK, false);
    }
}
