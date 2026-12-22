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
import androidx.appcompat.widget.SwitchCompat;

import com.example.vamosalaplaya.R;
import com.example.vamosalaplaya.core.ui.AsistenteVisibilidadContrasenia;
import com.example.vamosalaplaya.feature.playas.MainPlayasActivity;

public class PantallaInicioSesion extends AppCompatActivity {

    // Constantes para SharedPreferences. Estas constantes servirán para identificar las preferencias de inicio de sesión.
    private static final String PREFS_NOMBRE = "PreferenciasLogin";
    private static final String KEY_CORREO = "correo";
    private static final String KEY_CONTRASENA = "contrasena";
    private static final String KEY_RECORDAR_CUENTA = "recordarCuenta";

    // Componentes de la interfaz
    private EditText etCorreo;
    private EditText etContrasena;
    private SwitchCompat swRecordarCuenta;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.pantalla_inicio_sesion);

        // Inicializamos las vistas conectándolos con sus IDs del XML
        etCorreo = findViewById(R.id.etCorreo);
        etContrasena = findViewById(R.id.etContrasena);
        swRecordarCuenta = findViewById(R.id.swRecordarCuenta);
        Button btnIniciarSesion = findViewById(R.id.btnIniciarSesion);
        Button btnIniciarSinCuenta = findViewById(R.id.btnIniciarSinCuenta);
        Button btnCrearCuenta = findViewById(R.id.btnCrearCuenta);
        ImageButton btnToggleContrasena = findViewById(R.id.btnToggleContrasena);


        /**
- Inicializamos SharedPreferences.
- SharedPreferences --> Una clase que nos permite almacenar datos dentro del dispositivo mediante pares de clave-valor.
         */
        sharedPreferences = getSharedPreferences(PREFS_NOMBRE, Context.MODE_PRIVATE);

        // Cargamos los datos guardados previamente (si es que el usuario activó la opción de "Recordar Cuenta")
        cargarDatosGuardados();

        // Configuramos los eventos al hacer clic en los botones
        btnIniciarSesion.setOnClickListener(v -> iniciarSesion());
        btnIniciarSinCuenta.setOnClickListener(v -> {
            // Navegaremos directamente al menú principal sin validar ni guardar credenciales
            irAPantalla(MainPlayasActivity.class, false);
        });
        btnCrearCuenta.setOnClickListener(v -> {
            // Navegamos directamente a la pantalla de registro de cuenta
            irAPantalla(PantallaCrearCuenta.class, false);
        });

        // Añadimos la clase AsistenteVisibilidadContrasenia para vincular el evento de visibilidad de contraseña
        AsistenteVisibilidadContrasenia.vincularToggleContrasenia(etContrasena, btnToggleContrasena);
    }

    /**
- Metodo para cargar los datos guardados en SharedPreferences.
     */
    private void cargarDatosGuardados() {
        boolean recordar = sharedPreferences.getBoolean(KEY_RECORDAR_CUENTA, false);
        if (recordar) {
            String correoGuardado = sharedPreferences.getString(KEY_CORREO, "");
            String contrasenaGuardada = sharedPreferences.getString(KEY_CONTRASENA, "");

            etCorreo.setText(correoGuardado);
            etContrasena.setText(contrasenaGuardada);
            swRecordarCuenta.setChecked(true);
        }
    }

    /**
- Metodo para manejar el inicio de sesión.
     */
    private void iniciarSesion() {
        String correo = etCorreo.getText().toString().trim();
        String contrasena = etContrasena.getText().toString().trim();

        // Aviso al ususario sobre los campos vacíos en el correo y la contraseña para evitar que estos se queden vacíos
        if (TextUtils.isEmpty(correo)) {
            etCorreo.setError("Introduce tu correo electrónico");
            etCorreo.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(contrasena)) {
            etContrasena.setError("Introduce tu contraseña");
            etContrasena.requestFocus();
            return;
        }

        // Aquí guardamos o limpiamos las credenciales según el estado del Switch
        SharedPreferences.Editor editor = sharedPreferences.edit();
        if (swRecordarCuenta.isChecked()) {
            editor.putBoolean(KEY_RECORDAR_CUENTA, true);
            editor.putString(KEY_CORREO, correo);
            editor.putString(KEY_CONTRASENA, contrasena);
        } else {
            // Si el usuario desenmarca el switch, borramos los datos que han sido guardados
            editor.clear();
        }
        editor.apply();

        // Añadimos lógica de autenticación aquí

        // Si el inicio de sesión es correcto, navegamos al menú principal
        Toast.makeText(this, "Inicio de sesión correcto", Toast.LENGTH_SHORT).show();
        irAPantalla(MainPlayasActivity.class, true);
    }

    /**
- Metodo auxiliar para gestionar los saltos entre pantallas
- @param destino Clase de la Activity destino
- @param cerrarActual true si queremos evitar que el usuario vuelva al login pulsando "Atrás"
     */
    private void irAPantalla(Class<?> destino, boolean cerrarActual) {
        Intent intent = new Intent(PantallaInicioSesion.this, destino);
        startActivity(intent);
        if (cerrarActual) {
            finish();
        }
    }
}
