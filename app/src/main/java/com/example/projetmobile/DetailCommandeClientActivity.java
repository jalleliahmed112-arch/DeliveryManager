package com.example.projetmobile;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.ListenerRegistration;

public class DetailCommandeClientActivity extends BaseActivity {
    private String orderId;
    private Commande order;
    private ListenerRegistration listener;

    // Initialise le détail de commande du client.
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_client_order_detail);

        orderId = getIntent().getStringExtra("id");
        Button mapsButton = findViewById(R.id.client_detail_maps);
        mapsButton.setOnClickListener(new View.OnClickListener() {
            // Demande l’ouverture de l’adresse de livraison.
            @Override
            public void onClick(View view) {
                ouvrirCarte();
            }
        });

        FirebaseUser user = auth.getCurrentUser();
        if (user == null || orderId == null) {
            seDeconnecter();
            return;
        }

        listener = data.listenCommande(orderId, new FirestoreRepository.CommandeResult() {
            // Actualise le détail suivi par le client.
            @Override
            public void done(@Nullable Commande item, Exception error) {
                if (error != null) {
                    failure(error);
                    return;
                }
                if (item == null) {
                    toast("Cette commande n'est pas disponible.");
                    finish();
                    return;
                }
                order = item;
                afficher();
            }
        });
    }

    // Affiche les informations de commande dans l’espace client.
    private void afficher() {
        ((TextView) findViewById(R.id.client_detail_reference))
                .setText(getString(R.string.ui_reference_commande, order.reference));
        ((TextView) findViewById(R.id.client_detail_state))
                .setText(getString(R.string.ui_etat_commande, order.etat));
        ((TextView) findViewById(R.id.client_detail_address))
                .setText(getString(R.string.ui_adresse_label, order.adresse));
        ((TextView) findViewById(R.id.client_detail_description))
                .setText(getString(R.string.ui_description_label, order.description));

        TextView courierName = findViewById(R.id.client_detail_courier);
        TextView courierPhone = findViewById(R.id.client_detail_courier_phone);
        if (order.livreurId == null || order.livreurId.isEmpty()) {
            courierName.setText(getString(R.string.ui_attente_affectation));
            courierPhone.setText("");
            courierPhone.setOnClickListener(null);
        } else {
            courierName.setText(getString(R.string.ui_livreur_label, order.livreurNom));
            courierPhone.setText(getString(
                    R.string.ui_livreur_telephone, order.livreurTelephone));
            courierPhone.setOnClickListener(new View.OnClickListener() {
                // Lance un appel au numéro du livreur.
                @Override
                public void onClick(View view) {
                    appeler(order.livreurTelephone);
                }
            });
        }
    }

    // Ouvre l’adresse de livraison dans une application de cartes.
    private void ouvrirCarte() {
        if (order == null) {
            return;
        }
        String mapUri = "geo:0,0?q=" + Uri.encode(order.adresse);
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(mapUri)));
        } catch (Exception error) {
            toast("Aucune application de cartographie disponible.");
        }
    }

    // Arrête les écouteurs Firestore liés à cet écran.
    @Override
    protected void onDestroy() {
        if (listener != null) {
            listener.remove();
        }
        super.onDestroy();
    }
}
