# Compte rendu — Delivery Manager

## Fonctionnalités réalisées

- Connexion de démonstration : contrôle des champs non vides, sans authentification réelle.
- Tableau de bord avec compteurs Firestore et raccourcis vers les écrans métier.
- Commandes : création, liste, recherche par référence ou nom du client, fiche, modification, suppression confirmée, affectation d'un livreur et mise à jour des cinq états demandés.
- Livreurs : création, liste, recherche par nom, modification, disponibilité et suppression confirmée.
- Historique des commandes livrées ou annulées.
- Appel depuis les numéros de téléphone avec `ACTION_CALL`, URI `tel:` et demande de permission Android à l'exécution.
- Ouverture de l'adresse d'une commande avec `ACTION_VIEW` et URI `geo:0,0?q=...`.
- Authentification Firebase anonyme lancée automatiquement en arrière-plan. Elle est distincte du formulaire de connexion, qui reste une démonstration et ne crée pas de compte utilisateur.
- Navigation par Activities et Intents explicites avec identifiant de commande transmis dans l'Intent.

## Organisation

- `LoginActivity` : connexion de démonstration.
- `MainActivity` : tableau de bord.
- `CommandeActivity`, `AjouterCommandeActivity`, `DetailCommandeActivity` : commandes.
- `LivreurActivity`, `AjouterLivreurActivity` : livreurs.
- `HistoriqueActivity` : livraisons terminées et annulées.
- `Commande` et `Livreur` : modèles Firestore.
- `FirestoreRepository` : écoute en temps réel, ajout, lecture, modification et suppression dans les collections `commandes` et `livreurs`.
- Les écrans et les lignes de listes sont définis dans `app/src/main/res/layout`. Les listes utilisent `RecyclerView`, des adaptateurs et des ViewHolders.

## Configuration Firebase

Le fichier `app/google-services.json` est maintenant présent et correspond au projet Firebase `projetmobile-8d050` ainsi qu'au package Android `com.example.projetmobile`. La tâche Gradle `processDebugGoogleServices` s'exécute avec succès.

Firebase Auth restaure une session anonyme au démarrage. Les appels Firestore attendent la fin de cette authentification. Les règles de `firestore.rules` exigent le fournisseur anonyme et valident les champs acceptés pour les commandes et les livreurs. Elles ne mettent pas en place de comptes individuels ni de rôles : toutes les sessions anonymes de ce projet peuvent accéder à ces deux collections. Effacer les données de l'application ou changer d'appareil peut créer un autre utilisateur anonyme.

## Vérifications effectuées

- `:app:assembleDebug` : réussi.
- `:app:testDebugUnitTest` : réussi, y compris les tests du modèle commande.
- Les tests unitaires couvrent 3 cas au total : 3 réussis, 0 échec.
- `:app:connectedDebugAndroidTest` : réussi sur l'émulateur Pixel 6 (2 tests instrumentés réussis, 0 échec ; vérification du package et test CRUD distant anonyme).
- `:app:lintDebug` : réussi avec des avertissements de présentation/performance non bloquants.
- `:app:lintDebug` passe avec 13 avertissements non bloquants (principalement sur le dessin des fonds et les notifications d'adaptateur).
- L'application a été installée et lancée sur l'émulateur Pixel 6 (Android 17).
- Les journaux confirment la session anonyme restaurée, des lectures Firestore, et le succès distant des créations, modifications et suppressions testées.
- Une requête Firestore REST en lecture seule sans jeton d'authentification a reçu HTTP 403 ; les opérations de l'application, avec la session anonyme, ont réussi.
- Les tests CRUD ont créé des commandes et livreurs nommés pour l'essai, puis supprimé ces entrées. La liste des livreurs relisait zéro document après le nettoyage.
- Lors de la reprise, un livreur et une commande fictifs ont été créés avec l'application, le livreur a été affecté à la commande et les cinq états ont été constatés : En attente à la création, puis En préparation, En cours de livraison, Livrée et Annulée après mise à jour Firestore. La fiche affichait le livreur affecté ; l'historique a affiché la commande avec les états Livrée et Annulée.
- Les deux fiches fictives de cette reprise ont été supprimées depuis l'application. Les lectures Firestore consécutives confirmaient zéro commande et zéro livreur.
- Vérification finale dans la Console Firebase : la base `(default)` affiche « Just add data » après le nettoyage, donc aucune collection ni fiche de test ne reste.
- La recherche de commande et de livreur, les états En préparation et Livrée, l'historique, les écrans de connexion et le tableau de bord ont été parcourus.
- Le bouton Maps de la commande a lancé Google Maps avec l'adresse enregistrée. Un test de recherche avec une adresse artificielle n'a pas fourni de résultat ; un second test `geo:` avec une adresse connue a affiché son repère dans Maps.
- Le numéro synthétique a déclenché la demande Android `CALL_PHONE` puis l'interface d'appel de l'émulateur. L'appel a été terminé ; aucun appel mobile réel ne peut être validé sur un émulateur sans ligne téléphonique.
- L'APK debug final est généré dans `app/build/outputs/apk/debug/app-debug.apk`.

## Reprise diagnostique et vérification finale — 30 novembre 2026

- Le dossier réellement ouvert dans Android Studio est `C:\Users\hosni\AndroidStudioProjects\ProjetMobile`, avec le module `app`, l'application ID `com.example.projetmobile`, la configuration Run `app` et la cible `Pixel 6`.
- Une seule copie locale portant le nom `ProjetMobile` a été trouvée dans `AndroidStudioProjects`; les autres projets repérés sont des exercices séparés.
- Le modèle Gradle et le cache d'index de l'IDE étaient incohérents : l'éditeur signalait notamment des méthodes héritées inexistantes alors que Gradle compilait le code. Après synchronisation, puis invalidation des caches/index (nécessaire car les faux diagnostics persistaient), la synchronisation s'est achevée en 54,7 s et les erreurs rouges Java ont disparu. Il reste seulement des inspections jaunes de style/dictionnaire.
- Le premier état ADB observé était indisponible/hors ligne. Une fois `Pixel_6` en état `device`, l'installation ADB a réussi sans désinstaller de package existant ni effacer les données de l'émulateur. Le Run d'Android Studio a également affiché « Install successfully finished »; `LoginActivity` était l'activité au premier plan.
- Les journaux de l'application confirment « Anonymous Firebase sign-in succeeded ». Le test instrumenté `FirestoreCrudInstrumentedTest` a utilisé une session anonyme et testé création, lecture, mise à jour et suppression dans `commandes` et `livreurs`; les deux documents temporaires ont été vérifiés absents après leur suppression. Résultat : 1 test CRUD réussi, 0 échec.
- La compilation Debug après `:app:clean`, les tests unitaires (3/3) et `:app:lintDebug` réussissent. Lint ne signale aucune erreur et 13 avertissements non bloquants.
- L'APK reconstruit puis installé/lancé est `app/build/outputs/apk/debug/app-debug.apk` (application ID `com.example.projetmobile`, version 1, cible Android 37).
- Logcat a aussi contenu des messages `Firebase Installations Service is unavailable` / `FIS_AUTH_ERROR` sous les tags FirebaseInstanceId/GnpSdk. Leur processus d'origine n'a pas été établi; ils n'ont pas empêché l'authentification anonyme de l'application ni les opérations CRUD réelles, qui ont réussi.
- Après le nettoyage final, `:app:connectedDebugAndroidTest` a été relancé : 2 tests instrumentés sur 2 réussis, dont le CRUD Firestore. Le paquet de livraison a ensuite été réinstallé et `LoginActivity` vérifiée au premier plan sur Pixel 6.
