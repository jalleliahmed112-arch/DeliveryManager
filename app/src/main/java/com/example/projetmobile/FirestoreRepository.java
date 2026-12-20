package com.example.projetmobile;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.List;

public class FirestoreRepository {
    public interface Result {
        // Signale la réussite ou l’échec de l’opération Firestore.
        void done(Exception error);
    }

    public interface CommandesResult {
        // Transmet les commandes reçues et une éventuelle erreur.
        void done(List<Commande> items, Exception error);
    }

    public interface CommandeResult {
        // Transmet la commande reçue et une éventuelle erreur.
        void done(Commande item, Exception error);
    }

    public interface LivreursResult {
        // Transmet les livreurs reçus et une éventuelle erreur.
        void done(List<Livreur> items, Exception error);
    }

    public interface LivreurResult {
        // Transmet le livreur reçu et une éventuelle erreur.
        void done(Livreur item, Exception error);
    }

    public interface AccountResult {
        // Indique si le compte du livreur est encore actif.
        void done(boolean active, Exception error);
    }

    public interface ClientsResult {
        // Transmet les profils clients reçus et une éventuelle erreur.
        void done(List<Utilisateur> items, Exception error);
    }

    private final FirebaseFirestore db;

    // Récupère l’instance Firestore utilisée par le dépôt.
    public FirestoreRepository() {
        db = FirebaseFirestore.getInstance();
    }

    // Écoute les changements de commandes dans Firestore.
    public ListenerRegistration listenCommandes(final CommandesResult callback) {
        return db.collection("commandes")
                .orderBy("date", Query.Direction.DESCENDING)
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(
                            @Nullable QuerySnapshot snapshot,
                            @Nullable FirebaseFirestoreException error) {
                        if (error != null) {
                            callback.done(null, error);
                            return;
                        }

                        callback.done(readCommandes(snapshot), null);
                    }
                });
    }

    public ListenerRegistration listenCommandesClient(
            String clientUid,
            final CommandesResult callback) {
        return db.collection("commandes")
                .whereEqualTo("clientUid", clientUid)
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(
                            @Nullable QuerySnapshot snapshot,
                            @Nullable FirebaseFirestoreException error) {
                        if (error != null) {
                            callback.done(null, error);
                            return;
                        }

                        callback.done(readCommandes(snapshot), null);
                    }
                });
    }

    public ListenerRegistration listenCommandesLivreur(
            String livreurUid,
            final CommandesResult callback) {
        return db.collection("commandes")
                .whereEqualTo("livreurId", livreurUid)
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(
                            @Nullable QuerySnapshot snapshot,
                            @Nullable FirebaseFirestoreException error) {
                        if (error != null) {
                            callback.done(null, error);
                            return;
                        }

                        callback.done(readCommandes(snapshot), null);
                    }
                });
    }

    public ListenerRegistration listenCommande(
            String id,
            final CommandeResult callback) {
        return db.collection("commandes")
                .document(id)
                .addSnapshotListener(new EventListener<DocumentSnapshot>() {
                    @Override
                    public void onEvent(
                            @Nullable DocumentSnapshot snapshot,
                            @Nullable FirebaseFirestoreException error) {
                        if (error != null) {
                            callback.done(null, error);
                            return;
                        }

                        if (snapshot == null || !snapshot.exists()) {
                            callback.done(null, null);
                            return;
                        }

                        callback.done(Commande.from(snapshot), null);
                    }
                });
    }

    // Écoute les changements de la liste des livreurs.
    public ListenerRegistration listenLivreurs(final LivreursResult callback) {
        return db.collection("livreurs")
                .orderBy("nom")
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(
                            @Nullable QuerySnapshot snapshot,
                            @Nullable FirebaseFirestoreException error) {
                        if (error != null) {
                            callback.done(null, error);
                            return;
                        }

                        List<Livreur> items = new ArrayList<>();
                        if (snapshot != null) {
                            List<DocumentSnapshot> documents = snapshot.getDocuments();
                            for (int i = 0; i < documents.size(); i++) {
                                items.add(Livreur.from(documents.get(i)));
                            }
                        }
                        callback.done(items, null);
                    }
                });
    }

    // Écoute le document du livreur connecté pour suivre sa disponibilité.
    public ListenerRegistration listenLivreur(String uid, final LivreurResult callback) {
        return db.collection("livreurs").document(uid)
                .addSnapshotListener(new EventListener<DocumentSnapshot>() {
                    @Override
                    public void onEvent(
                            @Nullable DocumentSnapshot snapshot,
                            @Nullable FirebaseFirestoreException error) {
                        if (error != null) {
                            callback.done(null, error);
                            return;
                        }
                        if (snapshot == null || !snapshot.exists()) {
                            callback.done(null, null);
                            return;
                        }
                        callback.done(Livreur.from(snapshot), null);
                    }
                });
    }

    // Écoute le profil utilisateur pour fermer l’espace si le compte est désactivé.
    public ListenerRegistration listenLivreurAccount(
            String uid,
            final AccountResult callback) {
        return db.collection("users").document(uid)
                .addSnapshotListener(new EventListener<DocumentSnapshot>() {
                    @Override
                    public void onEvent(
                            @Nullable DocumentSnapshot snapshot,
                            @Nullable FirebaseFirestoreException error) {
                        if (error != null) {
                            callback.done(false, error);
                            return;
                        }
                        boolean active = snapshot != null && snapshot.exists()
                                && "livreur".equals(snapshot.getString("role"));
                        if (active && (!snapshot.contains("active")
                                || !(snapshot.get("active") instanceof Boolean))) {
                            callback.done(false, new IllegalStateException(
                                    "L'état du compte est absent ou invalide."));
                            return;
                        }
                        active = active && Boolean.TRUE.equals(snapshot.getBoolean("active"));
                        callback.done(active, null);
                    }
                });
    }

    // Écoute les changements des profils clients actifs.
    public ListenerRegistration listenClients(final ClientsResult callback) {
        return db.collection("users")
                .whereEqualTo("role", "client")
                .whereEqualTo("active", true)
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(
                            @Nullable QuerySnapshot snapshot,
                            @Nullable FirebaseFirestoreException error) {
                        if (error != null) {
                            callback.done(null, error);
                            return;
                        }

                        List<Utilisateur> items = new ArrayList<>();
                        if (snapshot != null) {
                            List<DocumentSnapshot> documents = snapshot.getDocuments();
                            for (int i = 0; i < documents.size(); i++) {
                                items.add(Utilisateur.from(documents.get(i)));
                            }
                        }
                        callback.done(items, null);
                    }
                });
    }

    // Convertit les documents reçus en liste de commandes.
    private List<Commande> readCommandes(@Nullable QuerySnapshot snapshot) {
        List<Commande> items = new ArrayList<>();
        if (snapshot != null) {
            List<DocumentSnapshot> documents = snapshot.getDocuments();
            for (int i = 0; i < documents.size(); i++) {
                items.add(Commande.from(documents.get(i)));
            }
        }
        return items;
    }

    // Ajoute ou met à jour une commande dans Firestore.
    public void saveCommande(final Commande item, final Result callback) {
        CollectionReference orders = db.collection("commandes");
        DocumentReference reference;
        if (item.id == null || item.id.isEmpty()) {
            reference = orders.document();
            item.id = reference.getId();
        } else {
            reference = orders.document(item.id);
        }

        reference.set(item.toMap())
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    // Signale l’enregistrement réussi de la commande.
                    @Override
                    public void onSuccess(Void ignored) {
                        callback.done(null);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    // Transmet l’échec d’enregistrement de la commande.
                    @Override
                    public void onFailure(@NonNull Exception error) {
                        callback.done(error);
                    }
                });
    }

    // Modifie le nom et le téléphone d’un livreur déjà lié à un compte.
    public void saveLivreur(final Livreur item, final Result callback) {
        if (item.id == null || item.id.isEmpty() || item.uid == null || item.uid.isEmpty()) {
            callback.done(new IllegalArgumentException(
                    "Un livreur doit avoir un compte Firebase avant sa sauvegarde."));
            return;
        }
        db.collection("livreurs").document(item.id)
                .update("nom", item.nom, "telephone", item.telephone)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    // Signale l’enregistrement réussi du livreur.
                    @Override
                    public void onSuccess(Void ignored) {
                        callback.done(null);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    // Transmet l’échec d’enregistrement du livreur.
                    @Override
                    public void onFailure(@NonNull Exception error) {
                        callback.done(error);
                    }
                });
    }

    // Active ou désactive le compte du livreur dans ses deux profils Firestore.
    public void setLivreurActive(final Livreur item, boolean active, final Result callback) {
        if (item.uid == null || item.uid.isEmpty()) {
            callback.done(new IllegalArgumentException(
                    "Ce livreur ne possède pas de compte Firebase individuel."));
            return;
        }
        WriteBatch batch = db.batch();
        batch.update(db.collection("users").document(item.uid), "active", active);
        batch.update(db.collection("livreurs").document(item.id), "active", active);
        batch.commit().addOnCompleteListener(new OnCompleteListener<Void>() {
            // Transmet le résultat du changement d’état du compte.
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                callback.done(task.isSuccessful() ? null : task.getException());
            }
        });
    }

    // Enregistre uniquement la disponibilité choisie par le livreur connecté.
    public void setLivreurDisponibilite(
            String uid,
            String disponibilite,
            final Result callback) {
        if (!"Disponible".equals(disponibilite)
                && !"Indisponible".equals(disponibilite)) {
            callback.done(new IllegalArgumentException("Disponibilité non reconnue."));
            return;
        }
        db.collection("livreurs").document(uid)
                .update("disponibilite", disponibilite)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    // Transmet le résultat de la mise à jour de disponibilité.
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        callback.done(task.isSuccessful() ? null : task.getException());
                    }
                });
    }

    public void updateCommandeState(
            String orderId,
            String state,
            final Result callback) {
        db.collection("commandes")
                .document(orderId)
                .update("etat", state)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    // Signale la mise à jour réussie de l’état.
                    @Override
                    public void onSuccess(Void ignored) {
                        callback.done(null);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    // Transmet l’échec de mise à jour de l’état.
                    @Override
                    public void onFailure(@NonNull Exception error) {
                        callback.done(error);
                    }
                });
    }

    // Supprime la commande indiquée dans Firestore.
    public void deleteCommande(String id, final Result callback) {
        db.collection("commandes")
                .document(id)
                .delete()
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    // Transmet le résultat de suppression de la commande.
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            callback.done(null);
                        } else {
                            callback.done(task.getException());
                        }
                    }
                });
    }

    // Désactive le profil puis supprime le livreur dans Firestore.
    public void deleteLivreur(final String id, final Result callback) {
        final DocumentReference courierReference = db.collection("livreurs").document(id);
        courierReference.get().addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
            // Récupère le profil livreur avant sa suppression.
            @Override
            public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                if (!task.isSuccessful() || task.getResult() == null) {
                    callback.done(task.getException());
                    return;
                }

                DocumentSnapshot snapshot = task.getResult();
                WriteBatch batch = db.batch();
                String uid = snapshot.getString("uid");
                if (uid != null && !uid.isEmpty()) {
                    batch.update(db.collection("users").document(uid), "active", false);
                }
                batch.delete(courierReference);

                batch.commit().addOnCompleteListener(new OnCompleteListener<Void>() {
                    // Transmet le résultat de suppression du livreur et de son profil.
                    @Override
                    public void onComplete(@NonNull Task<Void> deleteTask) {
                        if (deleteTask.isSuccessful()) {
                            callback.done(null);
                        } else {
                            callback.done(deleteTask.getException());
                        }
                    }
                });
            }
        });
    }
}
