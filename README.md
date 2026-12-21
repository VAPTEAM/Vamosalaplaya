# Vamosalaplaya

Desarrolladores: Miguel Rey García, Carlos Isael Cedeño Altamirano, Bryan Rodríguez Ramón
-

La APP tiene el objetivo de otorgar información sobre diferentes playas a los usuarios y de los servicios que se ofrecen en cada una de ellas, tales como servicio de salvamento, policía local, existencia de baños públicos, parques infantiles, entre otros.

La aplicación está dirigida principalmente a socorristas y a usuarios que desconocen las playas con las que no están familiarizados.

=======
Implementaciónes del LOGIN:
Encontramos 3 pantallas en la aplicación con sus 3 respectivos archivos .java:

  - activity_main.xml --> Diseño del inicio de la aplicación, la pantalla previa al inicio de sesión.

  ===
  
  - MainActivity.java --> Funcionalidades de la pantalla donde se encuentra un carrusel de imágenes (que cambia de imagen cada 5 segundos) y un botón que nos lleva a la pantalla de inicio de sesión.
  
  ===
  
  - pantalla_inicio_sesion.xml --> Diseño de una pantalla de log in donde el usuario debe añadir su correo electrónico y contraseña para poder entrar al menú principal.

  ===
  
  - PantallaInicioSesion.java --> Funcionalidades de la pantalla de inicio de sesión donde añadimos una clase SharedPreferences que nos permite almacenar datos dentro del dispositivo.
Métodos:
    - cargarDatosGuardados() --> Método para cargar los datos guardados en SharedPreferences.
    - iniciarSesion() --> Método para manejar el inicio de sesión. Es decir, si los campos están vacíos, el sistema avisa al usuario para que los añada. Además, guardamos o limpiamos las credenciales del usuario según el estado del Switch para "recordar cuenta".
    - irAPantalla() --> Método auxiliar para gestionar el salto de pantalla entre pantalla_inicio_sesion.xml y MainPlayasActivity / PantallaCrearCuenta.

  ===
    
  - pantalla_crear_cuenta.xml --> Diseño de pantalla donde el usuario puede crear una cuenta nueva con su nombre, correo electrónico y contraseña.

  ===
  
  - PantallaCrearCuenta.java --> Funcionalidades de la pantalla de creación de cuenta donde validamos y creamos una cuenta nueva al usuario.
Métodos:
    - validarYCrearCuenta() --> Método para validar y crear la cuenta de usuario.
    - guardarUsuario() --> Método donde guardamos los datos en SharedPreferences (por ahora).
    - irAIniciarSesion() --> Método de salto de pantalla hacia la pantalla de inicio de sesión.

=======
Implementaciones del MENÚ PRINCIPAL:

=======
Implementaciónes de AJUSTES:
Encontramos 4 archivos, 2 xml y 2 java:
  - activity_ajustes.xml: layout de la pantalla principal de los ajustes. En esta pantalla aparecen las distintas opciones que modificarán la aplicación.
  - activity_perfil.xml: layout de la pantalla para modificar características del perfil
  - Ajustes.java: clase que contiene las funcionalidades de activity_ajustes.xml
  - perfilActivity.java: clase que contiene las funcionalidades de activity_perfil.xml
