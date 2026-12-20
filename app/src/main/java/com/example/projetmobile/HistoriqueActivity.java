package com.example.projetmobile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

public class HistoriqueActivity extends BaseActivity {
    private ListenerRegistration listener;

    // Initialise l’historique des commandes.
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_historique);

        final CommandeAdapter adapter = new CommandeAdapter(new CommandeAdapter.Click() {
            // Ouvre le détail de la commande sélectionnée.
            @Override
            public void select(Commande commande) {
                Intent intent = new Intent(
                        HistoriqueActivity.this, DetailCommandeActivity.class);
                intent.putExtra("id", commande.id);
                startActivity(intent);
            }
        });

        RecyclerView list = findViewById(R.id.historique_liste);
        list.setAdapter(adapter);

        listener = data.listenCommandes(new FirestoreRepository.CommandesResult() {
            // Affiche les commandes terminées dans l’historique.
            @Override
            public void done(List<Commande> items, Exception error) {
                if (error != null) {
                    TextView errorView = findViewById(R.id.historique_erreur);
                    errorView.setText(error.getMessage());
                    return;
                }

                List<Commande> finished = new ArrayList<>();
                for (int i = 0; i < items.size(); i++) {
                    Commande commande = items.get(i);
                    if (commande.etat.equals("Livrée") || commande.etat.equals("Annulée")) {
                        finished.add(commande);
                    }
                }
                adapter.setItems(finished);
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
