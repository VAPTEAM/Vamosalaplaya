package com.example.vamosalaplaya.feature.playas;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.vamosalaplaya.R;
import com.example.vamosalaplaya.data.model.Playa;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

// Adaptador que conecta la lista de objetos Playa con las tarjetas del RecyclerView mediante PlayaViewHolder
public class PlayaAdapter extends RecyclerView.Adapter<PlayaAdapter.PlayaViewHolder> {

    // Interfaz para notificar a la actividad cuando se pulsa una playa
    public interface OnPlayaClickListener {
        void onPlayaClick(Playa playa);
    }

    // Lista actual de playas mostrada por el RecyclerView
    private List<Playa> listaPlayas;

    // Oyente que recibe el clic sobre una tarjeta
    private final OnPlayaClickListener listener;

    // Constructor que guarda la lista inicial de playas y el listener de clic
    public PlayaAdapter(List<Playa> listaPlayas, OnPlayaClickListener listener) {
        this.listaPlayas = listaPlayas;
        this.listener = listener;
    }

    // Reemplaza la lista actual por una copia de nuevaLista y refresca el RecyclerView
    public void actualizarLista(List<Playa> nuevaLista) {
        this.listaPlayas = (nuevaLista != null) ? new ArrayList<>(nuevaLista) : new ArrayList<>();
        notifyDataSetChanged();
    }

    // Infla item_playa.xml y crea un nuevo PlayaViewHolder
    @NonNull
    @Override
    public PlayaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_playa, parent, false);
        return new PlayaViewHolder(vista);
    }

    // Rellena los datos de la playa y configura el clic en la tarjeta
    @Override
    public void onBindViewHolder(@NonNull PlayaViewHolder holder, int position) {
        Playa playa = listaPlayas.get(position);

        holder.tvNombrePlaya.setText(playa.getNombre());
        holder.tvUbicacion.setText(playa.getUbicacion());

        Glide.with(holder.itemView.getContext())
                .load(playa.getImagenResId())
                .centerCrop()
                .into(holder.ivPlaya);

        // Modificado para capturar el toque tanto en cardPlaya (clickable="true" en XML) como en itemView
        View.OnClickListener clickListener = v -> {
            if (listener != null) {
                listener.onPlayaClick(playa);
            }
        };
        if (holder.cardPlaya != null) {
            holder.cardPlaya.setOnClickListener(clickListener);
        }
        holder.itemView.setOnClickListener(clickListener);
    }

    // Devuelve el número total de elementos de la lista
    @Override
    public int getItemCount() {
        return listaPlayas != null ? listaPlayas.size() : 0;
    }

    // ViewHolder que guarda las referencias a las vistas internas de cada tarjeta
    public static class PlayaViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardPlaya;
        ImageView ivPlaya;
        TextView tvNombrePlaya, tvUbicacion;

        public PlayaViewHolder(@NonNull View itemView) {
            super(itemView);
            cardPlaya = itemView.findViewById(R.id.cardPlaya);
            ivPlaya = itemView.findViewById(R.id.ivPlaya);
            tvNombrePlaya = itemView.findViewById(R.id.tvNombrePlaya);
            tvUbicacion = itemView.findViewById(R.id.tvUbicacion);
        }
    }
}
