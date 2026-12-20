package com.example.projetmobile;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class CommandeTest {
    // Vérifie que la commande fournit les champs attendus par Firestore.
    @Test public void commandeFirestoreMapContainsRequiredFields() {
        Commande c = new Commande();
        c.reference = "CMD-TEST"; c.nomClient = "Client"; c.telephoneClient = "+21620000000";
        c.adresse = "Ariana"; c.description = "Colis"; c.date = "2026-11-28 12:00";
        c.etat = "En attente"; c.livreurId = "l1"; c.livreurNom = "Livreur";
        c.clientUid = "client-uid"; c.livreurTelephone = "+21621000000";
        assertEquals(11, c.toMap().size());
        assertEquals("CMD-TEST", c.toMap().get("reference"));
        assertEquals("En attente", c.toMap().get("etat"));
        assertEquals("client-uid", c.toMap().get("clientUid"));
        assertEquals("+21621000000", c.toMap().get("livreurTelephone"));
    }

    // Vérifie que la référence commence par le préfixe attendu.
    @Test public void referenceIsGeneratedWithExpectedPrefix() {
        assertTrue(Commande.nouvelleReference().startsWith("CMD-"));
    }
}
