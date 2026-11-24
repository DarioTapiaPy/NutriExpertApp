# NutriExpert · Etapa «Crear predio»

## Qué se hizo

Se integró **Mis predios** al inicio de la versión adjunta por el equipo (commit base `647275c`). Se pueden **crear, ver, editar y eliminar** predios, confirmando su eliminación. Los datos se guardan **en el teléfono con Room/SQLite**. Cada cuenta visualiza sus predios mediante el correo de la sesión activa.

El formulario pide nombre, tipo de cultivo, etapa fenológica y superficie en hectáreas. El sector de riego es opcional. Hay validaciones reactivas (nombre, longitud, selección, hectáreas positivas). Al crear se registra la fecha y hora del dispositivo.

**No se cambió** el login de AWS, el clima, los cálculos ni el catálogo. Tampoco se han creado endpoints de predios en Spring Boot: la guía AWS suministrada documenta únicamente endpoints de usuarios. No se anuncia sincronización remota.

## Cómo probarlo en Android Studio / teléfono real

1. Extrae el ZIP en una carpeta distinta de la versión de tu compañero.
2. Abre **NutriExpertApp** desde Android Studio y permite el Gradle Sync.
3. Conecta el teléfono Android con depuración USB (no es necesario el emulador).
4. Si el backend de usuarios no responde, pídele a tu compañero que revise su instancia AWS e IP actual en `data/remote/NutriApiConfig.kt` según su guía. No utilices contraseñas personales en la demo HTTP.
5. Ingresa con una cuenta de demostración al inicio, abre **5. Mis predios** y pulsa **Crear predio**.
6. Completa, por ejemplo: nombre **El Almendral**, sector **Norte**, cultivo **Palto**, etapa **Floración**, superficie **2,5**.
7. Guarda y comprueba que aparece una tarjeta con fecha y hora. Edita el sector y confirma que se actualiza. Elimina y confirma el diálogo.
8. Para probar persistencia, crea un predio, cierra por completo la app y vuelve a iniciar sesión con **la misma cuenta**: el predio debe permanecer. Después de iniciar sesión puedes poner el teléfono en modo avión y gestionar los predios localmente.

**Atención:** debido a que el login actual usa AWS y mantiene el token en memoria, la app **no permite iniciar una sesión nueva sin conexión**. Lo que funciona offline es **el módulo de predios una vez iniciada la sesión**.

## Si prefieres integrar sólo el parche

Desde la raíz del repositorio del proyecto actualizado, crea una rama:

```bash
git switch -c feat/predios-room
```

Después coloca `NutriExpert_Predios.patch` en la raíz y aplica:

```bash
git apply --check --ignore-whitespace NutriExpert_Predios.patch
git apply --ignore-whitespace NutriExpert_Predios.patch
```

Si falla `git apply --check --ignore-whitespace`, **no fuerces** la aplicación del parche. Puede indicar que algún archivo cambió tras el ZIP. En ese caso usa el ZIP completo como referencia o revisa las diferencias manualmente.

## Archivos de integración

- `data/room/PredioEntity.kt`, `PredioDao.kt`, `AppDatabase.kt`: tabla SQLite `predios`, consultas y migración v1 → v2 (mantiene `usuarios`).
- `data/repository/PredioRepository.kt`: acceso a Room.
- `domain/ValidacionPredio.kt`: validaciones puras.
- `ui/viewmodel/PrediosViewModel.kt`: estado, validaciones y operaciones.
- `ui/views/PrediosScreen.kt`: listado y formulario Compose.
- `di/AppContainer.kt`: registra `PredioRepository`.
- `ui/viewmodel/AppViewModelProvider.kt`: registra `PrediosViewModel`.
- `navigation/Navigation.kt`: registra ruta `predios`.
- `ui/views/InicioScreen.kt`: botón **5. Mis predios**.
- `app/src/test/.../ValidacionPredioTest.kt`: seis tests JUnit de reglas de negocio.

## Limitaciones deliberadas

- **No** hay integración de predios al backend AWS; no se documentaron ni se incluyeron los controladores de predios. **No inventamos rutas ni modificamos el microservicio de login.**
- Los predios se almacenan en cada dispositivo; no se sincronizan con otros teléfonos.
- Falta ejecutar el build de Android con el SDK del equipo. En este entorno sólo pudimos ejecutar 8 verificaciones de validación Kotlin con el compilador instalado y validar el SQL de migración con SQLite. No se certifica compilación completa ni cobertura del 80%.
- Si se desinstala la app se eliminan sus datos locales, salvo mecanismos externos de respaldo que no se implementaron aquí.

## Futuro paso recomendado (sin hacerlo ahora)

Cuando el compañero facilite el código del backend o el contrato REST específico para predios, se podrá incorporar un `PredioApiService` con Retrofit detrás del `PredioRepository` y agregar una política de sincronización. **No cambiar** `LoginScreen`, `RegistroScreen` ni `InicioScreen` más de lo necesario.
