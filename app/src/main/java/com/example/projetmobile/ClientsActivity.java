package com.example.projetmobile;

import android.os.Bundle;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.ListenerRegistration;

import java.util.List;

public class ClientsActivity extends BaseActivity {
    private ListenerRegistration listener;
    private UtilisateurAdapter adapter;

    // Initialise la liste des clients.
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_clients);

        adapter = new UtilisateurAdapter();
        RecyclerView list = findViewById(R.id.clients_liste);
        list.setAdapter(adapter);

        listener = data.listenClients(new FirestoreRepository.ClientsResult() {
            // Affiche les profils clients récupérés depuis Firestore.
            @Override
            public void done(List<Utilisateur> items, Exception error) {
                if (error != null) {
                    TextView errorView = findViewById(R.id.clients_erreur);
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
