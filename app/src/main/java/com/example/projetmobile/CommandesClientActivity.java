package com.example.projetmobile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.List;

public class CommandesClientActivity extends BaseActivity {
    private ListenerRegistration listener;
    private CommandeAdapter adapter;

    // Initialise la liste des commandes du client.
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_client_orders);

        adapter = new CommandeAdapter(new CommandeAdapter.Click() {
            // Ouvre le détail de la commande sélectionnée.
            @Override
            public void select(Commande commande) {
                Intent intent = new Intent(
                        CommandesClientActivity.this, DetailCommandeClientActivity.class);
                intent.putExtra("id", commande.id);
                startActivity(intent);
            }
        });
        RecyclerView list = findViewById(R.id.client_orders_liste);
        list.setAdapter(adapter);

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            seDeconnecter();
            return;
        }

        listener = data.listenCommandesClient(user.getUid(),
                new FirestoreRepository.CommandesResult() {
                    // Affiche les commandes du client connecté.
                    @Override
                    public void done(List<Commande> items, Exception error) {
                        if (error != null) {
                            TextView errorView = findViewById(R.id.client_orders_erreur);
                            errorView.setText(error.getMessage());
                            return;
                        }
                        adapter.setItems(items);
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
