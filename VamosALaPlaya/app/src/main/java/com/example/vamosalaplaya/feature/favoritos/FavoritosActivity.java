package com.example.vamosalaplaya.feature.favoritos;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vamosalaplaya.R;
import com.example.vamosalaplaya.core.network.SupabaseHelper;
import com.example.vamosalaplaya.data.model.Playa;
import com.example.vamosalaplaya.data.repository.FavoritosManager;
import com.example.vamosalaplaya.feature.playas.DetallePlayaActivity;
import com.example.vamosalaplaya.feature.playas.PlayaAdapter;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class FavoritosActivity extends AppCompatActivity {

    private static final String TAG = "FavoritosActivity";

    private RecyclerView rvFavoritos;
    private TextView tvFavoritosVacio;
    private PlayaAdapter adaptador;
    private FavoritosManager favoritosManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favoritos);

        favoritosManager = new FavoritosManager(this);
        rvFavoritos = findViewById(R.id.rvFavoritos);
        tvFavoritosVacio = findViewById(R.id.tvFavoritosVacio);

        if (rvFavoritos != null) {
            rvFavoritos.setLayoutManager(new LinearLayoutManager(this));
            adaptador = new PlayaAdapter(new ArrayList<>(), this::abrirDetallePlaya);
            rvFavoritos.setAdapter(adaptador);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarPlayasFavoritas();
    }

    private void abrirDetallePlaya(Playa playa) {
        if (playa == null) return;
        Intent intent = new Intent(this, DetallePlayaActivity.class);
        intent.putExtra(DetallePlayaActivity.EXTRA_ID, playa.getId());
        intent.putExtra(DetallePlayaActivity.EXTRA_NOMBRE, playa.getNombre());
        intent.putExtra(DetallePlayaActivity.EXTRA_UBICACION, playa.getUbicacion());
        intent.putExtra(DetallePlayaActivity.EXTRA_IMAGEN_RES, playa.getImagenResId());
        intent.putExtra(DetallePlayaActivity.EXTRA_BANDERA, playa.getEstadoBandera());
        intent.putExtra(DetallePlayaActivity.EXTRA_TEMPERATURA, playa.getTemperatura());
        intent.putExtra(DetallePlayaActivity.EXTRA_VIENTO, playa.getViento());
        intent.putExtra(DetallePlayaActivity.EXTRA_LLUVIA, playa.getProbabilidadLluvia());
        startActivity(intent);
    }

    private void cargarPlayasFavoritas() {
        Set<String> idsFavoritos = favoritosManager != null
                ? favoritosManager.obtenerIdsFavoritos()
                : null;

        if (idsFavoritos == null || idsFavoritos.isEmpty()) {
            mostrarListaFavoritas(new ArrayList<>());
            return;
        }

        SupabaseHelper.fetchRows(this, "playa", new SupabaseHelper.DataCallback() {
            @Override
            public void onSuccess(String jsonResponse) {
                List<Playa> filtradas = parsearYFiltrarFavoritas(jsonResponse, idsFavoritos);
                runOnUiThread(() -> mostrarListaFavoritas(filtradas));
            }

            @Override
            public void onError(String errorMessage) {
                Log.e(TAG, "Error al cargar favoritos: " + errorMessage);
                runOnUiThread(() -> {
                    Toast.makeText(
                            FavoritosActivity.this,
                            "No se pudieron cargar tus favoritos",
                            Toast.LENGTH_SHORT
                    ).show();
                    mostrarListaFavoritas(new ArrayList<>());
                });
            }
        });
    }

    private List<Playa> parsearYFiltrarFavoritas(String jsonResponse, Set<String> idsFavoritos) {
        List<Playa> resultado = new ArrayList<>();
        if (jsonResponse == null || jsonResponse.trim().isEmpty()) {
            return resultado;
        }

        try {
            JSONArray array = new JSONArray(jsonResponse);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj == null) continue;

                String id = obj.optString("id", "");
                if (!idsFavoritos.contains(id)) continue;

                String nombre = obj.optString("nombre", "");
                String ubicacion = obj.optString("ubicacion", "");
                String bandera = obj.optString("bandera", "Verde");
                String temperatura = obj.optString("temperatura", "24°C");
                String viento = obj.optString("viento", "12 km/h");
                String lluvia = obj.optString("lluvia", "10%");
                int imagenRes = R.drawable.postiguet;

                resultado.add(new Playa(
                        id,
                        nombre,
                        ubicacion,
                        imagenRes,
                        bandera,
                        temperatura,
                        viento,
                        lluvia,
                        true
                ));
            }
        } catch (JSONException e) {
            Log.e(TAG, "Error al parsear JSON en FavoritosActivity", e);
        }

        return resultado;
    }

    private void mostrarListaFavoritas(List<Playa> favoritas) {
        if (adaptador != null) {
            adaptador.actualizarLista(favoritas);
        }
        boolean estaVacia = favoritas == null || favoritas.isEmpty();
        if (tvFavoritosVacio != null) {
            tvFavoritosVacio.setVisibility(estaVacia ? View.VISIBLE : View.GONE);
        }
        if (rvFavoritos != null) {
            rvFavoritos.setVisibility(estaVacia ? View.GONE : View.VISIBLE);
        }
    }
}
