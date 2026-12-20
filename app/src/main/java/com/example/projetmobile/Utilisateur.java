package com.example.projetmobile;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.HashMap;
import java.util.Map;

public class Utilisateur {
    public String uid = "";
    public String role = "";
    public String nomComplet = "";
    public String telephone = "";
    public String adresse = "";
    public String email = "";
    public boolean active = false;

    // Fournit le constructeur vide utilisé pour charger les données Firestore.
    public Utilisateur() {
    }

    // Convertit un document Firestore en profil utilisateur.
    public static Utilisateur from(DocumentSnapshot snapshot) {
        Utilisateur utilisateur = snapshot.toObject(Utilisateur.class);
        if (utilisateur == null) {
            utilisateur = new Utilisateur();
        }
        utilisateur.uid = snapshot.getId();
        return utilisateur;
    }

    // Prépare les champs du profil pour Firestore.
    public Map<String, Object> toMap() {
        Map<String, Object> values = new HashMap<>();
        values.put("uid", uid);
        values.put("role", role);
        values.put("email", email);
        values.put("active", active);
        if ("client".equals(role)) {
            values.put("nomComplet", nomComplet);
            values.put("telephone", telephone);
            values.put("adresse", adresse);
        }
        return values;
    }
}
