package com.example.projetmobile;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class CommandeAdapter extends RecyclerView.Adapter<CommandeAdapter.Holder> {
    public interface Click {
        void select(Commande item);
    }

    private final List<Commande> rows = new ArrayList<>();
    private final Click click;

    // Mémorise le callback de sélection des éléments de la liste.
    public CommandeAdapter(Click click) {
        this.click = click;
    }

    public void setItems(List<Commande> items) {
        rows.clear();
        rows.addAll(items);
        notifyDataSetChanged();
    }

    // Crée la vue utilisée pour afficher une ligne de commande.
    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.row_commande, parent, false));
    }

    // Remplit la ligne avec les données de la commande.
    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        final Commande c = rows.get(position);
        h.nom.setText(c.nomClient);
        h.ref.setText(h.itemView.getContext().getString(
                R.string.ui_row_order, c.reference, c.adresse, c.date));
        h.etat.setText(c.etat);
        h.itemView.setOnClickListener(new View.OnClickListener() {
            // Transmet la commande choisie à l’écran appelant.
            @Override
            public void onClick(View view) {
                click.select(c);
            }
        });
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }
    static class Holder extends RecyclerView.ViewHolder {
        TextView nom, ref, etat;
        Holder(View v) {
            super(v);
            nom = v.findViewById(R.id.row_nom);
            ref = v.findViewById(R.id.row_ref);
            etat = v.findViewById(R.id.row_etat);
        }
    }
}
