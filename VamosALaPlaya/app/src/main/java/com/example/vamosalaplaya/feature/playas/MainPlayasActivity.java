package com.example.vamosalaplaya.feature.playas;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vamosalaplaya.R;
import com.example.vamosalaplaya.core.network.SupabaseHelper;
import com.example.vamosalaplaya.data.model.Playa;
import com.example.vamosalaplaya.data.repository.FavoritosManager;
import com.example.vamosalaplaya.feature.ajustes.AjustesActivity;
import com.example.vamosalaplaya.feature.ajustes.PerfilActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainPlayasActivity extends AppCompatActivity {

    private static final String TAG = "SupabasePlayas";
    private static final int COLOR_AZUL_CELESTE_SUAVE = Color.parseColor("#7DD3FC");

    private final List<Playa> listaCompletaPlayas = new ArrayList<>();
    private PlayaAdapter adaptador;
    private FavoritosManager favoritosManager;
    private EditText etBuscarPlayas;
    private TextView tvTituloDescubre;
    private TextView btnIrFavoritos;
    private ImageButton btnVolverFavoritos;
    private boolean soloFavoritos = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_playas);

        // Implementado para gestionar el estado local de playas favoritas entre pantallas
        favoritosManager = new FavoritosManager(this);

        RecyclerView rvPlayas = findViewById(R.id.rvPlayas);
        rvPlayas.setLayoutManager(new LinearLayoutManager(this));

        etBuscarPlayas = findViewById(R.id.etBuscarPlayas);
        tvTituloDescubre = findViewById(R.id.tvTituloDescubre);
        btnIrFavoritos = findViewById(R.id.btnIrFavoritos);

        // Implementado para abrir el detalle de la playa seleccionada al pulsar una fila
        this.adaptador = new PlayaAdapter(new ArrayList<>(), this::abrirDetallePlaya);
        rvPlayas.setAdapter(this.adaptador);

        // Modificar el color del toolbar de nuestro movil para cuando el fondo sea blanco que los iconos del movil sean oscuros
        android.view.Window window = getWindow();
        androidx.core.view.WindowInsetsControllerCompat controller =
                androidx.core.view.WindowCompat.getInsetsController(window, window.getDecorView());
        if (controller != null) {
            controller.setAppearanceLightStatusBars(true);
        }

        // Métodos
        prepararAperturaTeclado();
        configurarBuscador();
        configurarFavoritos();
        configurarAjustes();
        cargarPlayasDesdeSupabase();
        configurarPerfil();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Implementado para refrescar favoritos y filtros al volver desde otras pantallas
        if (!listaCompletaPlayas.isEmpty()) {
            sincronizarFavoritosEnMemoria();
            aplicarFiltros();
        }
    }

    private void abrirDetallePlaya(Playa playa) {
        if (playa == null) return;
        // Modificado para comprobar en Logcat si el clic en la tarjeta llega a lanzar el Intent
        Log.d(TAG, "Abriendo detalle para playa: " + playa.getNombre());

        // Implementado para enviar los datos básicos de la playa a DetallePlayaActivity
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

    private void cargarPlayasDesdeSupabase() {
        // Implementado para obtener el listado de playas desde la tabla public.playa
        SupabaseHelper.fetchRows(this, "playa", new SupabaseHelper.DataCallback() {
            @Override
            public void onSuccess(String jsonResponse) {
                List<Playa> playasParseadas = parsearPlayasJson(jsonResponse);
                runOnUiThread(() -> {
                    listaCompletaPlayas.clear();
                    listaCompletaPlayas.addAll(playasParseadas);
                    aplicarFiltros();
                });
            }

            @Override
            public void onError(String errorMessage) {
                Log.e(TAG, "Error al cargar playas: " + errorMessage);
                runOnUiThread(() -> Toast.makeText(
                        MainPlayasActivity.this,
                        "No se pudieron cargar las playas",
                        Toast.LENGTH_SHORT
                ).show());
            }
        });
    }

    private List<Playa> parsearPlayasJson(String jsonResponse) {
        List<Playa> resultado = new ArrayList<>();
        if (jsonResponse == null || jsonResponse.trim().isEmpty()) {
            return resultado;
        }

        try {
            JSONArray array = new JSONArray(jsonResponse);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj == null) continue;

                // Implementado para mapear las columnas reales de public.playa al modelo Playa
                String id = obj.optString("id_playa", String.valueOf(i + 1));
                String nombre = obj.optString("nombre", "");
                String ubicacion = obj.optString("ubicacion", "");
                String bandera = obj.optString("estado_bandera", "Verde");
                String temperatura = "-";
                String viento = "-";
                String lluvia = "-";
                boolean favorita = favoritosManager != null && favoritosManager.esFavorita(id);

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
                        favorita
                ));
            }
        } catch (JSONException e) {
            Log.e(TAG, "Error al parsear JSON de playa", e);
        }

        return resultado;
    }

    private void sincronizarFavoritosEnMemoria() {
        if (favoritosManager == null) return;
        for (Playa playa : listaCompletaPlayas) {
            playa.setEsFavorita(favoritosManager.esFavorita(playa.getId()));
        }
    }

    private void prepararAperturaTeclado() {
        if (etBuscarPlayas == null) return;
        etBuscarPlayas.setOnClickListener(v -> {
            etBuscarPlayas.requestFocus();
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.showSoftInput(etBuscarPlayas, InputMethodManager.SHOW_IMPLICIT);
            }
        });
    }

    private void configurarBuscador() {
        if (etBuscarPlayas == null) return;
        // Implementado para filtrar la lista en tiempo real al escribir en el buscador
        etBuscarPlayas.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                aplicarFiltros();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void configurarFavoritos() {
        if (btnIrFavoritos == null) return;
        // Implementado para alternar entre todas las playas y solo las favoritas
        btnIrFavoritos.setOnClickListener(v -> {
            soloFavoritos = !soloFavoritos;
            actualizarEstadoVistaFavoritos();
            aplicarFiltros();
        });
    }

    /**
     * Configura la acción al pulsar el botón de Ajustes en la barra inferior,
     * abriendo la pantalla {@link AjustesActivity} mediante un {@link Intent}.
     */
    private void configurarAjustes() {
        TextView btnIrAjustes = findViewById(R.id.btnIrAjustes);
        if (btnIrAjustes != null) {
            btnIrAjustes.setOnClickListener(v -> {
                Intent intent = new Intent(MainPlayasActivity.this, AjustesActivity.class);
                startActivity(intent);
            });
        }
    }

    // Para viajar al ajuste de perfil cuando cliquemos en el icono de perfil del MainPlayasActivity
    private void configurarPerfil() {
        ImageView ivPerfil = findViewById(R.id.ivPerfil);
        if (ivPerfil != null) {
            ivPerfil.setOnClickListener(v -> {
                Intent intent = new Intent(MainPlayasActivity.this, PerfilActivity.class);
                startActivity(intent);
            });
        }
    }

    private void salirDeFavoritos() {
        soloFavoritos = false;
        actualizarEstadoVistaFavoritos();
        aplicarFiltros();
    }

    /**
     * Actualiza el encabezado y la apariencia de {@code btnIrFavoritos} según el estado
     * de {@code soloFavoritos}.
     */
    private void actualizarEstadoVistaFavoritos() {
        if (btnVolverFavoritos == null) {
            btnVolverFavoritos = findViewById(R.id.btnVolverFavoritos);
            if (btnVolverFavoritos != null) {
                btnVolverFavoritos.setOnClickListener(v -> salirDeFavoritos());
            }
        }

        if (tvTituloDescubre != null) {
            tvTituloDescubre.setText(soloFavoritos ? "Playas favoritas" : "Descubre playas");
        }

        if (btnVolverFavoritos != null) {
            if (soloFavoritos) {
                btnVolverFavoritos.setVisibility(View.VISIBLE);
                btnVolverFavoritos.setAlpha(1f);
            } else {
                btnVolverFavoritos.setAlpha(0f);
                btnVolverFavoritos.setVisibility(View.GONE);
            }
        }

        if (btnIrFavoritos != null) {
            if (soloFavoritos) {
                btnIrFavoritos.setText("");
                btnIrFavoritos.setCompoundDrawablePadding(0);

                // Se ajusta el tamaño del drawable manualmente porque setCompoundDrawablesWithIntrinsicBounds
                // usaría su tamaño base (24dp) en lugar de igualarlo al icono de Ajustes.
                android.graphics.drawable.Drawable flecha =
                        androidx.core.content.ContextCompat.getDrawable(this, R.drawable.ic_flecha_atras);
                if (flecha != null) {
                    int sizePx = obtenerTamanoIconoAjustesPx();
                    flecha.setBounds(0, 0, sizePx, sizePx);
                    btnIrFavoritos.setCompoundDrawables(flecha, null, null, null);
                }

                // Se aplica tinte blanco porque ic_flecha_atras usa trazo oscuro (#0B314F)
                // sobre una barra inferior del mismo color.
                androidx.core.widget.TextViewCompat.setCompoundDrawableTintList(
                        btnIrFavoritos,
                        android.content.res.ColorStateList.valueOf(Color.WHITE)
                );
                btnIrFavoritos.setTextColor(COLOR_AZUL_CELESTE_SUAVE);
                btnIrFavoritos.setContentDescription("Volver a todas las playas");
            } else {
                int paddingPx = (int) (4 * getResources().getDisplayMetrics().density);
                btnIrFavoritos.setText("Favoritos");
                btnIrFavoritos.setCompoundDrawablePadding(paddingPx);
                btnIrFavoritos.setCompoundDrawablesWithIntrinsicBounds(
                        android.R.drawable.btn_star_big_on, 0, 0, 0
                );
                androidx.core.widget.TextViewCompat.setCompoundDrawableTintList(
                        btnIrFavoritos,
                        android.content.res.ColorStateList.valueOf(Color.WHITE)
                );
                btnIrFavoritos.setTextColor(Color.WHITE);
                btnIrFavoritos.setContentDescription("Favoritos");
            }
        }
    }

    /**
     * Obtiene en píxeles el ancho actual del drawable inicial de {@code btnIrAjustes}
     * para igualar el tamaño visual de la flecha; si aún no tiene bounds, usa 28dp como respaldo.
     */
    private int obtenerTamanoIconoAjustesPx() {
        TextView btnAjustes = findViewById(R.id.btnIrAjustes);
        if (btnAjustes != null) {
            android.graphics.drawable.Drawable[] drawables = btnAjustes.getCompoundDrawables();
            if (drawables[0] != null && drawables[0].getBounds().width() > 0) {
                return drawables[0].getBounds().width();
            }
        }
        return Math.round(28 * getResources().getDisplayMetrics().density);
    }

    private void aplicarFiltros() {
        String consulta = etBuscarPlayas != null && etBuscarPlayas.getText() != null
                ? etBuscarPlayas.getText().toString()
                : "";
        String textoNormalizado = normalizarTexto(consulta).trim();
        List<Playa> filtradas = new ArrayList<>();

        for (Playa playa : listaCompletaPlayas) {
            if (soloFavoritos && !playa.isFavorita()) {
                continue;
            }

            String nombre = normalizarTexto(playa.getNombre());
            String ubicacion = normalizarTexto(playa.getUbicacion());
            boolean coincideTexto = textoNormalizado.isEmpty()
                    || nombre.contains(textoNormalizado)
                    || ubicacion.contains(textoNormalizado);

            if (coincideTexto) {
                filtradas.add(playa);
            }
        }

        if (adaptador != null) {
            adaptador.actualizarLista(filtradas);
        }
    }

    private String normalizarTexto(String texto) {
        if (texto == null) return "";
        // Implementado para ignorar tildes y mayúsculas al buscar por nombre o ubicación
        String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinTildes.toLowerCase(Locale.ROOT);
    }
}