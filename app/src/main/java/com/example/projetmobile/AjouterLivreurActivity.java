package com.example.projetmobile;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.google.firebase.firestore.ListenerRegistration;

import java.util.List;
import java.util.Locale;

public class AjouterLivreurActivity extends BaseActivity {
    private String id = "";
    private Livreur current;
    private ListenerRegistration listener;
    private EditText nom;
    private EditText tel;
    private EditText email;

    // Initialise le formulaire de livreur.
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_ajouter_livreur);

        nom = findViewById(R.id.livreur_nom);
        tel = findViewById(R.id.livreur_telephone);
        email = findViewById(R.id.livreur_email);
        id = getIntent().getStringExtra("id");
        if (id == null) {
            id = "";
        }

        Button saveButton = findViewById(R.id.livreur_enregistrer);
        saveButton.setOnClickListener(new View.OnClickListener() {
            // Enregistre les informations du formulaire de livreur.
            @Override
            public void onClick(View view) {
                save();
            }
        });

        Button deleteButton = findViewById(R.id.livreur_supprimer);
        if (!id.isEmpty()) {
            TextView title = findViewById(R.id.livreur_form_titre);
            title.setText(R.string.ui_edit_courier);
            deleteButton.setVisibility(View.VISIBLE);
            deleteButton.setOnClickListener(new View.OnClickListener() {
                // Demande confirmation avant de supprimer le livreur.
                @Override
                public void onClick(View view) {
                    confirmation(
                            "Supprimer le livreur",
                            "Le profil sera retiré et son accès à l'application sera bloqué.",
                            new Runnable() {
                                // Supprime le livreur après confirmation de l’administrateur.
                                @Override
                                public void run() {
                                    data.deleteLivreur(
                                            AjouterLivreurActivity.this.id,
                                            new FirestoreRepository.Result() {
                                                // Affiche le résultat de suppression du livreur.
                                                @Override
                                                public void done(Exception error) {
                                                    if (error != null) {
                                                        failure(error);
                                                    } else {
                                                        toast("Livreur supprimé.");
                                                        finish();
                                                    }
                                                }
                                            });
                                }
                            });
                }
            });

            listener = data.listenLivreurs(new FirestoreRepository.LivreursResult() {
                // Charge les livreurs existants pour leur modification.
                @Override
                public void done(List<Livreur> items, Exception error) {
                    if (error != null) {
                        failure(error);
                        return;
                    }

                    for (int i = 0; i < items.size(); i++) {
                        Livreur livreur = items.get(i);
                        if (livreur.id.equals(AjouterLivreurActivity.this.id)) {
                            current = livreur;
                            nom.setText(livreur.nom);
                            tel.setText(livreur.telephone);
                            email.setText(livreur.email);
                            email.setEnabled(false);
                            break;
                        }
                    }
                }
            });
        }
    }

    // Crée ou modifie le profil du livreur depuis le formulaire.
    private void save() {
        String name = nom.getText().toString().trim();
        String phone = tel.getText().toString().trim();
        String emailAddress = email.getText().toString().trim().toLowerCase(Locale.ROOT);
        if (name.isEmpty() || phone.isEmpty() || emailAddress.isEmpty()) {
            toast(getString(R.string.ui_saisir_tous_champs));
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(emailAddress).matches()) {
            toast(getString(R.string.ui_email_obligatoire));
            return;
        }

        if (current == null) {
            auth.createLivreurForAdmin(name, phone, emailAddress,
                    new FirestoreRepository.Result() {
                        // Affiche le résultat de création du compte livreur.
                        @Override
                        public void done(Exception error) {
                            if (error != null) {
                                failure(error);
                            } else {
                                toast(getString(R.string.ui_compte_livreur_cree));
                                finish();
                            }
                        }
                    });
            return;
        }

        current.nom = name;
        current.telephone = phone;
        data.saveLivreur(current, new FirestoreRepository.Result() {
            // Affiche le résultat de la sauvegarde du profil livreur.
            @Override
            public void done(Exception error) {
                if (error != null) {
                    failure(error);
                } else {
                    toast("Livreur enregistré dans Firestore.");
                    finish();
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
