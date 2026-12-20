package com.example.projetmobile;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class LivreurAdapter extends RecyclerView.Adapter<LivreurAdapter.Holder> {
    public interface Click {
        // Ouvre le formulaire du livreur sélectionné.
        void select(Livreur item);

        // Demande le changement d’état du compte sélectionné.
        void changeActive(Livreur item);
    }

    private final List<Livreur> rows = new ArrayList<>();
    private final Click click;

    // Mémorise le callback de sélection des éléments de la liste.
    public LivreurAdapter(Click click) {
        this.click = click;
    }

    // Remplace les livreurs affichés par la liste reçue de Firestore.
    public void setItems(List<Livreur> items) {
        rows.clear();
        rows.addAll(items);
        notifyDataSetChanged();
    }

    // Crée la vue utilisée pour afficher une ligne de livreur.
    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_livreur, parent, false);
        return new Holder(row);
    }

    // Affiche les informations du livreur et les commandes de gestion du compte.
    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        final Livreur livreur = rows.get(position);
        holder.nom.setText(livreur.nom);
        holder.tel.setText(livreur.telephone);
        holder.email.setText(livreur.email);
        holder.dispo.setText(livreur.disponibilite);
        holder.accountState.setText(livreur.active
                ? R.string.ui_compte_active : R.string.ui_compte_desactive);
        holder.accountButton.setText(livreur.active
                ? R.string.ui_desactiver_compte : R.string.ui_activer_compte);
        holder.accountButton.setOnClickListener(new View.OnClickListener() {
            // Demande l’activation ou la désactivation du compte livreur.
            @Override
            public void onClick(View view) {
                click.changeActive(livreur);
            }
        });

        holder.tel.setOnClickListener(new View.OnClickListener() {
            // Lance un appel au numéro du livreur.
            @Override
            public void onClick(View view) {
                ((BaseActivity) view.getContext()).appeler(livreur.telephone);
            }
        });

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            // Transmet le livreur choisi à l’écran appelant.
            @Override
            public void onClick(View view) {
                click.select(livreur);
            }
        });
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView nom;
        TextView tel;
        TextView email;
        TextView dispo;
        TextView accountState;
        Button accountButton;

        Holder(View view) {
            super(view);
            nom = view.findViewById(R.id.row_nom);
            tel = view.findViewById(R.id.row_tel);
            email = view.findViewById(R.id.row_email);
            dispo = view.findViewById(R.id.row_disponibilite);
            accountState = view.findViewById(R.id.row_compte_etat);
            accountButton = view.findViewById(R.id.row_compte_action);
        }
    }
}
