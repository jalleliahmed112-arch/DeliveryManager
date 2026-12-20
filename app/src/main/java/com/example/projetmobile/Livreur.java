package com.example.projetmobile;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.HashMap;
import java.util.Map;

public class Livreur {
    public String id = "";
    public String uid = "";
    public String nom = "";
    public String telephone = "";
    public String email = "";
    public String disponibilite = "Indisponible";
    public boolean active = false;

    // Fournit le constructeur vide utilisé pour charger les données Firestore.
    public Livreur() {
    }

    // Convertit un document Firestore en objet livreur.
    public static Livreur from(DocumentSnapshot snapshot) {
        Livreur livreur = snapshot.toObject(Livreur.class);
        if (livreur == null) {
            livreur = new Livreur();
        }
        livreur.id = snapshot.getId();
        return livreur;
    }

    // Prépare les champs du livreur pour Firestore.
    public Map<String, Object> toMap() {
        Map<String, Object> values = new HashMap<>();
        values.put("uid", uid);
        values.put("nom", nom);
        values.put("telephone", telephone);
        values.put("email", email);
        values.put("disponibilite", disponibilite);
        values.put("active", active);
        return values;
    }
}
