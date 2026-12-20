package com.example.projetmobile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.google.firebase.firestore.ListenerRegistration;

import java.util.List;

public class MainActivity extends BaseActivity {
    private ListenerRegistration commandesListener;

    // Initialise le tableau de bord administrateur.
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);

        Button commandes = findViewById(R.id.dashboard_commandes);
        Button livreurs = findViewById(R.id.dashboard_livreurs);
        Button historique = findViewById(R.id.dashboard_historique);
        Button ajouter = findViewById(R.id.dashboard_ajouter);
        Button clients = findViewById(R.id.dashboard_clients);
        Button logout = findViewById(R.id.dashboard_logout);

        commandes.setOnClickListener(new View.OnClickListener() {
            // Ouvre la liste des commandes après le clic.
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, CommandeActivity.class));
            }
        });

        livreurs.setOnClickListener(new View.OnClickListener() {
            // Ouvre la liste des livreurs après le clic.
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, LivreurActivity.class));
            }
        });

        historique.setOnClickListener(new View.OnClickListener() {
            // Ouvre l’historique des commandes après le clic.
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, HistoriqueActivity.class));
            }
        });

        ajouter.setOnClickListener(new View.OnClickListener() {
            // Ouvre le formulaire de commande après le clic.
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, AjouterCommandeActivity.class));
            }
        });

        clients.setOnClickListener(new View.OnClickListener() {
            // Ouvre la liste des clients après le clic.
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, ClientsActivity.class));
            }
        });

        logout.setOnClickListener(new View.OnClickListener() {
            // Ferme la session Firebase en cours.
            @Override
            public void onClick(View view) {
                seDeconnecter();
            }
        });

        auth.loadCurrentProfile(new AuthRepository.ProfileResult() {
            // Vérifie le rôle administrateur du profil chargé.
            @Override
            public void done(Utilisateur profile, Exception error) {
                if (error != null || profile == null || !"admin".equals(profile.role)) {
                    seDeconnecter();
                }
            }
        });

        commandesListener = data.listenCommandes(new FirestoreRepository.CommandesResult() {
            // Met à jour le compteur du tableau de bord.
            @Override
            public void done(List<Commande> items, Exception error) {
                if (error != null) {
                    View errorView = findViewById(R.id.dashboard_error);
                    errorView.setVisibility(View.VISIBLE);
                    ((TextView) errorView).setText(error.getMessage());
                    return;
                }

                int total = items.size();
                int active = 0;
                int done = 0;
                int waiting = 0;

                for (int i = 0; i < items.size(); i++) {
                    Commande commande = items.get(i);
                    if (commande.etat.equals("Livrée") || commande.etat.equals("Annulée")) {
                        done++;
                    } else {
                        active++;
                    }

                    if (commande.etat.equals("En attente")) {
                        waiting++;
                    }
                }

                ((TextView) findViewById(R.id.dashboard_total)).setText(
                        getString(R.string.ui_dashboard_count_orders, total));
                ((TextView) findViewById(R.id.dashboard_active)).setText(
                        getString(R.string.ui_dashboard_count_active, active));
                ((TextView) findViewById(R.id.dashboard_done)).setText(
                        getString(R.string.ui_dashboard_count_completed, done));
                ((TextView) findViewById(R.id.dashboard_waiting)).setText(
                        getString(R.string.ui_dashboard_count_waiting, waiting));
            }
        });
    }

    // Arrête les écouteurs Firestore liés à cet écran.
    @Override
    protected void onDestroy() {
        if (commandesListener != null) {
            commandesListener.remove();
        }
        super.onDestroy();
    }
}
