package com.example.projetmobile;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.security.SecureRandom;

public class AuthRepository {
    public interface ProfileResult {
        // Transmet le résultat du chargement du profil et une éventuelle erreur.
        void done(Utilisateur profile, Exception error);
    }

    private final FirebaseAuth auth;
    private final FirebaseFirestore db;
    private final Context appContext;

    // Prépare les services Firebase utilisés pour les comptes.
    public AuthRepository(Context context) {
        appContext = context.getApplicationContext();
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    // Crée un compte Firebase individuel et ses profils pour le livreur.
    public void createLivreurForAdmin(
            String name,
            String phone,
            String email,
            final FirestoreRepository.Result callback) {
        FirebaseApp secondaryApp;
        try {
            secondaryApp = FirebaseApp.getInstance("courier_account_creator");
        } catch (IllegalStateException error) {
            secondaryApp = FirebaseApp.initializeApp(
                    appContext,
                    FirebaseApp.getInstance().getOptions(),
                    "courier_account_creator");
        }

        final FirebaseAuth secondaryAuth = FirebaseAuth.getInstance(secondaryApp);
        final String temporaryPassword = createTemporaryPassword();

        secondaryAuth.createUserWithEmailAndPassword(email, temporaryPassword)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    // Vérifie la création du compte temporaire du livreur.
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (!task.isSuccessful()) {
                            secondaryAuth.signOut();
                            callback.done(task.getException());
                            return;
                        }

                        final FirebaseUser courierUser = secondaryAuth.getCurrentUser();
                        if (courierUser == null) {
                            secondaryAuth.signOut();
                            callback.done(new IllegalStateException(
                                    "Le compte livreur n'a pas été créé."));
                            return;
                        }

                        creerProfilLivreurAdmin(
                                courierUser, secondaryAuth, name, phone,
                                email, callback);
                    }
                });
    }

    // Enregistre les profils Firestore du compte livreur créé par l’administrateur.
    private void creerProfilLivreurAdmin(
            final FirebaseUser courierUser,
            final FirebaseAuth secondaryAuth,
            String name,
            String phone,
            String email,
            final FirestoreRepository.Result callback) {
        final String uid = courierUser.getUid();
        Utilisateur userProfile = new Utilisateur();
        userProfile.uid = uid;
        userProfile.role = "livreur";
        userProfile.email = email;
        userProfile.active = true;

        Livreur courierProfile = new Livreur();
        courierProfile.id = uid;
        courierProfile.uid = uid;
        courierProfile.nom = name;
        courierProfile.telephone = phone;
        courierProfile.email = email;
        courierProfile.disponibilite = "Indisponible";
        courierProfile.active = true;

        WriteBatch batch = db.batch();
        batch.set(db.collection("users").document(uid), userProfile.toMap());
        batch.set(db.collection("livreurs").document(uid), courierProfile.toMap());
        batch.commit().addOnCompleteListener(new OnCompleteListener<Void>() {
            // Vérifie l’enregistrement des profils livreur dans Firestore.
            @Override
            public void onComplete(@NonNull Task<Void> saveTask) {
                if (!saveTask.isSuccessful()) {
                    supprimerCompteLivreur(courierUser, secondaryAuth);
                    callback.done(saveTask.getException());
                    return;
                }

                secondaryAuth.sendPasswordResetEmail(courierUser.getEmail())
                        .addOnCompleteListener(new OnCompleteListener<Void>() {
                            // Termine l’envoi du courriel de définition du mot de passe.
                            @Override
                            public void onComplete(@NonNull Task<Void> emailTask) {
                                secondaryAuth.signOut();
                                if (emailTask.isSuccessful()) {
                                    callback.done(null);
                                } else {
                                    retirerProfilLivreur(uid);
                                    supprimerCompteLivreur(courierUser, secondaryAuth);
                                    callback.done(emailTask.getException());
                                }
                            }
                        });
            }
        });
    }

    // Désactive le profil utilisateur et retire le profil livreur.
    private void retirerProfilLivreur(String uid) {
        WriteBatch batch = db.batch();
        batch.update(db.collection("users").document(uid), "active", false);
        batch.delete(db.collection("livreurs").document(uid));
        batch.commit();
    }

    private void supprimerCompteLivreur(
            FirebaseUser courierUser,
            final FirebaseAuth secondaryAuth) {
        courierUser.delete().addOnCompleteListener(new OnCompleteListener<Void>() {
            // Termine la suppression du compte Firebase du livreur.
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                secondaryAuth.signOut();
            }
        });
    }

    // Génère un mot de passe temporaire aléatoire.
    private String createTemporaryPassword() {
        String alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#%"; 
        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder();
        for (int i = 0; i < 32; i++) {
            password.append(alphabet.charAt(random.nextInt(alphabet.length())));
        }
        return password.toString();
    }

    // Connecte le compte avec son adresse e-mail et son mot de passe.
    public void signIn(String email, String password, final ProfileResult callback) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    // Transmet le résultat de connexion puis charge le profil.
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (!task.isSuccessful()) {
                            callback.done(null, task.getException());
                            return;
                        }

                        loadCurrentProfile(callback);
                    }
                });
    }

    public void registerClient(
            String name,
            String phone,
            String address,
            String email,
            String password,
            final ProfileResult callback) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    // Vérifie la création du compte Firebase du client.
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (!task.isSuccessful()) {
                            callback.done(null, task.getException());
                            return;
                        }

                        FirebaseUser firebaseUser = auth.getCurrentUser();
                        if (firebaseUser == null) {
                            callback.done(null, new IllegalStateException(
                                    "Le compte Firebase n'a pas été créé."));
                            return;
                        }

                        final Utilisateur profile = new Utilisateur();
                        profile.uid = firebaseUser.getUid();
                        profile.role = "client";
                        profile.nomComplet = name;
                        profile.telephone = phone;
                        profile.adresse = address;
                        profile.email = email;
                        profile.active = true;

                        db.collection("users")
                                .document(profile.uid)
                                .set(profile.toMap())
                                .addOnCompleteListener(new OnCompleteListener<Void>() {
                                    // Vérifie l’enregistrement du profil client dans Firestore.
                                    @Override
                                    public void onComplete(@NonNull Task<Void> saveTask) {
                                        if (saveTask.isSuccessful()) {
                                            callback.done(profile, null);
                                        } else {
                                            removeNewAccount(firebaseUser, saveTask.getException(), callback);
                                        }
                                    }
                                });
                    }
                });
    }

    // Crée les profils du livreur activés avec une disponibilité initiale indisponible.
    public void registerLivreur(
            String name,
            String phone,
            String email,
            String password,
            final ProfileResult callback) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    // Vérifie la création du compte Firebase du livreur.
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (!task.isSuccessful()) {
                            callback.done(null, task.getException());
                            return;
                        }

                        final FirebaseUser firebaseUser = auth.getCurrentUser();
                        if (firebaseUser == null) {
                            callback.done(null, new IllegalStateException(
                                    "Le compte Firebase n'a pas été créé."));
                            return;
                        }

                        enregistrerProfilLivreur(
                                firebaseUser, name, phone, email, callback);
                    }
                });
    }

    private void enregistrerProfilLivreur(
            final FirebaseUser firebaseUser,
            final String name,
            final String phone,
            final String email,
            final ProfileResult callback) {
        final String uid = firebaseUser.getUid();
        final String profileId = uid;

        final Utilisateur profile = new Utilisateur();
        profile.uid = uid;
        profile.role = "livreur";
        profile.email = email;
        profile.nomComplet = name;
        profile.telephone = phone;
        profile.active = true;

        Livreur livreur = new Livreur();
        livreur.id = profileId;
        livreur.uid = uid;
        livreur.nom = name;
        livreur.telephone = phone;
        livreur.email = email;
        livreur.active = true;

        WriteBatch batch = db.batch();
        batch.set(db.collection("users").document(uid), profile.toMap());
        batch.set(db.collection("livreurs").document(profileId), livreur.toMap());

        batch.commit().addOnCompleteListener(new OnCompleteListener<Void>() {
            // Vérifie l’enregistrement des profils livreur dans Firestore.
            @Override
            public void onComplete(@NonNull Task<Void> saveTask) {
                if (saveTask.isSuccessful()) {
                    callback.done(profile, null);
                } else {
                    removeNewAccount(firebaseUser, saveTask.getException(), callback);
                }
            }
        });
    }

    // Charge et vérifie le profil du compte connecté.
    // Charge le profil et distingue un état absent d’un compte désactivé.
    public void loadCurrentProfile(final ProfileResult callback) {
        final FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser == null) {
            callback.done(null, new IllegalStateException(
                    "Connectez-vous avec votre adresse e-mail et votre mot de passe."));
            return;
        }

        db.collection("users")
                .document(firebaseUser.getUid())
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    // Récupère le profil du compte connecté depuis Firestore.
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        if (!task.isSuccessful()) {
                            callback.done(null, task.getException());
                            return;
                        }

                        DocumentSnapshot snapshot = task.getResult();
                        if (snapshot == null || !snapshot.exists()) {
                            callback.done(null, new IllegalStateException(
                                    "Aucun profil Delivery Manager n'est lié à ce compte."));
                            return;
                        }

                        if (!snapshot.contains("active")
                                || !(snapshot.get("active") instanceof Boolean)) {
                            callback.done(null, new IllegalStateException(
                                    "L'état du compte est absent ou invalide. Contactez l'administrateur."));
                            return;
                        }

                        Utilisateur profile = Utilisateur.from(snapshot);
                        if (!profile.active) {
                            callback.done(null, new IllegalStateException(
                                    "Ce compte a été désactivé par l'administrateur."));
                            return;
                        }

                        if ("livreur".equals(profile.role)) {
                            loadLivreurProfile(profile, callback);
                        } else if ("client".equals(profile.role)
                                || "admin".equals(profile.role)) {
                            callback.done(profile, null);
                        } else {
                            callback.done(null, new IllegalStateException(
                                    "Le rôle de ce compte n'est pas reconnu."));
                        }
                    }
                });
    }

    private void loadLivreurProfile(
            final Utilisateur profile,
            final ProfileResult callback) {
        db.collection("livreurs")
                .whereEqualTo("uid", profile.uid)
                .whereEqualTo("active", true)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    // Récupère le profil livreur associé au compte connecté.
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (!task.isSuccessful()) {
                            callback.done(null, task.getException());
                            return;
                        }

                        if (task.getResult() == null || task.getResult().isEmpty()) {
                            callback.done(null, new IllegalStateException(
                                    "Le profil livreur n'est plus disponible."));
                            return;
                        }

                        DocumentSnapshot snapshot =
                                task.getResult().getDocuments().get(0);
                        profile.nomComplet = snapshot.getString("nom");
                        profile.telephone = snapshot.getString("telephone");
                        callback.done(profile, null);
                    }
                });
    }

    private void removeNewAccount(
            final FirebaseUser firebaseUser,
            @Nullable final Exception cause,
            final ProfileResult callback) {
        firebaseUser.delete()
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    // Termine le nettoyage après un échec du profil.
                    @Override
                    public void onComplete(@NonNull Task<Void> deleteTask) {
                        auth.signOut();
                        if (cause != null) {
                            Log.e("DeliveryManager", "Profile creation failed", cause);
                            callback.done(null, cause);
                        } else {
                            callback.done(null, new IllegalStateException(
                                    "Le profil n'a pas pu être enregistré."));
                        }
                    }
                });
    }

    // Ferme la session du compte Firebase actuel.
    public void signOut() {
        auth.signOut();
    }

    @Nullable
    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }
}
