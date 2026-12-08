<div align="center">
  <img src="app/src/main/res/drawable/nutriexpert_logo.png" alt="Logo de NutriExpert" width="112" />

  # 🌱 NutriExpert

  ### Registro y Estimación Nutricional Agrícola en Terreno

  **Duoc UC · DSY1105 — Desarrollo de Aplicaciones Móviles**  
  **Examen Transversal · 2026**

  Aplicación Android de apoyo a la nutrición vegetal, los cálculos de fertilización y la gestión de predios agrícolas.
</div>

---

## 👥 Integrantes

*Ordenados alfabéticamente por primer apellido:*

1. **Vicente Alejandro Araya Carrasco**
2. **José Manuel Donoso Rivas**
3. **Darío Néstor Antonio Tapia González**

## 📌 Presentación del caso

**Caso académico:** *Registro y Estimación Nutricional Agrícola en Terreno*.  
**Organización:** Consultora Gestión y Proyectos Limitada, dedicada a la asesoría, innovación y gestión de proyectos agrícolas.

El caso describe cómo, durante las visitas a predios, agricultores y asesores anotan manualmente el estado fenológico de los cultivos y los resultados de mediciones de suelo y agua. Posteriormente, los cálculos nutricionales y programas de fertirriego se elaboran mediante planillas, lo que retrasa el procesamiento de la información y aumenta el riesgo de errores o pérdida de registros.

**Problema a resolver:** disponer de una herramienta móvil que permita consultar datos relevantes y efectuar estimaciones nutricionales durante el trabajo en terreno, reduciendo la dependencia de anotaciones y cálculos manuales.

## 💡 Solución propuesta

**NutriExpert** es un prototipo de aplicación para teléfonos Android, desarrollado con **Kotlin, Jetpack Compose y Material Design 3**. Organiza herramientas de cálculo, consulta de fertilizantes, información meteorológica y registro de predios en una interfaz centralizada.

### Funcionalidades

| Módulo | Función |
|---|---|
| **Registro e inicio de sesión** | Permite registrar usuarios e iniciar sesión mediante un servicio remoto de autenticación. |
| **Inicio** | Presenta el acceso a los módulos y un resumen meteorológico cuando la ubicación y la conexión lo permiten. |
| **Cálculo inverso** | Estima dosis de fertilizantes a partir de una demanda nutricional introducida. |
| **Calculadora directa y estanques** | Calcula aportes nutricionales a partir de materiales y cantidades seleccionados. |
| **Distribución fenológica y operación de riego** | Permite distribuir aportes nutricionales entre etapas fenológicas y realizar cálculos relacionados con el riego. |
| **Catálogo de materiales** | Consulta información físico-química y nutricional de fertilizantes desde un catálogo incorporado a la aplicación. |
| **Mis predios** | Permite crear, consultar, editar y eliminar predios, con datos guardados localmente mediante Room/SQLite en el módulo desarrollado. |
| **Clima** | Consulta temperatura, humedad relativa y estado meteorológico mediante la API externa Open-Meteo. |

**Alcance:** NutriExpert es una propuesta académica para apoyar estimaciones; no sustituye un diagnóstico agronómico profesional ni una prescripción de fertilización validada en campo.

## 🧩 Arquitectura de la aplicación

La aplicación utiliza **Jetpack Compose** para la presentación, **ViewModels** para gestionar los estados y las validaciones, y **Repositories** para acceder a las fuentes de datos correspondientes. El módulo de predios se orienta al almacenamiento local y el acceso de usuarios a un servidor remoto.

```mermaid
flowchart TB
    UI["Pantallas · Jetpack Compose"]
    VM["ViewModels · estado y validaciones"]
    REP["Repositories"]
    ROOM[("Room / SQLite")]
    API["Servicio HTTP de usuarios"]
    AWS["Spring Boot · AWS EC2"]
    MARIA[("MariaDB")]
    CLIMA["ClimaApiService · HTTP"]
    METEO["Open-Meteo"]

    UI --> VM
    VM --> REP
    REP --> ROOM
    REP --> API
    API --> AWS
    AWS --> MARIA
    UI --> CLIMA
    CLIMA --> METEO
```

> **Precisión técnica:** en el código Android revisado, las solicitudes de usuarios y de clima se realizan con `HttpURLConnection` y JSON. No se presenta esa implementación como Retrofit. La integración del servicio de autenticación con Spring Boot y MariaDB se encuentra documentada por el equipo.

### Conexión con AWS

Según la guía técnica del equipo, el servicio de usuarios se desarrolló con **Java 17 y Spring Boot**, y se desplegó en una instancia **AWS EC2** conectada a **MariaDB**. Los endpoints documentados son:

| Método | Ruta | Propósito |
|---|---|---|
| `POST` | `/api/v1/usuarios/registro` | Registro de usuarios. |
| `POST` | `/api/v1/usuarios/login` | Autenticación y obtención del token de sesión. |
| `GET` | `/api/v1/usuarios/me` | Consulta autenticada, documentada para el servicio backend. |

El token obtenido tras el inicio de sesión se mantiene **en memoria** en la aplicación. La disponibilidad de registro e ingreso depende de que el servidor de AWS esté activo y de que su dirección sea accesible.

**Límites de la integración:** el módulo de predios guarda datos localmente; no se afirma una sincronización de predios con MariaDB. La guía del equipo describe una conexión **HTTP sin cifrar** para demostraciones académicas, por lo que no se deben utilizar credenciales personales o sensibles en ese entorno.

### Consulta de clima

El servicio meteorológico utiliza **Open-Meteo** para consultar condiciones actuales con coordenadas de ubicación. La interfaz solicita autorización del dispositivo antes de utilizar la ubicación; la consulta requiere conexión a internet.

## 🧭 Flujo de navegación

```mermaid
flowchart TD
    A["Splash / bienvenida"] --> B["Iniciar sesión"]
    B --> C["Crear cuenta"]
    C --> B
    B -->|"Autenticación correcta"| D["Inicio / menú principal"]
    D --> E["Cálculo inverso"]
    D --> F["Calculadora directa y estanques"]
    D --> G["Distribución fenológica y riego"]
    D --> H["Catálogo de materiales"]
    D --> I["Mis predios"]
    I --> J["Crear predio"]
    I --> K["Consultar / editar / eliminar"]
    J --> I
    K --> I
    D -->|"Cerrar sesión"| B
```

### Flujo de registro de un predio

```mermaid
flowchart LR
    A["Mis predios"] --> B["Nuevo predio"]
    B --> C["Ingresar nombre, sector, cultivo, etapa y superficie"]
    C --> D{"¿Datos válidos?"}
    D -->|"No"| C
    D -->|"Sí"| E["Guardar en Room / SQLite"]
    E --> F["Mostrar en listado"]
```

El acceso local de demostración desarrollado para **compilaciones Debug** permite probar predios sin iniciar sesión en AWS. **No está disponible en la APK Release firmada**, en la configuración revisada.

## 🛠️ Tecnologías empleadas

| Tecnología | Uso |
|---|---|
| Kotlin | Desarrollo de la aplicación Android. |
| Jetpack Compose / Material 3 | Pantallas y componentes de interfaz. |
| MVVM / StateFlow / corrutinas | Estados, validaciones y tareas asíncronas. |
| Navigation Compose | Navegación entre pantallas. |
| Room / SQLite | Persistencia local. |
| HTTP / JSON | Comunicación con los servicios externos. |
| Open-Meteo | Información meteorológica. |
| Java 17 / Spring Boot | Servicio remoto de usuarios documentado por el equipo. |
| AWS EC2 / MariaDB | Alojamiento y persistencia remota de usuarios según la guía técnica. |
| Gradle / Git / GitHub | Compilación y control de versiones. |

**Configuración Android del código revisado:** `minSdk 24`, `compileSdk 36` y `targetSdk 36`.

**Pruebas:** el proyecto contiene pruebas unitarias para motores de cálculo y validaciones. No se declara un porcentaje de cobertura sin una medición verificable.

## 📥 APK firmada — Examen Transversal

El equipo ha incorporado una **APK Release firmada** al repositorio para su instalación y revisión.

**🔗 [Acceder al repositorio y descargar la APK](https://github.com/DarioTapiaPy/NutriExpertApp)**

**Instalación:**

1. Abrir el repositorio desde el navegador del teléfono Android.
2. Localizar y descargar el archivo `.apk` entregado por el equipo.
3. Abrir el archivo descargado y autorizar la instalación desde esa fuente si Android lo solicita.
4. Instalar y ejecutar NutriExpert.

> **Importante para la evaluación:** la versión Release utiliza el inicio de sesión remoto, por lo que el servicio de AWS debe estar disponible para completar el acceso. El modo local de demostración corresponde a Debug.

## 📂 Organización del proyecto

```text
app/src/main/java/com/nutriexpert/app/
├── data/
│   ├── model/        # Modelos y catálogo de fertilizantes
│   ├── remote/       # Servicios HTTP y configuración de API
│   ├── repository/   # Acceso a datos
│   └── room/         # Persistencia Room / SQLite
├── di/               # Inyección manual: AppContainer
├── domain/           # Motores de cálculo
├── navigation/       # Navegación Compose
├── ui/
│   ├── components/   # Componentes reutilizables
│   ├── theme/        # Paleta y tema visual
│   ├── viewmodel/    # ViewModels
│   └── views/        # Pantallas
└── utils/            # Utilidades y validaciones
```

## 🎓 Información académica

- **Asignatura:** DSY1105 — Desarrollo de Aplicaciones Móviles.
- **Institución:** Duoc UC.
- **Instancia de evaluación:** Examen Transversal 2026.
- **Caso:** Registro y Estimación Nutricional Agrícola en Terreno.
- **Repositorio de entrega:** [DarioTapiaPy/NutriExpertApp](https://github.com/DarioTapiaPy/NutriExpertApp).

---

<div align="center">
  <strong>NutriExpert 🌿 · Herramientas digitales para la nutrición vegetal</strong>
</div>
