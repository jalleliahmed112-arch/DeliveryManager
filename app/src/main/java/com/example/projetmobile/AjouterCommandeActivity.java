package com.example.projetmobile;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import com.google.firebase.firestore.ListenerRegistration;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AjouterCommandeActivity extends BaseActivity {
    private final List<Livreur> livreurs = new ArrayList<>();

    private String editId = "";
    private Commande editing;
    private ListenerRegistration commandesListener;
    private ListenerRegistration livreursListener;
    private EditText nom;
    private EditText tel;
    private EditText adresse;
    private EditText description;
    private Spinner choixLivreur;

    // Initialise le formulaire de commande.
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_ajouter_commande);
        // initialisation des vues
        nom = findViewById(R.id.commande_nom);
        tel = findViewById(R.id.commande_telephone);
        adresse = findViewById(R.id.commande_adresse);
        description = findViewById(R.id.commande_description);
        choixLivreur = findViewById(R.id.commande_livreur);

        editId = getIntent().getStringExtra("id");
        if (editId == null) {
            editId = "";
        }

        if (!editId.isEmpty()) {
            TextView title = findViewById(R.id.commande_form_titre);
            title.setText(R.string.ui_modifier_la_commande);
        }

        Button saveButton = findViewById(R.id.commande_enregistrer);
        saveButton.setOnClickListener(new View.OnClickListener() {
            // Enregistre les informations du formulaire de commande.
            @Override
            public void onClick(View view) {
                enregistrer();
            }
        });

        livreursListener = data.listenLivreurs(new FirestoreRepository.LivreursResult() {
            // Charge les livreurs disponibles pour affectation.
            @Override
            public void done(List<Livreur> items, Exception error) {
                if (error != null) {
                    failure(error);
                    return;
                }

                livreurs.clear();
                for (int i = 0; i < items.size(); i++) {
                    Livreur livreur = items.get(i);
                    if (livreur.uid != null && !livreur.uid.isEmpty() && livreur.active) {
                        livreurs.add(livreur);
                    }
                }

                List<String> names = new ArrayList<>();
                if (livreurs.isEmpty()) {
                    names.add(getString(R.string.ui_no_courier_available));
                } else {
                    for (int i = 0; i < livreurs.size(); i++) {
                        Livreur livreur = livreurs.get(i);
                        names.add(livreur.nom + " — " + livreur.disponibilite);
                    }
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        AjouterCommandeActivity.this,
                        android.R.layout.simple_spinner_item,
                        names);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                choixLivreur.setAdapter(adapter);

                if (editing != null) {
                    selectLivreur(editing.livreurId);
                }
            }
        });

        if (!editId.isEmpty()) {
            commandesListener = data.listenCommandes(new FirestoreRepository.CommandesResult() {
                // Vérifie la référence avant d’enregistrer la commande.
                @Override
                public void done(List<Commande> items, Exception error) {
                    if (error != null) {
                        failure(error);
                        return;
                    }

                    for (int i = 0; i < items.size(); i++) {
                        Commande commande = items.get(i);
                        if (commande.id.equals(editId)) {
                            editing = commande;
                            nom.setText(commande.nomClient);
                            tel.setText(commande.telephoneClient);
                            adresse.setText(commande.adresse);
                            description.setText(commande.description);
                            selectLivreur(commande.livreurId);
                            break;
                        }
                    }
                }
            });
        }
    }

    // Associe au formulaire le livreur choisi dans la liste.
    private void selectLivreur(String id) {
        for (int i = 0; i < livreurs.size(); i++) {
            if (livreurs.get(i).id.equals(id)) {
                choixLivreur.setSelection(i);
                break;
            }
        }
    }

    // Crée ou modifie une commande depuis le formulaire.
    private void enregistrer() {
        if (nom.getText().toString().trim().isEmpty()
                || tel.getText().toString().trim().isEmpty()
                || adresse.getText().toString().trim().isEmpty()
                || description.getText().toString().trim().isEmpty()) {
            toast("Veuillez remplir tous les champs.");
            return;
        }

        if (livreurs.isEmpty()) {
            toast("Ajoutez d'abord un livreur avant d'affecter une commande.");
            return;
        }

        Livreur livreur = livreurs.get(choixLivreur.getSelectedItemPosition());
        Commande commande;
        if (editing == null) {
            commande = new Commande();
            commande.reference = Commande.nouvelleReference();
            commande.etat = "En attente";
            commande.date = new SimpleDateFormat(
                    "yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
        } else {
            commande = editing;
        }

        commande.nomClient = nom.getText().toString().trim();
        commande.telephoneClient = tel.getText().toString().trim();
        commande.adresse = adresse.getText().toString().trim();
        commande.description = description.getText().toString().trim();
        commande.livreurId = livreur.id;
        commande.livreurNom = livreur.nom;
        commande.livreurTelephone = livreur.telephone;

        data.saveCommande(commande, new FirestoreRepository.Result() {
            // Affiche le résultat d’enregistrement de la commande.
            @Override
            public void done(Exception error) {
                if (error != null) {
                    failure(error);
                } else {
                    toast("Commande enregistrée dans Firestore.");
                    finish();
                }
            }
        });
    }

    // Arrête les écouteurs Firestore liés à cet écran.
    @Override
    protected void onDestroy() {
        if (commandesListener != null) {
            commandesListener.remove();
        }
        if (livreursListener != null) {
            livreursListener.remove();
        }
        super.onDestroy();
    }
}
