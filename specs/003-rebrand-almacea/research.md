# Research — Rebrand StoreFlow → Almacea

**Fecha**: 2026-11-30 · **Spec**: [spec.md](./spec.md)

Investigación hecha sobre el código real (`grep` de "StoreFlow"/"storeflow" en `app/src/`,
`play-store/` y `res/`). Cada decisión resuelve un punto del Technical Context del plan.

---

## R-1 — Qué se renombra y qué no (frontera visible / interno)

**Decisión**: se cambian **solo los textos que ve el usuario**. Todo identificador
interno conserva "storeflow".

| Se mantiene (interno) | Por qué |
|---|---|
| `applicationId = "cl.storeflow.app"` | FR-004. Cambiarlo crea otra app en Play. |
| `namespace` / paquete Kotlin `cl.storeflow.warehouse` | No es visible. Renombrarlo toca ~150 archivos sin aportar nada. |
| `AppDatabase.NOMBRE_DB = "storeflow.db"` | FR-008. Con otro nombre, Room abre una base vacía y los datos "desaparecen". |
| DataStore `"storeflow_datastore"` (`di/AppModule.kt:23`) | FR-008. Lo mismo para las preferencias (tema, onboarding visto, etc.). |
| `SyncWorker.WORK_NAME = "storeflow_sync"`, `PullWorker.WORK_NAME = "storeflow_pull"` | Con otro nombre, WorkManager deja corriendo el trabajo viejo y encola uno nuevo: sincronización duplicada. |
| `StoreFlowApp`, `Theme.StoreFlow`, `StoreFlowTheme`, `StoreFlowColoresExtendidos` | Nombres de clase y estilo. No se ven y hay riesgo de romper el manifest. |
| `R.raw.guia_storeflow` (nombre del recurso) | No se ve. El contenido del PDF es otro tema (R-6). |
| Tag de Crashlytics `"StoreFlow"` (`CrashlyticsTree.kt:13`) | Solo se ve en la consola de Firebase. |
| Mensaje `error("StoreFlowColoresExtendidos no proporcionados…")` (`Theme.kt:65`) | Error de programación, nunca llega a la UI. |

**Por qué**: el rebrand es de marca, no de código (spec, no-objetivos). Mantener los
identificadores hace que FR-008 se cumpla por construcción: no hay migración ni cambio de
almacenamiento.

**Alternativa descartada**: renombrar el paquete Kotlin a `cl.almacea.*`. No aporta nada al
usuario, genera un diff enorme y cambia la carpeta de esquemas Room
(`app/schemas/cl.storeflow.warehouse...`), de la que dependen `EsquemaInvariantesTest` y otros.

---

## R-2 — Inventario de textos visibles con "StoreFlow"

Todos son literales en Kotlin o recursos. Se reemplazan por "Almacea".

| Archivo:línea | Superficie | FR |
|---|---|---|
| `res/values/strings.xml:2` (`app_name`) | Nombre en el launcher y en la tarea reciente (manifest `android:label`) | FR-001 |
| `ui/auth/LoginScreen.kt:46` | **Wordmark** (Text grande del login) | FR-005 |
| `ui/auth/RegistroScreen.kt:56` | "Crea tu cuenta en StoreFlow" | FR-002 |
| `ui/ayuda/OnboardingDialog.kt:37` | "¡Bienvenido a StoreFlow!" | FR-002 |
| `ui/ayuda/GuiaPdf.kt:13` | Nombre de archivo `StoreFlow_Guia_Rapida.pdf` (aparece en el visor de PDF) | FR-002 |
| `ui/configuracion/ConfiguracionScreen.kt:145, 162, 177, 224` | Explicaciones, texto para compartir, "Guía rápida de StoreFlow" | FR-002, FR-007 |
| `ui/dashboard/DashboardScreen.kt:385` | Ayuda de usuarios | FR-002 |
| `ui/movimientos/MovimientosScreen.kt:419, 423` | Ayuda FEFO | FR-002 |
| `ui/productos/ProductosListScreen.kt:683, 733, 809` | Ayudas y encabezado del texto compartido "Inventario completo — StoreFlow" | FR-002 |
| `ui/alertas/AlertasScreen.kt:142` | Encabezado del texto compartido "Alertas — StoreFlow" | FR-002 |
| `ui/reportar/ReportarErrorScreen.kt:261, 268` | Encabezado y pie del reporte de error | FR-002, FR-007 |
| `ui/plan/AvisoPlanBanner.kt:23` | "Para recuperar tu plan, contacta a StoreFlow." | FR-002 |
| `ui/dashboard/DashboardScreen.kt:155` *(encontrado al implementar, T018)* | Contorno del wordmark del Dashboard `"STOREFLOW"` → `"ALMACEA"` | FR-005 |
| `ui/dashboard/DashboardScreen.kt:166-167` *(encontrado al implementar)* | **Segundo wordmark, bicolor**: `"STORE"` (cian) + `"FLOW"` (naranja) → `"ALMA"` + `"CEA"`. Mantiene la forma (S-2); la división está **por confirmar con el dueño**. S-2 suponía un solo wordmark: hay dos | FR-005 |

Hay un test que fija uno de estos literales: `constitucion/AntiSteeringApkTest.kt:60` usa
"Para recuperar tu plan, contacta a StoreFlow." como caso negativo del detector. Ese caso
se actualiza a "Almacea". Es un dato de prueba: el criterio del test no cambia.

**Hallazgo, se reporta y no se corrige**: `ReportarErrorScreen.kt:268` tiene la versión
escrita a mano (`"v1.0"`) en vez de usar `BuildConfig.VERSION_NAME`. Solo se cambia el nombre.

---

## R-3 — Notificaciones (FR-006 / SC-007)

**Hallazgo**: la app **no tiene notificaciones**. Sin `NotificationChannel`,
`NotificationCompat`, `NotificationManager` ni Firebase Messaging en `app/src/main`.

**Decisión**: FR-006 hoy **no tiene a qué aplicarse**. SC-007 (test instrumentado sobre
`NotificationChannel.name`) no se puede escribir porque no hay canal. Lo reemplaza el
escaneo de literales de R-5: si mañana se agrega una notificación con "StoreFlow" en un
literal, el test falla.

**Pendiente para la spec**: marcar FR-006 como "aplica cuando existan notificaciones" o
quitarlo (decide el dueño, por ejemplo con `/speckit-clarify`). No bloquea el plan.

---

## R-4 — Splash y pantalla "Acerca de" (FR-002 / FR-007 / SC-003)

**Hallazgo**: no hay pantalla splash (ni `SplashScreen` API ni Composable) ni pantalla "Acerca
de". Donde aparece la marca: el login (wordmark), el registro, el onboarding, la
configuración (incluye "Guía rápida") y el reporte de error.

**Decisión**: SC-003 se cumple con un **test unitario que escanea el código fuente**, no
con un test de UI de Compose sobre tres pantallas. Por qué:
- Los textos están escritos a mano en unas 10 pantallas. Un test de UI sobre splash,
  onboarding y "Acerca de" cubriría dos pantallas que no existen y dejaría fuera las demás.
- Ya existe un test igual en el repo: `AntiSteeringApkTest` extrae los literales de los `.kt`
  y falla si encuentra términos prohibidos. Corre en `pre-push` (puerta 1).
- No necesita emulador.

**Alternativa descartada**: tests `createComposeRule` por pantalla. Son lentos, requieren
dispositivo, no corren en `pre-push` y cubren menos.

---

## R-5 — Diseño del guard de marca (SC-001, SC-002, SC-003, SC-009)

**Decisión**: un test nuevo, `constitucion/MarcaAlmaceaTest.kt`, igual que
`AntiSteeringApkTest`. Contrato en [contracts/marca.md](./contracts/marca.md).
- Literales de `app/src/main/java/**/ui/**/*.kt` + `app/src/main/res/values*/strings.xml`
  → ninguno contiene `store\s*flow` (sin distinguir mayúsculas), salvo una lista
  explícita de excepciones (R-7).
- `strings.xml` → `app_name == "Almacea"`, y `AndroidManifest.xml` usa
  `android:label="@string/app_name"` en `<application>` y en la activity. Así se cumple SC-002
  sin dispositivo.
- `LoginScreen.kt` contiene el literal `"Almacea"` (wordmark, SC-009 automatizado: el
  wordmark es un `Text` de Compose, no una imagen).

**Desvío de la spec**: SC-002 pide un test *instrumentado* con `getApplicationLabel`. Se
reemplaza por la verificación de `strings.xml` + manifest, que corre en `pre-push`. La
etiqueta que ve el usuario se confirma en el dispositivo (quickstart, paso 3). Si el dueño
prefiere el test instrumentado, se agrega sin cambiar nada más.

---

## R-6 — Recursos binarios con la marca

| Recurso | Estado | Decisión |
|---|---|---|
| `res/raw/guia_storeflow.pdf` (20 KB) | El texto está comprimido o codificado y no se pudo extraer en esta sesión. Es muy probable que diga "StoreFlow". **No hay fuente en el repo** para regenerarlo. | Revisión manual (quickstart, paso 5). Si dice "StoreFlow", el dueño entrega un PDF nuevo y solo se reemplaza el archivo, manteniendo el nombre del recurso. |
| `play-store/storeflow_feature_graphic_1024x500.png` | **Dice "StoreFlow" en grande** (verificado visualmente). Se ve en la ficha pública de Play. | Fuera del repo de la app, pero es el mismo riesgo legal que FR-003. Se suma a la verificación manual SC-008: hay que subir un gráfico nuevo con "Almacea". No hay fuente editable en el repo. |
| `play-store/ic_launcher_512.png`, íconos `mipmap-*` | Ícono sin texto (formas de color). | No se tocan (A-2). |
| `play-store/capturas de pantalla/*` | Muestran la UI actual, que incluye el wordmark del login. | Se vuelven a capturar después del rebrand si alguna muestra "StoreFlow" (manual, SC-008). |

---

## R-7 — Excepciones permitidas del guard (residuos visibles fuera de alcance)

- `ConfiguracionScreen.kt:50` `DASHBOARD_URL = "https://storeflow-dashboard-bice.vercel.app"`.
  El usuario **ve** esta URL (y la comparte). Es del dashboard web, que S-1 deja fuera. Queda
  como **excepción explícita** del guard, con un comentario que la vincula a S-1. Cuando el
  dashboard cambie de dominio, se quita la excepción.

- `ui/theme/Theme.kt:65`, el mensaje de `error("StoreFlowColoresExtendidos no
  proporcionados…")`. Es un error de programación y no se muestra al usuario. Como está
  bajo `ui/**`, el escaneo lo vería, así que va como excepción con su motivo.

El tag de Crashlytics (`CrashlyticsTree.kt`) no está bajo `ui/**`, así que el escaneo no lo
alcanza y no necesita excepción.

---

## R-8 — Versión y upgrade (FR-008 / FR-009 / SC-004 / SC-005 / SC-006)

**Decisión**:
- `versionCode 5 → 6`, `versionName "1.1.0" → "1.2.0"`. Es MINOR porque cambia lo que ve el
  usuario y no la funcionalidad.
- **No hay CI** (constitución, "Alcance del nivel 3"). SC-006 se cumple con un test unitario
  que lee `app/build.gradle.kts` y verifica `versionCode > 5`, la constante del último
  `versionCode` en Producción, con comentario de dónde se actualiza. Corre en `pre-push`.
- SC-004: test unitario `BuildConfig.APPLICATION_ID == "cl.storeflow.app"` (en
  `testDebugUnitTest` no se aplica el sufijo `.sandbox`).
- SC-005: el rebrand **no toca nada de almacenamiento** (R-1), así que la garantía se
  divide en:
  1. Test unitario que fija los identificadores de los que dependen los datos:
     `NOMBRE_DB == "storeflow.db"`, el nombre del archivo DataStore y los `WORK_NAME`.
     Falla si alguien los renombra "de paso".
  2. **Prueba de upgrade real en dispositivo** (puerta de calidad 4 de la constitución):
     instalar vc 5 desde Play o el AAB anterior, crear datos, instalar vc 6 encima y
     comparar conteos (quickstart, paso 4).
  - El test automatizado "instalar el APK viejo sobre el nuevo" que describe SC-005 no se
    puede hacer con las herramientas del repo (no hay CI ni harness de APKs). Se reemplaza
    por 1 + 2.

---

## R-9 — Fuera de la app (S-5 / A-3)

No investigado en esta fase. Plantillas de correo de Supabase Auth, Edge Functions y
`supabase/`: la spec lo deja como ítem aparte. Queda como pendiente informado.
