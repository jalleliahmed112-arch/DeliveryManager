package com.example.projetmobile;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assume.assumeTrue;

@RunWith(AndroidJUnit4.class)
public class FirestoreCrudInstrumentedTest {
    private static final long TIMEOUT_SECONDS = 30;

    // Vérifie les opérations Firestore sur une commande avec une session administrateur.
    @Test
    public void adminSessionCanCreateReadUpdateAndDeleteOrder() throws Exception {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        assumeTrue("Connectez d'abord un compte administrateur dans l'application.", user != null);

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Map<String, Object> profile = Tasks.await(
                db.collection("users").document(user.getUid()).get(),
                TIMEOUT_SECONDS,
                TimeUnit.SECONDS).getData();
        assumeTrue("Les règles publiées et le profil administrateur sont requis.",
                profile != null && "admin".equals(profile.get("role"))
                        && Boolean.TRUE.equals(profile.get("active")));

        String suffix = UUID.randomUUID().toString();
        DocumentReference order = db.collection("commandes").document("test-" + suffix);
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("reference", "TEST-" + suffix);
            data.put("nomClient", "Client test");
            data.put("telephoneClient", "+21600000000");
            data.put("adresse", "Adresse de test");
            data.put("description", "Commande temporaire de test");
            data.put("date", "2026-11-30 00:00");
            data.put("etat", "En attente");
            data.put("livreurId", "");
            data.put("livreurNom", "");
            data.put("livreurTelephone", "");
            data.put("clientUid", "test-client");

            Tasks.await(order.set(data), TIMEOUT_SECONDS, TimeUnit.SECONDS);
            assertEquals("Client test", Tasks.await(
                    order.get(), TIMEOUT_SECONDS, TimeUnit.SECONDS).getString("nomClient"));

            Tasks.await(order.update("etat", "En préparation"),
                    TIMEOUT_SECONDS, TimeUnit.SECONDS);
            assertEquals("En préparation", Tasks.await(
                    order.get(), TIMEOUT_SECONDS, TimeUnit.SECONDS).getString("etat"));

            Tasks.await(order.delete(), TIMEOUT_SECONDS, TimeUnit.SECONDS);
            assertFalse(Tasks.await(order.get(), TIMEOUT_SECONDS, TimeUnit.SECONDS).exists());
        } finally {
            Tasks.await(order.delete(), TIMEOUT_SECONDS, TimeUnit.SECONDS);
        }
    }
}
