# Cuisine : projet Android complet (Java)

Catalogue de plats faits maison et commandes. MVVM + Repository, Room, Retrofit, géolocalisation, caméra, BroadcastReceiver.

## Ouvrir et lancer

1. Décompresser l'archive. Dans Android Studio : **File > Open** et choisir le dossier **Cuisine** (celui qui contient `settings.gradle`).
2. Attendre la synchronisation Gradle (Android Studio télécharge Gradle 8.2 et les bibliothèques ; une connexion Internet est nécessaire la première fois). Utiliser le JDK intégré à Android Studio (JDK 17).
3. Brancher un téléphone (débogage USB) ou lancer un émulateur, puis cliquer sur **Run**.
4. Sur l'écran de connexion, appuyer sur **Continuer en mode démo** : l'application fonctionne sans serveur, avec 6 plats d'exemple.

## Serveur de test (facultatif)

```bash
cd mock-api
node server.js          # http://localhost:3000/api
```

- **Émulateur** : rien à faire (le projet utilise 10.0.2.2).
- **Téléphone en USB** : exécuter `adb reverse tcp:3000 tcp:3000` (à refaire à chaque branchement).
- **Téléphone en Wi-Fi** : dans `util/Constants.java`, remplacer `http://localhost:3000/api/` par `http://IP_DE_VOTRE_PC:3000/api/`.
- Connexion : n'importe quel e-mail et mot de passe (compte cuisinier).

## Fonctionnalités (fiche de conception)

F1 Connexion · F2 Catalogue asynchrone · F3 À proximité (GPS) · F4 Détail + favoris · F5 Panier · F6 Favoris · F7 Validation de commande · F8 Historique + état d'envoi · F9 Nouveau plat + caméra · F10 BroadcastReceiver / réseau.

## Notes

- Le package est `com.example.cuisine` (modifiable via *Refactor > Rename*).
- Hors ligne, les commandes restent « En attente d'envoi » et sont renvoyées au retour du réseau.
- `usesCleartextTraffic="true"` sert au serveur de test en http ; à retirer avec une vraie API HTTPS.
- Si Android Studio signale un import manquant, utiliser Alt+Entrée.
