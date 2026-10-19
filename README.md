# NutriExpert — Primer avance Android (inicio de sesión)

Proyecto académico creado a partir de la **organización arquitectónica** de `DSY1105_2026-EA2-MisNotesAppMVVM` de la profesora. Se conservan las responsabilidades MVVM, `AppContainer`, navegación centralizada y Room para persistencia.

## Qué funciona

1. **Crear cuenta** con correo electrónico, contraseña y confirmación.
2. Validaciones por campo desde ViewModels: formato del email, contraseña con mínimo 8 caracteres, confirmación y correo duplicado.
3. **Iniciar sesión** con las cuentas creadas localmente; credenciales incorrectas muestran un mensaje de error.
4. Mostrar/ocultar contraseña, indicadores de carga y animaciones para retroalimentación visual.
5. **Pantalla de bienvenida** donde se muestra el correo autenticado y se puede cerrar sesión.
6. **Room/SQLite** persiste usuarios entre reinicios; la sesión actual se mantiene solo en memoria, como en el ejemplo.
7. Contraseñas almacenadas como derivaciones PBKDF2 con salt aleatoria en lugar de texto plano.

## Cómo abrir en Android Studio

1. Descomprime este archivo ZIP.
2. Abre **Android Studio > Open** y selecciona la carpeta `NutriExpert_Login_MVVM` (la que contiene `settings.gradle.kts`).
3. Espera a que finalice **Gradle Sync**. Requiere acceso a internet para descargar dependencias y un SDK Android con API 36, igual que el ejemplo docente.
4. Selecciona un emulador/dispositivo con Android 7.0 (API 24) o superior y ejecuta el módulo **app**.
5. En la primera ejecución, toca **Crear cuenta**, registra un correo de prueba y una contraseña de 8 o más caracteres. Vuelve al login e ingresa esas credenciales.
6. Prueba dejar campos vacíos, introducir un correo inválido, escribir una contraseña demasiado corta, usar credenciales incorrectas y crear una cuenta repetida.
7. Cierra y vuelve a abrir la app: la cuenta sigue disponible gracias a Room, aunque debes iniciar sesión nuevamente.

## Estructura (igual patrón del ejemplo)

```text
app/src/main/java/com/nutriexpert/app/
├── MainActivity.kt
├── MyApplication.kt
├── di/AppContainer.kt
├── navigation/Navigation.kt
├── data/
│   ├── room/              (UsuarioEntity, UsuarioDao, AppDatabase)
│   └── repository/        (UsuarioRepository, SesionRepository)
├── ui/
│   ├── components/        (CampoPassword, MarcaNutriExpert)
│   ├── theme/             (Color, Theme)
│   ├── viewmodel/         (Login, Registro, Inicio, AppViewModelProvider)
│   └── views/             (Login, Registro, Inicio)
└── utils/                 (Validaciones, PasswordSecurity)
```

La vista no valida ni llama a Room; los ViewModels manejan estado y validaciones; los repositorios acceden a Room. La navegación reside exclusivamente en `Navigation.kt`.

## Alcance y límites

**Esta es una primera etapa, no el producto terminado.** No están implementados cálculos, catálogo, predios, mediciones, sincronización con Spring Boot/Retrofit ni los dos recursos nativos de la rúbrica. Tampoco existe backend de autenticación ni recuperación de contraseñas. No uses datos ni contraseñas reales: son cuentas de **demostración local académica**, no una solución de producción.

La cuenta de prueba se crea desde el propio formulario, por lo que no hay contraseñas fijas publicadas en el código. Para reiniciar los registros, borra el almacenamiento de la app en el emulador.

## Revisión y entrega

- Abrir el proyecto y probarlo en un emulador o teléfono Android.
- Agregar las siguientes funcionalidades en *ramas nuevas* de GitHub, sin reescribir las pantallas actuales.
- Registrar tareas y Pull Requests auténticos del equipo en Trello/GitHub; este ZIP **no crea evidencia colaborativa retroactiva**.
- **No modificar el repositorio después del plazo de entrega**, según la pauta.

### Comprobación del código

Se han revisado estructura, rutas e importaciones del proyecto; **no fue posible compilar ni ejecutar un emulador dentro de este entorno**, que no cuenta con Android SDK. Realicen `Gradle Sync`, `Build` y pruebas manuales en Android Studio antes de entregar.
