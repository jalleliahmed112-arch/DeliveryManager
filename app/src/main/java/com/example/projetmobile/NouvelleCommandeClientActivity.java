package com.example.projetmobile;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseUser;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NouvelleCommandeClientActivity extends BaseActivity {
    private EditText addressField;
    private EditText descriptionField;
    private Utilisateur clientProfile;

    // Initialise le formulaire de commande du client.
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_client_create_order);

        addressField = findViewById(R.id.client_order_adresse);
        descriptionField = findViewById(R.id.client_order_description);

        Button saveButton = findViewById(R.id.client_order_enregistrer);
        saveButton.setOnClickListener(new View.OnClickListener() {
            // Ferme la session Firebase en cours.
            @Override
            public void onClick(View view) {
                enregistrer();
            }
        });

        auth.loadCurrentProfile(new AuthRepository.ProfileResult() {
            // Vérifie que le compte peut créer une commande client.
            @Override
            public void done(Utilisateur profile, Exception error) {
                if (error != null || profile == null || !"client".equals(profile.role)) {
                    seDeconnecter();
                    return;
                }

                clientProfile = profile;
                ((TextView) findViewById(R.id.client_order_nom))
                        .setText(profile.nomComplet);
                ((TextView) findViewById(R.id.client_order_telephone))
                        .setText(profile.telephone);
                addressField.setText(profile.adresse);
            }
        });
    }

    // Crée une commande depuis les informations saisies par le client.
    private void enregistrer() {
        if (clientProfile == null || auth.getCurrentUser() == null) {
            toast(getString(R.string.ui_compte_invalide));
            return;
        }

        String address = addressField.getText().toString().trim();
        String description = descriptionField.getText().toString().trim();
        if (address.isEmpty() || description.isEmpty()) {
            toast(getString(R.string.ui_saisir_tous_champs));
            return;
        }

        FirebaseUser user = auth.getCurrentUser();
        Commande order = new Commande();
        order.reference = Commande.nouvelleReference();
        order.nomClient = clientProfile.nomComplet;
        order.telephoneClient = clientProfile.telephone;
        order.adresse = address;
        order.description = description;
        order.date = new SimpleDateFormat(
                "yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
        order.etat = "En attente";
        order.clientUid = user.getUid();
        order.livreurId = "";
        order.livreurNom = "";
        order.livreurTelephone = "";

        data.saveCommande(order, new FirestoreRepository.Result() {
            // Affiche le résultat de la création de commande client.
            @Override
            public void done(Exception error) {
                if (error != null) {
                    failure(error);
                } else {
                    toast("Commande enregistrée.");
                    finish();
                }
            }
        });
    }
}
