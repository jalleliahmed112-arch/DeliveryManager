package com.example.projetmobile;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CommandeActivity extends BaseActivity {
    private final List<Commande> toutes = new ArrayList<>();

    private CommandeAdapter adapter;
    private ListenerRegistration listener;
    private EditText recherche;

    // Initialise la liste et la recherche des commandes.
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_commande);

        adapter = new CommandeAdapter(new CommandeAdapter.Click() {
            // Ouvre le détail de la commande sélectionnée.
            @Override
            public void select(Commande commande) {
                Intent intent = new Intent(CommandeActivity.this, DetailCommandeActivity.class);
                intent.putExtra("id", commande.id);
                startActivity(intent);
            }
        });

        RecyclerView list = findViewById(R.id.commande_liste);
        list.setAdapter(adapter);
        recherche = findViewById(R.id.commande_recherche);

        Button addButton = findViewById(R.id.commande_ajouter);
        addButton.setOnClickListener(new View.OnClickListener() {
            // Ouvre le formulaire de commande après le clic.
            @Override
            public void onClick(View view) {
                startActivity(new Intent(CommandeActivity.this, AjouterCommandeActivity.class));
            }
        });

        recherche.addTextChangedListener(new TextWatcher() {
            // Ne lance aucune action avant la modification du texte.
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            // Relance la recherche quand le texte change.
            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
                filtrer();
            }

            // Ne lance aucune action après la modification du texte.
            @Override
            public void afterTextChanged(Editable text) {
            }
        });

        listener = data.listenCommandes(new FirestoreRepository.CommandesResult() {
            // Actualise les commandes et applique le filtre.
            @Override
            public void done(List<Commande> items, Exception error) {
                if (error != null) {
                    TextView errorView = findViewById(R.id.commande_erreur);
                    errorView.setText(error.getMessage());
                    return;
                }

                toutes.clear();
                toutes.addAll(items);
                filtrer();
            }
        });
    }

    // Affiche les commandes correspondant au texte recherché.
    private void filtrer() {
        String query = recherche.getText().toString().trim().toLowerCase(Locale.ROOT);
        List<Commande> filtered = new ArrayList<>();

        for (int i = 0; i < toutes.size(); i++) {
            Commande commande = toutes.get(i);
            if (commande.reference.toLowerCase(Locale.ROOT).contains(query)
                    || commande.nomClient.toLowerCase(Locale.ROOT).contains(query)) {
                filtered.add(commande);
            }
        }

        adapter.setItems(filtered);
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
