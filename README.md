
# FlorApp Móvil — Concientización sobre Flora Autóctona de Córdoba

&gt; **Aplicación Android Nativa (Java)** del ecosistema **FlorApp** para la consulta pública del catálogo botánico, gestión de fichas por docentes y administración integral de contenidos y usuarios.

---

## 1. Visión General y Roles

Proyecto integrador desarrollado para el **Instituto Superior Politécnico Córdoba (ISPC)** (*Tecnicatura Superior en Desarrollo Web y Aplicaciones Digitales*).

* **Modo Invitado:** Acceso directo para niños y estudiantes sin registro para explorar el catálogo, filtrar por categorías y enviar consultas en Contacto.
* **Modo Docente:** Inicio de sesión con JWT. Permite consultar el catálogo, editar su perfil y realizar ABM exclusivo sobre sus propias fichas botánicas (`GestionFichasActivity` / `ABMFichasActivity`).
* **Modo Administrador:** Control integral mediante `GestionFichasAdminActivity`, `GestionUsuariosAdminActivity` y `ABMUsuariosActivity`.

---

## 2. Arquitectura y Tecnologías

* **Lenguaje:** Java nativo (JDK 17, `minSdk 24`, `targetSdk 33`).
* **Red y Serialización:** Retrofit 2.9.0, OkHttp Logging Interceptor y Gson.
* **Seguridad Local:** `EncryptedSharedPreferences` (`androidx.security:security-crypto`) con `MasterKey` `AES256_GCM` en `SessionManager.java`.
* **Carga de Imágenes:** Glide 4.16.0.
* **Arquitectura de Pruebas:** JUnit 4, Mockito, `MockWebServer`, Espresso, `AccessibilityChecks` y Newman (Postman CLI).

---

## 3. Requisitos Previos

* **Android Studio:** Iguana / Jellyfish o superior.
* **JDK:** Java 17 configurado en *Gradle JDK*.
* **Dispositivo:** Teléfono físico con Android 8.0+ (API 26+) y Depuración USB habilitada, o Emulador AVD.
* **Backend:** Servidor Django en ejecución (ver instrucciones del repositorio `https://github.com/practica-ISPC-aplicaciones-para-moviles/aplicaciones-para-moviles-django-backend`).

---

## 4. Configuración de IPv4 Local para Teléfono Físico

La URL base del servidor se inyecta automáticamente en `BuildConfig.BASE_URL` desde `local.properties` (sin IPs hardcodeadas en el código fuente):

1. Conecta tu PC y tu teléfono a la **misma red Wi-Fi**.
2. En Windows, ejecuta `ipconfig` en la terminal y copia la **Dirección IPv4** del adaptador Wi-Fi (ej. `192.168.1.107`). *(No uses IPs de adaptadores virtuales como VirtualBox)*.
3. Abre `local.properties` en la raíz del proyecto Android y agrega al final:
```properties
   florapp.ip=192.168.1.107
```
---

*(Si no se define esta propiedad, Gradle usará* *10.0.2.2* *por defecto para el emulador).

* 4.Haz clic en **Sync Project with Gradle Files** y ejecuta la aplicación (**Run**). 
* 5.Asegúrate de que el backend Django esté corriendo con `python manage.py runserver 0.0.0.0:8000` y con esa IP incluida en `ALLOWED_HOSTS`.

---

## 5. Endpoints Consumidos por el Cliente Android (`FlorAppApi.java`)

| Acción en la App                | Método                         | Endpoint                                                                                 |
| ------------------------------- | ------------------------------ | ---------------------------------------------------------------------------------------- |
| Inicio de sesión (JWT)          | `POST`                         | `api/token/`                                                                             |
| Registro de nuevo docente       | `POST`                         | `api/usuarios/`                                                                          |
| Consulta y edición de perfil    | `GET`, `PUT`                   | `api/usuarios/{id}/`                                                                     |
| Listado global de especies      | `GET`                          | `api/flora/especies/`                                                                    |
| Listado de categorías           | `GET`                          | `api/flora/categorias/`                                                                  |
| Envío de formulario de contacto | `POST`                         | `api/interacciones/`                                                                     |
| Panel ABM Fichas y Usuarios     | `GET`, `POST`, `PUT`, `DELETE` | `api/flora/especies/`, `api/flora/especies/mis-especies/`, `api/usuarios/`, `api/roles/` |

---

## 6. Ejecución de Suites de Pruebas

### Pruebas Unitarias y MockWebServer (JVM Local)

```
./gradlew testDebugUnitTest

```

*Reporte:* `app/build/reports/tests/testDebugUnitTest/index.html`

### Pruebas Instrumentadas de UI y Accesibilidad (Espresso)

Desactivar animaciones en el dispositivo antes de correr:

```
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0

./gradlew connectedDebugAndroidTest
```

*Reporte:* `app/build/reports/androidTests/connected/index.html`

### Pruebas de Seguridad e Integración API (Newman)

```
newman run Postman/FlorApp_Security_Collection.json -e Postman/FlorApp_Local_Environment.json

```

*(Para más detalle, consultar* *Testing.md* *).*

---

## 7. Equipo de Desarrollo (1A&gt; DEVELOPERS)

* **Carlos Eduardo Balbastro** — Product Owner / Dev / Tester / Analista de Ciberseguridad
* **Ignacio Martín Bentivoglio** — Scrum Master / Dev / Tester / Analista de Ciberseguridad
* **Ruben Dario Bosque** — Dev / Tester / Analista de Ciberseguridad
* **Kiara Fernandez** — Dev / Tester / Analista de Ciberseguridad
* **Eric Victor Hugo Heredia** — Dev / Tester / Analista de Ciberseguridad
* **María Florencia Lorenzati** — Scrum Master / Dev / Tester / Analista de Ciberseguridad
