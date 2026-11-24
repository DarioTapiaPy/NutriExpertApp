# NutriExpert — modo demostración sin AWS

## Para qué sirve

Este cambio agrega **Entrar en modo demostración** a la pantalla de inicio de sesión **solo en compilaciones Debug** (las que ejecutas normalmente con ▶ Run en Android Studio). No tienes que crear cuentas ni encender EC2 para probar **Mis predios**.

- Correo ficticio de la sesión: `demo.predios@nutriexpert.local`.
- No requiere contraseña ni envía peticiones a Spring Boot para entrar.
- Los predios se guardan en **Room/SQLite** en el dispositivo, asociados a ese correo ficticio. Persisten al cerrar y volver a entrar a Demo, pero no se sincronizan con AWS.
- La sesión de demostración dura mientras vive el proceso Android; al reiniciar la app hay que pulsar de nuevo el botón (los predios seguirán en Room).
- El inicio de sesión y registro reales por AWS siguen intactos. Al hacer logout se borra la sesión activa, no los predios locales.
- En **Release** no se muestra el botón ni se permite `ingresarDemo()` porque el ViewModel verifica `BuildConfig.DEBUG`.

## Pasos de prueba

1. Abre `NutriExpertApp` en Android Studio.
2. Ejecuta la configuración **app** en su variante `debug` sobre teléfono real o emulador.
3. Desde login, pulsa **Entrar en modo demostración** sin rellenar correo ni contraseña.
4. En Inicio aparecerá el aviso **MODO DEMOSTRACIÓN**. Entra en **5. Mis predios**.
5. Crea un predio de prueba, edítalo y comprueba el listado. Si quieres, prueba la eliminación.
6. Cierra sesión, abre de nuevo el modo demostración y verifica que el predio continúa guardado.

Si aparece una solicitud para acceder a la ubicación, puedes rechazarla: el módulo de predios no la necesita. El clima es independiente y puede requerir internet.

## Precauciones

- Este acceso **no es una cuenta real**, no es un mecanismo de seguridad ni demuestra un backend de predios.
- Si te piden comprobar registro y login en Spring Boot, necesitas reactivar AWS y entrar con credenciales ficticias reales del backend.
- Las compilaciones Release excluyen esta entrada de pruebas, pero la seguridad final depende de implementar correctamente autenticación/autorización en el servidor, que aquí no modificamos.

## Archivos cambiados

- `app/build.gradle.kts`: habilita `BuildConfig` para distinguir Debug y Release.
- `data/repository/SesionRepository.kt`: sesión ficticia, token nulo, indicador demo.
- `ui/viewmodel/LoginViewModel.kt`: acción `ingresarDemo`, restringida a Debug.
- `ui/views/LoginScreen.kt`: botón y leyenda bajo el login real.
- `ui/viewmodel/InicioViewModel.kt`: expone el indicador demo.
- `ui/views/InicioScreen.kt`: avisa si la sesión es ficticia.
- `app/src/test/java/com/nutriexpert/app/data/repository/SesionRepositoryTest.kt`: pruebas del estado de sesión.

No se ha cambiado `RegistroViewModel`, `UsuarioApiService`, los endpoints del compañero, Room ni `Navigation.kt`.
