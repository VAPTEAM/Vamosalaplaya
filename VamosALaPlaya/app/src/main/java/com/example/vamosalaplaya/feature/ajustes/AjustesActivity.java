package com.example.vamosalaplaya.feature.ajustes;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.vamosalaplaya.R;
import com.example.vamosalaplaya.feature.playas.MainPlayasActivity;

public class AjustesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ajustes);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_ajustes), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        /*Declaración de botones*/
        ImageButton btn_Atras_Main = findViewById(R.id.btn_Atras_Main);
        Button Btn_cambio_perfil= findViewById(R.id.Btn_cambio_perfil);
        Button Btn_cambio_tema= findViewById(R.id.Btn_cambio_tema);
        Button Btn_cambio_idioma= findViewById(R.id.Btn_cambio_idioma);
        Button Btn_cambio_pass= findViewById(R.id.Btn_cambio_pass);
        Button Btn_cerrar_sesion= findViewById(R.id.Btn_cerrar_sesion);
        Button Btn_eliminar_cuenta= findViewById(R.id.Btn_eliminar_cuenta);


        btn_Atras_Main.setOnClickListener(v ->{
            Intent itent_Main= new Intent(AjustesActivity.this, MainPlayasActivity.class);
            startActivity(itent_Main);
        });

        Btn_cambio_perfil.setOnClickListener(v ->{
            Intent intentPerfil= new Intent(AjustesActivity.this, PerfilActivity.class);
            startActivity(intentPerfil);
        });

        /*Botones cuya funcionalidad está por implementar. Borrar la parte indicada*/
        Btn_cambio_tema.setOnClickListener(v-> {

            /*Borra esto cuando se implemente la funcionalidad*/
            new AlertDialog.Builder(AjustesActivity.this)
                    .setTitle("Alerta")
                    .setMessage("Funcionalidad por implementar. Disculpa las molestias")
                    .setPositiveButton("Aceptar", (dialog, which)->{
                        dialog.dismiss();
                    })
                    .show();
        });

        Btn_cambio_idioma.setOnClickListener(v-> {

            /*Borra esto cuando se implemente la funcionalidad*/
            new AlertDialog.Builder(AjustesActivity.this)
                    .setTitle("Alerta")
                    .setMessage("Funcionalidad por implementar. Disculpa las molestias")
                    .setPositiveButton("Aceptar", (dialog, which)->{
                        dialog.dismiss();
                    })
                    .show();
        });

        Btn_cambio_pass.setOnClickListener(v-> {

            /*Borra esto cuando se implemente la funcionalidad*/
            new AlertDialog.Builder(AjustesActivity.this)
                    .setTitle("Alerta")
                    .setMessage("Funcionalidad por implementar. Disculpa las molestias")
                    .setPositiveButton("Aceptar", (dialog, which)->{
                        dialog.dismiss();
                    })
                    .show();
        });

        Btn_cerrar_sesion.setOnClickListener(v-> {

            /*Borra esto cuando se implemente la funcionalidad*/
            new AlertDialog.Builder(AjustesActivity.this)
                    .setTitle("Alerta")
                    .setMessage("Funcionalidad por implementar. Disculpa las molestias")
                    .setPositiveButton("Aceptar", (dialog, which)->{
                        dialog.dismiss();
                    })
                    .show();
        });

        Btn_eliminar_cuenta.setOnClickListener(v-> {

            /*Borra esto cuando se implemente la funcionalidad*/
            new AlertDialog.Builder(AjustesActivity.this)
                    .setTitle("Alerta")
                    .setMessage("Funcionalidad por implementar. Disculpa las molestias")
                    .setPositiveButton("Aceptar", (dialog, which)->{
                        dialog.dismiss();
                    })
                    .show();
        });
    }
}
