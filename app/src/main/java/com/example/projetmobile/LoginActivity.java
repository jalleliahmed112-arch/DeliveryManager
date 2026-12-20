package com.example.projetmobile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;

public class LoginActivity extends BaseActivity {
    private EditText emailField;
    private EditText passwordField;
    private boolean restoringSession;

    // Initialise la vue de connexion et ses commandes.
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_login);

        emailField = findViewById(R.id.login_identifiant);
        passwordField = findViewById(R.id.login_password);

        Button loginButton = findViewById(R.id.login_button);
        loginButton.setOnClickListener(new View.OnClickListener() {
            // Lance la connexion avec les identifiants saisis.
            @Override
            public void onClick(View view) {
                seConnecter();
            }
        });

        Button clientSignup = findViewById(R.id.login_inscription_client);
        clientSignup.setOnClickListener(new View.OnClickListener() {
            // Ouvre l’inscription client après le clic.
            @Override
            public void onClick(View view) {
                startActivity(new Intent(LoginActivity.this, InscriptionClientActivity.class));
            }
        });

        Button courierSignup = findViewById(R.id.login_inscription_livreur);
        courierSignup.setOnClickListener(new View.OnClickListener() {
            // Ouvre le formulaire d’inscription du livreur.
            @Override
            public void onClick(View view) {
                startActivity(new Intent(LoginActivity.this, InscriptionLivreurActivity.class));
            }
        });
    }

    // Restaure le profil de la session Firebase déjà ouverte.
    @Override
    protected void onStart() {
        super.onStart();
        if (auth.getCurrentUser() != null && !restoringSession) {
            restoringSession = true;
            auth.loadCurrentProfile(new AuthRepository.ProfileResult() {
                // Restaure l’espace de la session existante.
                @Override
                public void done(Utilisateur profile, Exception error) {
                    restoringSession = false;
                    if (profile != null) {
                        ouvrirEspace(profile);
                    } else {
                        auth.signOut();
                        if (error != null) {
                            failure(error);
                        }
                    }
                }
            });
        }
    }

    // Vérifie les champs puis connecte le compte avec Firebase.
    private void seConnecter() {
        String email = emailField.getText().toString().trim();
        String password = passwordField.getText().toString();
        if (email.isEmpty() || password.isEmpty()) {
            toast(getString(R.string.ui_saisir_tous_champs));
            return;
        }

        auth.signIn(email, password, new AuthRepository.ProfileResult() {
            // Ouvre l’espace correspondant au profil connecté.
            @Override
            public void done(Utilisateur profile, Exception error) {
                if (error != null || profile == null) {
                    if (error != null && error.getMessage() != null
                            && error.getMessage().contains("OPERATION_NOT_ALLOWED")) {
                        failure(new IllegalStateException(
                                "Activez le fournisseur Email/Password dans Firebase Authentication."));
                    } else {
                        failure(error);
                    }
                    auth.signOut();
                    return;
                }

                ouvrirEspace(profile);
            }
        });
    }
}
