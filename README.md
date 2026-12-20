# Delivery Manager (ProjetMobile)

Application Android (Java) de gestion de livraisons : commandes, livreurs, historique.
Base distante : Firebase Firestore. Navigation : Activities + Intents.

## Pour lancer le projet
1. Ouvrir le dossier `ProjetMobile` dans Android Studio (File > Open) puis attendre la synchronisation Gradle.
2. Copier TON fichier `google-services.json` (telecharge depuis la console Firebase) dans le dossier `app/`.
   Le package Android doit etre `com.example.projetmobile`.
3. Dans la console Firebase : activer **Firestore Database** et **Authentication > Anonymous**,
   puis coller les regles du fichier `firestore.rules`.
4. Lancer (Run) sur un emulateur ou un telephone.

Voir le PDF `Guide_Delivery_Manager.pdf` pour toutes les explications.
