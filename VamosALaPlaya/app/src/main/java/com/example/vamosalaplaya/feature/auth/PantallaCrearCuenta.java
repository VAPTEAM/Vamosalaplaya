package com.example.vamosalaplaya.feature.auth;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.vamosalaplaya.R;
import com.example.vamosalaplaya.core.ui.AsistenteVisibilidadContrasenia;

public class PantallaCrearCuenta extends AppCompatActivity {

    // Archivo SharedPreferences temporal para usuarios registrados localmente en la APP
    private static final String PREFS_USUARIOS = "UsuariosRegistrados";

    private EditText etNombreCompleto;
    private EditText etCorreoRegistro;
    private EditText etContrasenaRegistro;
    private EditText etConfirmarContrasena;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.pantalla_crear_cuenta);

        // Vinculamos los elementos de la interfaz con las variables correspondientes
        etNombreCompleto = findViewById(R.id.etNombreCompleto);
        etCorreoRegistro = findViewById(R.id.etCorreoRegistro);
        etContrasenaRegistro = findViewById(R.id.etContrasenaRegistro);
        etConfirmarContrasena = findViewById(R.id.etConfirmarContrasena);
        Button btnCrearCuentaRegistro = findViewById(R.id.btnCrearCuentaRegistro);
        Button btnIniciarSesion = findViewById(R.id.btnIrIniciarSesion);
        ImageButton btnToggleContrasenaRegistro = findViewById(R.id.btnToggleContrasenaRegistro);
        ImageButton btnToggleConfirmarContrasena = findViewById(R.id.btnToggleConfirmarContrasena);

        // Acción al pulsar el botón "Crear Cuenta ->"
        btnCrearCuentaRegistro.setOnClickListener(v -> validarYCrearCuenta());

        // Acción al pulsar el botón "Iniciar Sesión"
        btnIniciarSesion.setOnClickListener(v -> irAIniciarSesion());

        // Añadimos la clase AsistenteVisibilidadContrasenia para vincular el evento de visibilidad de contraseña en ambos campos
        AsistenteVisibilidadContrasenia.vincularToggleContrasenia(etContrasenaRegistro, btnToggleContrasenaRegistro);
        AsistenteVisibilidadContrasenia.vincularToggleContrasenia(etConfirmarContrasena, btnToggleConfirmarContrasena);
    }

    private void validarYCrearCuenta() {
        String nombre = etNombreCompleto.getText().toString().trim();
        String correo = etCorreoRegistro.getText().toString().trim();
        String contrasena = etContrasenaRegistro.getText().toString().trim();
        String confirmarContrasena = etConfirmarContrasena.getText().toString().trim();

        // Validamos el nombre completo
        if (TextUtils.isEmpty(nombre)) {
            etNombreCompleto.setError("Introduce tu nombre completo");
            etNombreCompleto.requestFocus();
            return;
        }

        // Validamos el correo electrónico (no vacío y debe contener "@")
        if (TextUtils.isEmpty(correo)) {
            etCorreoRegistro.setError("Introduce tu correo electrónico");
            etCorreoRegistro.requestFocus();
            return;
        }
        if (!correo.contains("@")) {
            etCorreoRegistro.setError("El correo electrónico debe contener @");
            etCorreoRegistro.requestFocus();
            return;
        }

        // Validamos la longitud de la contraseña (mínimo 8 caracteres))
        if (contrasena.length() < 8) {
            etContrasenaRegistro.setError("La contraseña debe tener al menos 8 caracteres");
            etContrasenaRegistro.requestFocus();
            return;
        }

        // Validamos que ambas contraseñas, en contraseña y repetir contraseña, coincidan
        if (!contrasena.equals(confirmarContrasena)) {
            etConfirmarContrasena.setError("Las contraseñas no coinciden");
            etConfirmarContrasena.requestFocus();
            return;
        }

        // Finalmente guardamos el usuario (temporalmente en local, luego será vía API a PostgreSQL)
        guardarUsuario(nombre, correo, contrasena);
    }

    private void guardarUsuario(String nombre, String correo, String contrasena) {
        /**
         * Guardamos los datos en SharedPreferences usando el correo como prefijo clave
         * Esto nos permite registrar varias cuentas distintas en el mismo dispositivo
         */
        SharedPreferences prefs = getSharedPreferences(PREFS_USUARIOS, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putString(correo + "_nombre", nombre);
        editor.putString(correo + "_correo", correo);
        editor.putString(correo + "_contrasena", contrasena);
        editor.apply();
        // TODO: A futuro se sustituirá este bloque anterior por una llamada HTTP al backend conectado con PostgreSQL

        Toast.makeText(this, "Cuenta creada con éxito", Toast.LENGTH_SHORT).show();
        irAIniciarSesion();
    }

    private void irAIniciarSesion() {
        Intent intent = new Intent(PantallaCrearCuenta.this, PantallaInicioSesion.class);
        // Evitamos acumular múltiples instancias de PantallaInicioSesion en la pila
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}
