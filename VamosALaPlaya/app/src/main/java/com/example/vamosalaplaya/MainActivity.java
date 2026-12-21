package com.example.vamosalaplaya;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.vamosalaplaya.feature.ajustes.AjustesActivity;
import com.example.vamosalaplaya.feature.auth.PantallaInicioSesion;

public class MainActivity extends AppCompatActivity {


    public static final long INTERVALO_CARRUSEL_MS = 5000L; // 5 segundos
    private ImageView ivPlaya; // Elemento ImageView que relacionaremos con el elemento de activity_main.xml
    private Button btnEmpiezaAhora; // Elemento Button que relacionaremos con el elemento de activity_main.xml

    // Aquí guardamos todas las imágenes guardadas en res/drawable
    private final int[] carruselDeImagenes = {
            R.drawable.img_cala_portitxol,
            R.drawable.img_cala_del_tio_ximo,
            R.drawable.img_playa_de_la_fossa
    };

    private int indiceActual = 0; // Esta variable llevará la cuenta de qué posición del array carruselDeImagenes se está mostrando actualmente
    private final Handler handlerCarrusel = new Handler(Looper.getMainLooper()); // Programador de tareas para el carrusel que cambiará la imagen cada 5 segundos

    /**
     * Esta tarea se ejecutará en el hilo principal. Cada vez que toque cambiar de imagen ocurren tres cosas:
     * - Se avanza al siguiente índice y al final del array el módulo % hace que el índice vuelva automáticamente a 0 para que el carrusel realice un bucle.
     * - Luego se actualiza la imagen en el ImageView con la nueva imagen correspondiente.
     * - Finalmente, el programa Runnable() vuelve a ejecutarse cada 5 segundos indicado en INTERVALO_CARRUSEL_MS.
     */
    private final Runnable runnableCarrusel = new Runnable() {
        @Override
        public void run() {
            indiceActual = (indiceActual + 1) % carruselDeImagenes.length;

            // Transición de fundido: Fundido de salida (250ms), luego cambio de imagen y finalmente fundido de entrada (250ms)
            ivPlaya.animate().alpha(0f).setDuration(250).withEndAction(() -> {
                ivPlaya.setImageResource(carruselDeImagenes[indiceActual]);
                ivPlaya.animate().alpha(1f).setDuration(250).start();
            }).start();

            handlerCarrusel.postDelayed(this, INTERVALO_CARRUSEL_MS);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Relacionamos los elementos de la vista "activity_main" con las variables
        ivPlaya = findViewById(R.id.ivPlaya);
        btnEmpiezaAhora = findViewById(R.id.btnEmpiezaAhora);

        // Mostramos la primera imagen al iniciar
        ivPlaya.setImageResource(carruselDeImagenes[indiceActual]);

        // Navegamos a PantallaInicioSesion al pulsar el botón "Empieza Ahora ->"
        btnEmpiezaAhora.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, PantallaInicioSesion.class);
                startActivity(intent);
            }
        });

        Button btn_Ajustes = findViewById(R.id.btn_Ajustes);

        btn_Ajustes.setOnClickListener(v -> {
            Intent ajustesItent= new Intent(MainActivity.this, AjustesActivity.class);
            startActivity(ajustesItent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Iniciamos o reanudamos el carrusel cada 5 segundos
        handlerCarrusel.removeCallbacks(runnableCarrusel);
        handlerCarrusel.postDelayed(runnableCarrusel, INTERVALO_CARRUSEL_MS);
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Detenemos el temporizador cuando la pantalla no está visible
        handlerCarrusel.removeCallbacks(runnableCarrusel);

        // Detenemos la animación de la imagen
        ivPlaya.animate().cancel();
    }
}