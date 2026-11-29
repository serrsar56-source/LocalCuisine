package com.example.cuisine.util;

import android.os.Build;

public final class Constants {
    private Constants() {}

    // Émulateur : 10.0.2.2 = votre PC.
    // Vrai téléphone en USB : lancer  adb reverse tcp:3000 tcp:3000  (localhost = votre PC).
    // Vrai téléphone en Wi-Fi : remplacer par  http://IP_DE_VOTRE_PC:3000/api/
    public static final String BASE_URL = isEmulator()
            ? "http://10.0.2.2:3000/api/"
            : "http://localhost:3000/api/";

    private static boolean isEmulator() {
        return Build.FINGERPRINT.startsWith("generic") || Build.FINGERPRINT.contains("emulator")
                || Build.MODEL.contains("Emulator") || Build.MODEL.contains("Android SDK built for")
                || Build.PRODUCT.contains("sdk");
    }

    public static final String PREFS_NAME = "cuisine_prefs";

    public static final String EXTRA_DISH_ID = "extra_dish_id";
    public static final String EXTRA_ORDER_ID = "extra_order_id";
    public static final String EXTRA_TOTAL = "extra_total";

    public static final int DEFAULT_RADIUS_KM = 5;
    public static final int PAGE_SIZE = 20;
}
