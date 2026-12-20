package com.example.projetmobile;

import com.google.firebase.firestore.DocumentSnapshot;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class Commande {
    public String id = "";
    public String reference = "";
    public String nomClient = "";
    public String telephoneClient = "";
    public String adresse = "";
    public String description = "";
    public String date = "";
    public String etat = "En attente";
    public String livreurId = "";
    public String livreurNom = "";
    public String livreurTelephone = "";
    public String clientUid = "";

    // Fournit le constructeur vide utilisé pour charger les données Firestore.
    public Commande() {
    }

    // Convertit un document Firestore en objet commande.
    public static Commande from(DocumentSnapshot snapshot) {
        Commande c = snapshot.toObject(Commande.class);
        if (c == null) {
            c = new Commande();
        }
        c.id = snapshot.getId();
        if (c.reference == null || c.reference.isEmpty()) {
            c.reference = snapshot.getId();
        }
        return c;
    }

    // Génère une référence pour une nouvelle commande.
    public static String nouvelleReference() {
        return "CMD-" + new SimpleDateFormat("yyMMdd-HHmmss-SSS", Locale.getDefault()).format(new Date());
    }

    // Prépare les champs de la commande pour Firestore.
    public Map<String, Object> toMap() {
        Map<String, Object> m = new HashMap<>();
        m.put("reference", reference);
        m.put("nomClient", nomClient);
        m.put("telephoneClient", telephoneClient);
        m.put("adresse", adresse);
        m.put("description", description);
        m.put("date", date);
        m.put("etat", etat);
        m.put("livreurId", livreurId);
        m.put("livreurNom", livreurNom);
        m.put("livreurTelephone", livreurTelephone);
        m.put("clientUid", clientUid);
        return m;
    }
}
