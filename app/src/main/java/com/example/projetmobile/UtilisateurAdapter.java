package com.example.projetmobile;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class UtilisateurAdapter extends RecyclerView.Adapter<UtilisateurAdapter.Holder> {
    private final List<Utilisateur> users = new ArrayList<>();

    public void setItems(List<Utilisateur> items) {
        users.clear();
        users.addAll(items);
        notifyDataSetChanged();
    }

    // Crée la vue utilisée pour afficher une ligne de client.
    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_client, parent, false);
        return new Holder(row);
    }

    // Remplit la ligne avec les données du profil utilisateur.
    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Utilisateur user = users.get(position);
        holder.name.setText(user.nomComplet);
        holder.email.setText(user.email);
        holder.phone.setText(user.telephone);
        holder.address.setText(user.adresse);
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView name;
        TextView email;
        TextView phone;
        TextView address;

        Holder(View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.client_row_nom);
            email = itemView.findViewById(R.id.client_row_email);
            phone = itemView.findViewById(R.id.client_row_phone);
            address = itemView.findViewById(R.id.client_row_address);
        }
    }
}
