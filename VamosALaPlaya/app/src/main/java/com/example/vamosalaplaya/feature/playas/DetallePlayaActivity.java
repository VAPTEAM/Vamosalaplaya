package com.example.vamosalaplaya.feature.playas;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.vamosalaplaya.R;
import com.example.vamosalaplaya.core.network.SupabaseConfig;
import com.example.vamosalaplaya.data.repository.FavoritosManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.Request;
import okhttp3.Response;

public class DetallePlayaActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "extra_id";
    public static final String EXTRA_NOMBRE = "extra_nombre";
    public static final String EXTRA_UBICACION = "extra_ubicacion";
    public static final String EXTRA_IMAGEN_RES = "extra_imagen_res";
    public static final String EXTRA_BANDERA = "extra_bandera";
    public static final String EXTRA_TEMPERATURA = "extra_temperatura";
    public static final String EXTRA_VIENTO = "extra_viento";
    public static final String EXTRA_LLUVIA = "extra_lluvia";

    private static final String TAG = "DetallePlaya";

    // Implementado para ejecutar peticiones de red fuera del hilo principal de UI
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private FavoritosManager favoritosManager;

    private String idPlaya;
    private boolean esFavorita;

    private TextView tvNombre;
    private TextView tvUbicacion;
    private TextView tvEstadoClima;
    private TextView tvMeteorologiaDetalle;
    private ImageView ivImagen;
    private ImageButton btnVolverDetalle;
    private Button btnFavorito;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_playa);

        favoritosManager = new FavoritosManager(this);

        tvNombre = findViewById(R.id.tvDetalleNombre);
        tvUbicacion = findViewById(R.id.tvDetalleUbicacion);
        tvEstadoClima = findViewById(R.id.tvDetalleClima);
        tvMeteorologiaDetalle = findViewById(R.id.tvMeteorologiaSupabase);
        ivImagen = findViewById(R.id.ivDetallePlaya);
        btnFavorito = findViewById(R.id.btnToggleFavorito);


        // Implementado para recuperar los datos de la playa enviados desde la pantalla anterior
        Intent intent = getIntent();
        idPlaya = intent.getStringExtra(EXTRA_ID);
        String nombre = intent.getStringExtra(EXTRA_NOMBRE);
        String ubicacion = intent.getStringExtra(EXTRA_UBICACION);
        int imagenRes = intent.getIntExtra(EXTRA_IMAGEN_RES, R.drawable.postiguet);
        String bandera = intent.getStringExtra(EXTRA_BANDERA);

        if (tvNombre != null) {
            tvNombre.setText(nombre != null ? nombre : "");
        }
        if (tvUbicacion != null) {
            tvUbicacion.setText(ubicacion != null ? ubicacion : "");
        }
        if (ivImagen != null) {
            ivImagen.setImageResource(imagenRes);
        }
        if (tvEstadoClima != null) {
            tvEstadoClima.setText("Estado de bandera: " + (bandera != null && !bandera.isEmpty() ? bandera : "-"));
        }

        esFavorita = favoritosManager.esFavorita(idPlaya);
        actualizarTextoBotonFavorito();

        if (btnFavorito != null) {
            // Implementado para añadir o quitar la playa actual de favoritos
            btnFavorito.setOnClickListener(v -> {
                esFavorita = favoritosManager.alternarFavorita(idPlaya);
                actualizarTextoBotonFavorito();
                Toast.makeText(
                        this,
                        esFavorita ? "Añadida a favoritos" : "Quitada de favoritos",
                        Toast.LENGTH_SHORT
                ).show();
            });
        }

        if (idPlaya != null && !idPlaya.isEmpty()) {
            cargarMeteorologiaPorPlaya(idPlaya);
        } else if (tvMeteorologiaDetalle != null) {
            tvMeteorologiaDetalle.setText("Sin identificador de playa.");
        }
    }

    private void actualizarTextoBotonFavorito() {
        if (btnFavorito != null) {
            btnFavorito.setText(esFavorita ? "En favoritos" : "Guardar en favoritos");
        }
    }

    private void cargarMeteorologiaPorPlaya(String playaId) {
        // Implementado para consultar la meteorología filtrando por id_playa en Supabase
        String url = SupabaseConfig.getRestUrl("meteorologia")
                + "?id_playa=eq." + playaId + "&select=*";

        executorService.execute(() -> {
            Request request = SupabaseConfig.authorizedRequest(url).build();
            try (Response response = SupabaseConfig.getClient().newCall(request).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    String msg = "HTTP " + response.code();
                    runOnUiThread(() -> mostrarErrorMeteorologia(msg));
                    return;
                }

                String body = response.body().string();
                String textoFormateado = formatearMeteorologia(body);
                runOnUiThread(() -> {
                    if (tvMeteorologiaDetalle != null) {
                        tvMeteorologiaDetalle.setText(textoFormateado);
                    }
                });
            } catch (IOException e) {
                Log.e(TAG, "Error de red al consultar meteorologia", e);
                runOnUiThread(() -> mostrarErrorMeteorologia(e.getMessage()));
            }
        });
    }

    private String formatearMeteorologia(String jsonResponse) {
        try {
            JSONArray array = new JSONArray(jsonResponse);
            if (array.length() == 0) {
                return "Sin registros meteorológicos disponibles.";
            }

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.optJSONObject(i);
                if (item == null) continue;

                // Implementado para mostrar las columnas reales de public.meteorologia en pantalla
                String sensacion = item.optString("sensacion_termica", "-");
                String viento = item.optString("viento", "-");
                String lluvia = item.optString("probabilidad_lluvia", "-");
                String humedad = item.optString("humedad", "-");
                String presion = item.optString("presion_atmosferica", "-");
                String uv = item.optString("indice_uv", "-");

                sb.append("• Sensación térmica: ").append(sensacion).append(" °C\n")
                        .append("• Viento: ").append(viento).append(" km/h\n")
                        .append("• Prob. lluvia: ").append(lluvia).append(" %\n")
                        .append("• Humedad: ").append(humedad).append(" %\n")
                        .append("• Presión: ").append(presion).append(" hPa\n")
                        .append("• Índice UV: ").append(uv);
                if (i < array.length() - 1) {
                    sb.append("\n\n");
                }
            }
            return sb.toString();
        } catch (JSONException e) {
            Log.e(TAG, "Error al parsear meteorologia", e);
            return "No se pudo leer la meteorología.";
        }
    }

    private void mostrarErrorMeteorologia(String detalle) {
        Log.e(TAG, "Meteorologia error: " + detalle);
        if (tvMeteorologiaDetalle != null) {
            tvMeteorologiaDetalle.setText("Error al cargar meteorología.");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Implementado para liberar el hilo de red al cerrar la actividad
        executorService.shutdown();
    }
}
