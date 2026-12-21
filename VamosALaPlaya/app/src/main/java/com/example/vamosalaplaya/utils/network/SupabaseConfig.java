package com.example.vamosalaplaya.utils.network;

import com.example.vamosalaplaya.BuildConfig;
import okhttp3.OkHttpClient;
import okhttp3.Request;

// Configuracion de red para consultar la API REST de Supabase desde Java
public class SupabaseConfig {

    // Cliente compartido para reutilizar conexiones HTTP
    private static final OkHttpClient client = new OkHttpClient();

    public static OkHttpClient getClient() {
        return client;
    }

    // Arma la URL de una tabla: <SUPABASE_URL>/rest/v1/<tabla>
    public static String getRestUrl(String tableName) {
        return BuildConfig.SUPABASE_URL + "/rest/v1/" + tableName;
    }

    // Agrega las cabeceras apikey y Authorization con la clave publica del proyecto
    public static Request.Builder authorizedRequest(String url) {
        String key = BuildConfig.SUPABASE_PUBLISHABLE_KEY;
        return new Request.Builder()
                .url(url)
                .addHeader("apikey", key)
                .addHeader("Authorization", "Bearer " + key);
    }
}
