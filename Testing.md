# Estrategia y Guía de Ejecución de Pruebas (QA) — FlorApp Móvil

Este documento consolida la estrategia integral de aseguramiento de la calidad (QA) de **FlorApp Móvil**, alineada con el estándar **IEEE 830**, las directrices de **ISTQB** y las pautas de accesibilidad **WCAG 2.1 / 2.2 (Nivel AA)**.

---

## Requisitos Previos del Entorno

* **IDE:** Android Studio (Iguana 2023.2.1 o superior).
* **JDK:** Versión 17 configurada en el proyecto (`Gradle JDK`).
* **Dispositivo de Prueba:** Emulador o teléfono físico (ej. Samsung Galaxy J7 / Android 8.0+) conectado por USB con **Depuración USB** habilitada.
* **Configuración del Dispositivo para Espresso:** Desactivar animaciones de pantalla para prevenir excepciones de sincronización (`PerformException` / `SecurityException`):

```bash
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
```

---

## 1. Pruebas Unitarias y de Aislamiento (JVM Local)

Evalúan la lógica de negocio, validaciones sintácticas y la reactividad de la arquitectura MVVM con LiveData/StateFlow sin requerir emulador ni backend real.

### Componentes Auditados

* **ContactoValidadorTest:** Validación sintáctica de nombres (sin símbolos/números), formatos RFC 5322 de correos electrónicos y longitud mínima de mensajes.
* **ContactoViewModelTest:** Comportamiento asíncrono y emisión reactiva de estados (`Enviando`, `Exito`, `Error`).
* **ContactoRepositoryTest:** Simulación de respuestas de red (`HTTP 201 Created`, `HTTP 400 Bad Request`, `HTTP 500`) aislando la capa de datos con `MockWebServer`.

### Ejecución desde Android Studio

1. En el panel de proyecto, navega a `app/src/test/java/com/ispc/florappmovil/`.
2. Haz clic derecho sobre el paquete `florappmovil` (o una clase específica).
3. Selecciona **"Run 'Tests in florappmovil'"**.

### Ejecución por Terminal (Gradle)

```bash
./gradlew testDebugUnitTest
```

### Ubicación del Reporte HTML

`app/build/reports/tests/testDebugUnitTest/index.html`

---

## 2. Pruebas Instrumentadas de UI y Accesibilidad (Espresso)

Ejecutan la aplicación en un dispositivo físico o emulador para validar la navegación, interacción de componentes y el cumplimiento estricto de accesibilidad en tiempo de ejecución.

### Componentes y Suites Auditadas

* **LoginFlujoCriticoTest:** Flujo completo de autenticación de usuario docente/administrador (`LoginActivity`), verificación de credenciales vía JWT, navegación fluida a `GaleriaActivity` y cierre de sesión con eliminación segura del token en `SessionManager`.
* **AccesibilidadCompletaTest:** Auditoría de accesibilidad en vivo integrando la regla:

```java
AccessibilityChecks.enable().setRunChecksFromRootView(true);
```

Evalúa de forma automática:
* Ratio de contraste cromático mínimo de **4.5:1** para texto normal y **3:1** para componentes gráficos (`TextContrastViewCheck`).
* Áreas táctiles mínimas de **48x48 dp** (`TouchTargetSizeViewCheck`) en botones de la `navbar` y tarjetas.
* Etiquetas descriptivas para TalkBack (`SpeakableTextPresentCheck` / `contentDescription`) en íconos, botones y campos `Spinner`.

### Ejecución desde Android Studio

1. Conecta el dispositivo físico o inicia el emulador.
2. Navega a `app/src/androidTest/java/com/ispc/florappmovil/`.
3. Haz clic derecho sobre la suite deseada (`LoginFlujoCriticoTest` o `AccesibilidadCompletaTest`) y selecciona **"Run..."**.

### Ejecución por Terminal (Gradle)

Para ejecutar todas las pruebas instrumentadas:

```bash
./gradlew connectedDebugAndroidTest
```

Para ejecutar únicamente la suite de accesibilidad:

```bash
./gradlew connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.ispc.florappmovil.accesibilidad.AccesibilidadCompletaTest
```

### Ubicación del Reporte HTML

`app/build/reports/androidTests/connected/index.html`

---

## 3. Pruebas de Integración y Seguridad API (Backend Django REST)

Verifican el ciclo de vida del token JWT, control de accesos basado en roles (RBAC) y prevención de vulnerabilidades de acceso directo no autorizado (IDOR), tanto mediante peticiones externas como desde la suite automatizada del servidor.

### A. Ejecución en Servidor Django (`APITestCase`)

La suite `BackendFlorAppSecurityTests` ubicada en `flora/tests.py` ejecuta **7 pruebas automatizadas** sobre una base de datos efímera aislada:

```bash
python manage.py test flora
```

* **Casos validados (`TC-API-SEC-01` a `TC-API-SEC-07`):**
  * `test_01_login_jwt_emision_exitosa` / `test_02_login_jwt_credenciales_invalidas`: Emisión de `access`/`refresh` (`200 OK`) y rechazo de clave errónea (`400 Bad Request`) en `/api/token/`.
  * `test_03_mis_especies_rechaza_peticion_anonima_401` / `test_04_mis_especies_ignora_parametro_url_sin_token`: Bloqueo anónimo (`401`/`403`) e invalidación de bypass por `?usuario_id=` en `/api/flora/especies/mis-especies/`.
  * `test_05_mis_especies_autenticado_retorna_solo_fichas_propias`: Aislamiento estricto por `request.user` (`200 OK`).
  * `test_06_modificacion_ficha_por_tercero_deniega_403` / `test_07_eliminacion_ficha_por_tercero_deniega_403`: Bloqueo Anti-IDOR (`403 Forbidden`) en `PUT` y `DELETE` sobre `/api/flora/especies/{id}/`.

### B. Ejecución con Newman (CLI / Postman)

```bash
newman run Postman/FlorApp_Security_Collection.json -e Postman/FlorApp_Local_Environment.json
```

* **Casos validados:**
  * Obtención de token (`POST /api/token/`) y tiempo de expiración.
  * Acceso público permitido a `/api/flora/especies/` y `/api/flora/categorias/`.
  * Denegación estricta (`HTTP 401 Unauthorized`) a endpoints de perfil y gestión sin cabecera `Authorization: Bearer <token>`.
  * Aislamiento de fichas de docente (`GET /api/flora/especies/mis-especies/`) impidiendo que un docente edite o elimine contenido de terceros.

### Ubicación del Reporte HTML

`FlorAppMovil\reportes\reporte-seguridad-florapp.html`

---

## 4. Matriz de Trazabilidad de Requisitos (RTM) y Casos Manuales

La totalidad de los casos de prueba manuales de caja negra, pruebas exploratorias, pruebas de resiliencia ante cortes de red (`TC-NET-ERR-01`) y validaciones defensivas de formularios están vinculados uno a uno con los requisitos funcionales del estándar **IEEE 830**:

* **Planilla Oficial:** [Matriz de Trazabilidad y Casos de Prueba QA — FlorApp](https://docs.google.com/spreadsheets/d/1QFcWaQ9GHkIbHVMBObtZgB1HdLWV78gz/edit?gid=718940714#gid=718940714)
* **Pestañas disponibles:**
  1. `QA Test Cases`: Especificación formal (Precondición, Pasos, Datos, Resultado Esperado y Obtenido).
  2. `Trazabilidad`: Mapeo Requisito IEEE 830 ↔ Caso de Prueba ↔ Activity Android ↔ Endpoint Django.
  3. `Resumen`: Métricas automáticas consolidadas.

---

## 5. Resumen del Estado de Calidad (Post-Remediación)

| Métrica | Valor | Observación |
| :--- | :---: | :--- |
| **Casos Totales Diseñados** | **70** | 58 base depurados + 5 ABM/Resiliencia + 7 `APITestCase` Django. |
| **Casos Ejecutados** | **70** | 100% del alcance planificado. |
| **Casos Aprobados (Pass)** | **70** | Cero defectos bloqueantes, críticos o altos pendientes. |
| **Casos Fallidos (Fail)** | **0** | Bugs de Splash, formularios y contrastes remediados exitosamente. |
| **Tasa de Éxito (% Pass)** | **100%** | Sobre la totalidad de casos ejecutados. |
| **Cobertura de Requisitos (IEEE 830)** | **100%** | Los 11 requisitos funcionales y 5 no funcionales están validados. |

### Desglose de Cobertura por Módulo

| Módulo | Diseñados | Ejecutados | Pass | Fail | % Cobertura |
| :--- | :---: | :---: | :---: | :---: | :---: |
| **Splash / Bienvenida** (`REQ-01`) | 4 | 4 | 4 | 0 | **100%** |
| **Login** (`REQ-02`) | 7 | 7 | 7 | 0 | **100%** |
| **Registro** (`REQ-03`) | 7 | 7 | 7 | 0 | **100%** |
| **Galería de Fichas** (`REQ-04`) | 5 | 5 | 5 | 0 | **100%** |
| **Contacto** (`REQ-05`) | 6 | 6 | 6 | 0 | **100%** |
| **Perfil** (`REQ-06`) | 6 | 6 | 6 | 0 | **100%** |
| **Navegación** (`REQ-07`) | 2 | 2 | 2 | 0 | **100%** |
| **Ingreso** (`REQ-08`) | 7 | 7 | 7 | 0 | **100%** |
| **Gestión Docente / Admin** (`REQ-09`, `10`, `11`) | 5 | 5 | 5 | 0 | **100%** |
| **Accesibilidad / UI** (`REQNF-01`) | 6 | 6 | 6 | 0 | **100%** |
| **Red / Resiliencia** (`REQNF-03`) | 1 | 1 | 1 | 0 | **100%** |
| **Seguridad / RBAC / IDOR** (`REQNF-05`) | 14 | 14 | 14 | 0 | **100%** |
| **TOTAL GENERAL** | **70** | **70** | **70** | **0** | **100%** |
