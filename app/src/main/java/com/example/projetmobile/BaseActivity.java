package com.example.projetmobile;

import android.Manifest;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public abstract class BaseActivity extends AppCompatActivity {
    protected FirestoreRepository data;
    protected AuthRepository auth;
    private String pendingPhone;
    private static final int CALL_PERMISSION_REQUEST = 72;

    // Prépare les services partagés par les autres écrans.
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        data = new FirestoreRepository();
        auth = new AuthRepository(this);
    }

    // Affiche un court message à l’écran.
    protected void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    // Affiche un message adapté à l’erreur reçue.
    protected void failure(Exception error) {
        String message;
        if (error == null) {
            message = "Une erreur est survenue.";
        } else {
            message = error.getMessage();
        }

        new AlertDialog.Builder(this).setTitle("Opération impossible")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    // Demande confirmation avant l’action choisie.
    protected void confirmation(String title, String message, Runnable yes) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Supprimer", new DialogInterface.OnClickListener() {
                    // Exécute l’action choisie après confirmation.
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        yes.run();
                    }
                })
                .show();
    }

    // Vérifie le numéro puis prépare l’appel téléphonique.
    protected void appeler(String numero) {
        if (numero == null || numero.trim().isEmpty()) {
            toast("Aucun numéro de téléphone.");
            return;
        }
        pendingPhone = numero.trim();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                == PackageManager.PERMISSION_GRANTED) {
            lancerAppel();
        } else {
            requestPermissions(new String[]{Manifest.permission.CALL_PHONE}, CALL_PERMISSION_REQUEST);
        }
    }

    // Ouvre l’écran correspondant au rôle du profil connecté.
    protected void ouvrirEspace(Utilisateur profile) {
        Intent intent;
        if ("admin".equals(profile.role)) {
            intent = new Intent(this, MainActivity.class);
        } else if ("client".equals(profile.role)) {
            intent = new Intent(this, ClientDashboardActivity.class);
        } else if ("livreur".equals(profile.role)) {
            intent = new Intent(this, LivreurDashboardActivity.class);
        } else {
            toast("Le rôle de ce compte n'est pas reconnu.");
            auth.signOut();
            return;
        }

        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    // Ferme la session et revient à l’écran de connexion.
    protected void seDeconnecter() {
        auth.signOut();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    // Lance l’appel si la permission téléphonique est accordée.
    private void lancerAppel() {
        try {
            startActivity(new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + Uri.encode(pendingPhone))));
        } catch (Exception e) {
            toast("Impossible de lancer l'appel sur cet appareil.");
        }
    }

    // Traite la réponse Android à la demande de permission d’appel.
    @Override
    public void onRequestPermissionsResult(int request, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(request, permissions, results);
        if (request == CALL_PERMISSION_REQUEST) {
            if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) {
                lancerAppel();
            } else {
                toast("L'autorisation d'appel est nécessaire pour appeler ce numéro.");
            }
        }
    }
}
