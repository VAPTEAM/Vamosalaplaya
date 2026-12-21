package com.example.vamosalaplaya.data.repository;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

public class FavoritosManager {

    private static final String PREFS_NAME = "vamos_a_la_playa_prefs";
    private static final String KEY_FAVORITOS = "ids_playas_favoritas";

    private final SharedPreferences prefs;

    public FavoritosManager(Context context) {
        Context appContext = context.getApplicationContext();
        this.prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public Set<String> obtenerIdsFavoritos() {
        Set<String> guardados = prefs.getStringSet(KEY_FAVORITOS, null);
        return guardados != null ? new HashSet<>(guardados) : new HashSet<>();
    }

    public boolean esFavorita(String idPlaya) {
        if (idPlaya == null) return false;
        return obtenerIdsFavoritos().contains(idPlaya);
    }

    public void establecerFavorita(String idPlaya, boolean favorita) {
        if (idPlaya == null) return;
        Set<String> actualizados = obtenerIdsFavoritos();
        if (favorita) {
            actualizados.add(idPlaya);
        } else {
            actualizados.remove(idPlaya);
        }
        prefs.edit().putStringSet(KEY_FAVORITOS, actualizados).apply();
    }

    public boolean alternarFavorita(String idPlaya) {
        boolean nuevoEstado = !esFavorita(idPlaya);
        establecerFavorita(idPlaya, nuevoEstado);
        return nuevoEstado;
    }
}
