package com.example.vamosalaplaya.utils.network;

import android.app.Activity;
import android.util.Log;

import com.example.vamosalaplaya.utils.network.SupabaseConfig;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.Request;
import okhttp3.Response;

public class SupabaseHelper {

    private static final ExecutorService executor = Executors.newSingleThreadExecutor();

    public interface DataCallback {
        void onSuccess(String jsonResponse);
        void onError(String errorMessage);
    }

    public static void fetchRows(Activity activity, String tableName, DataCallback callback) {
        executor.execute(() -> {
            String url = SupabaseConfig.getRestUrl(tableName) + "?select=*";
            Request request = SupabaseConfig.authorizedRequest(url)
                    .get()
                    .build();

            try (Response response = SupabaseConfig.getClient().newCall(request).execute()) {
                String body = response.body() != null ? response.body().string() : "";

                if (response.isSuccessful()) {
                    activity.runOnUiThread(() -> callback.onSuccess(body));
                } else {
                    activity.runOnUiThread(() -> callback.onError("HTTP " + response.code() + ": " + body));
                }
            } catch (IOException e) {
                Log.e("SupabaseHelper", "Error en petición GET", e);
                activity.runOnUiThread(() -> callback.onError(e.getMessage()));
            }
        });
    }
}
