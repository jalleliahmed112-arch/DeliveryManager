package com.example.projetmobile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.List;

public class LivreurDashboardActivity extends BaseActivity {
    private ListenerRegistration listener;
    private ListenerRegistration courierListener;
    private ListenerRegistration accountListener;
    private CommandeAdapter adapter;
    private RadioGroup availabilityGroup;
    private String courierUid;

    // Initialise le tableau de bord du livreur.
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_livreur_dashboard);

        adapter = new CommandeAdapter(new CommandeAdapter.Click() {
            // Ouvre le détail de la commande sélectionnée.
            @Override
            public void select(Commande commande) {
                Intent intent = new Intent(
                        LivreurDashboardActivity.this, DetailCommandeLivreurActivity.class);
                intent.putExtra("id", commande.id);
                startActivity(intent);
            }
        });

        RecyclerView list = findViewById(R.id.livreur_dashboard_liste);
        list.setAdapter(adapter);

        availabilityGroup = findViewById(R.id.livreur_dashboard_disponibilite);
        Button saveAvailability = findViewById(R.id.livreur_dashboard_save_disponibilite);
        saveAvailability.setOnClickListener(new View.OnClickListener() {
            // Enregistre la disponibilité choisie par le livreur connecté.
            @Override
            public void onClick(View view) {
                enregistrerDisponibilite();
            }
        });

        Button logout = findViewById(R.id.livreur_dashboard_logout);
        logout.setOnClickListener(new View.OnClickListener() {
            // Ferme la session Firebase en cours.
            @Override
            public void onClick(View view) {
                seDeconnecter();
            }
        });

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            seDeconnecter();
            return;
        }
        courierUid = user.getUid();

        ((TextView) findViewById(R.id.livreur_dashboard_email))
                .setText(getString(R.string.ui_adresse_email, user.getEmail()));

        auth.loadCurrentProfile(new AuthRepository.ProfileResult() {
            // Vérifie que le profil correspond à un livreur actif.
            @Override
            public void done(Utilisateur profile, Exception error) {
                if (error != null || profile == null || !"livreur".equals(profile.role)) {
                    seDeconnecter();
                    return;
                }

                ((TextView) findViewById(R.id.livreur_dashboard_nom))
                        .setText(profile.nomComplet);
                ((TextView) findViewById(R.id.livreur_dashboard_telephone))
                        .setText(getString(
                                R.string.ui_telephone_profil, profile.telephone));
            }
        });

        accountListener = data.listenLivreurAccount(courierUid,
                new FirestoreRepository.AccountResult() {
                    // Ferme l’espace si l’administrateur désactive le compte.
                    @Override
                    public void done(boolean active, Exception error) {
                        if (error != null) {
                            failure(error);
                        } else if (!active) {
                            toast(getString(R.string.ui_compte_desactive));
                            seDeconnecter();
                        }
                    }
                });

        courierListener = data.listenLivreur(courierUid,
                new FirestoreRepository.LivreurResult() {
                    // Affiche la disponibilité enregistrée dans le profil livreur.
                    @Override
                    public void done(Livreur item, Exception error) {
                        if (error != null) {
                            failure(error);
                            return;
                        }
                        if (item == null || !item.active) {
                            return;
                        }
                        int selectedId = "Disponible".equals(item.disponibilite)
                                ? R.id.livreur_dashboard_disponible
                                : R.id.livreur_dashboard_indisponible;
                        if (availabilityGroup.getCheckedRadioButtonId() != selectedId) {
                            availabilityGroup.check(selectedId);
                        }
                    }
                });

        listener = data.listenCommandesLivreur(user.getUid(),
                new FirestoreRepository.CommandesResult() {
                    // Affiche les commandes du livreur connecté.
                    @Override
                    public void done(List<Commande> items, Exception error) {
                        if (error != null) {
                            TextView errorView = findViewById(R.id.livreur_dashboard_erreur);
                            errorView.setText(error.getMessage());
                            return;
                        }
                        adapter.setItems(items);
                    }
                });
    }

    // Arrête les écouteurs Firestore liés au compte et aux commandes.
    @Override
    protected void onDestroy() {
        if (listener != null) {
            listener.remove();
        }
        if (courierListener != null) {
            courierListener.remove();
        }
        if (accountListener != null) {
            accountListener.remove();
        }
        super.onDestroy();
    }

    // Envoie uniquement la disponibilité choisie pour ce compte à Firestore.
    private void enregistrerDisponibilite() {
        int selectedId = availabilityGroup.getCheckedRadioButtonId();
        if (selectedId == -1 || courierUid == null) {
            toast(getString(R.string.ui_choisir_disponibilite));
            return;
        }
        String availability = selectedId == R.id.livreur_dashboard_disponible
                ? "Disponible" : "Indisponible";
        data.setLivreurDisponibilite(courierUid, availability,
                new FirestoreRepository.Result() {
                    // Affiche le résultat de l’enregistrement de disponibilité.
                    @Override
                    public void done(Exception error) {
                        if (error != null) {
                            failure(error);
                        } else {
                            toast(getString(R.string.ui_disponibilite_enregistree));
                        }
                    }
                });
    }
}
