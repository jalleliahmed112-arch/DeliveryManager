package com.example.projetmobile;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

public class DetailCommandeLivreurActivity extends BaseActivity {
    private String orderId;
    private Commande order;
    private ListenerRegistration listener;
    private Spinner stateSpinner;
    private List<String> availableStates = new ArrayList<>();
    private Button updateButton;

    // Initialise le détail de commande du livreur.
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_livreur_order_detail);
        orderId = getIntent().getStringExtra("id");

        stateSpinner = findViewById(R.id.livreur_detail_etat);
        updateButton = findViewById(R.id.livreur_detail_actualiser);

        Button mapsButton = findViewById(R.id.livreur_detail_maps);
        mapsButton.setOnClickListener(new View.OnClickListener() {
            // Ouvre l’adresse de livraison dans une application de cartes.
            @Override
            public void onClick(View view) {
                ouvrirCarte();
            }
        });

        updateButton.setOnClickListener(new View.OnClickListener() {
            // Enregistre l’état choisi par le livreur.
            @Override
            public void onClick(View view) {
                mettreAJour();
            }
        });

        if (orderId == null || auth.getCurrentUser() == null) {
            seDeconnecter();
            return;
        }

        listener = data.listenCommande(orderId, new FirestoreRepository.CommandeResult() {
            // Actualise le détail de commande du livreur.
            @Override
            public void done(@Nullable Commande item, Exception error) {
                if (error != null) {
                    failure(error);
                    return;
                }
                if (item == null) {
                    toast("Cette commande ne vous est pas affectée.");
                    finish();
                    return;
                }

                order = item;
                afficher();
            }
        });
    }

    // Affiche la commande affectée au livreur.
    private void afficher() {
        ((TextView) findViewById(R.id.livreur_detail_reference))
                .setText(getString(R.string.ui_reference_commande, order.reference));
        ((TextView) findViewById(R.id.livreur_detail_state))
                .setText(getString(R.string.ui_etat_commande, order.etat));
        ((TextView) findViewById(R.id.livreur_detail_client))
                .setText(getString(R.string.ui_nom_client_label, order.nomClient));

        TextView phone = findViewById(R.id.livreur_detail_telephone);
        phone.setText(getString(R.string.ui_customer_phone, order.telephoneClient));
        phone.setOnClickListener(new View.OnClickListener() {
            // Lance un appel au numéro affiché.
            @Override
            public void onClick(View view) {
                appeler(order.telephoneClient);
            }
        });

        ((TextView) findViewById(R.id.livreur_detail_address))
                .setText(getString(R.string.ui_adresse_label, order.adresse));
        ((TextView) findViewById(R.id.livreur_detail_description))
                .setText(getString(R.string.ui_description_label, order.description));

        availableStates.clear();
        if ("En préparation".equals(order.etat)) {
            availableStates.add("En cours de livraison");
        } else if ("En cours de livraison".equals(order.etat)) {
            availableStates.add("En cours de livraison");
            availableStates.add("Livrée");
        } else if ("Livrée".equals(order.etat)) {
            availableStates.add("Livrée");
        }

        if (availableStates.isEmpty()) {
            availableStates.add("Aucune mise à jour disponible");
            updateButton.setEnabled(false);
        } else {
            updateButton.setEnabled(true);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, availableStates);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        stateSpinner.setAdapter(adapter);

        if (availableStates.contains(order.etat)) {
            stateSpinner.setSelection(availableStates.indexOf(order.etat));
        }
    }

    // Enregistre l’état choisi par le livreur.
    private void mettreAJour() {
        if (order == null || availableStates.isEmpty()) {
            return;
        }

        String selectedState = availableStates.get(stateSpinner.getSelectedItemPosition());
        if (selectedState.equals(order.etat)) {
            toast("Choisissez un nouvel état de livraison.");
            return;
        }

        updateButton.setEnabled(false);
        data.updateCommandeState(order.id, selectedState, new FirestoreRepository.Result() {
            // Affiche le résultat de mise à jour de livraison.
            @Override
            public void done(Exception error) {
                if (error != null) {
                    updateButton.setEnabled(true);
                    failure(error);
                } else {
                    toast("État de livraison mis à jour.");
                }
            }
        });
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
