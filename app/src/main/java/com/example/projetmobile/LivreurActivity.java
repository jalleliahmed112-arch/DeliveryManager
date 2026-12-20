package com.example.projetmobile;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LivreurActivity extends BaseActivity {
    private final List<Livreur> all = new ArrayList<>();

    private LivreurAdapter adapter;
    private ListenerRegistration listener;
    private EditText search;

    // Initialise la liste et la recherche des livreurs.
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_livreur);

        adapter = new LivreurAdapter(new LivreurAdapter.Click() {
            // Ouvre les options du livreur sélectionné.
            @Override
            public void select(Livreur livreur) {
                Intent intent = new Intent(
                        LivreurActivity.this, AjouterLivreurActivity.class);
                intent.putExtra("id", livreur.id);
                startActivity(intent);
            }

            // Enregistre le changement d’état du compte livreur.
            @Override
            public void changeActive(final Livreur livreur) {
                final boolean active = !livreur.active;
                data.setLivreurActive(livreur, active, new FirestoreRepository.Result() {
                    // Affiche le résultat de l’activation ou de la désactivation.
                    @Override
                    public void done(Exception error) {
                        if (error != null) {
                            failure(error);
                        } else {
                            toast(active ? getString(R.string.ui_compte_active)
                                    : getString(R.string.ui_compte_desactive));
                        }
                    }
                });
            }
        });

        RecyclerView list = findViewById(R.id.livreur_liste);
        list.setAdapter(adapter);
        search = findViewById(R.id.livreur_recherche);

        findViewById(R.id.livreur_ajouter).setOnClickListener(new View.OnClickListener() {
            // Ouvre le formulaire de livreur après le clic.
            @Override
            public void onClick(View view) {
                startActivity(new Intent(LivreurActivity.this, AjouterLivreurActivity.class));
            }
        });

        search.addTextChangedListener(new TextWatcher() {
            // Ne lance aucune action avant la modification du texte.
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            // Relance le filtre quand le nom recherché change.
            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
                filtrer();
            }

            // Ne lance aucune action après la modification du texte.
            @Override
            public void afterTextChanged(Editable text) {
            }
        });

        listener = data.listenLivreurs(new FirestoreRepository.LivreursResult() {
            // Actualise la liste des livreurs.
            @Override
            public void done(List<Livreur> items, Exception error) {
                if (error != null) {
                    TextView errorView = findViewById(R.id.livreur_erreur);
                    errorView.setText(error.getMessage());
                    return;
                }

                all.clear();
                all.addAll(items);
                filtrer();
            }
        });
    }

    // Affiche les livreurs correspondant au nom recherché.
    private void filtrer() {
        String query = search.getText().toString().toLowerCase(Locale.ROOT);
        List<Livreur> filtered = new ArrayList<>();

        for (int i = 0; i < all.size(); i++) {
            Livreur livreur = all.get(i);
            if (livreur.nom.toLowerCase(Locale.ROOT).contains(query)) {
                filtered.add(livreur);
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
