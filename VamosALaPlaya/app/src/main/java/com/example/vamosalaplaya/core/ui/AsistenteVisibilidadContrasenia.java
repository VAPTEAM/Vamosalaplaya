package com.example.vamosalaplaya.core.ui;

import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.EditText;
import android.widget.ImageButton;
import com.example.vamosalaplaya.R;

/**
 * Esta clase sirve únicamente para generar un evento sobre el icono "ic_ojo_tachado" de los campos de contraseñas en pantalla_inicio_sesion.xml y pantalla_crear_cuenta.xml.
 * Esta es una clase reutilizable, pues es necesario en ambas pantallas mencionadas anteriormente, ya que necesitan la misma funcionalidad.
 * TODO: Funcionalidad -> Cada vez que se hace clic sobre el icono "ic_ojo_tachado" este cambia a "ic_ojo_sin_tachar" y además cambiará la visibilidad de la contraseña a carácteres (en vez de puntos).
 */
public class AsistenteVisibilidadContrasenia {

    public static void vincularToggleContrasenia(EditText editText, ImageButton toggleButton) {

        // Estado inicial: la contraseña se encuentra oculta
        final boolean[] esVisible = {false};

        toggleButton.setOnClickListener(v -> {

            // Guardamos la posición del cursor antes de cambiar la visibilidad
            int posicionCursor = editText.getSelectionEnd();

            // Cambiamos el estado de visibilidad de la contraseña para que siempre se muestre al inicio el icono "ic_ojo_tachado"
            esVisible[0] = !esVisible[0];

            if (esVisible[0]) {
                // Mostramos el texto gracias al metodo HideReturnsTransformationMethod y cambiamos el icono a "ic_ojo_sin_tachar"
                editText.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                toggleButton.setImageResource(R.drawable.ic_ojo_sin_tachar);
            } else {
                // Ocultamos el texto gracias al metodo PasswordTransformationMethod y cambiamos el icono a "ic_ojo_tachado"
                editText.setTransformationMethod(PasswordTransformationMethod.getInstance());
                toggleButton.setImageResource(R.drawable.ic_ojo_tachado);
            }

            // Finalmente, restauramos el cursor en la posición en la que estaba
            if (posicionCursor >= 0) {
                editText.setSelection(posicionCursor);
            }
        });
    }
}
