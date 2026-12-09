---

description: "Task list — Rebrand StoreFlow → Almacea (app Android)"
---

# Tasks: Rebrand StoreFlow → Almacea (app Android)

**Input**: Design documents from `specs/003-rebrand-almacea/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/marca.md, quickstart.md

**Tests**: la spec los pide (SC-001…SC-007). La forma de cada test sigue el plan (sección
"Desvíos respecto de la spec"): tests unitarios en `app/src/test/java/cl/storeflow/warehouse/constitucion/`
que escanean fuentes y corren en `pre-push`, más validación en dispositivo.

**Organization**: por historia de usuario (US1–US4 de la spec).

## Format: `[ID] [P?] [Story] Description`

- **[P]**: puede ir en paralelo (archivo distinto, sin dependencias pendientes)
- **[Story]**: historia de usuario a la que pertenece

## Path Conventions

- Código: `app/src/main/java/cl/storeflow/warehouse/` (abreviado `…/warehouse/`)
- Tests: `app/src/test/java/cl/storeflow/warehouse/constitucion/` (abreviado `…/constitucion/`)
- **Nunca** renombrar paquetes, clases, `storeflow.db`, `storeflow_datastore`, `WORK_NAME` ni `R.raw.guia_storeflow` (research R-1).

---

## Phase 1: Setup

**Purpose**: dejar el entorno listo. No hay inicialización de proyecto: el módulo `app` ya existe.

- [X] T001 Verificar que la rama activa sea `feat/rebrand-almacea` y que `git config core.hooksPath` devuelva `.githooks` (si no, ejecutar `git config core.hooksPath .githooks`)
- [X] T002 Correr `./gradlew testDebugUnitTest` en la rama sin cambios y registrar que está en verde (línea base para comparar)

---

## Phase 2: Foundational

**Purpose**: nada bloqueante. Las historias no comparten infraestructura nueva. Los dos
tests nuevos copian la forma de `…/constitucion/AntiSteeringApkTest.kt`
(`raiz` = primer directorio entre `.` y `..` que contenga `gradle/libs.versions.toml`;
`literales(archivo)` = strings entre comillas de líneas que no empiezan con `//`, `*` ni `/*`).

**Checkpoint**: se puede empezar US1 de inmediato.

---

## Phase 3: User Story 1 — "Almacea" en todas las superficies de la app (Priority: P1) 🎯 MVP

**Goal**: ningún texto visible de la app dice "StoreFlow". El launcher y el wordmark dicen "Almacea".

**Independent Test**: `./gradlew testDebugUnitTest --tests "cl.storeflow.warehouse.constitucion.MarcaAlmaceaTest"` en verde, más el quickstart, paso 3 (recorrido visual en el dispositivo).

### Tests for User Story 1 (escribir primero; deben FALLAR antes de T005)

- [X] T003 [US1] Crear `…/constitucion/MarcaAlmaceaTest.kt` (contrato C-1 de `contracts/marca.md`) con 4 tests:
  1. `sin marca vieja en los textos de UI`: recorre `app/src/main/java/cl/storeflow/warehouse/ui/**/*.kt` (`walkTopDown`, extensión `kt`), extrae `literales()` y falla si alguno coincide con `Regex("""store\s*flow""", RegexOption.IGNORE_CASE)` y no está en `excepciones`. El mensaje de fallo lista `archivo: literal`.
  2. `sin marca vieja en los recursos de texto`: el mismo regex sobre el contenido de `<string …>…</string>` de `app/src/main/res/values*/strings*.xml` (igual que `AntiSteeringApkTest.sin terminos de compra en los recursos de texto`).
  3. `nombre de la app es Almacea`: en `app/src/main/res/values/strings.xml`, el `<string name="app_name">` vale exactamente `Almacea`. Además, `app/src/main/AndroidManifest.xml` contiene `android:label="@string/app_name"` **al menos 2 veces** (en `<application>` y en la activity launcher).
  4. `wordmark del login es Almacea`: `literales(…/ui/auth/LoginScreen.kt)` contiene `"Almacea"`.
  - `excepciones` es un `Map<String, String>` literal → motivo, con exactamente 2 entradas: `"https://storeflow-dashboard-bice.vercel.app"` → "Dashboard web fuera de alcance (spec S-1); quitar cuando migre de dominio", y el literal completo del `error(...)` de `…/warehouse/ui/theme/Theme.kt:65` (copiarlo textual del archivo) → "Error de programación; nunca se muestra al usuario".
- [X] T004 [US1] Correr `./gradlew testDebugUnitTest --tests "cl.storeflow.warehouse.constitucion.MarcaAlmaceaTest"` y confirmar que **falla** listando los literales de research R-2 (prueba de que el detector funciona)

### Implementation for User Story 1

Reemplazar **solo** la palabra "StoreFlow" por "Almacea" en cada literal. No reescribir el resto del texto (no corregir voseo ni versiones: plan, "Alcance").

- [X] T005 [P] [US1] `app/src/main/res/values/strings.xml`: `app_name` → `Almacea` (no tocar `themes.xml` ni `Theme.StoreFlow`)
- [X] T006 [P] [US1] Wordmark: `…/warehouse/ui/auth/LoginScreen.kt:46` `text = "StoreFlow"` → `"Almacea"`
- [X] T007 [P] [US1] `…/warehouse/ui/auth/RegistroScreen.kt:56` → "Crea tu cuenta en Almacea"
- [X] T008 [P] [US1] `…/warehouse/ui/ayuda/OnboardingDialog.kt:37` → "¡Bienvenido a Almacea!"
- [X] T009 [P] [US1] `…/warehouse/ui/ayuda/GuiaPdf.kt:13` nombre de archivo en caché → `"Almacea_Guia_Rapida.pdf"` (no renombrar `R.raw.guia_storeflow`)
- [X] T010 [P] [US1] `…/warehouse/ui/configuracion/ConfiguracionScreen.kt` líneas 145, 162, 177, 224 → "Almacea". **No** cambiar `DASHBOARD_URL` (línea 50); agregarle encima el comentario `// Dominio del dashboard web: fuera del rebrand (specs/003-rebrand-almacea, S-1).`
- [X] T011 [P] [US1] `…/warehouse/ui/dashboard/DashboardScreen.kt:385` → "Almacea"
- [X] T012 [P] [US1] `…/warehouse/ui/movimientos/MovimientosScreen.kt` líneas 419 y 423 → "Almacea"
- [X] T013 [P] [US1] `…/warehouse/ui/productos/ProductosListScreen.kt` líneas 683, 733 y 809 → "Almacea" (en la 733, mantener "ingresás" tal cual: es un hallazgo reportado, no pedido)
- [X] T014 [P] [US1] `…/warehouse/ui/alertas/AlertasScreen.kt:142` → "⚠️ *Alertas — Almacea*"
- [X] T015 [P] [US1] `…/warehouse/ui/reportar/ReportarErrorScreen.kt` líneas 261 y 268 → "Almacea" (mantener `v1.0` tal cual: hallazgo reportado)
- [X] T016 [P] [US1] `…/warehouse/ui/plan/AvisoPlanBanner.kt:23` `PARA_RECUPERAR` → "Para recuperar tu plan, contacta a Almacea."
- [X] T017 [US1] `…/constitucion/AntiSteeringApkTest.kt:60`: el caso negativo "Para recuperar tu plan, contacta a StoreFlow." → "…contacta a Almacea." (depende de T016; solo cambia el dato, no el criterio)
- [X] T018 *(resultado: aparecieron 2 literales fuera de R-2 en `DashboardScreen.kt` — `"STOREFLOW"` y el wordmark bicolor `"STORE"`+`"FLOW"` — reemplazados por `"ALMACEA"` y `"ALMA"`+`"CEA"`; `MarcaAlmaceaTest` ahora también detecta las mitades sueltas)* [US1] `grep -rIn -i "store\s*flow" app/src/main/java/cl/storeflow/warehouse/ui app/src/main/res/values` → solo deben quedar las 2 excepciones de T003 y los nombres de símbolos (`StoreFlowTheme`, `StoreFlowColoresExtendidos`, imports `cl.storeflow.*`). Si aparece otro literal visible no listado en R-2, reemplazarlo y anotarlo en `research.md` R-2
- [X] T019 [US1] Correr `./gradlew testDebugUnitTest` completo: `MarcaAlmaceaTest` y `AntiSteeringApkTest` en verde, sin regresiones respecto de T002

**Checkpoint**: US1 completa y verificable sola (quickstart, paso 3).

---

## Phase 4: User Story 2 — Ficha de Play muestra "Almacea" (Priority: P1)

**Goal**: el canal público no muestra "StoreFlow" (FR-003, SC-008).

**Independent Test**: checklist del quickstart, paso 5, verificado en Play Console por el dueño.

> Tareas **manuales del dueño** en Play Console o con material fuera del repo. El agente no las ejecuta: las deja listadas y registra su estado.

- [ ] T020 [US2] (Dueño) Play Console → Presencia en Play Store → Ficha principal: nombre de la app → "Almacea"
- [ ] T021 [US2] (Dueño) Hacer y subir un gráfico destacado de 1024×500 con "Almacea" que reemplace al actual (`play-store/storeflow_feature_graphic_1024x500.png` dice "StoreFlow"; no hay fuente editable en el repo). Guardar el nuevo como `play-store/almacea_feature_graphic_1024x500.png`
- [ ] T022 [US2] (Dueño) Revisar las capturas de `play-store/capturas de pantalla/` y las publicadas. Volver a capturar las que muestran "StoreFlow" (por ejemplo, el login) con la build de US1
- [ ] T023 [US2] (Dueño) Tras la aprobación de Google, confirmar que la ficha pública muestra "Almacea" (SC-008)

**Checkpoint**: US2 se puede hacer en paralelo con US1. T022 necesita la build de US1 en un dispositivo.

---

## Phase 5: User Story 3 — Actualizar sin perder datos (Priority: P2)

**Goal**: instalar encima de vc 5 conserva Room, DataStore y la sesión (FR-008, SC-005).

**Independent Test**: `IdentidadCongeladaTest` en verde, más el quickstart, paso 4 (upgrade real).

### Tests for User Story 3

- [X] T024 [US3] Crear `…/constitucion/IdentidadCongeladaTest.kt` (contrato C-2) con los tests de almacenamiento. Fijan valores que ya existen, así que **pasan desde el primer día** y protegen contra cambios futuros:
  - `nombre de la base local no cambia`: `assertEquals("storeflow.db", AppDatabase.NOMBRE_DB)` (`cl.storeflow.warehouse.data.local.AppDatabase`)
  - `archivo de DataStore no cambia`: el texto de `app/src/main/java/cl/storeflow/warehouse/di/AppModule.kt` contiene `preferencesDataStoreFile("storeflow_datastore")`
  - `nombres de workers no cambian`: `assertEquals("storeflow_sync", SyncWorker.WORK_NAME)` y `assertEquals("storeflow_pull", PullWorker.WORK_NAME)` (`cl.storeflow.warehouse.data.sync`)
  - KDoc de la clase: "Si cambian, una actualización pierde los datos locales o duplica la sincronización (specs/003-rebrand-almacea, FR-008)."
- [X] T025 [US3] Correr `./gradlew testDebugUnitTest --tests "cl.storeflow.warehouse.constitucion.IdentidadCongeladaTest"` en verde. Prueba de que detecta: cambiar `NOMBRE_DB` a mano, ver que falla y revertir

### Validation for User Story 3

- [ ] T026 [US3] (Dueño, en dispositivo) Quickstart, paso 4, camino A o B: instalar vc 5, anotar conteos (productos, movimientos, bodegas) y tema, instalar la build con US1 encima sin desinstalar, verificar conteos iguales, sesión iniciada, tema conservado, un movimiento nuevo que sincroniza y un solo `storeflow_sync`

**Checkpoint**: US3 verificada. No hay código de producción: la garantía viene de no haber tocado el almacenamiento.

---

## Phase 6: User Story 4 — `applicationId` estable (Priority: P3)

**Goal**: el package sigue siendo `cl.storeflow.app` (FR-004, SC-004).

**Independent Test**: test `applicationId no cambia` en verde.

- [X] T027 [US4] En `…/constitucion/IdentidadCongeladaTest.kt` agregar `applicationId no cambia`: `assertEquals("cl.storeflow.app", cl.storeflow.warehouse.BuildConfig.APPLICATION_ID)` (corre sobre la variante debug, sin sufijo `.sandbox`). Depende de T024 (mismo archivo)
- [X] T028 [US4] Verificar que `app/build.gradle.kts` mantiene `applicationId = "cl.storeflow.app"` y `namespace = "cl.storeflow.warehouse"` sin cambios (`git diff main -- app/build.gradle.kts` muestra solo cambios de versión, después de T029)

---

## Phase 7: Polish & release

**Purpose**: versión, validación final y registro.

- [X] T029 `app/build.gradle.kts`: `versionCode = 5` → `6`, `versionName = "1.1.0"` → `"1.2.0"` (FR-009)
- [X] T030 En `…/constitucion/IdentidadCongeladaTest.kt` agregar `versionCode supera al de Produccion` (SC-006): constante `private val ULTIMO_VERSION_CODE_PRODUCCION = 5`, con comentario "Actualizar al publicar cada versión en Producción (mismo commit que .harness/ESTADO.md)". Leer `Regex("""versionCode\s*=\s*(\d+)""")` de `app/build.gradle.kts` y verificar que es `> ULTIMO_VERSION_CODE_PRODUCCION`. Depende de T027 y T029
- [X] T031 Correr `./gradlew testDebugUnitTest` completo en verde y `grep -ri "storeflow" app/src/main/res/values*/strings.xml` sin resultados (SC-001)
- [ ] T032 (Dueño, en dispositivo) Quickstart, paso 3: recorrido visual completo (launcher, recientes, login, registro, onboarding, configuración, compartir inventario y alertas, reporte de error, ayudas)
- [ ] T033 (Dueño) Quickstart, paso 5: abrir "Guía rápida" y revisar si el PDF dice "StoreFlow". Si lo dice, el dueño entrega el PDF nuevo y se reemplaza el **contenido** de `app/src/main/res/raw/guia_storeflow.pdf` sin renombrarlo
- [X] T034 Registrar el rebrand en `.harness/ESTADO.md`: versión 6/1.2.0, estado de T020–T023 y T033, y pendientes informados (S-5/A-3 correos Supabase, URL del dashboard, voseo en `ProductosListScreen.kt:733`, `v1.0` escrito a mano en `ReportarErrorScreen.kt:268`, FR-006 sin notificaciones)
- [ ] T035 Commits semánticos en inglés en la rama (por ejemplo, `feat(brand): rename user-facing StoreFlow to Almacea`, `test(brand): guard brand and frozen identifiers`, `chore(release): bump version to 1.2.0 (versionCode 6)`). Push, que dispara `pre-push`. El merge a `main` es solo después de la confirmación del dueño en dispositivo (puerta de calidad 3)

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (T001–T002)** → antes que todo.
- **Foundational**: vacía.
- **US1 (T003–T019)**: depende de Setup. Es el MVP.
- **US2 (T020–T023)**: independiente del código. T022 necesita la build de US1.
- **US3 (T024–T026)**: independiente de US1 en código. T026 necesita la build de US1 para que el upgrade sea el real.
- **US4 (T027–T028)**: T027 depende de T024 (mismo archivo).
- **Polish (T029–T035)**: T030 depende de T027 y T029. T032/T033 necesitan US1. T035 va al final.

### Within User Story 1

T003 → T004 (rojo) → T005–T016 en paralelo → T017 → T018 → T019 (verde).

### Parallel Opportunities

- T005–T016: 12 archivos distintos, todos [P].
- US2 (manual, dueño) en paralelo con todo el trabajo de código.
- US3 (T024) puede escribirse en paralelo con la implementación de US1 (archivo distinto).

## Parallel Example: User Story 1

```text
# Después de T004 (test en rojo), en paralelo:
T005 strings.xml          T006 LoginScreen.kt        T007 RegistroScreen.kt
T008 OnboardingDialog.kt  T009 GuiaPdf.kt            T010 ConfiguracionScreen.kt
T011 DashboardScreen.kt   T012 MovimientosScreen.kt  T013 ProductosListScreen.kt
T014 AlertasScreen.kt     T015 ReportarErrorScreen.kt T016 AvisoPlanBanner.kt
```

## Implementation Strategy

### MVP (US1)

1. Setup → US1 (T003–T019) → validar en dispositivo (quickstart, paso 3).
2. Con esto la app ya dice "Almacea" en todas partes. Falta el canal público (US2) y el cierre de la release.

### Incremental

1. US1 → US3/US4 (tests de identidad, no tocan producción) → Polish (versión).
2. US2 en paralelo, a cargo del dueño, hasta la aprobación de Google.
3. Una sola release: vc 6 / 1.2.0.

## Notes

- Cambio de alcance mínimo: en cada literal solo cambia la palabra de marca (constitución, "Alcance de los cambios").
- Los hallazgos (voseo, `v1.0` escrito a mano, PDF, feature graphic, URL del dashboard, correos Supabase) se **reportan** en T034, no se corrigen.
- No hay migración Room ni cambios en `supabase/`.
