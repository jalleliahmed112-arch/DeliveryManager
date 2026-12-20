package com.example.projetmobile;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import java.util.Locale;

public class InscriptionClientActivity extends BaseActivity {
    private EditText nameField;
    private EditText phoneField;
    private EditText addressField;
    private EditText emailField;
    private EditText passwordField;
    private EditText confirmPasswordField;

    // Initialise le formulaire d’inscription du client.
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_inscription_client);

        nameField = findViewById(R.id.client_inscription_nom);
        phoneField = findViewById(R.id.client_inscription_telephone);
        addressField = findViewById(R.id.client_inscription_adresse);
        emailField = findViewById(R.id.client_inscription_email);
        passwordField = findViewById(R.id.client_inscription_password);
        confirmPasswordField = findViewById(R.id.client_inscription_confirm_password);

        Button createButton = findViewById(R.id.client_inscription_creer);
        createButton.setOnClickListener(new View.OnClickListener() {
            // Lance la création du compte depuis le formulaire.
            @Override
            public void onClick(View view) {
                creerCompte();
            }
        });
    }

    // Valide le formulaire et crée le compte client.
    private void creerCompte() {
        final String name = nameField.getText().toString().trim();
        final String phone = phoneField.getText().toString().trim();
        final String address = addressField.getText().toString().trim();
        final String email = emailField.getText().toString().trim().toLowerCase(Locale.ROOT);
        String password = passwordField.getText().toString();
        String confirmPassword = confirmPasswordField.getText().toString();

        if (name.isEmpty() || phone.isEmpty() || address.isEmpty()
                || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            toast(getString(R.string.ui_saisir_tous_champs));
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            toast(getString(R.string.ui_email_obligatoire));
            return;
        }
        if (password.length() < 6) {
            toast(getString(R.string.ui_password_minimum));
            return;
        }
        if (!password.equals(confirmPassword)) {
            toast(getString(R.string.ui_mots_de_passe_differents));
            return;
        }

        auth.registerClient(
                name, phone, address, email, password,
                new AuthRepository.ProfileResult() {
                    // Ouvre l’espace client après la création du profil.
                    @Override
                    public void done(Utilisateur profile, Exception error) {
                        if (error != null || profile == null) {
                            if (error != null) {
                                failure(error);
                            } else {
                                toast(getString(R.string.ui_inscription_impossible));
                            }
                            return;
                        }

                        toast(getString(R.string.ui_compte_cree));
                        ouvrirEspace(profile);
                    }
                });
    }
}
