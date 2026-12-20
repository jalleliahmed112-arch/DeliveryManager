package com.example.projetmobile;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import com.google.firebase.firestore.ListenerRegistration;

import java.util.Arrays;
import java.util.List;

public class DetailCommandeActivity extends BaseActivity {
    private static final List<String> ETATS = Arrays.asList(
            "En attente",
            "En préparation",
            "En cours de livraison",
            "Livrée",
            "Annulée");

    private String id;
    private Commande commande;
    private ListenerRegistration listener;
    private Spinner etat;

    // Initialise le détail de commande pour l’administrateur.
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_detail_commande);
        id = getIntent().getStringExtra("id");

        etat = findViewById(R.id.detail_etat);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, ETATS);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        etat.setAdapter(adapter);

        Button mapsButton = findViewById(R.id.detail_maps);
        mapsButton.setOnClickListener(new View.OnClickListener() {
            // Ouvre l’adresse de livraison dans une application de cartes.
            @Override
            public void onClick(View view) {
                ouvrirCarte();
            }
        });

        Button updateButton = findViewById(R.id.detail_actualiser);
        updateButton.setOnClickListener(new View.OnClickListener() {
            // Enregistre le nouvel état de la commande.
            @Override
            public void onClick(View view) {
                mettreAJour();
            }
        });

        Button editButton = findViewById(R.id.detail_modifier);
        editButton.setOnClickListener(new View.OnClickListener() {
            // Ouvre le formulaire de commande après le clic.
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(
                        DetailCommandeActivity.this, AjouterCommandeActivity.class);
                intent.putExtra("id", id);
                startActivity(intent);
            }
        });

        Button deleteButton = findViewById(R.id.detail_supprimer);
        deleteButton.setOnClickListener(new View.OnClickListener() {
            // Demande confirmation avant de supprimer la commande.
            @Override
            public void onClick(View view) {
                confirmation(
                        "Supprimer la commande",
                        "Cette suppression est définitive.",
                        new Runnable() {
                            // Supprime la commande après confirmation de l’administrateur.
                            @Override
                            public void run() {
                                data.deleteCommande(id, new FirestoreRepository.Result() {
                                    // Affiche le résultat de suppression de commande.
                                    @Override
                                    public void done(Exception error) {
                                        if (error != null) {
                                            failure(error);
                                        } else {
                                            toast("Commande supprimée.");
                                            finish();
                                        }
                                    }
                                });
                            }
                        });
            }
        });

        listener = data.listenCommandes(new FirestoreRepository.CommandesResult() {
            // Récupère la commande sélectionnée et affiche son détail.
            @Override
            public void done(List<Commande> items, Exception error) {
                if (error != null) {
                    failure(error);
                    return;
                }

                for (int i = 0; i < items.size(); i++) {
                    Commande current = items.get(i);
                    if (current.id.equals(id)) {
                        commande = current;
                        afficher();
                        return;
                    }
                }

                if (commande == null) {
                    toast("Cette commande n'existe plus.");
                }
            }
        });
    }

    // Affiche les informations de la commande sélectionnée.
    private void afficher() {
        ((TextView) findViewById(R.id.detail_titre)).setText(
                getString(R.string.ui_order_detail_title, commande.reference));
        ((TextView) findViewById(R.id.detail_reference)).setText(
                getString(R.string.ui_order_reference, commande.reference));
        ((TextView) findViewById(R.id.detail_nom)).setText(
                getString(R.string.ui_customer_name, commande.nomClient));

        TextView phone = findViewById(R.id.detail_telephone);
        phone.setText(getString(R.string.ui_customer_phone, commande.telephoneClient));
        phone.setOnClickListener(new View.OnClickListener() {
            // Lance un appel au numéro affiché.
            @Override
            public void onClick(View view) {
                appeler(commande.telephoneClient);
            }
        });

        ((TextView) findViewById(R.id.detail_adresse)).setText(
                getString(R.string.ui_delivery_address, commande.adresse));
        ((TextView) findViewById(R.id.detail_description)).setText(
                getString(R.string.ui_order_description, commande.description));
        ((TextView) findViewById(R.id.detail_livreur)).setText(
                getString(R.string.ui_assigned_courier, commande.livreurNom));
        ((TextView) findViewById(R.id.detail_date)).setText(
                getString(R.string.ui_order_date, commande.date));

        int position = ETATS.indexOf(commande.etat);
        if (position >= 0) {
            etat.setSelection(position);
        }
    }

    // Ouvre l’adresse de livraison dans une application de cartes.
    private void ouvrirCarte() {
        if (commande == null) {
            return;
        }

        String uri = "geo:0,0?q=" + Uri.encode(commande.adresse);
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(uri)));
        } catch (Exception e) {
            toast("Aucune application de cartographie disponible.");
        }
    }

    // Enregistre les modifications de la commande.
    private void mettreAJour() {
        if (commande == null) {
            return;
        }

        commande.etat = ETATS.get(etat.getSelectedItemPosition());
        data.saveCommande(commande, new FirestoreRepository.Result() {
            // Affiche le résultat de mise à jour de commande.
            @Override
            public void done(Exception error) {
                if (error != null) {
                    failure(error);
                } else {
                    toast("État actualisé dans Firestore.");
                }
            }
        });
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
