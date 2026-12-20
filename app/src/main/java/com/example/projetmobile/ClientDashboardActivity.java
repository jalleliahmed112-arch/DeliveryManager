package com.example.projetmobile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class ClientDashboardActivity extends BaseActivity {
    // Initialise l’accueil et les actions du client.
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_client_dashboard);

        Button createOrder = findViewById(R.id.client_dashboard_creer);
        createOrder.setOnClickListener(new View.OnClickListener() {
            // Ouvre la création de commande client après le clic.
            @Override
            public void onClick(View view) {
                startActivity(new Intent(
                        ClientDashboardActivity.this, NouvelleCommandeClientActivity.class));
            }
        });

        Button myOrders = findViewById(R.id.client_dashboard_commandes);
        myOrders.setOnClickListener(new View.OnClickListener() {
            // Ouvre les commandes du client après le clic.
            @Override
            public void onClick(View view) {
                startActivity(new Intent(
                        ClientDashboardActivity.this, CommandesClientActivity.class));
            }
        });

        Button logout = findViewById(R.id.client_dashboard_logout);
        logout.setOnClickListener(new View.OnClickListener() {
            // Ferme la session Firebase en cours.
            @Override
            public void onClick(View view) {
                seDeconnecter();
            }
        });

        auth.loadCurrentProfile(new AuthRepository.ProfileResult() {
            // Vérifie que le profil correspond à un client actif.
            @Override
            public void done(Utilisateur profile, Exception error) {
                if (error != null || profile == null || !"client".equals(profile.role)) {
                    seDeconnecter();
                    return;
                }

                ((TextView) findViewById(R.id.client_dashboard_nom))
                        .setText(profile.nomComplet);
                ((TextView) findViewById(R.id.client_dashboard_email))
                        .setText(getString(R.string.ui_adresse_email, profile.email));
                ((TextView) findViewById(R.id.client_dashboard_telephone))
                        .setText(getString(R.string.ui_telephone_profil, profile.telephone));
                ((TextView) findViewById(R.id.client_dashboard_adresse))
                        .setText(getString(R.string.ui_adresse_profil, profile.adresse));
            }
        });
    }
}
